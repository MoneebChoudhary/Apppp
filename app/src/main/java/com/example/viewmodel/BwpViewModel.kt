package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.data.local.AuditLogEntity
import com.example.data.local.ComplaintEntity
import com.example.data.local.ComplaintTimelineEntity
import com.example.data.local.DemoDataSeeder
import com.example.data.local.NotificationEntity
import com.example.data.local.SightingEntity
import com.example.data.local.TheftReportEntity
import com.example.data.local.TheftTimelineEntity
import com.example.data.local.UserEntity
import com.example.data.model.ComplaintCategory
import com.example.data.model.ComplaintStatusStage
import com.example.data.model.PoliceJurisdictionResult
import com.example.data.model.SightingVerificationStatus
import com.example.data.model.TheftCategory
import com.example.data.model.TheftStatusStage
import com.example.data.model.UserRole
import com.example.data.repository.AqiSnapshot
import com.example.data.repository.PublicTheftAlert
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AqiUiState {
    data object Loading : AqiUiState
    data class Ready(val snapshot: AqiSnapshot) : AqiUiState
}

data class DashboardMetrics(
    val totalComplaints: Int = 0,
    val pendingComplaints: Int = 0,
    val underReviewComplaints: Int = 0,
    val activeWorkComplaints: Int = 0,
    val resolvedComplaints: Int = 0,
    val activeTheftReports: Int = 0,
    val recoveredTheftReports: Int = 0
)

class BwpViewModel(private val container: AppContainer) : ViewModel() {

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _aqiState = MutableStateFlow<AqiUiState>(AqiUiState.Loading)
    val aqiState: StateFlow<AqiUiState> = _aqiState.asStateFlow()

    private val _jurisdictionResult = MutableStateFlow<PoliceJurisdictionResult?>(null)
    val jurisdictionResult: StateFlow<PoliceJurisdictionResult?> = _jurisdictionResult.asStateFlow()

    private val _resolvingStation = MutableStateFlow(false)
    val resolvingStation: StateFlow<Boolean> = _resolvingStation.asStateFlow()

