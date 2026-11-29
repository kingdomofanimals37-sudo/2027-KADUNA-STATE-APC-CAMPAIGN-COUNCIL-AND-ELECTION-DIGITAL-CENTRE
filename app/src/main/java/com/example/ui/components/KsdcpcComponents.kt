package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.KadunaGeoCatalog
import com.example.data.KadunaLgaInfo
import com.example.ui.theme.ApcGold
import com.example.ui.theme.ApcGreen
import com.example.ui.theme.ApcRed
import com.example.ui.theme.BrandEnvironment
import com.example.ui.theme.GovCeremonialGold
import com.example.ui.theme.GovDeepEmerald
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.StatusCritical
import com.example.ui.theme.StatusDemoBg
import com.example.ui.theme.StatusDemoText
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusVerified
import com.example.ui.theme.StatusVerifiedBg
import com.example.ui.theme.StatusVerifiedText
import com.example.ui.theme.StatusWarning
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.hypot

@Composable
fun EnvironmentHeaderBanner(
    environment: BrandEnvironment,
    roleLabel: String,
    isOnline: Boolean,
    hasPendingWrites: Boolean,
    onSwitchEnvironment: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bannerRes = if (environment == BrandEnvironment.GOVERNMENT) {
        R.drawable.img_gov_command_banner_1795921929633
    } else {
        R.drawable.img_apc_campaign_banner_1795921930835
    }

    val overlayColors = if (environment == BrandEnvironment.GOVERNMENT) {
        listOf(Color(0x99064B30), Color(0xEE042A1B))
    } else {
        listOf(Color(0x8808783D), Color(0xEE06331F))
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 4.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = bannerRes),
                contentDescription = "${environment.displayName} banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Brush.horizontalGradient(overlayColors))
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Institutional separation badge
                    Surface(
                        color = if (environment == BrandEnvironment.GOVERNMENT) GovCeremonialGold else ApcRed,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (environment == BrandEnvironment.GOVERNMENT) {
                                "OFFICIAL GOVERNMENT WORKSPACE"
                            } else {
                                "SEPARATE APC CAMPAIGN WORKSPACE"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (environment == BrandEnvironment.GOVERNMENT) Color(0xFF211600) else Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    // Connectivity / Offline Sync telemetry pill
                    SyncStatusPill(isOnline = isOnline, hasPendingWrites = hasPendingWrites)
                }

                Text(
                    text = if (environment == BrandEnvironment.GOVERNMENT) {
                        "Kaduna State Digital Command & Performance Centre"
                    } else {
                        "APC Kaduna Campaign Council Command"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Role: $roleLabel",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE0ECE5)
                    )
                    Surface(
                        color = Color.White.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onSwitchEnvironment)
                            .testTag("switch_environment_chip")
                    ) {
                        Text(
                            text = if (environment == BrandEnvironment.GOVERNMENT) "Switch to Campaign" else "Switch to Government",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SyncStatusPill(isOnline: Boolean, hasPendingWrites: Boolean) {
    val (bg, icon, text) = when {
        !isOnline -> Triple(Color(0xFFD97706), Icons.Filled.CloudOff, "Offline Cache")
        hasPendingWrites -> Triple(Color(0xFF2563EB), Icons.Filled.Sync, "Syncing...")
        else -> Triple(Color(0xFF15803D), Icons.Filled.CloudDone, "Synced")
    }
    Surface(
        color = bg.copy(alpha = 0.92f),
        shape = RoundedCornerShape(999.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = text, tint = Color.White, modifier = Modifier.size(13.dp))
            Text(text, style = MaterialTheme.typography.labelSmall, color = Color.White)
        }
    }
}

@Composable
fun DataClassificationBadge(classification: String, modifier: Modifier = Modifier) {
    val isOfficial = classification == "OFFICIAL_VERIFIED" || classification == "VERIFIED_OFFICIAL"
    Surface(
        color = if (isOfficial) StatusVerifiedBg else StatusDemoBg,
        shape = RoundedCornerShape(6.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (isOfficial) {
                Icon(
                    Icons.Filled.Verified,
                    contentDescription = "Official verified record",
                    tint = StatusVerifiedText,
                    modifier = Modifier.size(11.dp)
                )
            }
            Text(
                text = if (isOfficial) "OFFICIAL VERIFIED" else "DEMO DATA",
                style = MaterialTheme.typography.labelSmall,
                color = if (isOfficial) StatusVerifiedText else StatusDemoText,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun StatusPill(label: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        color = color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f)),
        modifier = modifier
    ) {
        Text(
            text = label.replace("_", " "),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

fun statusSemanticColor(status: String): Color = when (status.uppercase(Locale.US)) {
    "APPROVED", "RESOLVED", "AUDITED", "DELIVERED", "VERIFIED", "OFFICIAL_VERIFIED", "LOW" -> StatusVerified
    "SUBMITTED", "UNDER_REVIEW", "IN_PROGRESS", "ALLOCATED", "IN_TRANSIT", "MODERATE", "MEDIUM" -> StatusInfo
    "PENDING", "PENDING_APPROVAL", "OPEN", "MAINTENANCE", "UNVERIFIED", "HIGH", "RETURNED" -> StatusWarning
    "CRITICAL", "ESCALATED", "REJECTED", "DISMISSED" -> StatusCritical
    else -> GovDeepEmerald
}

@Composable
fun ExecutiveKpiCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = modifier.then(
            if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = title, tint = accentColor, modifier = Modifier.size(16.dp))
                }
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = JetBrainsMono),
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun KadunaInteractiveMap(
    selectedLgaName: String?,
    incidentCountByLga: Map<String, Int>,
    reportCountByLga: Map<String, Int>,
    onSelectLga: (KadunaLgaInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    val lgas = KadunaGeoCatalog.lgas
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val primaryColor = MaterialTheme.colorScheme.primary
    val outlineColor = MaterialTheme.colorScheme.outline

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, outlineColor.copy(alpha = 0.4f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Kaduna State 23-LGA Geographic Intelligence",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Tap any LGA node to inspect wards, reports & operational alerts",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Legend
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MapLegendDot(color = ApcGreen, label = "North (8)")
                MapLegendDot(color = GovCeremonialGold, label = "Central (7)")
                MapLegendDot(color = StatusInfo, label = "South (8)")
                MapLegendDot(color = ApcRed, label = "Alert")
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(surfaceVariant.copy(alpha = 0.45f))
                    .testTag("kaduna_interactive_map")
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(lgas) {
                            detectTapGestures { offset ->
                                val w = size.width.toFloat()
                                val h = size.height.toFloat()
                                val padX = 28f
                                val padY = 24f
                                val nearest = lgas.minByOrNull { lga ->
                                    val cx = padX + lga.mapX * (w - padX * 2)
                                    val cy = padY + lga.mapY * (h - padY * 2)
                                    hypot(offset.x - cx, offset.y - cy)
                                }
                                if (nearest != null) {
                                    onSelectLga(nearest)
                                }
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height
                    val padX = 28f
                    val padY = 24f

                    // Subtle stylized Kaduna State boundary polygon silhouette
                    val boundary = Path().apply {
                        moveTo(w * 0.12f, h * 0.30f)
                        lineTo(w * 0.52f, h * 0.08f)
                        lineTo(w * 0.80f, h * 0.12f)
                        lineTo(w * 0.93f, h * 0.42f)
                        lineTo(w * 0.80f, h * 0.94f)
                        lineTo(w * 0.32f, h * 0.88f)
                        lineTo(w * 0.08f, h * 0.46f)
                        close()
                    }
                    drawPath(boundary, color = primaryColor.copy(alpha = 0.08f))
                    drawPath(boundary, color = primaryColor.copy(alpha = 0.28f), style = Stroke(width = 2.5f))

                    // Subtle coordinate grid
                    for (i in 1..3) {
                        val gx = w * i / 4f
                        val gy = h * i / 4f
                        drawLine(outlineColor.copy(alpha = 0.18f), Offset(gx, 0f), Offset(gx, h), 1f)
                        drawLine(outlineColor.copy(alpha = 0.18f), Offset(0f, gy), Offset(w, gy), 1f)
                    }

                    // Plot all 23 LGAs
                    lgas.forEach { lga ->
                        val cx = padX + lga.mapX * (w - padX * 2)
                        val cy = padY + lga.mapY * (h - padY * 2)
                        val hasAlert = (incidentCountByLga[lga.name] ?: 0) > 0
                        val hasReport = (reportCountByLga[lga.name] ?: 0) > 0
                        val isSelected = lga.name.equals(selectedLgaName, ignoreCase = true)

                        val baseColor = when {
                            hasAlert -> ApcRed
                            lga.senatorialDistrict == "Kaduna North" -> ApcGreen
                            lga.senatorialDistrict == "Kaduna Central" -> GovCeremonialGold
                            else -> StatusInfo
                        }

                        if (isSelected) {
                            drawCircle(
                                color = baseColor.copy(alpha = 0.25f),
                                radius = 22f,
                                center = Offset(cx, cy)
                            )
                            drawCircle(
                                color = baseColor,
                                radius = 14f,
                                center = Offset(cx, cy),
                                style = Stroke(width = 3f)
                            )
                        }
                        drawCircle(
                            color = baseColor,
                            radius = if (hasReport || hasAlert) 9.5f else 7f,
                            center = Offset(cx, cy)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 3f,
                            center = Offset(cx, cy)
                        )
                    }
                }
            }

            // Selected LGA readout strip
            val focused = lgas.firstOrNull { it.name.equals(selectedLgaName, ignoreCase = true) } ?: lgas.first()
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${focused.name} LGA (${focused.code})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${focused.senatorialDistrict} • HQ: ${focused.headquarters} • ${focused.wards.size} Wards",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${reportCountByLga[focused.name] ?: 0} Reports",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${incidentCountByLga[focused.name] ?: 0} Alerts",
                            style = MaterialTheme.typography.labelSmall,
                            color = if ((incidentCountByLga[focused.name] ?: 0) > 0) ApcRed else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MapLegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun HorizontalScoreBar(
    label: String,
    score: Int,
    target: Int,
    modifier: Modifier = Modifier
) {
    val barBg = MaterialTheme.colorScheme.surfaceVariant
    val primary = MaterialTheme.colorScheme.primary
    val accent = if (score >= target) StatusVerified else if (score >= 70) ApcGold else StatusWarning

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "$score% / $target%",
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.Bold
            )
        }
        Canvas(modifier = Modifier.fillMaxWidth().height(9.dp)) {
            drawRoundRect(color = barBg, cornerRadius = CornerRadius(8f, 8f), size = size)
            val fillWidth = (size.width * (score.coerceIn(0, 100) / 100f))
            drawRoundRect(
                color = accent,
                cornerRadius = CornerRadius(8f, 8f),
                size = Size(fillWidth, size.height)
            )
            val targetX = size.width * (target.coerceIn(0, 100) / 100f)
            drawLine(
                color = primary,
                start = Offset(targetX, 0f),
                end = Offset(targetX, size.height),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
        }
    }
}

fun formatNairaCompact(amount: Double): String {
    return when {
        amount >= 1_000_000_000.0 -> String.format(Locale.US, "₦%.2fB", amount / 1_000_000_000.0)
        amount >= 1_000_000.0 -> String.format(Locale.US, "₦%.1fM", amount / 1_000_000.0)
        amount >= 1_000.0 -> String.format(Locale.US, "₦%.1fK", amount / 1_000.0)
        else -> NumberFormat.getCurrencyInstance(Locale("en", "NG")).format(amount)
    }
}
