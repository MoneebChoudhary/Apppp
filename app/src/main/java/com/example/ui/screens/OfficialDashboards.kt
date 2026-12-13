package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AuditLogEntity
import com.example.data.local.ComplaintEntity
import com.example.data.local.SightingEntity
import com.example.data.local.TheftReportEntity
import com.example.data.local.UserEntity
import com.example.data.model.ComplaintStatusStage
import com.example.data.model.SightingVerificationStatus
import com.example.data.model.TheftCategory
import com.example.data.model.TheftStatusStage
import com.example.data.model.UserRole
import com.example.ui.components.ComplaintStatusBadge
import com.example.ui.components.MonoTrackingPill
import com.example.ui.components.StatusPill
import com.example.ui.components.TheftStatusBadge
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberOnContainer
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonOnContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldOnContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SlateContainer
import com.example.ui.theme.SlateOnContainer
import com.example.ui.theme.SlateSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OperationsConsoleScreen(
    currentUser: UserEntity,
    allUsers: List<UserEntity>,
    complaints: List<ComplaintEntity>,
    theftReports: List<TheftReportEntity>,
    sightings: List<SightingEntity>,
    auditLogs: List<AuditLogEntity>,
    onUpdateComplaint: (
        trackingId: String,
        newStage: ComplaintStatusStage,
        department: String,
        supervisorName: String,
        estimatedDate: String?,
        confirmedDate: String?,
        afterPhotoUri: String?,
        updateNote: String
    ) -> Unit,
    onUpdateTheft: (
        caseId: String,
        newStage: TheftStatusStage,
        verified: Boolean,
        flagged: Boolean,
        assignedOfficerId: String?,
        assignedOfficerName: String?,
        privateNote: String,
        publicUpdate: String,
        recoveredPhotoUri: String?
    ) -> Unit,
    onReviewSighting: (sightingId: Long, status: SightingVerificationStatus, officerNote: String) -> Unit,
    onOpenComplaintDetail: (String) -> Unit,
    onOpenTheftDetail: (String) -> Unit,
    onOpenRoleSwitcher: () -> Unit
) {
    val canMunicipal = currentUser.role.isMunicipalStaff || currentUser.role.isSuperAdmin
    val canPolice = currentUser.role.isPoliceStaff || currentUser.role.isSuperAdmin

    if (!canMunicipal && !canPolice) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(24.dp)) {
            Card(shape = MaterialTheme.shapes.large) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(40.dp))
                    Text("Official Operations Console", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "You are currently signed in as a Citizen. Switch to a Municipal Admin, Field Supervisor, Police Admin, or Police Officer demo role to demonstrate administrative workflows.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onOpenRoleSwitcher,
                        modifier = Modifier.testTag("console_switch_role_button")
                    ) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Switch Demo Role")
                    }
                }
            }
        }
        return
    }

    val availableTabs = buildList {
        if (canMunicipal) add("Municipal")
        if (canPolice) add("Police Cases")
        if (canPolice) add("Sightings")
        add("Audit Log")
    }
    var selectedTabIdx by remember(currentUser.role) { mutableIntStateOf(0) }
    val activeTab = availableTabs.getOrElse(selectedTabIdx) { availableTabs.first() }

    var editingComplaint by remember { mutableStateOf<ComplaintEntity?>(null) }
    var editingTheft by remember { mutableStateOf<TheftReportEntity?>(null) }
    var reviewingSighting by remember { mutableStateOf<SightingEntity?>(null) }

    // Police filter state
    var policeFilter by remember { mutableStateOf("ALL") }

    // Police Officer RBAC: only see assigned cases or cases awaiting verification if Police Admin/Super Admin
    val scopedTheftReports = remember(theftReports, currentUser, policeFilter) {
        val roleScoped = when (currentUser.role) {
            UserRole.POLICE_OFFICER -> theftReports.filter { it.assignedOfficerId == currentUser.id }
            else -> theftReports
        }
        roleScoped.filter { r ->
            when (policeFilter) {
                "MOBILE" -> r.category == TheftCategory.MOBILE_PHONES
                "MOTORCYCLE" -> r.category == TheftCategory.MOTORCYCLES
                "CAR" -> r.category == TheftCategory.CARS
                "OTHER" -> r.category !in listOf(TheftCategory.MOBILE_PHONES, TheftCategory.MOTORCYCLES, TheftCategory.CARS)
                "PENDING" -> !r.isOfficiallyVerified && !r.isFlagged
                "INVESTIGATION" -> r.status == TheftStatusStage.INVESTIGATION_IN_PROGRESS
                "MATCH" -> r.status == TheftStatusStage.POTENTIAL_MATCH_FOUND
                "RECOVERED" -> r.status == TheftStatusStage.PROPERTY_RECOVERED || r.status == TheftStatusStage.CASE_CLOSED
                else -> true
            }
        }
    }

    // Municipal Officer RBAC: Department Officer sees department cases; Admin/Supervisor sees all
    val scopedComplaints = remember(complaints, currentUser) {
        when (currentUser.role) {
            UserRole.DEPARTMENT_OFFICER -> complaints.filter {
                it.assignedDepartment.contains("WASA", ignoreCase = true) ||
                    currentUser.departmentOrStation.contains(it.assignedDepartment, ignoreCase = true)
            }
            else -> complaints
        }
    }

    Box(contentAlignment = Alignment.TopCenter, modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.widthIn(max = 860.dp).fillMaxSize()) {
            TabRow(selectedTabIndex = selectedTabIdx.coerceAtMost(availableTabs.lastIndex)) {
                availableTabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIdx == index,
                        onClick = { selectedTabIdx = index },
                        text = { Text(title) }
                    )
                }
            }

            when (activeTab) {
                "Municipal" -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = EmeraldContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "${currentUser.role.displayName} • ${currentUser.departmentOrStation}. Tap Update to assign departments, supervisors, completion dates, and after-work verification photos.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldOnContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                        items(scopedComplaints, key = { it.trackingId }) { cmp ->
                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        MonoTrackingPill(cmp.trackingId)
                                        ComplaintStatusBadge(cmp.status)
                                    }
                                    Text(cmp.title, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "${cmp.areaName} • ${cmp.assignedDepartment} • ${cmp.supervisorDisplayName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = { onOpenComplaintDetail(cmp.trackingId) },
                                            modifier = Modifier.weight(1f)
                                        ) { Text("Inspect") }
                                        Button(
                                            onClick = { editingComplaint = cmp },
                                            modifier = Modifier.weight(1f).testTag("muni_update_${cmp.trackingId}")
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Update")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "Police Cases" -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = SlateContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "${currentUser.role.displayName} • ${if (currentUser.role == UserRole.POLICE_OFFICER) "Showing cases assigned to you." else "Full District Safety Cell access."}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateOnContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                val filters = listOf(
                                    "ALL" to "All",
                                    "MOBILE" to "Mobile Theft",
                                    "MOTORCYCLE" to "Motorcycle",
                                    "CAR" to "Car Theft",
                                    "OTHER" to "Other Property",
                                    "PENDING" to "Pending Verification",
                                    "INVESTIGATION" to "Investigation",
                                    "MATCH" to "Potential Match",
                                    "RECOVERED" to "Recovered"
                                )
                                items(filters) { (key, label) ->
                                    FilterChip(
                                        selected = policeFilter == key,
                                        onClick = { policeFilter = key },
                                        label = { Text(label) }
                                    )
                                }
                            }
                        }
                        items(scopedTheftReports, key = { it.caseId }) { report ->
                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        MonoTrackingPill(report.caseId)
                                        TheftStatusBadge(report.status)
                                    }
                                    Text(report.itemTitle, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "Victim: ${report.victimFullNamePrivate} (${report.victimPhonePrivate}) • Area: ${report.lastKnownArea}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusPill(
                                            text = if (report.isOfficiallyVerified) "Verified" else "Unverified Citizen Report",
                                            containerColor = if (report.isOfficiallyVerified) EmeraldContainer else AmberContainer,
                                            contentColor = if (report.isOfficiallyVerified) EmeraldOnContainer else AmberOnContainer
                                        )
                                        if (report.isFlagged) {
                                            StatusPill("Flagged", CrimsonContainer, CrimsonOnContainer)
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = { onOpenTheftDetail(report.caseId) },
                                            modifier = Modifier.weight(1f)
                                        ) { Text("Case File") }
                                        Button(
                                            onClick = { editingTheft = report },
                                            colors = ButtonDefaults.buttonColors(containerColor = SlateSecondary),
                                            modifier = Modifier.weight(1f).testTag("police_manage_${report.caseId}")
                                        ) {
                                            Text("Verify / Update")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "Sightings" -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(sightings, key = { it.id }) { s ->
                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        MonoTrackingPill(s.theftCaseId)
                                        StatusPill(
                                            text = s.verificationStatus.label,
                                            containerColor = when (s.verificationStatus) {
                                                SightingVerificationStatus.VERIFIED_LEAD -> EmeraldContainer
                                                SightingVerificationStatus.PENDING_REVIEW -> AmberContainer
                                                SightingVerificationStatus.DISMISSED -> MaterialTheme.colorScheme.surfaceVariant
                                            },
                                            contentColor = when (s.verificationStatus) {
                                                SightingVerificationStatus.VERIFIED_LEAD -> EmeraldOnContainer
                                                SightingVerificationStatus.PENDING_REVIEW -> AmberOnContainer
                                                SightingVerificationStatus.DISMISSED -> MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                    }
                                    Text("${s.observedArea} • ${s.observedDateTime}", style = MaterialTheme.typography.titleSmall)
                                    Text(s.description, style = MaterialTheme.typography.bodySmall)
                                    if (s.officerNote.isNotBlank()) {
                                        Text("Officer Note: ${s.officerNote}", style = MaterialTheme.typography.labelSmall, color = SlateSecondary)
                                    }
                                    Button(
                                        onClick = { reviewingSighting = s },
                                        colors = ButtonDefaults.buttonColors(containerColor = SlateSecondary),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Review Sighting Lead")
                                    }
                                }
                            }
                        }
                    }
                }

                "Audit Log" -> {
                    val sdf = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.ENGLISH) }
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(auditLogs, key = { it.id }) { log ->
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(log.action, style = MaterialTheme.typography.labelLarge, color = EmeraldPrimary)
                                        Text(sdf.format(Date(log.timestamp)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text("${log.actorName} (${log.actorRole.shortBadge}) • Target: ${log.targetId}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                    Text(log.details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingComplaint?.let { cmp ->
        UpdateComplaintDialog(
            complaint = cmp,
            onSave = { stage, dept, sup, est, conf, afterPhoto, note ->
                onUpdateComplaint(cmp.trackingId, stage, dept, sup, est, conf, afterPhoto, note)
                editingComplaint = null
            },
            onDismiss = { editingComplaint = null }
        )
    }

    editingTheft?.let { report ->
        val officers = allUsers.filter { it.role == UserRole.POLICE_OFFICER || it.role == UserRole.POLICE_ADMIN }
        UpdateTheftDialog(
            report = report,
            officers = officers,
            onSave = { stage, verified, flagged, offId, offName, privNote, pubUpdate, recPhoto ->
                onUpdateTheft(report.caseId, stage, verified, flagged, offId, offName, privNote, pubUpdate, recPhoto)
                editingTheft = null
            },
            onDismiss = { editingTheft = null }
        )
    }

    reviewingSighting?.let { sighting ->
        ReviewSightingDialog(
            sighting = sighting,
            onSave = { status, note ->
                onReviewSighting(sighting.id, status, note)
                reviewingSighting = null
            },
            onDismiss = { reviewingSighting = null }
        )
    }
}

@Composable
private fun UpdateComplaintDialog(
    complaint: ComplaintEntity,
    onSave: (
        stage: ComplaintStatusStage,
        dept: String,
        sup: String,
        est: String?,
        conf: String?,
        afterPhoto: String?,
        note: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedStage by remember { mutableStateOf(complaint.status) }
    var department by remember { mutableStateOf(complaint.assignedDepartment) }
    var supervisor by remember { mutableStateOf(complaint.supervisorDisplayName) }
    var estDate by remember { mutableStateOf(complaint.estimatedCompletionDate ?: "") }
    var note by remember { mutableStateOf("") }
    var afterPhotoUri by remember { mutableStateOf(complaint.afterPhotoUri) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) afterPhotoUri = uri.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update ${complaint.trackingId}") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text("Select Stage (9-Step Accountability)", style = MaterialTheme.typography.labelLarge)
                ComplaintStatusStage.entries.forEach { stage ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedStage = stage }
                    ) {
                        Checkbox(checked = selectedStage == stage, onCheckedChange = { selectedStage = stage })
                        Text("${stage.stageNumber}. ${stage.label} (${stage.defaultProgress}%)", style = MaterialTheme.typography.bodySmall)
                    }
                }
                OutlinedTextField(
                    value = department,
                    onValueChange = { department = it },
                    label = { Text("Assigned Department") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = supervisor,
                    onValueChange = { supervisor = it },
                    label = { Text("Supervisor / Contractor Display Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = estDate,
                    onValueChange = { estDate = it },
                    label = { Text("Estimated Completion Date") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Work Progress Update Note") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (afterPhotoUri == null) "Attach After-Work Photo" else "After-Work Photo Attached")
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    selectedStage,
                    department,
                    supervisor,
                    estDate.ifBlank { null },
                    if (selectedStage == ComplaintStatusStage.RESOLVED_VERIFIED) "Confirmed Today" else null,
                    afterPhotoUri,
                    note.ifBlank { "Updated to ${selectedStage.label}" }
                )
            }) { Text("Save Update") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun UpdateTheftDialog(
    report: TheftReportEntity,
    officers: List<UserEntity>,
    onSave: (
        stage: TheftStatusStage,
        verified: Boolean,
        flagged: Boolean,
        officerId: String?,
        officerName: String?,
        privateNote: String,
        publicUpdate: String,
        recoveredPhotoUri: String?
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedStage by remember { mutableStateOf(report.status) }
    var verified by remember { mutableStateOf(report.isOfficiallyVerified) }
    var flagged by remember { mutableStateOf(report.isFlagged) }
    var assignedOfficer by remember { mutableStateOf(officers.firstOrNull { it.id == report.assignedOfficerId } ?: officers.firstOrNull()) }
    var privateNote by remember { mutableStateOf(report.privateInvestigationNotes) }
    var publicUpdate by remember { mutableStateOf("") }
    var recoveredPhoto by remember { mutableStateOf(report.recoveredPhotoUri) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) recoveredPhoto = uri.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Police Case Management (${report.caseId})") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { verified = !verified }) {
                    Checkbox(checked = verified, onCheckedChange = { verified = it })
                    Text("Officially Verify Report", style = MaterialTheme.typography.bodySmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { flagged = !flagged }) {
                    Checkbox(checked = flagged, onCheckedChange = { flagged = it })
                    Text("Flag Duplicate / Invalid Report", style = MaterialTheme.typography.bodySmall)
                }
                Text("Investigation Status", style = MaterialTheme.typography.labelLarge)
                TheftStatusStage.entries.forEach { st ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().clickable { selectedStage = st }
                    ) {
                        Checkbox(checked = selectedStage == st, onCheckedChange = { selectedStage = st })
                        Text("${st.stageNumber}. ${st.label}", style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (officers.isNotEmpty()) {
                    Text("Assign Investigating Officer", style = MaterialTheme.typography.labelLarge)
                    officers.forEach { off ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().clickable { assignedOfficer = off }
                        ) {
                            Checkbox(checked = assignedOfficer?.id == off.id, onCheckedChange = { assignedOfficer = off })
                            Text("${off.publicDisplayName} (${off.departmentOrStation})", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                OutlinedTextField(
                    value = privateNote,
                    onValueChange = { privateNote = it },
                    label = { Text("Private Investigation Notes (Officers Only)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = publicUpdate,
                    onValueChange = { publicUpdate = it },
                    label = { Text("Public / Victim Status Update") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (recoveredPhoto == null) "Upload Recovered-Property Photo" else "Recovered Photo Attached")
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    selectedStage,
                    verified,
                    flagged,
                    assignedOfficer?.id,
                    assignedOfficer?.publicDisplayName,
                    privateNote,
                    publicUpdate.ifBlank { "Updated to ${selectedStage.label}" },
                    recoveredPhoto
                )
            }) { Text("Apply Police Update") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun ReviewSightingDialog(
    sighting: SightingEntity,
    onSave: (status: SightingVerificationStatus, note: String) -> Unit,
    onDismiss: () -> Unit
) {
    var status by remember { mutableStateOf(sighting.verificationStatus) }
    var note by remember { mutableStateOf(sighting.officerNote) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Verify Sighting (${sighting.theftCaseId})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${sighting.observedArea} • ${sighting.observedDateTime}", style = MaterialTheme.typography.labelMedium)
                Text(sighting.description, style = MaterialTheme.typography.bodySmall)
                SightingVerificationStatus.entries.forEach { opt ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().clickable { status = opt }
                    ) {
                        Checkbox(checked = status == opt, onCheckedChange = { status = opt })
                        Text(opt.label, style = MaterialTheme.typography.bodySmall)
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Officer Verification Note") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(status, note) }) { Text("Save Review") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun AccountProfileScreen(
    currentUser: UserEntity,
    onOpenRoleSwitcher: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenAqi: () -> Unit,
    onLogout: () -> Unit
) {
    Box(contentAlignment = Alignment.TopCenter, modifier = Modifier.fillMaxSize()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = EmeraldContainer,
                            modifier = Modifier.size(52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = EmeraldOnContainer)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(currentUser.fullName, style = MaterialTheme.typography.titleLarge)
                            Text(currentUser.role.displayName, style = MaterialTheme.typography.labelLarge, color = EmeraldPrimary)
                        }
                    }
                    HorizontalDivider()
                    DetailRow("Station / Affiliation", currentUser.departmentOrStation)
                    DetailRow("Masked Demo CNIC", currentUser.maskedCnic)
                    DetailRow("Mobile Number (Private)", currentUser.phoneNumber)
                    DetailRow("Public Display Label", currentUser.publicDisplayName)
                    DetailRow("Account Mode", if (currentUser.isDemoAccount) "Demonstration Account" else "Standard Account")
                }
            }

            Button(
                onClick = onOpenRoleSwitcher,
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("account_switch_role_button")
            ) {
                Icon(Icons.Default.SwapHoriz, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Switch Active Demo Role")
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onOpenStats,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) { Text("Public Safety Stats") }
                OutlinedButton(
                    onClick = onOpenAqi,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) { Text("Bahawalpur AQI") }
            }

            OutlinedButton(
                onClick = onLogout,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("account_logout_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Sign Out")
            }
        }
    }
}