    val allDemoUsers: StateFlow<List<UserEntity>> = container.authRepository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val complaints: StateFlow<List<ComplaintEntity>> = container.complaintRepository.allComplaints
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val theftReports: StateFlow<List<TheftReportEntity>> = container.theftRepository.allTheftReports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val publicAlerts: StateFlow<List<PublicTheftAlert>> = container.theftRepository.publicAlerts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sightings: StateFlow<List<SightingEntity>> = container.theftRepository.allSightings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allNotifications: StateFlow<List<NotificationEntity>> = container.database.notificationDao()
        .observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<AuditLogEntity>> = container.database.auditLogDao()
        .observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val visibleNotifications: StateFlow<List<NotificationEntity>> = combine(
        allNotifications,
        currentUser
    ) { list, user ->
        if (user == null) emptyList()
        else list.filter { it.targetUserId == null || it.targetUserId == user.id || user.role.isSuperAdmin || user.role.isPoliceStaff || user.role.isMunicipalStaff }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadNotificationCount: StateFlow<Int> = combine(visibleNotifications) { arr ->
        arr[0].count { !it.isRead }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val dashboardMetrics: StateFlow<DashboardMetrics> = combine(
        complaints,
        theftReports
    ) { cmpList, theftList ->
        DashboardMetrics(
            totalComplaints = cmpList.size,
            pendingComplaints = cmpList.count { it.status.isPending },
            underReviewComplaints = cmpList.count { it.status.isUnderReview },
            activeWorkComplaints = cmpList.count { it.status.isActiveWork },
            resolvedComplaints = cmpList.count { it.status.isResolved },
            activeTheftReports = theftList.count { it.status.isActiveCase && !it.isFlagged },
            recoveredTheftReports = theftList.count {
                it.status == TheftStatusStage.PROPERTY_RECOVERED || it.status == TheftStatusStage.CASE_CLOSED
            }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardMetrics())

    init {
        viewModelScope.launch(Dispatchers.IO) {
            DemoDataSeeder.seedIfEmpty(container.database)
        }
        refreshAqi()
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun loginWithCredentials(phone: String, password: String) {
        viewModelScope.launch {
            _authError.value = null
            container.authRepository.login(phone, password)
                .onSuccess { user ->
                    _currentUser.value = user
                    _snackbarMessage.value = "Signed in as ${user.fullName} (${user.role.shortBadge})"
                }
                .onFailure { err ->
                    _authError.value = err.message ?: "Authentication failed"
                }
        }
    }

    fun quickLoginUser(user: UserEntity) {
        viewModelScope.launch {
            _authError.value = null
            _currentUser.value = user
            container.database.auditLogDao().insert(
                AuditLogEntity(
                    actorUserId = user.id,
                    actorName = user.fullName,
                    actorRole = user.role,
                    action = "DEMO_QUICK_LOGIN",
                    targetId = user.id,
                    details = "Switched into demo role ${user.role.displayName}",
                    timestamp = System.currentTimeMillis()
                )
            )
            _snackbarMessage.value = "Demo session active: ${user.role.displayName}"
        }
    }

    fun switchRole(role: UserRole) {
        val matching = allDemoUsers.value.firstOrNull { it.role == role }
        if (matching != null) {
            quickLoginUser(matching)
        }
    }

    fun registerCitizen(
        fullName: String,
        cnic: String,
        phone: String,
        password: String
    ) {
        viewModelScope.launch {
            _authError.value = null
            container.authRepository.registerCitizen(fullName, cnic, phone, password)
                .onSuccess { user ->
                    _currentUser.value = user
                    _snackbarMessage.value = "Citizen account verified & signed in."
                }
                .onFailure { err ->
                    _authError.value = err.message ?: "Registration failed"
                }
        }
    }

    fun logout() {
        _currentUser.value = null
        _snackbarMessage.value = "Signed out securely."
    }

    fun observeComplaint(trackingId: String): Flow<ComplaintEntity?> =
        container.complaintRepository.observeComplaint(trackingId)

    fun observeComplaintTimeline(trackingId: String): Flow<List<ComplaintTimelineEntity>> =
        container.complaintRepository.observeTimeline(trackingId)

    fun observeTheftReport(caseId: String): Flow<TheftReportEntity?> =
        container.theftRepository.observeReport(caseId)

    fun observeTheftTimeline(caseId: String): Flow<List<TheftTimelineEntity>> =
        container.theftRepository.observeTimeline(caseId)

    fun observeSightingsForCase(caseId: String): Flow<List<SightingEntity>> =
        container.theftRepository.observeSightingsForCase(caseId)

    fun submitComplaint(
        title: String,
        category: ComplaintCategory,
        description: String,
        areaName: String,
        latitude: Double,
        longitude: Double,
        photoUri: String?,
        onSubmitted: (String) -> Unit
    ) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val id = container.complaintRepository.submitComplaint(
                reporterUserId = user.id,
                title = title,
                category = category,
                description = description,
                areaName = areaName,
                latitude = latitude,
                longitude = longitude,
                photoUri = photoUri
            )
            _snackbarMessage.value = "Complaint submitted: $id"
            onSubmitted(id)
        }
    }

    fun updateComplaintStatus(
        trackingId: String,
        newStage: ComplaintStatusStage,
        department: String,
        supervisorName: String,
        estimatedDate: String?,
        confirmedDate: String?,
        afterPhotoUri: String?,
        updateNote: String
    ) {
        val actor = _currentUser.value ?: return
        if (!actor.role.isMunicipalStaff && !actor.role.isSuperAdmin) {
            _snackbarMessage.value = "Unauthorized: Municipal staff permissions required."
            return
        }
        viewModelScope.launch {
            container.complaintRepository.updateComplaintStatus(
                trackingId = trackingId,
                newStage = newStage,
                department = department,
                supervisorName = supervisorName,
                estimatedDate = estimatedDate,
                confirmedDate = confirmedDate,
                afterPhotoUri = afterPhotoUri,
                updateNote = updateNote,
                actor = actor
            )
            _snackbarMessage.value = "$trackingId updated to ${newStage.label}"
        }
    }

    fun submitTheftReport(
        submittedFromBorrowedDevice: Boolean,
        category: TheftCategory,
        itemTitle: String,
        theftDateTimeDisplay: String,
        lastKnownArea: String,
        lastKnownLandmarkPrivate: String,
        latitude: Double,
        longitude: Double,
        incidentDescription: String,
        photoUri: String?,
        evidenceNotes: String,
        witnessInfoPrivate: String,
        policeStation: String,
        existingFirNumber: String,
        altContact: String,
        mobileBrand: String,
        mobileModel: String,
        itemColor: String,
        imei1: String,
        imei2: String,
        simNumberPrivate: String,
        serialNumber: String,
        identifyingMarks: String,
        vehicleType: String,
        vehicleMakeModel: String,
        registrationNumber: String,
        modelYear: String,
        chassisNumber: String,
        engineNumber: String,
        onSubmitted: (String) -> Unit
    ) {
        val victim = _currentUser.value ?: return
        viewModelScope.launch {
            val report = TheftReportEntity(
                caseId = "",
                victimUserId = victim.id,
                victimFullNamePrivate = victim.fullName,
                victimPhonePrivate = victim.phoneNumber,
                altContactPrivate = altContact.trim(),
                cnicVerifiedDemo = true,
                submittedFromBorrowedDevice = submittedFromBorrowedDevice,
                category = category,
                itemTitle = itemTitle.trim(),
                theftDateTimeDisplay = theftDateTimeDisplay.trim(),
                lastKnownArea = lastKnownArea,
                lastKnownLandmarkPrivate = lastKnownLandmarkPrivate.trim(),
                latitude = latitude,
                longitude = longitude,
                incidentDescription = incidentDescription.trim(),
                photoUri = photoUri,
                evidenceNotes = evidenceNotes.trim(),
                witnessInfoPrivate = witnessInfoPrivate.trim(),
                policeStation = policeStation.trim(),
                existingFirNumber = existingFirNumber.trim(),
                mobileBrand = mobileBrand.trim(),
                mobileModel = mobileModel.trim(),
                itemColor = itemColor.trim(),
                imei1 = imei1.trim(),
                imei2 = imei2.trim(),
                simNumberPrivate = simNumberPrivate.trim(),
                serialNumber = serialNumber.trim(),
                identifyingMarks = identifyingMarks.trim(),
                vehicleType = vehicleType.trim(),
                vehicleMakeModel = vehicleMakeModel.trim(),
                registrationNumber = registrationNumber.trim(),
                modelYear = modelYear.trim(),
                chassisNumber = chassisNumber.trim(),
                engineNumber = engineNumber.trim(),
                status = TheftStatusStage.AWAITING_VERIFICATION,
                isOfficiallyVerified = false,
                assignedOfficerId = null,
                assignedOfficerName = null,
                latestPublicUpdate = "Awaiting verification",
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            val caseId = container.theftRepository.submitTheftReport(report, victim)
            _snackbarMessage.value = "Stolen property report filed: $caseId"
            onSubmitted(caseId)
        }
    }

    fun updateTheftByPolice(
        caseId: String,
        newStage: TheftStatusStage,
        verified: Boolean,
        flagged: Boolean,
        assignedOfficerId: String?,
        assignedOfficerName: String?,
        privateNote: String,
        publicUpdate: String,
        recoveredPhotoUri: String?
    ) {
        val actor = _currentUser.value ?: return
        if (!actor.role.isPoliceStaff && !actor.role.isSuperAdmin) {
            _snackbarMessage.value = "Unauthorized: Police role required."
            return
        }
        viewModelScope.launch {
            container.theftRepository.updateTheftByPolice(
                caseId = caseId,
                newStage = newStage,
                verified = verified,
                flagged = flagged,
                assignedOfficerId = assignedOfficerId,
                assignedOfficerName = assignedOfficerName,
                privateNote = privateNote,
                publicUpdate = publicUpdate,
                recoveredPhotoUri = recoveredPhotoUri,
                actor = actor
            )
            _snackbarMessage.value = "Case $caseId updated (${newStage.label})"
        }
    }

    fun submitSighting(
        theftCaseId: String,
        observedArea: String,
        latitude: Double,
        longitude: Double,
        observedDateTime: String,
        description: String,
        photoUri: String?
    ) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            container.theftRepository.submitSighting(
                theftCaseId = theftCaseId,
                reporterUserId = user.id,
                observedArea = observedArea,
                latitude = latitude,
                longitude = longitude,
                observedDateTime = observedDateTime,
                description = description,
                photoUri = photoUri
            )
            _snackbarMessage.value = "Sighting sent securely to Police Safety Cell."
        }
    }

    fun reviewSighting(
        sightingId: Long,
        status: SightingVerificationStatus,
        officerNote: String
    ) {
        val actor = _currentUser.value ?: return
        if (!actor.role.isPoliceStaff && !actor.role.isSuperAdmin) {
            _snackbarMessage.value = "Unauthorized: Police role required."
            return
        }
        viewModelScope.launch {
            container.theftRepository.reviewSighting(sightingId, status, officerNote, actor)
            _snackbarMessage.value = "Sighting marked ${status.label}"
        }
    }

    fun markNotificationRead(id: Long) {
        viewModelScope.launch {
            container.database.notificationDao().markRead(id)
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            container.database.notificationDao().markAllRead()
        }
    }

    fun refreshAqi() {
        viewModelScope.launch {
            _aqiState.value = AqiUiState.Loading
            val snapshot = container.aqiRepository.fetchBahawalpurAqi()
            _aqiState.value = AqiUiState.Ready(snapshot)
        }
    }

    fun resolvePoliceStationForPin(lat: Double, lon: Double) {
        viewModelScope.launch {
            _resolvingStation.value = true
            val result = container.policeJurisdictionService.resolveForLocation(lat, lon)
            _jurisdictionResult.value = result
            _resolvingStation.value = false
        }
    }
}

class BwpViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BwpViewModel::class.java)) {
            return BwpViewModel(container) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
