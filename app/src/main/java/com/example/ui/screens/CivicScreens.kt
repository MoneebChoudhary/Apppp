package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.ComplaintEntity
import com.example.data.local.ComplaintTimelineEntity
import com.example.data.local.UserEntity
import com.example.data.model.BahawalpurGeo
import com.example.data.model.ComplaintCategory
import com.example.data.model.ComplaintStatusStage
import com.example.ui.components.ComplaintStatusBadge
import com.example.ui.components.EvidencePhotoPreview
import com.example.ui.components.MonoTrackingPill
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldOnContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SlateContainer
import com.example.ui.theme.SlateOnContainer
import com.google.android.gms.location.LocationServices
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CivicListScreen(
    currentUser: UserEntity,
    complaints: List<ComplaintEntity>,
    onOpenDetail: (String) -> Unit,
    onOpenSubmit: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    var filterTab by remember { mutableStateOf("ALL") } // ALL, MINE, PENDING, WORK, RESOLVED

    val filtered = remember(complaints, search, filterTab, currentUser) {
        complaints.filter { c ->
            val tabOk = when (filterTab) {
                "MINE" -> c.reporterUserId == currentUser.id
                "PENDING" -> c.status.isPending || c.status.isUnderReview
                "WORK" -> c.status.isActiveWork
                "RESOLVED" -> c.status.isResolved
                else -> true
            }
            val queryOk = search.isBlank() ||
                c.trackingId.contains(search, ignoreCase = true) ||
                c.title.contains(search, ignoreCase = true) ||
                c.areaName.contains(search, ignoreCase = true) ||
                c.category.label.contains(search, ignoreCase = true)
            tabOk && queryOk
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onOpenSubmit,
                containerColor = EmeraldPrimary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("civic_fab_new_complaint")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Submit new civic complaint")
            }
        }
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search Tracking ID (BWP-CMP-...) or Bahawalpur area") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("civic_search_input")
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val tabs = listOf(
                        "ALL" to "All (${complaints.size})",
                        "MINE" to "My Complaints",
                        "PENDING" to "Pending / Review",
                        "WORK" to "Active Work",
                        "RESOLVED" to "Resolved"
                    )
                    items(tabs) { (key, label) ->
                        FilterChip(
                            selected = filterTab == key,
                            onClick = { filterTab = key },
                            label = { Text(label) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (filtered.isEmpty()) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(
                            text = "No civic complaints match your filter.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 88.dp)
                    ) {
                        items(filtered, key = { it.trackingId }) { cmp ->
                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.medium)
                                    .clickable { onOpenDetail(cmp.trackingId) }
                                    .testTag("civic_item_${cmp.trackingId}")
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                        text = "${cmp.category.label} • ${cmp.areaName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    LinearProgressIndicator(
                                        progress = { cmp.progressPercent / 100f },
                                        modifier = Modifier.fillMaxWidth().height(6.dp)
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = cmp.assignedDepartment,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "${cmp.progressPercent}% • ${cmp.confirmedCompletionDate ?: cmp.estimatedCompletionDate ?: "Est. TBD"}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubmitComplaintScreen(
    onSubmit: (
        title: String,
        category: ComplaintCategory,
        description: String,
        areaName: String,
        lat: Double,
        lon: Double,
        photoUri: String?
    ) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ComplaintCategory.MISSING_MANHOLE_COVER) }
    var description by remember { mutableStateOf("") }
    var selectedArea by remember { mutableStateOf(BahawalpurGeo.areas.first().name) }
    var lat by remember { mutableDoubleStateOf(BahawalpurGeo.areas.first().latitude) }
    var lon by remember { mutableDoubleStateOf(BahawalpurGeo.areas.first().longitude) }
    var photoUri by remember { mutableStateOf<String?>(null) }
    var showMapPicker by remember { mutableStateOf(false) }
    var gpsStatus by remember { mutableStateOf<String?>(null) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) photoUri = uri.toString()
    }

    @SuppressLint("MissingPermission")
    fun fetchCurrentGps() {
        val client = LocationServices.getFusedLocationProviderClient(context)
        client.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                lat = location.latitude
                lon = location.longitude
                selectedArea = BahawalpurGeo.nearestAreaName(lat, lon)
                gpsStatus = "GPS lock acquired: $selectedArea (${String.format("%.4f", lat)}, ${String.format("%.4f", lon)})"
            } else {
                gpsStatus = "GPS signal unavailable in simulator; using Bahawalpur area pin ($selectedArea)."
            }
        }.addOnFailureListener {
            gpsStatus = "Unable to read GPS; please select pin on map."
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            fetchCurrentGps()
        } else {
            gpsStatus = "Location permission denied; tap 'Pin on Bahawalpur Map' instead."
        }
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = EmeraldContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Your citizen identity remains hidden from public tracking pages while you receive full status updates and a unique tracking ID.",
                    style = MaterialTheme.typography.bodySmall,
                    color = EmeraldOnContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it; validationError = null },
                label = { Text("Complaint Title *") },
                placeholder = { Text("e.g. Open sewer manhole near corner mosque") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("complaint_title_input")
            )

            Text("Select Civic Category *", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ComplaintCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.testTag("cat_${cat.name.lowercase()}")
                    )
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it; validationError = null },
                label = { Text("Detailed Description *") },
                placeholder = { Text("Describe the hazard, nearest landmark, and duration...") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth().testTag("complaint_description_input")
            )

            // Photo Upload via Zero-Permission Android Photo Picker
            Text("Photograph Evidence", style = MaterialTheme.typography.titleSmall)
            EvidencePhotoPreview(label = "Before-Work Photo", photoUri = photoUri)
            OutlinedButton(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("complaint_pick_photo_button")
            ) {
                Icon(Icons.Default.PhotoCamera, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (photoUri == null) "Attach Photo (Android Photo Picker)" else "Change Attached Photo")
            }

            // Location Selection (Area + Interactive Map Pin + GPS)
            Text("Bahawalpur Location & GPS *", style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(BahawalpurGeo.areas) { area ->
                    FilterChip(
                        selected = selectedArea == area.name,
                        onClick = {
                            selectedArea = area.name
                            lat = area.latitude
                            lon = area.longitude
                        },
                        label = { Text(area.name) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { showMapPicker = true },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("complaint_map_pin_button")
                ) {
                    Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Pin on Map")
                }
                OutlinedButton(
                    onClick = {
                        val hasPerm = ContextCompat.checkSelfPermission(
                            context, Manifest.permission.ACCESS_COARSE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasPerm) fetchCurrentGps()
                        else locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("complaint_gps_button")
                ) {
                    Icon(Icons.Default.GpsFixed, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Use GPS")
                }
            }
            Text(
                text = gpsStatus ?: "Selected pin: $selectedArea (${String.format("%.4f", lat)}, ${String.format("%.4f", lon)})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )

            if (validationError != null) {
                Text(validationError!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = {
                    if (title.isBlank() || description.isBlank()) {
                        validationError = "Please enter a complaint title and detailed description."
                    } else {
                        onSubmit(title, selectedCategory, description, selectedArea, lat, lon, photoUri)
                    }
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("complaint_submit_button")
            ) {
                Text("Submit Civic Complaint")
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showMapPicker) {
        MapCoordinatePickerDialog(
            initialLat = lat,
            initialLon = lon,
            onConfirm = { newLat, newLon, areaName ->
                lat = newLat
                lon = newLon
                selectedArea = areaName
                showMapPicker = false
            },
            onDismiss = { showMapPicker = false }
        )
    }
}

@Composable
fun ComplaintDetailScreen(
    complaint: ComplaintEntity?,
    timeline: List<ComplaintTimelineEntity>
) {
    if (complaint == null) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Text("Complaint record not found.")
        }
        return
    }
    val sdf = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH) }

    Box(contentAlignment = Alignment.TopCenter, modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()
        ) {
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            MonoTrackingPill(complaint.trackingId)
                            ComplaintStatusBadge(complaint.status)
                        }
                        Text(complaint.title, style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = "${complaint.category.label} • ${complaint.areaName}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(complaint.description, style = MaterialTheme.typography.bodyMedium)
                        HorizontalDivider()
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Overall Progress", style = MaterialTheme.typography.labelLarge)
                            Text("${complaint.progressPercent}%", style = MaterialTheme.typography.labelLarge, color = EmeraldPrimary)
                        }
                        LinearProgressIndicator(
                            progress = { complaint.progressPercent / 100f },
                            modifier = Modifier.fillMaxWidth().height(8.dp)
                        )
                    }
                }
            }

            // Accountability Metadata (Estimated vs Confirmed Dates)
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Department & Supervisor Accountability", style = MaterialTheme.typography.titleMedium)
                        DetailRow("Assigned Department", complaint.assignedDepartment)
                        DetailRow("Supervisor / Contractor", complaint.supervisorDisplayName)
                        DetailRow("Work Start Date", complaint.workStartDate ?: "Not started yet")
                        DetailRow("Estimated Completion", complaint.estimatedCompletionDate ?: "Pending estimate")
                        DetailRow(
                            "Confirmed Completion",
                            complaint.confirmedCompletionDate ?: "Not yet verified complete"
                        )
                        DetailRow("Latest Update", complaint.latestUpdate)
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = SlateContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Complainant Privacy Protected: Reporter name, CNIC, and phone number are hidden from public tracking.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateOnContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }

            // Before & After Photos
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Before & After Verification Photos", style = MaterialTheme.typography.titleMedium)
                        EvidencePhotoPreview("Before Work (Citizen Submission)", complaint.beforePhotoUri)
                        EvidencePhotoPreview("After Work (Official Verification)", complaint.afterPhotoUri)
                    }
                }
            }

            // 9-Stage Progress Timeline
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("9-Stage Resolution Timeline", style = MaterialTheme.typography.titleMedium)
                        ComplaintStatusStage.entries.forEach { stage ->
                            val reached = complaint.status.stageNumber >= stage.stageNumber
                            val matchingEvent = timeline.lastOrNull { it.stage == stage }
                            Row(
                                verticalAlignment = Alignment.Top,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = if (reached) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = stage.label,
                                    tint = if (reached) EmeraldPrimary else MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${stage.stageNumber}. ${stage.label}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = if (stage == complaint.status) FontWeight.Bold else FontWeight.Medium,
                                        color = if (reached) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (matchingEvent != null) {
                                        Text(
                                            text = "${matchingEvent.note} (${matchingEvent.actorDisplay} • ${sdf.format(Date(matchingEvent.timestamp))})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.42f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(0.58f)
        )
    }
}
