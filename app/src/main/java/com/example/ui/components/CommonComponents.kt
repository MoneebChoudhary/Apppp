package com.example.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.UserEntity
import com.example.data.model.ComplaintStatusStage
import com.example.data.model.TheftStatusStage
import com.example.data.model.UserRole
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BwpTopBar(
    title: String,
    subtitle: String? = null,
    currentUser: UserEntity?,
    unreadCount: Int,
    canNavigateBack: Boolean = false,
    onBack: () -> Unit = {},
    onOpenRoleSwitcher: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenBoundaryInfo: () -> Unit
) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface
        ),
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("top_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Navigate back"
                    )
                }
            }
        },
        title = {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        actions = {
            if (currentUser != null) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .heightIn(min = 36.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onOpenRoleSwitcher)
                        .testTag("quick_role_switcher_chip")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = "Switch demo role",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = currentUser.role.shortBadge,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
            IconButton(
                onClick = onOpenNotifications,
                modifier = Modifier.testTag("notifications_bell_button")
            ) {
                BadgedBox(
                    badge = {
                        if (unreadCount > 0) {
                            Badge(containerColor = CrimsonEmergency) {
                                Text(if (unreadCount > 9) "9+" else unreadCount.toString())
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Notifications"
                    )
                }
            }
            IconButton(
                onClick = onOpenBoundaryInfo,
                modifier = Modifier.testTag("demo_boundary_info_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Demo mode and operational boundaries"
                )
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickRoleSwitcherSheet(
    currentUser: UserEntity?,
    demoUsers: List<UserEntity>,
    onSelectUser: (UserEntity) -> Unit,
    onOpenProfile: () -> Unit,
    onLogout: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Quick Role Switcher",
                    style = MaterialTheme.typography.titleLarge
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = {
                        onDismiss()
                        onOpenProfile()
                    }) { Text("Profile") }
                    TextButton(onClick = {
                        onDismiss()
                        onLogout()
                    }) { Text("Sign Out", color = CrimsonEmergency) }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Switch instantly between Citizen, Municipal, and Police demo accounts to demonstrate role-based views and privacy isolation.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 24.dp)
            ) {
                items(demoUsers, key = { it.id }) { user ->
                    val isSelected = currentUser?.id == user.id
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable {
                                onSelectUser(user)
                                onDismiss()
                            }
                            .testTag("switch_role_${user.role.name.lowercase()}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Icon(
                                imageVector = when {
                                    user.role.isSuperAdmin -> Icons.Default.AdminPanelSettings
                                    user.role.isPoliceStaff -> Icons.Default.Security
                                    user.role.isMunicipalStaff -> Icons.Default.Badge
                                    else -> Icons.Default.Person
                                },
                                contentDescription = user.role.displayName,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = user.role.displayName,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "${user.fullName} • ${user.departmentOrStation}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Active role",
                                    tint = MaterialTheme.colorScheme.primary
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
fun DemoBoundaryDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Demonstration Mode & System Boundaries") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                BoundaryItem(
                    title = "Working in Demonstration Mode",
                    body = "Room SQLite persistence, role-based access control (7 roles), 14 civic categories, 9-stage repair timelines, borrowed-device theft reporting, community sightings, and audit logs."
                )
                BoundaryItem(
                    title = "Live External APIs",
                    body = "Bahawalpur Air Quality connects to Open-Meteo (with offline Sample Fallback). Map tiles load from OpenStreetMap, and pinned theft locations query Overpass API + Nominatim to auto-detect the nearest Police Station (with offline Bahawalpur Thana directory fallback)."
                )
                BoundaryItem(
                    title = "Requires Official Partnerships / Cloud Backend",
                    body = "Production Firebase/Supabase sync, SMS OTP gateways, real NADRA CNIC verification, PTA IMEI blocking, legally binding police hadood boundaries, and official FIR registration require authorized government integration."
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Understood") }
        }
    )
}

@Composable
private fun BoundaryItem(title: String, body: String) {
    Column {
        Text(text = title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        Text(text = body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun StatusPill(text: String, containerColor: Color, contentColor: Color) {
    Surface(
        shape = RoundedCornerShape(50),
        color = containerColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun ComplaintStatusBadge(stage: ComplaintStatusStage) {
    val (bg, fg) = when {
        stage.isResolved -> EmeraldContainer to EmeraldOnContainer
        stage.isActiveWork -> SlateContainer to SlateOnContainer
        stage.isUnderReview -> AmberContainer to AmberOnContainer
        else -> CrimsonContainer to CrimsonOnContainer
    }
    StatusPill(stage.label, bg, fg)
}

@Composable
fun TheftStatusBadge(stage: TheftStatusStage) {
    val (bg, fg) = when (stage) {
        TheftStatusStage.PROPERTY_RECOVERED, TheftStatusStage.CASE_CLOSED -> EmeraldContainer to EmeraldOnContainer
        TheftStatusStage.POTENTIAL_MATCH_FOUND -> AmberContainer to AmberOnContainer
        TheftStatusStage.INVESTIGATION_IN_PROGRESS, TheftStatusStage.VERIFIED, TheftStatusStage.FORWARDED_TO_POLICE -> SlateContainer to SlateOnContainer
        else -> CrimsonContainer to CrimsonOnContainer
    }
    StatusPill(stage.label, bg, fg)
}

@Composable
fun SafetyWarningBanner(modifier: Modifier = Modifier) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = CrimsonContainer,
        border = BorderStroke(1.dp, CrimsonEmergency.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.padding(14.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Safety warning",
                tint = CrimsonEmergency,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "Public Safety Rule — Contact Police (15)",
                    style = MaterialTheme.typography.titleSmall,
                    color = CrimsonOnContainer
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Never chase, confront, detain, or physically approach suspected individuals. Only observe from a safe distance and report sightings to authorized officers.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CrimsonOnContainer
                )
            }
        }
    }
}

@Composable
fun BorrowedDeviceInstructionCard(modifier: Modifier = Modifier) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = SlateContainer,
        border = BorderStroke(1.dp, SlateSecondary.copy(alpha = 0.3f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.padding(14.dp)
        ) {
            Icon(
                imageVector = Icons.Default.PhoneAndroid,
                contentDescription = "Borrowed phone instruction",
                tint = SlateSecondary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "Reporting From Someone Else's Phone?",
                    style = MaterialTheme.typography.titleSmall,
                    color = SlateOnContainer
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "If your mobile phone has been stolen, you can use another person's phone to access your account and submit a report. Your personal information will remain associated with your own account, not the borrowed device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateOnContainer
                )
            }
        }
    }
}

@Composable
fun EvidencePhotoPreview(
    label: String,
    photoUri: String?,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        if (photoUri == null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PhotoCamera,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "$label — No photo attached yet",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else if (photoUri.startsWith("demo_")) {
            val badgeText = when (photoUri) {
                "demo_before_manhole" -> "Demo Before Photo: Open Sewer Manhole"
                "demo_before_waste" -> "Demo Before Photo: Overflowing Bin"
                "demo_before_sewage" -> "Demo Before Photo: Blocked Sewer Line"
                "demo_after_clean" -> "Demo After Photo: Verified Site Cleared"
                else -> "Demo Evidence Attachment"
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(14.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (photoUri.contains("after")) EmeraldContainer else AmberContainer
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = badgeText,
                        tint = if (photoUri.contains("after")) EmeraldOnContainer else AmberOnContainer
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(label, style = MaterialTheme.typography.labelMedium)
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
                AsyncImage(
                    model = photoUri,
                    contentDescription = label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                )
            }
        }
    }
}

@Composable
fun MonoTrackingPill(id: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Text(
            text = id,
            style = MonoIdStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun SimpleHorizontalBarChart(
    items: List<Pair<String, Int>>,
    barColor: Color = EmeraldPrimary,
    modifier: Modifier = Modifier
) {
    val maxVal = (items.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        items.forEach { (label, value) ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = value.toString(),
                        style = MonoIdStyle,
                        color = barColor
                    )
                }
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                ) {
                    drawRoundRect(
                        color = barColor.copy(alpha = 0.14f),
                        size = size,
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    val fraction = value.toFloat() / maxVal.toFloat()
                    drawRoundRect(
                        color = barColor,
                        size = Size(size.width * fraction, size.height),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                }
            }
        }
    }
}

@Composable
fun TrendLineChart(
    labels: List<String>,
    values: List<Int>,
    lineColor: Color = EmeraldPrimary,
    modifier: Modifier = Modifier
) {
    if (values.isEmpty()) return
    val maxVal = (values.maxOrNull() ?: 1).coerceAtLeast(1)
    val minVal = (values.minOrNull() ?: 0)
    val range = (maxVal - minVal).coerceAtLeast(1)
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .padding(horizontal = 8.dp, vertical = 12.dp)
        ) {
            val stepX = if (values.size > 1) size.width / (values.size - 1) else size.width
            val points = values.mapIndexed { idx, v ->
                val x = idx * stepX
                val norm = (v - minVal).toFloat() / range.toFloat()
                val y = size.height - (norm * size.height * 0.82f) - (size.height * 0.08f)
                Offset(x, y)
            }
            val path = Path().apply {
                points.forEachIndexed { idx, pt ->
                    if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                }
            }
            drawPath(
                path = path,
                color = lineColor,
                style = Stroke(width = 6f, cap = StrokeCap.Round)
            )
            points.forEach { pt ->
                drawCircle(color = Color.White, radius = 9f, center = pt)
                drawCircle(color = lineColor, radius = 6f, center = pt)
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            labels.forEach { lbl ->
                Text(
                    text = lbl,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
