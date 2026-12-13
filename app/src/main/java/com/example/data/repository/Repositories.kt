package com.example.data.repository

import com.example.data.local.AuditLogDao
import com.example.data.local.AuditLogEntity
import com.example.data.local.ComplaintDao
import com.example.data.local.ComplaintEntity
import com.example.data.local.ComplaintTimelineEntity
import com.example.data.local.NotificationDao
import com.example.data.local.NotificationEntity
import com.example.data.local.SightingEntity
import com.example.data.local.TheftDao
import com.example.data.local.TheftReportEntity
import com.example.data.local.TheftTimelineEntity
import com.example.data.local.UserDao
import com.example.data.local.UserEntity
import com.example.data.model.ComplaintCategory
import com.example.data.model.ComplaintStatusStage
import com.example.data.model.SightingVerificationStatus
import com.example.data.model.TheftCategory
import com.example.data.model.TheftStatusStage
import com.example.data.model.UserRole
import com.example.data.remote.OpenMeteoAqiApi
import com.example.data.remote.OpenMeteoWeatherApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Privacy-safe public alert projection: NEVER exposes victim CNIC, phone, residential address, or private police notes
data class PublicTheftAlert(
    val caseId: String,
    val category: TheftCategory,
    val itemTitle: String,
    val color: String,
    val vehicleMakeModel: String,
    val registrationNumber: String,
    val lastKnownArea: String,
    val latitude: Double,
    val longitude: Double,
    val theftDateTimeDisplay: String,
    val policeStation: String = "Police Station Civil Lines",
    val status: TheftStatusStage,
    val isOfficiallyVerified: Boolean,
    val latestPublicUpdate: String,
    val photoUri: String?,
    val updatedAt: Long,
    val isDemoRecord: Boolean
)

fun TheftReportEntity.toPublicAlert(): PublicTheftAlert = PublicTheftAlert(
    caseId = caseId,
    category = category,
    itemTitle = itemTitle,
    color = itemColor,
    vehicleMakeModel = vehicleMakeModel,
    registrationNumber = registrationNumber,
    lastKnownArea = lastKnownArea,
    latitude = latitude,
    longitude = longitude,
    theftDateTimeDisplay = theftDateTimeDisplay,
    policeStation = policeStation.ifBlank { "Police Station Civil Lines" },
    status = status,
    isOfficiallyVerified = isOfficiallyVerified,
    latestPublicUpdate = latestPublicUpdate,
    photoUri = photoUri,
    updatedAt = updatedAt,
    isDemoRecord = isDemoRecord
)

data class AqiHourlyPoint(val hourLabel: String, val usAqi: Int, val pm25: Double)

data class AqiSnapshot(
    val usAqi: Int,
    val europeanAqi: Int,
    val pm25: Double,
    val pm10: Double,
    val temperatureC: Double,
    val humidityPercent: Int,
    val classification: String,
    val healthRecommendation: String,
    val lastUpdatedLabel: String,
    val isLiveApi: Boolean,
    val hourlyPoints: List<AqiHourlyPoint>
)

interface AuthRepository {
    val allUsers: Flow<List<UserEntity>>
    suspend fun login(phone: String, password: String): Result<UserEntity>
    suspend fun registerCitizen(fullName: String, maskedCnic: String, phone: String, password: String): Result<UserEntity>
    suspend fun getUserById(id: String): UserEntity?
}

interface ComplaintRepository {
    val allComplaints: Flow<List<ComplaintEntity>>
    fun observeComplaint(trackingId: String): Flow<ComplaintEntity?>
    fun observeTimeline(trackingId: String): Flow<List<ComplaintTimelineEntity>>
    suspend fun submitComplaint(
        reporterUserId: String,
        title: String,
        category: ComplaintCategory,
        description: String,
        areaName: String,
        latitude: Double,
        longitude: Double,
        photoUri: String?
    ): String

    suspend fun updateComplaintStatus(
        trackingId: String,
        newStage: ComplaintStatusStage,
        department: String,
        supervisorName: String,
        estimatedDate: String?,
        confirmedDate: String?,
        afterPhotoUri: String?,
        updateNote: String,
        actor: UserEntity
    )
}

