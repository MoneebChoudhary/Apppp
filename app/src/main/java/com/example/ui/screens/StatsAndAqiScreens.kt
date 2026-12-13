package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ComplaintEntity
import com.example.data.local.TheftReportEntity
import com.example.data.model.TheftStatusStage
import com.example.data.repository.PublicTheftAlert
import com.example.ui.components.MonoTrackingPill
import com.example.ui.components.SimpleHorizontalBarChart
import com.example.ui.components.StatusPill
import com.example.ui.components.TheftStatusBadge
import com.example.ui.components.TrendLineChart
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

@Composable
fun TransparencyStatsScreen(
    theftReports: List<TheftReportEntity>,
    complaints: List<ComplaintEntity>,
    publicAlerts: List<PublicTheftAlert>
) {
    val totalTheft = theftReports.size
    val verifiedTheft = theftReports.count { it.isOfficiallyVerified }
    val activeTheft = theftReports.count { it.status.isActiveCase && !it.isFlagged }
    val recoveredTheft = theftReports.count {
        it.status == TheftStatusStage.PROPERTY_RECOVERED || it.status == TheftStatusStage.CASE_CLOSED
    }

    val categoryCounts = remember(theftReports) {
        theftReports.groupingBy { it.category.label }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }
    }

    val areaCounts = remember(theftReports, complaints) {
        (theftReports.map { it.lastKnownArea } + complaints.map { it.areaName })
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(6)
            .map { it.key to it.value }
    }

    Box(contentAlignment = Alignment.TopCenter, modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.widthIn(max = 840.dp).fillMaxSize()
        ) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = AmberContainer,
                    border = BorderStroke(1.dp, AmberAlert.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Demonstration Data Notice: All statistics below reflect the seeded Bahawalpur demonstration dataset until connected to an operational municipal or police database.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AmberOnContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            item {
                Text("Public Safety & Theft Transparency", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    SummaryMetricCard("Submitted", totalTheft, SlateSecondary, Modifier.weight(1f))
                    SummaryMetricCard("Verified", verifiedTheft, EmeraldPrimary, Modifier.weight(1f))
                    SummaryMetricCard("Active", activeTheft, AmberAlert, Modifier.weight(1f))
                    SummaryMetricCard("Recovered", recoveredTheft, EmeraldPrimary, Modifier.weight(1f))
                }
            }

            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Theft Reports by Category (Demo)", style = MaterialTheme.typography.titleMedium)
                        SimpleHorizontalBarChart(items = categoryCounts, barColor = SlateSecondary)
                    }
                }
            }

            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Combined Civic & Safety Activity by Area (Demo)", style = MaterialTheme.typography.titleMedium)
                        SimpleHorizontalBarChart(items = areaCounts, barColor = EmeraldPrimary)
                    }
                }
            }

            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Monthly Stolen Property Trend (Demo Baseline)", style = MaterialTheme.typography.titleMedium)
                        TrendLineChart(
                            labels = listOf("Jun", "Jul", "Aug", "Sep", "Oct", "Nov"),
                            values = listOf(14, 18, 15, 19, 13, totalTheft),
                            lineColor = CrimsonEmergency
                        )
                    }
                }
            }

            item {
                Text("Recently Published Safety Alerts", style = MaterialTheme.typography.titleMedium)
            }
            items(publicAlerts.take(4), key = { it.caseId }) { alert ->
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            MonoTrackingPill(alert.caseId)
                            TheftStatusBadge(alert.status)
                        }
                        Text(alert.itemTitle, style = MaterialTheme.typography.titleSmall)
                        Text("${alert.lastKnownArea} • ${alert.theftDateTimeDisplay}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryMetricCard(label: String, value: Int, color: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp)
        ) {
            Text(value.toString(), style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = color)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun AqiDashboardScreen(
    aqiState: AqiUiState,
    onRefresh: () -> Unit
) {
    Box(contentAlignment = Alignment.TopCenter, modifier = Modifier.fillMaxSize()) {
        when (aqiState) {
            AqiUiState.Loading -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    CircularProgressIndicator(color = EmeraldPrimary)
                    Spacer(Modifier.height(12.dp))
                    Text("Fetching Bahawalpur Air Quality from Open-Meteo...")
                }
            }

            is AqiUiState.Ready -> {
                val snap = aqiState.snapshot
                val aqiAccent = when {
                    snap.usAqi <= 50 -> EmeraldPrimary
                    snap.usAqi <= 100 -> SlateSecondary
                    snap.usAqi <= 150 -> AmberAlert
                    else -> CrimsonEmergency
                }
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
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    StatusPill(
                                        text = if (snap.isLiveApi) "LIVE OPEN-METEO API" else "SAMPLE FALLBACK DATA (OFFLINE)",
                                        containerColor = if (snap.isLiveApi) EmeraldContainer else AmberContainer,
                                        contentColor = if (snap.isLiveApi) EmeraldOnContainer else AmberOnContainer
                                    )
                                    IconButton(
                                        onClick = onRefresh,
                                        modifier = Modifier.testTag("aqi_refresh_button")
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = "Refresh AQI")
                                    }
                                }

                                Text("Bahawalpur Air Quality Index", style = MaterialTheme.typography.titleLarge)
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Text(
                                        text = snap.usAqi.toString(),
                                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                                        color = aqiAccent
                                    )
                                    Column {
                                        Text(snap.classification, style = MaterialTheme.typography.titleMedium, color = aqiAccent)
                                        Text("US AQI • EU AQI: ${snap.europeanAqi}", style = MonoIdStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Text(
                                    text = "Last updated: ${snap.lastUpdatedLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            MetricBox("PM2.5", "${snap.pm25} µg/m³", Icons.Default.Air, EmeraldPrimary, Modifier.weight(1f))
                            MetricBox("PM10", "${snap.pm10} µg/m³", Icons.Default.Air, SlateSecondary, Modifier.weight(1f))
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            MetricBox("Temperature", "${snap.temperatureC} °C", Icons.Default.Thermostat, AmberAlert, Modifier.weight(1f))
                            MetricBox("Humidity", "${snap.humidityPercent}%", Icons.Default.WaterDrop, SlateSecondary, Modifier.weight(1f))
                        }
                    }

                    item {
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Public Health Recommendation", style = MaterialTheme.typography.titleMedium)
                                Text(snap.healthRecommendation, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    item {
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = if (snap.isLiveApi) "24-Hour US AQI Forecast (Open-Meteo)" else "Sample AQI Trend (Offline Fallback)",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                TrendLineChart(
                                    labels = snap.hourlyPoints.map { it.hourLabel },
                                    values = snap.hourlyPoints.map { it.usAqi },
                                    lineColor = aqiAccent
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp)
        ) {
            Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}
