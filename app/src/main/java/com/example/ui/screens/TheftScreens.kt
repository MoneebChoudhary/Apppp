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
import androidx.compose.material.icons.filled.AddAlert
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.data.local.SightingEntity
import com.example.data.local.TheftReportEntity
import com.example.data.local.TheftTimelineEntity
import com.example.data.local.UserEntity
import com.example.data.model.BahawalpurGeo
import com.example.data.model.PoliceJurisdictionResult
import com.example.data.model.TheftCategory
import com.example.data.model.TheftStatusStage
import com.example.data.repository.PublicTheftAlert
import com.example.ui.components.BorrowedDeviceInstructionCard
import com.example.ui.components.EvidencePhotoPreview
import com.example.ui.components.MonoTrackingPill
import com.example.ui.components.SafetyWarningBanner
import com.example.ui.components.StatusPill
import com.example.ui.components.TheftStatusBadge
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberOnContainer
import com.example.ui.theme.CrimsonEmergency
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldOnContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SlateContainer
import com.example.ui.theme.SlateOnContainer
import com.example.ui.theme.SlateSecondary
import com.google.android.gms.location.LocationServices
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AlertsHubScreen(
    alerts: List<PublicTheftAlert>,
    onOpenReportTheft: () -> Unit,
    onOpenTheftDetail: (String) -> Unit,
    onSubmitSighting: (
        caseId: String,
        area: String,
        lat: Double,
        lon: Double,
        dateTime: String,
        description: String,
        photoUri: String?
    ) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var categoryFilter by remember { mutableStateOf("ALL") } // ALL, MOTORCYCLES, CARS, MOBILE_PHONES, OTHER
    var sightingTargetAlert by remember { mutableStateOf<PublicTheftAlert?>(null) }
    val sdf = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.ENGLISH) }

    val filtered = remember(alerts, search, categoryFilter) {
        alerts.filter { a ->
            val catOk = when (categoryFilter) {
                "MOTORCYCLES" -> a.category == TheftCategory.MOTORCYCLES
                "CARS" -> a.category == TheftCategory.CARS
                "MOBILE_PHONES" -> a.category == TheftCategory.MOBILE_PHONES
                "OTHER" -> a.category !in listOf(TheftCategory.MOTORCYCLES, TheftCategory.CARS, TheftCategory.MOBILE_PHONES)
                else -> true
            }
            val queryOk = search.isBlank() ||
                a.caseId.contains(search, ignoreCase = true) ||
                a.itemTitle.contains(search, ignoreCase = true) ||
                a.lastKnownArea.contains(search, ignoreCase = true) ||
                a.registrationNumber.contains(search, ignoreCase = true)
            catOk && queryOk
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onOpenReportTheft,
                containerColor = AmberAlert,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("alerts_fab_report_theft")
            ) {
                Icon(Icons.Default.AddAlert, contentDescription = "Report stolen property")
            }
        }
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.widthIn(max = 840.dp).fillMaxSize()
            ) {
                item {
                    SafetyWarningBanner()
                }
                item {
                    BorrowedDeviceInstructionCard()
                }
                item {
                    Button(
                        onClick = onOpenReportTheft,
                        colors = ButtonDefaults.buttonColors(containerColor = SlateSecondary),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("alerts_report_stolen_button")
                    ) {
                        Icon(Icons.Default.Security, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Report Stolen Property (Vehicles, Mobiles, Valuables)")
                    }
                }
                item {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("Search Case ID (BWP-TH-0001), plate, area, or item") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("alerts_search_input")
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val chips = listOf(
                            "ALL" to "All Alerts (${alerts.size})",
                            "MOTORCYCLES" to "Motorcycles",
                            "CARS" to "Cars",
                            "MOBILE_PHONES" to "Mobile Phones",
                            "OTHER" to "Other Property"
                        )
                        items(chips) { (key, label) ->
                            FilterChip(
                                selected = categoryFilter == key,
                                onClick = { categoryFilter = key },
                                label = { Text(label) }
                            )
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxWidth().padding(32.dp)
                        ) {
                            Text("No stolen property alerts match this filter.")
                        }
                    }
                } else {
                    items(filtered, key = { it.caseId }) { alert ->
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(
                                1.dp,
                                if (alert.isOfficiallyVerified) CrimsonEmergency.copy(alpha = 0.35f)
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.large)
                                .clickable { onOpenTheftDetail(alert.caseId) }
                                .testTag("theft_alert_card_${alert.caseId}")
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    MonoTrackingPill(alert.caseId)
                                    TheftStatusBadge(alert.status)
                                }

                                Text(
                                    text = "STOLEN ${alert.category.label.uppercase()} ALERT",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CrimsonEmergency,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = alert.itemTitle,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                if (alert.registrationNumber.isNotBlank() || alert.color.isNotBlank()) {
                                    Text(
                                        text = buildString {
                                            if (alert.color.isNotBlank()) append("Color: ${alert.color}")
                                            if (alert.registrationNumber.isNotBlank()) {
                                                if (isNotEmpty()) append(" • ")
                                                append("Reg: ${alert.registrationNumber}")
                                            }
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Text(
                                    text = "Last area: ${alert.lastKnownArea} • ${alert.policeStation} • ${alert.theftDateTimeDisplay}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusPill(
                                        text = if (alert.isOfficiallyVerified) "Verified Demonstration Case" else "Citizen Report (Unverified)",
                                        containerColor = if (alert.isOfficiallyVerified) EmeraldContainer else AmberContainer,
                                        contentColor = if (alert.isOfficiallyVerified) EmeraldOnContainer else AmberOnContainer
                                    )
                                    Text(
                                        text = "Updated ${sdf.format(Date(alert.updatedAt))}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedButton(
                                        onClick = { onOpenTheftDetail(alert.caseId) },
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                    ) {
                                        Text("Case Details")
                                    }
                                    Button(
                                        onClick = { sightingTargetAlert = alert },
                                        colors = ButtonDefaults.buttonColors(containerColor = SlateSecondary),
                                        modifier = Modifier.weight(1.3f).heightIn(min = 48.dp).testTag("report_sighting_${alert.caseId}")
                                    ) {
                                        Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Report Sighting", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    sightingTargetAlert?.let { alert ->
        ReportSightingDialog(
            alert = alert,
            onSubmit = { area, lat, lon, dt, desc, photoUri ->
                onSubmitSighting(alert.caseId, area, lat, lon, dt, desc, photoUri)
                sightingTargetAlert = null
            },
            onDismiss = { sightingTargetAlert = null }
        )
    }
}

@Composable
fun ReportSightingDialog(
    alert: PublicTheftAlert,
    onSubmit: (area: String, lat: Double, lon: Double, dateTime: String, desc: String, photoUri: String?) -> Unit,
    onDismiss: () -> Unit
) {
    var area by remember { mutableStateOf(alert.lastKnownArea) }
    var lat by remember { mutableDoubleStateOf(alert.latitude) }
    var lon by remember { mutableDoubleStateOf(alert.longitude) }
    var dateTime by remember {
        mutableStateOf(SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH).format(Date()))
    }
    var description by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<String?>(null) }
    var showMapPicker by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) photoUri = uri.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Report a Possible Sighting (${alert.caseId})") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Text(
                        text = "Safety First: Observe only from a safe distance. Never confront or chase suspects. Sighting reports go to authorized police officers.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(8.dp)
                    )
                }
                OutlinedTextField(
                    value = area,
                    onValueChange = { area = it },
                    label = { Text("Observed Area / Landmark *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("sighting_area_input")
                )
                OutlinedButton(
                    onClick = { showMapPicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Pin Observed Location on Map")
                }
                OutlinedTextField(
                    value = dateTime,
                    onValueChange = { dateTime = it },
                    label = { Text("Observation Date & Time *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("sighting_time_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it; error = null },
                    label = { Text("Additional Description *") },
                    placeholder = { Text("Direction of travel, matching plate digits, condition...") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("sighting_desc_input")
                )
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (photoUri == null) "Attach Safe Photo (Optional)" else "Photo Attached")
                }
                if (error != null) {
                    Text(error!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (description.isBlank() || area.isBlank()) {
                        error = "Please enter observed location and description."
                    } else {
                        onSubmit(area, lat, lon, dateTime, description, photoUri)
                    }
                },
                modifier = Modifier.testTag("sighting_submit_button")
            ) {
                Text("Send to Police")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )

    if (showMapPicker) {
        MapCoordinatePickerDialog(
            initialLat = lat,
            initialLon = lon,
            onConfirm = { nLat, nLon, nArea ->
                lat = nLat
                lon = nLon
                area = nArea
                showMapPicker = false
            },
            onDismiss = { showMapPicker = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ReportTheftScreen(
    currentUser: UserEntity,
    jurisdictionResult: PoliceJurisdictionResult?,
    resolvingStation: Boolean,
    onResolvePoliceStation: (Double, Double) -> Unit,
    onSubmitTheft: (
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
        engineNumber: String
    ) -> Unit
) {
    val context = LocalContext.current
    var borrowedDevice by remember { mutableStateOf(false) }
    var cnicConfirmed by remember { mutableStateOf(true) }
    var category by remember { mutableStateOf(TheftCategory.MOTORCYCLES) }
    var itemTitle by remember { mutableStateOf("") }
    var altContact by remember { mutableStateOf("") }
    var theftDateTime by remember {
        mutableStateOf(SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH).format(Date()))
    }
    var selectedArea by remember { mutableStateOf(BahawalpurGeo.areas.first().name) }
    var landmarkPrivate by remember { mutableStateOf("") }
    var lat by remember { mutableDoubleStateOf(BahawalpurGeo.areas.first().latitude) }
    var lon by remember { mutableDoubleStateOf(BahawalpurGeo.areas.first().longitude) }
    var description by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<String?>(null) }
    var evidenceNotes by remember { mutableStateOf("") }
    var witnessInfo by remember { mutableStateOf("") }
    var policeStation by remember { mutableStateOf(BahawalpurGeo.areas.first().defaultPoliceStation) }
    var existingFir by remember { mutableStateOf("") }
    var stationMenuExpanded by remember { mutableStateOf(false) }
    var gpsStatus by remember { mutableStateOf<String?>(null) }

    // Mobile-specific
    var mobileBrand by remember { mutableStateOf("") }
    var mobileModel by remember { mutableStateOf("") }
    var itemColor by remember { mutableStateOf("") }
    var imei1 by remember { mutableStateOf("") }
    var imei2 by remember { mutableStateOf("") }
    var simInfo by remember { mutableStateOf("") }
    var serialNumber by remember { mutableStateOf("") }
    var identifyingMarks by remember { mutableStateOf("") }

    // Vehicle-specific
    var vehicleType by remember { mutableStateOf("Motorcycle") }
    var vehicleMakeModel by remember { mutableStateOf("") }
    var registrationNumber by remember { mutableStateOf("") }
    var modelYear by remember { mutableStateOf("") }
    var chassisNumber by remember { mutableStateOf("") }
    var engineNumber by remember { mutableStateOf("") }

    var showMapPicker by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        onResolvePoliceStation(lat, lon)
    }

    LaunchedEffect(jurisdictionResult) {
        if (jurisdictionResult != null) {
            policeStation = jurisdictionResult.stationName
        }
    }

    val stationOptions = remember(policeStation, jurisdictionResult) {
        linkedSetOf<String>().apply {
            add(policeStation)
            jurisdictionResult?.nearbyOptions?.let { addAll(it) }
            addAll(BahawalpurGeo.policeStations.map { it.name })
        }.toList()
    }

    val photoPicker = rememberLauncherForActivityResult(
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
                gpsStatus = "GPS lock: $selectedArea (${String.format("%.4f", lat)}, ${String.format("%.4f", lon)})"
                onResolvePoliceStation(lat, lon)
            } else {
                gpsStatus = "GPS unavailable in simulator; using selected pin ($selectedArea)."
            }
        }.addOnFailureListener {
            gpsStatus = "Unable to read GPS; pin on map instead."
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            fetchCurrentGps()
        } else {
            gpsStatus = "Location permission denied; tap 'Pin Theft Spot' instead."
        }
    }

    Box(contentAlignment = Alignment.TopCenter, modifier = Modifier.fillMaxSize()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            BorrowedDeviceInstructionCard()

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable { borrowedDevice = !borrowedDevice }
                        .padding(10.dp)
                ) {
                    Checkbox(
                        checked = borrowedDevice,
                        onCheckedChange = { borrowedDevice = it },
                        modifier = Modifier.testTag("theft_borrowed_device_checkbox")
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Submitting from someone else's borrowed phone",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Report binds strictly to victim account: ${currentUser.fullName} (${currentUser.phoneNumber})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Authenticated Victim Privacy Snapshot
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = SlateContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Authenticated Victim Record (Private — Never Published)", style = MaterialTheme.typography.labelLarge, color = SlateOnContainer)
                    Text("Victim Name: ${currentUser.fullName}", style = MaterialTheme.typography.bodySmall, color = SlateOnContainer)
                    Text("Primary Contact: ${currentUser.phoneNumber} • CNIC: ${currentUser.maskedCnic}", style = MaterialTheme.typography.bodySmall, color = SlateOnContainer)
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { cnicConfirmed = !cnicConfirmed }
            ) {
                Checkbox(checked = cnicConfirmed, onCheckedChange = { cnicConfirmed = it })
                Text(
                    text = "Simulated CNIC Verification Confirmed (${currentUser.maskedCnic})",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Text("1. Stolen Property Category *", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TheftCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = {
                            category = cat
                            if (cat == TheftCategory.MOTORCYCLES) vehicleType = "Motorcycle"
                            if (cat == TheftCategory.CARS) vehicleType = "Car"
                        },
                        label = { Text(cat.label) },
                        modifier = Modifier.testTag("theft_cat_${cat.name.lowercase()}")
                    )
                }
            }

            OutlinedTextField(
                value = itemTitle,
                onValueChange = { itemTitle = it; validationError = null },
                label = { Text("Item Summary Title *") },
                placeholder = { Text("e.g. Honda CG 125 Red 2023 or Samsung Galaxy A54") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("theft_title_input")
            )

            OutlinedTextField(
                value = itemColor,
                onValueChange = { itemColor = it },
                label = { Text("Color") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Dynamic Mobile Phone Fields
            if (category.isMobile) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Mobile Phone Identification Details", style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = mobileBrand,
                                onValueChange = { mobileBrand = it },
                                label = { Text("Brand *") },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("theft_mobile_brand")
                            )
                            OutlinedTextField(
                                value = mobileModel,
                                onValueChange = { mobileModel = it },
                                label = { Text("Model *") },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("theft_mobile_model")
                            )
                        }
                        OutlinedTextField(
                            value = imei1,
                            onValueChange = { imei1 = it },
                            label = { Text("IMEI 1 (15 digits)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("theft_imei1_input")
                        )
                        OutlinedTextField(
                            value = imei2,
                            onValueChange = { imei2 = it },
                            label = { Text("IMEI 2 (Optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = simInfo,
                            onValueChange = { simInfo = it },
                            label = { Text("Phone Number / SIM in Stolen Device (Private)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = serialNumber,
                            onValueChange = { serialNumber = it },
                            label = { Text("Device Serial Number") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Dynamic Vehicle Fields
            if (category.isVehicle) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Vehicle Identification Details", style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = vehicleType,
                                onValueChange = { vehicleType = it },
                                label = { Text("Vehicle Type") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = modelYear,
                                onValueChange = { modelYear = it },
                                label = { Text("Model Year") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = vehicleMakeModel,
                            onValueChange = { vehicleMakeModel = it },
                            label = { Text("Make & Model *") },
                            placeholder = { Text("e.g. Honda CG 125 / Suzuki Alto VXR") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("theft_vehicle_make_input")
                        )
                        OutlinedTextField(
                            value = registrationNumber,
                            onValueChange = { registrationNumber = it },
                            label = { Text("Registration / Number Plate *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("theft_reg_number_input")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = chassisNumber,
                                onValueChange = { chassisNumber = it },
                                label = { Text("Chassis Number") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = engineNumber,
                                onValueChange = { engineNumber = it },
                                label = { Text("Engine Number") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            if (!category.isMobile && !category.isVehicle) {
                OutlinedTextField(
                    value = serialNumber,
                    onValueChange = { serialNumber = it },
                    label = { Text("Serial / Asset Tag Number (If Applicable)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = identifyingMarks,
                onValueChange = { identifyingMarks = it },
                label = { Text("Identifying Marks / Distinguishing Features") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("2. Pin Theft Location & Auto-Select Police Station *", style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(BahawalpurGeo.areas) { area ->
                    FilterChip(
                        selected = selectedArea == area.name,
                        onClick = {
                            selectedArea = area.name
                            lat = area.latitude
                            lon = area.longitude
                            onResolvePoliceStation(area.latitude, area.longitude)
                        },
                        label = { Text(area.name) }
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { showMapPicker = true },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Pin Theft Spot", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = {
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                        if (granted) fetchCurrentGps() else locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.GpsFixed, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Use GPS", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            if (gpsStatus != null) {
                Text(gpsStatus!!, style = MaterialTheme.typography.bodySmall, color = EmeraldPrimary)
            }

            // Auto-Detected Police Station (Hadood Helper) Card
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = EmeraldContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth().testTag("auto_police_station_card")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.LocalPolice, contentDescription = null, tint = EmeraldOnContainer, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Auto-Detected Police Station (Hadood Helper)",
                                style = MaterialTheme.typography.titleSmall,
                                color = EmeraldOnContainer
                            )
                        }
                        if (resolvingStation) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else if (jurisdictionResult != null) {
                            StatusPill(
                                text = if (jurisdictionResult.isLiveOnlineLookup) "LIVE OSM ONLINE" else "DIRECTORY FALLBACK",
                                containerColor = if (jurisdictionResult.isLiveOnlineLookup) EmeraldPrimary else AmberAlert,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }

                    if (jurisdictionResult != null) {
                        Text(
                            text = "${jurisdictionResult.stationName} (${String.format("%.1f", jurisdictionResult.distanceKm)} km from pin)",
                            style = MaterialTheme.typography.titleMedium,
                            color = EmeraldOnContainer,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Area: ${jurisdictionResult.detectedArea} • ${jurisdictionResult.circle} • Phone: ${jurisdictionResult.phone}",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldOnContainer
                        )
                        Text(
                            text = "If a station disputes jurisdiction (hadood), quote the pinned coordinates & distance or call Police Control 15 / IGP Complaint 1787. Note: OSM proximity suggests the nearest Thana; official boundaries are verified by Police 15.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    ExposedDropdownMenuBox(
                        expanded = stationMenuExpanded,
                        onExpandedChange = { stationMenuExpanded = !stationMenuExpanded }
                    ) {
                        OutlinedTextField(
                            value = policeStation,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Assigned Police Station (Auto-Selected)") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stationMenuExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .testTag("police_station_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = stationMenuExpanded,
                            onDismissRequest = { stationMenuExpanded = false }
                        ) {
                            stationOptions.forEach { st ->
                                DropdownMenuItem(
                                    text = { Text(st) },
                                    onClick = {
                                        policeStation = st
                                        stationMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
            OutlinedTextField(
                value = landmarkPrivate,
                onValueChange = { landmarkPrivate = it },
                label = { Text("Exact Street/Landmark (Kept Private for Police Only)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = theftDateTime,
                onValueChange = { theftDateTime = it },
                label = { Text("Theft Date & Approximate Time *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it; validationError = null },
                label = { Text("Description of the Incident *") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth().testTag("theft_description_input")
            )

            Text("3. Photos, Evidence & Police Reference", style = MaterialTheme.typography.titleSmall)
            EvidencePhotoPreview("Photograph of Stolen Property", photoUri)
            OutlinedButton(
                onClick = {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Icon(Icons.Default.PhotoCamera, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (photoUri == null) "Attach Property Photo (Photo Picker)" else "Change Property Photo")
            }

            OutlinedTextField(
                value = altContact,
                onValueChange = { altContact = it },
                label = { Text("Alternative Contact Number (Private)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = evidenceNotes,
                onValueChange = { evidenceNotes = it },
                label = { Text("Additional Evidence Notes (Invoice, CCTV nearby, etc.)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = witnessInfo,
                onValueChange = { witnessInfo = it },
                label = { Text("Optional Witness Info (Private)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = existingFir,
                onValueChange = { existingFir = it },
                label = { Text("Existing FIR / Police Report Number (If Already Filed)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Surface(
                shape = MaterialTheme.shapes.small,
                color = AmberContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Notice: Submitting this form creates a citizen-submitted report awaiting police verification. It does not automatically register an official FIR.",
                    style = MaterialTheme.typography.bodySmall,
                    color = AmberOnContainer,
                    modifier = Modifier.padding(10.dp)
                )
            }

            if (validationError != null) {
                Text(validationError!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = {
                    val computedTitle = itemTitle.ifBlank {
                        when {
                            category.isMobile && (mobileBrand.isNotBlank() || mobileModel.isNotBlank()) -> "$mobileBrand $mobileModel".trim()
                            category.isVehicle && vehicleMakeModel.isNotBlank() -> "$vehicleMakeModel ($registrationNumber)".trim()
                            else -> ""
                        }
                    }
                    if (computedTitle.isBlank() || description.isBlank() || !cnicConfirmed) {
                        validationError = "Please enter item details, incident description, and confirm simulated CNIC check."
                    } else {
                        onSubmitTheft(
                            borrowedDevice, category, computedTitle, theftDateTime, selectedArea,
                            landmarkPrivate, lat, lon, description, photoUri, evidenceNotes, witnessInfo,
                            policeStation, existingFir, altContact, mobileBrand, mobileModel, itemColor,
                            imei1, imei2, simInfo, serialNumber, identifyingMarks, vehicleType,
                            vehicleMakeModel, registrationNumber, modelYear, chassisNumber, engineNumber
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SlateSecondary),
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("theft_submit_button")
            ) {
                Text("Submit Stolen Property Report")
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showMapPicker) {
        MapCoordinatePickerDialog(
            initialLat = lat,
            initialLon = lon,
            onConfirm = { nLat, nLon, nArea ->
                lat = nLat
                lon = nLon
                selectedArea = nArea
                showMapPicker = false
                onResolvePoliceStation(nLat, nLon)
            },
            onDismiss = { showMapPicker = false }
        )
    }
}

@Composable
fun TheftDetailScreen(
    currentUser: UserEntity,
    report: TheftReportEntity?,
    timeline: List<TheftTimelineEntity>,
    sightings: List<SightingEntity>,
    onSubmitSighting: (
        caseId: String,
        area: String,
        lat: Double,
        lon: Double,
        dateTime: String,
        description: String,
        photoUri: String?
    ) -> Unit
) {
    if (report == null) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Text("Theft report not found.")
        }
        return
    }
    val isVictimOwner = report.victimUserId == currentUser.id
    val isAuthorizedPolice = currentUser.role.isPoliceStaff || currentUser.role.isSuperAdmin
    val canViewPrivateFields = isVictimOwner || isAuthorizedPolice
    var showSightingDialog by remember { mutableStateOf(false) }
    val sdf = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH) }

    Box(contentAlignment = Alignment.TopCenter, modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()
        ) {
            item {
                SafetyWarningBanner()
            }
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
                            MonoTrackingPill(report.caseId)
                            TheftStatusBadge(report.status)
                        }
                        Text(report.itemTitle, style = MaterialTheme.typography.headlineSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusPill(
                                text = if (report.isOfficiallyVerified) "Officially Verified Police Record" else "Citizen-Submitted (Not Official FIR)",
                                containerColor = if (report.isOfficiallyVerified) EmeraldContainer else AmberContainer,
                                contentColor = if (report.isOfficiallyVerified) EmeraldOnContainer else AmberOnContainer
                            )
                            if (report.submittedFromBorrowedDevice) {
                                StatusPill("Borrowed Device Filing", SlateContainer, SlateOnContainer)
                            }
                        }
                        Text(
                            text = "Category: ${report.category.label} • Last Reported Area: ${report.lastKnownArea}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(report.incidentDescription, style = MaterialTheme.typography.bodyMedium)
                        DetailRow("Theft Date & Time", report.theftDateTimeDisplay)
                        if (report.itemColor.isNotBlank()) DetailRow("Color", report.itemColor)
                        if (report.identifyingMarks.isNotBlank()) DetailRow("Identifying Marks", report.identifyingMarks)
                        if (report.category.isVehicle) {
                            if (report.vehicleMakeModel.isNotBlank()) DetailRow("Make & Model", report.vehicleMakeModel)
                            if (report.registrationNumber.isNotBlank()) DetailRow("Registration", report.registrationNumber)
                            if (report.modelYear.isNotBlank()) DetailRow("Model Year", report.modelYear)
                            if (canViewPrivateFields && report.chassisNumber.isNotBlank()) {
                                DetailRow("Chassis / Engine", "${report.chassisNumber} / ${report.engineNumber}")
                            }
                        }
                        if (report.category.isMobile) {
                            if (report.mobileBrand.isNotBlank()) DetailRow("Brand / Model", "${report.mobileBrand} ${report.mobileModel}")
                            if (canViewPrivateFields && report.imei1.isNotBlank()) DetailRow("IMEI 1 (Protected)", report.imei1)
                        }
                        DetailRow("Police Station", report.policeStation.ifBlank { "District Safety Cell" })
                        if (report.existingFirNumber.isNotBlank()) DetailRow("FIR / Report Ref", report.existingFirNumber)
                        DetailRow("Assigned Officer", report.assignedOfficerName ?: "Awaiting Officer Assignment")
                    }
                }
            }

            // Protected Victim & Investigation Section (RBAC Enforced)
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Verified, contentDescription = null, tint = SlateSecondary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Identity & Investigation Privacy Protection", style = MaterialTheme.typography.titleMedium)
                        }
                        if (canViewPrivateFields) {
                            DetailRow("Victim Name (Private)", report.victimFullNamePrivate)
                            DetailRow("Contact Phone (Private)", report.victimPhonePrivate)
                            if (report.lastKnownLandmarkPrivate.isNotBlank()) {
                                DetailRow("Exact Landmark (Private)", report.lastKnownLandmarkPrivate)
                            }
                            if (isAuthorizedPolice && report.privateInvestigationNotes.isNotBlank()) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = SlateContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Private Police Notes: ${report.privateInvestigationNotes}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SlateOnContainer,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "Victim CNIC, phone numbers, exact residential/landmark details, and private police notes are strictly hidden for citizen privacy.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Photos
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Property & Recovery Photos", style = MaterialTheme.typography.titleMedium)
                        EvidencePhotoPreview("Reported Item Photo", report.photoUri)
                        if (report.recoveredPhotoUri != null || report.status == TheftStatusStage.PROPERTY_RECOVERED) {
                            EvidencePhotoPreview("Recovered Property Verification Photo", report.recoveredPhotoUri)
                        }
                    }
                }
            }

            // Sighting CTA
            item {
                Button(
                    onClick = { showSightingDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = SlateSecondary),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("detail_report_sighting_button")
                ) {
                    Icon(Icons.Default.Visibility, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Report a Possible Sighting to Police")
                }
            }

            // 8-Stage Timeline
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("8-Stage Police Case Timeline", style = MaterialTheme.typography.titleMedium)
                        TheftStatusStage.entries.forEach { stage ->
                            val reached = report.status.stageNumber >= stage.stageNumber
                            val event = timeline.lastOrNull { it.stage == stage }
                            Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) {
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
                                        color = if (reached) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (event != null) {
                                        Text(
                                            text = "${event.note} • ${event.actorDisplay} (${sdf.format(Date(event.timestamp))})",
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

            // Sightings List (Visible to Police or summary count to public)
            if (isAuthorizedPolice && sightings.isNotEmpty()) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Reported Sightings (${sightings.size})", style = MaterialTheme.typography.titleMedium)
                            sightings.forEach { s ->
                                HorizontalDivider()
                                Text("${s.observedArea} • ${s.observedDateTime}", style = MaterialTheme.typography.titleSmall)
                                Text(s.description, style = MaterialTheme.typography.bodySmall)
                                Text("Status: ${s.verificationStatus.label}", style = MaterialTheme.typography.labelSmall, color = SlateSecondary)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSightingDialog) {
        ReportSightingDialog(
            alert = PublicTheftAlert(
                caseId = report.caseId,
                category = report.category,
                itemTitle = report.itemTitle,
                color = report.itemColor,
                vehicleMakeModel = report.vehicleMakeModel,
                registrationNumber = report.registrationNumber,
                lastKnownArea = report.lastKnownArea,
                latitude = report.latitude,
                longitude = report.longitude,
                theftDateTimeDisplay = report.theftDateTimeDisplay,
                policeStation = report.policeStation,
                status = report.status,
                isOfficiallyVerified = report.isOfficiallyVerified,
                latestPublicUpdate = report.latestPublicUpdate,
                photoUri = report.photoUri,
                updatedAt = report.updatedAt,
                isDemoRecord = report.isDemoRecord
            ),
            onSubmit = { area, lat, lon, dt, desc, uri ->
                onSubmitSighting(report.caseId, area, lat, lon, dt, desc, uri)
                showSightingDialog = false
            },
            onDismiss = { showSightingDialog = false }
        )
    }
}
