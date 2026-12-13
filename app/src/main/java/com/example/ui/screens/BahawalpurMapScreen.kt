package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.local.ComplaintEntity
import com.example.data.model.BahawalpurGeo
import com.example.data.repository.PublicTheftAlert
import com.example.ui.components.ComplaintStatusBadge
import com.example.ui.components.MonoTrackingPill
import com.example.ui.components.TheftStatusBadge
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.CrimsonEmergency
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SlateSecondary
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon

enum class MapViewMode(val label: String) {
    CIVIC("Civic Issues Map"),
    SAFETY("Public Safety & Theft Map")
}

enum class DateFilterOption(val label: String, val maxAgeMs: Long?) {
    ALL("All Dates", null),
    DAY_1("24 Hours", 86_400_000L),
    DAY_3("3 Days", 3 * 86_400_000L),
    DAY_7("7 Days", 7 * 86_400_000L)
}

private sealed interface SelectedMapItem {
    data class Civic(val complaint: ComplaintEntity) : SelectedMapItem
    data class Theft(val alert: PublicTheftAlert) : SelectedMapItem
}

@Composable
fun BahawalpurMapScreen(
    initialMode: String,
    complaints: List<ComplaintEntity>,
    alerts: List<PublicTheftAlert>,
    onOpenComplaintDetail: (String) -> Unit,
    onOpenTheftDetail: (String) -> Unit
) {
    val context = LocalContext.current
    var mode by remember(initialMode) {
        mutableStateOf(if (initialMode == "SAFETY") MapViewMode.SAFETY else MapViewMode.CIVIC)
    }
    var searchQuery by remember { mutableStateOf("") }
    var selectedArea by remember { mutableStateOf("All Areas") }
    var dateFilter by remember { mutableStateOf(DateFilterOption.ALL) }
    var selectedItem by remember { mutableStateOf<SelectedMapItem?>(null) }
    var mapViewRef by remember { mutableStateOf<MapView?>(null) }

    val now = remember { System.currentTimeMillis() }

    val filteredComplaints = remember(complaints, searchQuery, selectedArea, dateFilter) {
        complaints.filter { c ->
            val areaOk = selectedArea == "All Areas" || c.areaName == selectedArea
            val dateOk = dateFilter.maxAgeMs == null || (now - c.createdAt) <= dateFilter.maxAgeMs!!
            val queryOk = searchQuery.isBlank() ||
                c.trackingId.contains(searchQuery, ignoreCase = true) ||
                c.title.contains(searchQuery, ignoreCase = true) ||
                c.category.label.contains(searchQuery, ignoreCase = true) ||
                c.areaName.contains(searchQuery, ignoreCase = true)
            areaOk && dateOk && queryOk
        }
    }

    val filteredAlerts = remember(alerts, searchQuery, selectedArea, dateFilter) {
        alerts.filter { a ->
            val areaOk = selectedArea == "All Areas" || a.lastKnownArea == selectedArea
            val dateOk = dateFilter.maxAgeMs == null || (now - a.updatedAt) <= dateFilter.maxAgeMs!!
            val queryOk = searchQuery.isBlank() ||
                a.caseId.contains(searchQuery, ignoreCase = true) ||
                a.itemTitle.contains(searchQuery, ignoreCase = true) ||
                a.category.label.contains(searchQuery, ignoreCase = true) ||
                a.lastKnownArea.contains(searchQuery, ignoreCase = true)
            areaOk && dateOk && queryOk
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            mapViewRef?.onDetach()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Map Controls Panel
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    MapViewMode.entries.forEachIndexed { index, m ->
                        SegmentedButton(
                            selected = mode == m,
                            onClick = {
                                mode = m
                                selectedItem = null
                            },
                            shape = SegmentedButtonDefaults.itemShape(index, MapViewMode.entries.size),
                            modifier = Modifier.testTag("map_mode_${m.name.lowercase()}")
                        ) {
                            Text(m.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search area, category, or ID (e.g. BWP-TH-0001)") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("map_search_input")
                )

                // Area & Date Filters
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(end = 8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedArea == "All Areas",
                            onClick = { selectedArea = "All Areas" },
                            label = { Text("All Areas") }
                        )
                    }
                    items(BahawalpurGeo.areas.take(8)) { area ->
                        FilterChip(
                            selected = selectedArea == area.name,
                            onClick = {
                                selectedArea = area.name
                                mapViewRef?.controller?.animateTo(GeoPoint(area.latitude, area.longitude))
                            },
                            label = { Text(area.name) }
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(DateFilterOption.entries) { opt ->
                        FilterChip(
                            selected = dateFilter == opt,
                            onClick = { dateFilter = opt },
                            label = { Text(opt.label) }
                        )
                    }
                }
            }
        }

        // Map Surface + Floating Info Card & Boundary Disclaimer
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    MapView(ctx).apply {
                        setTileSource(TileSourceFactory.MAPNIK)
                        setMultiTouchControls(true)
                        controller.setZoom(13.8)
                        controller.setCenter(GeoPoint(BahawalpurGeo.CENTER_LAT, BahawalpurGeo.CENTER_LON))
                        mapViewRef = this
                    }
                },
                update = { mapView ->
                    mapView.overlays.clear()

                    // Approximate coverage area circles (non-official orientation markers)
                    BahawalpurGeo.areas.forEach { area ->
                        val circle = Polygon(mapView).apply {
                            points = Polygon.pointsAsCircle(
                                GeoPoint(area.latitude, area.longitude),
                                area.approxRadiusMeters
                            )
                            fillPaint.color = if (mode == MapViewMode.CIVIC) 0x14046A38 else 0x141E3A5F
                            outlinePaint.color = if (mode == MapViewMode.CIVIC) 0x55046A38 else 0x551E3A5F
                            outlinePaint.strokeWidth = 2f
                            title = "${area.name} (Approx. Coverage Area)"
                        }
                        mapView.overlays.add(circle)
                    }

                    if (mode == MapViewMode.CIVIC) {
                        filteredComplaints.forEach { cmp ->
                            val pinColor = when {
                                cmp.status.isResolved -> EmeraldPrimary
                                cmp.status.isActiveWork -> SlateSecondary
                                cmp.status.isUnderReview -> AmberAlert
                                else -> CrimsonEmergency
                            }
                            val marker = Marker(mapView).apply {
                                position = GeoPoint(cmp.latitude, cmp.longitude)
                                title = "${cmp.trackingId}: ${cmp.title}"
                                snippet = "${cmp.category.label} • ${cmp.status.label}"
                                icon = createColoredMarkerDrawable(context, pinColor)
                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                setOnMarkerClickListener { _, _ ->
                                    selectedItem = SelectedMapItem.Civic(cmp)
                                    true
                                }
                            }
                            mapView.overlays.add(marker)
                        }
                    } else {
                        filteredAlerts.forEach { alert ->
                            val pinColor = when (alert.status.stageNumber) {
                                7, 8 -> EmeraldPrimary
                                6 -> AmberAlert
                                else -> CrimsonEmergency
                            }
                            val marker = Marker(mapView).apply {
                                position = GeoPoint(alert.latitude, alert.longitude)
                                title = "${alert.caseId}: ${alert.itemTitle}"
                                snippet = "Approx. area: ${alert.lastKnownArea} • ${alert.status.label}"
                                icon = createColoredMarkerDrawable(context, pinColor)
                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                setOnMarkerClickListener { _, _ ->
                                    selectedItem = SelectedMapItem.Theft(alert)
                                    true
                                }
                            }
                            mapView.overlays.add(marker)
                        }
                    }
                    mapView.invalidate()
                }
            )

            // Approximate Boundary & Count Pill at Top of Map
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(10.dp)
            ) {
                val count = if (mode == MapViewMode.CIVIC) filteredComplaints.size else filteredAlerts.size
                Text(
                    text = "$count pins shown • Circles indicate approximate Bahawalpur areas (not official boundaries)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            // Re-center Bahawalpur button
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 48.dp, end = 12.dp)
            ) {
                IconButton(
                    onClick = {
                        mapViewRef?.controller?.animateTo(
                            GeoPoint(BahawalpurGeo.CENTER_LAT, BahawalpurGeo.CENTER_LON),
                            13.8,
                            500L
                        )
                    },
                    modifier = Modifier.testTag("map_recenter_button")
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = "Center on Bahawalpur")
                }
            }

            // Detailed Info Card when Marker Clicked
            androidx.compose.animation.AnimatedVisibility(
                visible = selectedItem != null,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(12.dp)
            ) {
                when (val item = selectedItem) {
                    is SelectedMapItem.Civic -> {
                        val c = item.complaint
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    MonoTrackingPill(c.trackingId)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        ComplaintStatusBadge(c.status)
                                        IconButton(onClick = { selectedItem = null }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Default.Close, contentDescription = "Close card", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                                Text(c.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${c.category.label} • ${c.areaName} • ${c.assignedDepartment}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = { onOpenComplaintDetail(c.trackingId) },
                                    modifier = Modifier.fillMaxWidth().testTag("map_open_complaint_detail")
                                ) {
                                    Text("View 9-Stage Timeline & Photos (${c.progressPercent}%)")
                                }
                            }
                        }
                    }

                    is SelectedMapItem.Theft -> {
                        val a = item.alert
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, CrimsonEmergency.copy(alpha = 0.4f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    MonoTrackingPill(a.caseId)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        TheftStatusBadge(a.status)
                                        IconButton(onClick = { selectedItem = null }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Default.Close, contentDescription = "Close card", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                                Text("STOLEN ${a.category.label.uppercase()}: ${a.itemTitle}", style = MaterialTheme.typography.titleMedium, color = CrimsonEmergency)
                                Text(
                                    text = "Last area: ${a.lastKnownArea} • ${a.policeStation} • ${a.theftDateTimeDisplay}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = { onOpenTheftDetail(a.caseId) },
                                    colors = ButtonDefaults.buttonColors(containerColor = SlateSecondary),
                                    modifier = Modifier.fillMaxWidth().testTag("map_open_theft_detail")
                                ) {
                                    Text("View Case & Report a Possible Sighting")
                                }
                            }
                        }
                    }

                    null -> Unit
                }
            }
        }
    }
}