interface TheftRepository {
    val allTheftReports: Flow<List<TheftReportEntity>>
    val publicAlerts: Flow<List<PublicTheftAlert>>
    val allSightings: Flow<List<SightingEntity>>
    fun observeReport(caseId: String): Flow<TheftReportEntity?>
    fun observeTimeline(caseId: String): Flow<List<TheftTimelineEntity>>
    fun observeSightingsForCase(caseId: String): Flow<List<SightingEntity>>

    suspend fun submitTheftReport(report: TheftReportEntity, actor: UserEntity): String
    suspend fun updateTheftByPolice(
        caseId: String,
        newStage: TheftStatusStage,
        verified: Boolean,
        flagged: Boolean,
        assignedOfficerId: String?,
        assignedOfficerName: String?,
        privateNote: String,
        publicUpdate: String,
        recoveredPhotoUri: String?,
        actor: UserEntity
    )
    suspend fun submitSighting(
        theftCaseId: String,
        reporterUserId: String,
        observedArea: String,
        latitude: Double,
        longitude: Double,
        observedDateTime: String,
        description: String,
        photoUri: String?
    )
    suspend fun reviewSighting(
        sightingId: Long,
        status: SightingVerificationStatus,
        officerNote: String,
        actor: UserEntity
    )
}

interface AqiRepository {
    suspend fun fetchBahawalpurAqi(): AqiSnapshot
}

class LocalAuthRepository(
    private val userDao: UserDao,
    private val auditLogDao: AuditLogDao
) : AuthRepository {
    override val allUsers: Flow<List<UserEntity>> = userDao.observeAllUsers()

    override suspend fun login(phone: String, password: String): Result<UserEntity> {
        val cleanPhone = phone.trim()
        val user = userDao.authenticate(cleanPhone, password)
            ?: return Result.failure(IllegalArgumentException("Invalid mobile number or password."))
        auditLogDao.insert(
            AuditLogEntity(
                actorUserId = user.id,
                actorName = user.fullName,
                actorRole = user.role,
                action = "USER_LOGIN",
                targetId = user.id,
                details = "Authenticated in demo session as ${user.role.displayName}",
                timestamp = System.currentTimeMillis()
            )
        )
        return Result.success(user)
    }

    override suspend fun registerCitizen(
        fullName: String,
        maskedCnic: String,
        phone: String,
        password: String
    ): Result<UserEntity> {
        val cleanPhone = phone.trim()
        if (userDao.getByPhone(cleanPhone) != null) {
            return Result.failure(IllegalArgumentException("An account with this mobile number already exists."))
        }
        val newUser = UserEntity(
            id = "usr_${System.currentTimeMillis()}",
            fullName = fullName.trim(),
            maskedCnic = maskCnicForDemo(maskedCnic),
            phoneNumber = cleanPhone,
            passwordHash = password,
            role = UserRole.CITIZEN,
            departmentOrStation = "Bahawalpur Citizen",
            publicDisplayName = "Verified Citizen",
            isDemoAccount = true
        )
        userDao.insert(newUser)
        auditLogDao.insert(
            AuditLogEntity(
                actorUserId = newUser.id,
                actorName = newUser.fullName,
                actorRole = newUser.role,
                action = "CITIZEN_REGISTER",
                targetId = newUser.id,
                details = "Registered demo citizen account with OTP verification simulation.",
                timestamp = System.currentTimeMillis()
            )
        )
        return Result.success(newUser)
    }

    override suspend fun getUserById(id: String): UserEntity? = userDao.getUserById(id)

    private fun maskCnicForDemo(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return if (digits.length >= 13) {
            "${digits.substring(0, 5)}-***${digits.substring(8, 12)}-${digits.last()}"
        } else {
            "31202-***DEMO-1"
        }
    }
}

