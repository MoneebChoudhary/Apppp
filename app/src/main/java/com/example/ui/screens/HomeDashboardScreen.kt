package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ComplaintEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.UserEntity
import com.example.data.repository.PublicTheftAlert
import com.example.ui.components.ComplaintStatusBadge
import com.example.ui.components.MonoTrackingPill
import com.example.ui.components.StatusPill
import com.example.ui.components.TheftStatusBadge
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberOnContainer
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonEmergency
import com.example.ui.theme.CrimsonOnContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldOnContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MonoIdStyle
import com.example.ui.theme.SlateContainer
import com.example.ui.theme.SlateOnContainer
import com.example.ui.theme.SlateSecondary
import com.example.viewmodel.AqiUiState
import com.example.viewmodel.DashboardMetrics

@Composable
fun HomeDashboardScreen(
    currentUser: UserEntity,
    metrics: DashboardMetrics,
    recentComplaints: List<ComplaintEntity>,
    recentAlerts: List<PublicTheftAlert>,
    recentNotifications: List<NotificationEntity>,
    aqiState: AqiUiState,
    onOpenSubmitComplaint: () -> Unit,
    onOpenCivicList: () -> Unit,
    onOpenReportTheft: () -> Unit,
    onOpenAlertsHub: () -> Unit,
    onOpenMap: (String) -> Unit,
    onOpenAqi: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenOperationsConsole: () -> Unit,
    onOpenComplaintDetail: (String) -> Unit,
    onOpenTheftDetail: (String) -> Unit,
    onOpenNotifications: () -> Unit
) {
    var trackingQuery by remember { mutableStateOf("") }
    var lookupError by remember { mutableStateOf<String?>(null) }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize()
        ) {
            // Welcome & Role Banner
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Assalam-o-Alaikum, ${currentUser.fullName.substringBefore(" (")}",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = "Bahawalpur Civic & Public Safety Portal • ${currentUser.role.displayName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (currentUser.role.isMunicipalStaff || currentUser.role.isPoliceStaff || currentUser.role.isSuperAdmin) {
                            OutlinedButton(
                                onClick = onOpenOperationsConsole,
                                modifier = Modifier.testTag("home_open_console_button")
                            ) {
                                Icon(Icons.Default.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Console")
                            }
                        }
                    }

                    // Quick Tracking Lookup Bar
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = trackingQuery,
                            onValueChange = {
                                trackingQuery = it
                                lookupError = null
                            },
                            placeholder = { Text("Track ID (e.g. BWP-CMP-1001 or BWP-TH-0001)") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_tracking_search_input")
                        )
                        Button(
                            onClick = {
                                val code = trackingQuery.trim().uppercase()
                                when {
                                    code.startsWith("BWP-CMP-") && recentComplaints.any { it.trackingId == code } ->
                                        onOpenComplaintDetail(code)
                                    code.startsWith("BWP-TH-") && recentAlerts.any { it.caseId == code } ->
                                        onOpenTheftDetail(code)
                                    else -> lookupError = "No record found for '$code'. Try BWP-CMP-1001 or BWP-TH-0001."
                                }
                            },
                            modifier = Modifier
                                .heightIn(min = 52.dp)
                                .testTag("home_tracking_search_button")
                        ) {
                            Text("Track")
                        }
                    }
                    if (lookupError != null) {
                        Text(
                            text = lookupError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            // TWO PROMINENT MAIN INTEGRATED SYSTEMS
            item {
                Text(
                    text = "Core City Platforms",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // System A: Civic Services & Complaints
                    Card(
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(modifier = Modifier.height(155.dp)) {
                            Image(
                                painter = painterResource(id = R.drawable.img_bahawalpur_civic_banner_1795609123734),
                                contentDescription = "Civic Services Banner",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xEE04582E), Color(0xAA046A38))
                                        )
                                    )
                            )
                            Column(
                                verticalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp)
                            ) {
                                Column {
                                    StatusPill("SYSTEM A • MUNICIPAL SERVICES", Color.White.copy(alpha = 0.22f), Color.White)
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "Civic Services & Complaints",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Report manhole covers, sewage, roads, streetlights & track 9-stage repairs.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = onOpenSubmitComplaint,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.White,
                                            contentColor = EmeraldPrimary
                                        ),
                                        modifier = Modifier.testTag("home_submit_complaint_button")
                                    ) {
                                        Icon(Icons.Default.AddCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("New Complaint")
                                    }
                                    OutlinedButton(
                                        onClick = onOpenCivicList,
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.65f)),
                                        modifier = Modifier.testTag("home_browse_complaints_button")
                                    ) {
                                        Text("Track All (${metrics.totalComplaints})")
                                    }
                                }
                            }
                        }
                    }

                    // System B: Public Safety & Theft Reporting
                    Card(
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(modifier = Modifier.height(165.dp)) {
                            Image(
                                painter = painterResource(id = R.drawable.img_safety_shield_banner_1795609123406),
                                contentDescription = "Public Safety Banner",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xEB102542), Color(0xAA1E3A5F))
                                        )
                                    )
                            )
                            Column(
                                verticalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp)
                            ) {
                                Column {
                                    StatusPill("SYSTEM B • PUBLIC SAFETY & AUTO POLICE STATION", Color(0x44F59E0B), Color(0xFFFDE68A))
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "Public Safety & Theft Reporting",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Report stolen vehicles/phones (even from a borrowed phone) with online Police Station auto-selection.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = onOpenReportTheft,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = AmberAlert,
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier.testTag("home_report_theft_button")
                                    ) {
                                        Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Report Stolen Property")
                                    }
                                    OutlinedButton(
                                        onClick = onOpenAlertsHub,
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.65f)),
                                        modifier = Modifier.testTag("home_nearby_alerts_button")
                                    ) {
                                        Text("Alerts (${metrics.activeTheftReports})")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Dashboard Statistics Grid
            item {
                Text("Bahawalpur Live Operations Summary (Demo Data)", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    item { StatTile("Total Complaints", metrics.totalComplaints.toString(), Icons.Default.Assignment, EmeraldPrimary) }
                    item { StatTile("Pending", metrics.pendingComplaints.toString(), Icons.Default.ReportProblem, CrimsonEmergency) }
                    item { StatTile("Under Review", metrics.underReviewComplaints.toString(), Icons.Default.Campaign, AmberAlert) }
                    item { StatTile("Active Work", metrics.activeWorkComplaints.toString(), Icons.Default.Map, SlateSecondary) }
                    item { StatTile("Resolved", metrics.resolvedComplaints.toString(), Icons.Default.CheckCircle, EmeraldPrimary) }
                    item { StatTile("Active Theft Cases", metrics.activeTheftReports.toString(), Icons.Default.DirectionsBike, CrimsonEmergency) }
                }
            }

            // Quick Utility Shortcuts: Map, Live AQI, Transparency Stats
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    QuickModuleTile(
                        title = "City Map",
                        subtitle = "Civic & Theft Pins",
                        icon = Icons.Default.Map,
                        containerColor = EmeraldContainer,
                        contentColor = EmeraldOnContainer,
                        onClick = { onOpenMap("CIVIC") },
                        modifier = Modifier.weight(1f).testTag("home_shortcut_map")
                    )
                    val aqiSubtitle = when (aqiState) {
                        AqiUiState.Loading -> "Loading AQI..."
                        is AqiUiState.Ready -> "AQI ${aqiState.snapshot.usAqi} • ${if (aqiState.snapshot.isLiveApi) "Live" else "Sample"}"
                    }
                    QuickModuleTile(
                        title = "Bahawalpur AQI",
                        subtitle = aqiSubtitle,
                        icon = Icons.Default.Air,
                        containerColor = SlateContainer,
                        contentColor = SlateOnContainer,
                        onClick = onOpenAqi,
                        modifier = Modifier.weight(1f).testTag("home_shortcut_aqi")
                    )
                    QuickModuleTile(
                        title = "Public Stats",
                        subtitle = "Transparency",
                        icon = Icons.Default.Analytics,
                        containerColor = AmberContainer,
                        contentColor = AmberOnContainer,
                        onClick = onOpenStats,
                        modifier = Modifier.weight(1f).testTag("home_shortcut_stats")
                    )
                }
            }

            // Recent Stolen Property Alerts Preview
            item {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Nearby Stolen Property Alerts", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "View All",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenAlertsHub)
                            .padding(6.dp)
                    )
                }
            }
            items(recentAlerts.take(2), key = { it.caseId }) { alert ->
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, CrimsonEmergency.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onOpenTheftDetail(alert.caseId) }
                        .testTag("home_alert_card_${alert.caseId}")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            MonoTrackingPill(alert.caseId)
                            TheftStatusBadge(alert.status)
                        }
                        Text(
                            text = "STOLEN ${alert.category.label.uppercase()}: ${alert.itemTitle}",
                            style = MaterialTheme.typography.titleSmall,
                            color = CrimsonEmergency
                        )
                        Text(
                            text = "Last area: ${alert.lastKnownArea} • ${alert.policeStation} • ${alert.theftDateTimeDisplay}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Recently Updated Civic Cases
            item {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Recently Updated Civic Cases", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "All Issues",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenCivicList)
                            .padding(6.dp)
                    )
                }
            }
            items(recentComplaints.take(3), key = { it.trackingId }) { cmp ->
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onOpenComplaintDetail(cmp.trackingId) }
                        .testTag("home_complaint_card_${cmp.trackingId}")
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
                        Text(cmp.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            text = "${cmp.areaName} • ${cmp.assignedDepartment} • ${cmp.progressPercent}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Recent Activity & Notifications
            if (recentNotifications.isNotEmpty()) {
                item {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Recent Notifications", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Open Inbox",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onOpenNotifications)
                                .padding(6.dp)
                        )
                    }
                }
                items(recentNotifications.take(3), key = { it.id }) { notif ->
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable(onClick = onOpenNotifications)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = if (!notif.isRead) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(notif.title, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(notif.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, icon: ImageVector, accent: Color) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)),
        modifier = Modifier.width(134.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(20.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = accent)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun QuickModuleTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = containerColor,
        modifier = modifier
            .heightIn(min = 84.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
    ) {
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(12.dp)
        ) {
            Icon(icon, contentDescription = title, tint = contentColor, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.labelLarge, color = contentColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = contentColor.copy(alpha = 0.85f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