@Composable
fun MapCoordinatePickerDialog(
    initialLat: Double,
    initialLon: Double,
    onConfirm: (lat: Double, lon: Double, areaName: String) -> Unit,
    onDismiss: () -> Unit
) {
    var pickedLat by remember { mutableDoubleStateOf(initialLat) }
    var pickedLon by remember { mutableDoubleStateOf(initialLon) }
    val nearestArea = remember(pickedLat, pickedLon) {
        BahawalpurGeo.nearestAreaName(pickedLat, pickedLon)
    }
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tap Bahawalpur Map to Pin Location") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Nearest Area: $nearestArea (${String.format("%.4f", pickedLat)}, ${String.format("%.4f", pickedLon)})",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(270.dp)
                ) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            MapView(ctx).apply {
                                setTileSource(TileSourceFactory.MAPNIK)
                                setMultiTouchControls(true)
                                controller.setZoom(14.2)
                                controller.setCenter(GeoPoint(pickedLat, pickedLon))
                            }
                        },
                        update = { mapView ->
                            mapView.overlays.clear()
                            val eventsOverlay = MapEventsOverlay(object : MapEventsReceiver {
                                override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                                    if (p != null) {
                                        pickedLat = p.latitude
                                        pickedLon = p.longitude
                                    }
                                    return true
                                }

                                override fun longPressHelper(p: GeoPoint?): Boolean = false
                            })
                            mapView.overlays.add(eventsOverlay)
                            val marker = Marker(mapView).apply {
                                position = GeoPoint(pickedLat, pickedLon)
                                icon = createColoredMarkerDrawable(context, EmeraldPrimary)
                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                title = "Selected Pin"
                            }
                            mapView.overlays.add(marker)
                            mapView.invalidate()
                        }
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(pickedLat, pickedLon, nearestArea) }) {
                Text("Use Pin")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun createColoredMarkerDrawable(context: android.content.Context, color: Color): BitmapDrawable {
    val size = 54
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val outerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color.toArgb()
        style = Paint.Style.FILL
    }
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = android.graphics.Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 5f
    }
    val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = android.graphics.Color.WHITE
        style = Paint.Style.FILL
    }
    val cx = size / 2f
    val cy = size / 2f
    canvas.drawCircle(cx, cy, 20f, outerPaint)
    canvas.drawCircle(cx, cy, 20f, borderPaint)
    canvas.drawCircle(cx, cy, 7f, innerPaint)
    return BitmapDrawable(context.resources, bitmap)
}