class RoomComplaintRepository(
    private val complaintDao: ComplaintDao,
    private val notificationDao: NotificationDao,
    private val auditLogDao: AuditLogDao
) : ComplaintRepository {
    override val allComplaints: Flow<List<ComplaintEntity>> = complaintDao.observeAllComplaints()

    override fun observeComplaint(trackingId: String): Flow<ComplaintEntity?> =
        complaintDao.observeByTrackingId(trackingId)

    override fun observeTimeline(trackingId: String): Flow<List<ComplaintTimelineEntity>> =
        complaintDao.observeTimeline(trackingId)

    override suspend fun submitComplaint(
        reporterUserId: String,
        title: String,
        category: ComplaintCategory,
        description: String,
        areaName: String,
        latitude: Double,
        longitude: Double,
        photoUri: String?
    ): String {
        val nextNum = 1001 + complaintDao.countComplaints()
        val trackingId = "BWP-CMP-$nextNum"
        val now = System.currentTimeMillis()
        val entity = ComplaintEntity(
            trackingId = trackingId,
            reporterUserId = reporterUserId,
            title = title.trim(),
            category = category,
            description = description.trim(),
            areaName = areaName,
            latitude = latitude,
            longitude = longitude,
            status = ComplaintStatusStage.SUBMITTED,
            assignedDepartment = category.defaultDepartment,
            supervisorDisplayName = "Pending Assignment",
            workStartDate = null,
            estimatedCompletionDate = "Within 3–5 Days (Est.)",
            confirmedCompletionDate = null,
            progressPercent = ComplaintStatusStage.SUBMITTED.defaultProgress,
            latestUpdate = "Complaint submitted and queued for municipal intake review.",
            beforePhotoUri = photoUri,
            afterPhotoUri = null,
            createdAt = now,
            updatedAt = now,
            isDemoRecord = true
        )
        complaintDao.insert(entity)
        complaintDao.insertTimeline(
            ComplaintTimelineEntity(
                trackingId = trackingId,
                stage = ComplaintStatusStage.SUBMITTED,
                note = "Citizen complaint registered for $areaName (Identity kept private).",
                actorDisplay = "Citizen Portal (Private Identity)",
                timestamp = now
            )
        )
        notificationDao.insert(
            NotificationEntity(
                targetUserId = reporterUserId,
                title = "Complaint Submitted: $trackingId",
                message = "$title in $areaName logged for ${category.defaultDepartment}.",
                categoryTag = "CIVIC",
                referenceId = trackingId,
                createdAt = now
            )
        )
        auditLogDao.insert(
            AuditLogEntity(
                actorUserId = reporterUserId,
                actorName = "Citizen",
                actorRole = UserRole.CITIZEN,
                action = "SUBMIT_COMPLAINT",
                targetId = trackingId,
                details = "Submitted ${category.label} in $areaName",
                timestamp = now
            )
        )
        return trackingId
    }

    override suspend fun updateComplaintStatus(
        trackingId: String,
        newStage: ComplaintStatusStage,
        department: String,
        supervisorName: String,
        estimatedDate: String?,
        confirmedDate: String?,
        afterPhotoUri: String?,
        updateNote: String,
        actor: UserEntity
    ) {
        val existing = complaintDao.getByTrackingId(trackingId) ?: return
        val now = System.currentTimeMillis()
        val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date(now))
        val updated = existing.copy(
            status = newStage,
            assignedDepartment = department.ifBlank { existing.assignedDepartment },
            supervisorDisplayName = supervisorName.ifBlank { existing.supervisorDisplayName },
            workStartDate = existing.workStartDate ?: if (newStage.stageNumber >= 6) dateStr else null,
            estimatedCompletionDate = estimatedDate ?: existing.estimatedCompletionDate,
            confirmedCompletionDate = if (newStage == ComplaintStatusStage.RESOLVED_VERIFIED) {
                confirmedDate ?: "$dateStr (Confirmed)"
            } else existing.confirmedCompletionDate,
            progressPercent = newStage.defaultProgress,
            latestUpdate = updateNote.ifBlank { "Status updated to ${newStage.label}" },
            afterPhotoUri = afterPhotoUri ?: existing.afterPhotoUri,
            updatedAt = now
        )
        complaintDao.update(updated)
        complaintDao.insertTimeline(
            ComplaintTimelineEntity(
                trackingId = trackingId,
                stage = newStage,
                note = updated.latestUpdate,
                actorDisplay = actor.publicDisplayName,
                timestamp = now
            )
        )
        notificationDao.insert(
            NotificationEntity(
                targetUserId = existing.reporterUserId,
                title = "${newStage.label}: $trackingId",
                message = updated.latestUpdate,
                categoryTag = "CIVIC",
                referenceId = trackingId,
                createdAt = now
            )
        )
        auditLogDao.insert(
            AuditLogEntity(
                actorUserId = actor.id,
                actorName = actor.fullName,
                actorRole = actor.role,
                action = "UPDATE_COMPLAINT_${newStage.name}",
                targetId = trackingId,
                details = "${newStage.label} (${updated.progressPercent}%) • Dept: ${updated.assignedDepartment}",
                timestamp = now
            )
        )
    }
}

class RoomTheftRepository(
    private val theftDao: TheftDao,
    private val notificationDao: NotificationDao,
    private val auditLogDao: AuditLogDao
) : TheftRepository {
    override val allTheftReports: Flow<List<TheftReportEntity>> = theftDao.observeAllTheftReports()
    override val publicAlerts: Flow<List<PublicTheftAlert>> =
        theftDao.observeAllTheftReports().map { list ->
            list.filter { !it.isFlagged }.map { it.toPublicAlert() }
        }
    override val allSightings: Flow<List<SightingEntity>> = theftDao.observeAllSightings()

    override fun observeReport(caseId: String): Flow<TheftReportEntity?> = theftDao.observeByCaseId(caseId)
    override fun observeTimeline(caseId: String): Flow<List<TheftTimelineEntity>> = theftDao.observeTimeline(caseId)
    override fun observeSightingsForCase(caseId: String): Flow<List<SightingEntity>> =
        theftDao.observeSightingsForCase(caseId)

    override suspend fun submitTheftReport(report: TheftReportEntity, actor: UserEntity): String {
        val nextNum = 1 + theftDao.countTheftReports()
        val caseId = "BWP-TH-${nextNum.toString().padStart(4, '0')}"
        val now = System.currentTimeMillis()
        val toSave = report.copy(
            caseId = caseId,
            victimUserId = actor.id,
            status = TheftStatusStage.AWAITING_VERIFICATION,
            isOfficiallyVerified = false,
            latestPublicUpdate = "Citizen-submitted report awaiting police verification (does not auto-register an official FIR).",
            createdAt = now,
            updatedAt = now,
            isDemoRecord = true
        )
        theftDao.insert(toSave)
        theftDao.insertTimeline(
            TheftTimelineEntity(
                caseId = caseId,
                stage = TheftStatusStage.REPORT_SUBMITTED,
                note = if (toSave.submittedFromBorrowedDevice) {
                    "Submitted from a borrowed device. Ownership bound strictly to victim account."
                } else {
                    "Stolen property report submitted by victim."
                },
                actorDisplay = "Victim Account (Identity Protected)",
                isOfficialAction = false,
                timestamp = now
            )
        )
        val stationLabel = toSave.policeStation.ifBlank { "Police Station Civil Lines" }
        theftDao.insertTimeline(
            TheftTimelineEntity(
                caseId = caseId,
                stage = TheftStatusStage.AWAITING_VERIFICATION,
                note = "Auto-routed to $stationLabel for jurisdiction verification before official status upgrade.",
                actorDisplay = "Safety Intake System",
                isOfficialAction = false,
                timestamp = now + 500
            )
        )
        notificationDao.insert(
            NotificationEntity(
                targetUserId = actor.id,
                title = "Theft Report Submitted: $caseId",
                message = "${toSave.itemTitle} near ${toSave.lastKnownArea} routed to $stationLabel.",
                categoryTag = "THEFT",
                referenceId = caseId,
                createdAt = now
            )
        )
        auditLogDao.insert(
            AuditLogEntity(
                actorUserId = actor.id,
                actorName = actor.fullName,
                actorRole = actor.role,
                action = "SUBMIT_THEFT_REPORT",
                targetId = caseId,
                details = "${toSave.category.label} in ${toSave.lastKnownArea} -> $stationLabel (Borrowed device: ${toSave.submittedFromBorrowedDevice})",
                timestamp = now
            )
        )
        return caseId
    }

    override suspend fun updateTheftByPolice(
        caseId: String,
        newStage: TheftStatusStage,
        verified: Boolean,
        flagged: Boolean,
        assignedOfficerId: String?,
        assignedOfficerName: String?,
        privateNote: String,
        publicUpdate: String,
        recoveredPhotoUri: String?,
        actor: UserEntity
    ) {
        val existing = theftDao.getByCaseId(caseId) ?: return
        val now = System.currentTimeMillis()
        val updated = existing.copy(
            status = newStage,
            isOfficiallyVerified = verified || existing.isOfficiallyVerified,
            isFlagged = flagged,
            assignedOfficerId = assignedOfficerId ?: existing.assignedOfficerId,
            assignedOfficerName = assignedOfficerName ?: existing.assignedOfficerName,
            privateInvestigationNotes = privateNote.ifBlank { existing.privateInvestigationNotes },
            recoveredPhotoUri = recoveredPhotoUri ?: existing.recoveredPhotoUri,
            latestPublicUpdate = publicUpdate.ifBlank { "Updated to ${newStage.label} by authorized police unit." },
            updatedAt = now
        )
        theftDao.update(updated)
        theftDao.insertTimeline(
            TheftTimelineEntity(
                caseId = caseId,
                stage = newStage,
                note = updated.latestPublicUpdate,
                actorDisplay = actor.publicDisplayName,
                isOfficialAction = true,
                timestamp = now
            )
        )
        notificationDao.insert(
            NotificationEntity(
                targetUserId = existing.victimUserId,
                title = "${newStage.label}: $caseId",
                message = updated.latestPublicUpdate,
                categoryTag = "THEFT",
                referenceId = caseId,
                createdAt = now
            )
        )
        if (newStage == TheftStatusStage.VERIFIED && !existing.isOfficiallyVerified && !flagged) {
            notificationDao.insert(
                NotificationEntity(
                    targetUserId = null,
                    title = "STOLEN ${existing.category.label.uppercase()} ALERT — ${existing.lastKnownArea}",
                    message = "${existing.itemTitle} ($caseId) verified. Do not confront; report sightings safely.",
                    categoryTag = "ALERT",
                    referenceId = caseId,
                    createdAt = now + 100
                )
            )
        }
        auditLogDao.insert(
            AuditLogEntity(
                actorUserId = actor.id,
                actorName = actor.fullName,
                actorRole = actor.role,
                action = "POLICE_UPDATE_${newStage.name}",
                targetId = caseId,
                details = "Verified=${updated.isOfficiallyVerified}, Flagged=$flagged, Officer=${updated.assignedOfficerName ?: "Unassigned"}",
                timestamp = now
            )
        )
    }

    override suspend fun submitSighting(
        theftCaseId: String,
        reporterUserId: String,
        observedArea: String,
        latitude: Double,
        longitude: Double,
        observedDateTime: String,
        description: String,
        photoUri: String?
    ) {
        val now = System.currentTimeMillis()
        theftDao.insertSighting(
            SightingEntity(
                theftCaseId = theftCaseId,
                reporterUserId = reporterUserId,
                observedArea = observedArea,
                latitude = latitude,
                longitude = longitude,
                observedDateTime = observedDateTime,
                description = description.trim(),
                photoUri = photoUri,
                verificationStatus = SightingVerificationStatus.PENDING_REVIEW,
                createdAt = now
            )
        )
        notificationDao.insert(
            NotificationEntity(
                targetUserId = null,
                title = "Sighting Routed to Police: $theftCaseId",
                message = "Citizen sighting near $observedArea submitted for officer verification.",
                categoryTag = "THEFT",
                referenceId = theftCaseId,
                createdAt = now
            )
        )
        auditLogDao.insert(
            AuditLogEntity(
                actorUserId = reporterUserId,
                actorName = "Citizen Reporter",
                actorRole = UserRole.CITIZEN,
                action = "SUBMIT_SIGHTING",
                targetId = theftCaseId,
                details = "Sighting near $observedArea sent to authorized officers.",
                timestamp = now
            )
        )
    }

    override suspend fun reviewSighting(
        sightingId: Long,
        status: SightingVerificationStatus,
        officerNote: String,
        actor: UserEntity
    ) {
        val existing = theftDao.getSightingById(sightingId) ?: return
        val now = System.currentTimeMillis()
        theftDao.updateSighting(
            existing.copy(
                verificationStatus = status,
                officerNote = officerNote.trim()
            )
        )
        auditLogDao.insert(
            AuditLogEntity(
                actorUserId = actor.id,
                actorName = actor.fullName,
                actorRole = actor.role,
                action = "REVIEW_SIGHTING",
                targetId = existing.theftCaseId,
                details = "Sighting #$sightingId marked ${status.label}",
                timestamp = now
            )
        )
    }
}

class OpenMeteoAqiRepository(
    private val aqiApi: OpenMeteoAqiApi,
    private val weatherApi: OpenMeteoWeatherApi
) : AqiRepository {
    override suspend fun fetchBahawalpurAqi(): AqiSnapshot {
        return try {
            val aqiRes = aqiApi.getAirQuality()
            val weatherRes = weatherApi.getCurrentWeather()
            val current = aqiRes.current
            val weather = weatherRes.current
            val usAqi = current?.usAqi ?: 118
            val euAqi = current?.europeanAqi ?: 58
            val pm25 = current?.pm25 ?: 42.5
            val pm10 = current?.pm10 ?: 78.0
            val temp = weather?.temperature2m ?: 25.4
            val humidity = weather?.relativeHumidity2m ?: 44
            val hourlyTimes = aqiRes.hourly?.time ?: emptyList()
            val hourlyAqi = aqiRes.hourly?.usAqi ?: emptyList()
            val hourlyPm25 = aqiRes.hourly?.pm25 ?: emptyList()
            val points = hourlyTimes.indices.step(3).take(8).map { i ->
                val rawTime = hourlyTimes[i]
                val hour = rawTime.substringAfter("T", rawTime).take(5)
                AqiHourlyPoint(
                    hourLabel = hour,
                    usAqi = hourlyAqi.getOrNull(i) ?: usAqi,
                    pm25 = hourlyPm25.getOrNull(i) ?: pm25
                )
            }
            val (classification, advice) = classifyAqi(usAqi)
            val stamp = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH).format(Date())
            AqiSnapshot(
                usAqi = usAqi,
                europeanAqi = euAqi,
                pm25 = pm25,
                pm10 = pm10,
                temperatureC = temp,
                humidityPercent = humidity,
                classification = classification,
                healthRecommendation = advice,
                lastUpdatedLabel = stamp,
                isLiveApi = true,
                hourlyPoints = points.ifEmpty { defaultHourlyPoints() }
            )
        } catch (_: Exception) {
            fallbackSampleSnapshot()
        }
    }

    private fun fallbackSampleSnapshot(): AqiSnapshot {
        val (classification, advice) = classifyAqi(128)
        return AqiSnapshot(
            usAqi = 128,
            europeanAqi = 64,
            pm25 = 46.8,
            pm10 = 89.2,
            temperatureC = 24.5,
            humidityPercent = 42,
            classification = classification,
            healthRecommendation = advice,
            lastUpdatedLabel = "Sample Baseline (Offline Fallback)",
            isLiveApi = false,
            hourlyPoints = defaultHourlyPoints()
        )
    }

    private fun defaultHourlyPoints(): List<AqiHourlyPoint> = listOf(
        AqiHourlyPoint("00:00", 136, 49.2),
        AqiHourlyPoint("03:00", 142, 52.0),
        AqiHourlyPoint("06:00", 148, 54.5),
        AqiHourlyPoint("09:00", 132, 47.8),
        AqiHourlyPoint("12:00", 116, 41.2),
        AqiHourlyPoint("15:00", 112, 39.6),
        AqiHourlyPoint("18:00", 124, 44.5),
        AqiHourlyPoint("21:00", 131, 47.0)
    )

    private fun classifyAqi(usAqi: Int): Pair<String, String> = when {
        usAqi <= 50 -> "Good" to "Air quality is satisfactory for outdoor civic and athletic activities."
        usAqi <= 100 -> "Moderate" to "Acceptable air quality; unusually sensitive individuals should reduce prolonged exertion."
        usAqi <= 150 -> "Unhealthy for Sensitive Groups" to "Children, elderly citizens, and respiratory patients should limit heavy outdoor exertion and wear masks near busy roads."
        usAqi <= 200 -> "Unhealthy" to "Everyone should reduce prolonged outdoor activity; keep windows closed during peak traffic dust hours."
        else -> "Very Unhealthy" to "Avoid outdoor exertion, use N95 filtration outdoors, and monitor municipal dust-control advisories."
    }
}
