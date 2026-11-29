package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AssignmentLate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.KadunaGeoCatalog
import com.example.data.KsdcpcRole
import com.example.ui.components.DataClassificationBadge
import com.example.ui.components.EnvironmentHeaderBanner
import com.example.ui.components.ExecutiveKpiCard
import com.example.ui.components.HorizontalScoreBar
import com.example.ui.components.KadunaInteractiveMap
import com.example.ui.components.StatusPill
import com.example.ui.components.formatNairaCompact
import com.example.ui.components.statusSemanticColor
import com.example.ui.theme.ApcGold
import com.example.ui.theme.ApcRed
import com.example.ui.theme.BrandEnvironment
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusVerified
import com.example.ui.theme.StatusWarning
import com.example.viewmodel.AiBriefUiState
import com.example.viewmodel.CommandCentreData

@Composable
fun DashboardScreen(
    data: CommandCentreData,
    environment: BrandEnvironment,
    isOnline: Boolean,
    aiBriefState: AiBriefUiState,
    onSwitchEnvironment: () -> Unit,
    onGenerateAiBrief: (String) -> Unit,
    onResetAiBrief: () -> Unit,
    onNavigateToTab: (String) -> Unit
) {
    var selectedPeriod by remember { mutableStateOf("ALL") }
    var selectedLgaName by remember { mutableStateOf("Kaduna North") }
    var aiQuery by remember { mutableStateOf("") }

    val role = KsdcpcRole.fromWire(data.profile?.assignedRole)
    val filteredReports = remember(data.reports, selectedPeriod) {
        if (selectedPeriod == "ALL") data.reports
        else data.reports.filter { it.periodType == selectedPeriod }
    }

    val pendingApprovals = filteredReports.count { it.status != "APPROVED" } +
        data.finance.count { it.approvalStatus == "PENDING" }
    val completedActivities = filteredReports.count { it.status == "APPROVED" }
    val openIncidents = data.incidents.filter { it.resolutionStatus != "RESOLVED" }
    val verifiedPus = data.pollingUnits.count { it.verificationStatus == "OFFICIAL_VERIFIED" }

    val totalBudget = data.finance.sumOf { it.approvedBudgetNgn }
    val totalSpent = data.finance.sumOf { it.amountNgn }
    val budgetPct = if (totalBudget > 0) ((totalSpent / totalBudget) * 100).toInt() else 0

    val incidentCountByLga = remember(openIncidents) {
        openIncidents.groupingBy { it.lgaName }.eachCount()
    }
    val reportCountByLga = remember(filteredReports) {
        filteredReports.groupingBy { it.lgaName }.eachCount()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            EnvironmentHeaderBanner(
                environment = environment,
                roleLabel = role.label,
                isOnline = isOnline,
                hasPendingWrites = data.hasPendingWrites,
                onSwitchEnvironment = onSwitchEnvironment
            )
        }

        if (!isOnline) {
            item {
                Surface(
                    color = StatusWarning.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, StatusWarning.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.CloudOff, contentDescription = "Offline mode", tint = StatusWarning)
                        Text(
                            text = stringResource(R.string.offline_mode_banner),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Reporting period filter strip
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("ALL", "DAILY", "WEEKLY", "MONTHLY", "QUARTERLY", "ANNUAL").forEach { period ->
                    FilterChip(
                        selected = selectedPeriod == period,
                        onClick = { selectedPeriod = period },
                        label = { Text(if (period == "ALL") "All Periods" else period) }
                    )
                }
            }
        }

        // Executive KPI Grid (Modules 1 & 11)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ExecutiveKpiCard(
                        title = "Directorates & Comm.",
                        value = "${KadunaGeoCatalog.directorates.size} / ${KadunaGeoCatalog.committees.size}",
                        subtitle = "Active command units",
                        icon = Icons.Filled.AccountBalance,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateToTab("directory") }
                    )
                    ExecutiveKpiCard(
                        title = "Personnel Registry",
                        value = "${data.personnel.size}",
                        subtitle = "Verified & demo profiles",
                        icon = Icons.Filled.Groups,
                        accentColor = StatusInfo,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateToTab("directory") }
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ExecutiveKpiCard(
                        title = "LGAs & Wards",
                        value = "${KadunaGeoCatalog.totalLgaCount} / ${KadunaGeoCatalog.totalWardCount}",
                        subtitle = "3 Senatorial Districts",
                        icon = Icons.Filled.LocationCity,
                        accentColor = StatusVerified,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateToTab("directory") }
                    )
                    ExecutiveKpiCard(
                        title = "INEC Polling Units",
                        value = "${data.pollingUnits.size}",
                        subtitle = "$verifiedPus verified • ${data.pollingUnits.size - verifiedPus} template",
                        icon = Icons.Filled.HowToVote,
                        accentColor = ApcGold,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateToTab("situation") }
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ExecutiveKpiCard(
                        title = "Pending Approvals",
                        value = "$pendingApprovals",
                        subtitle = "$completedActivities approved reports",
                        icon = Icons.Filled.AssignmentLate,
                        accentColor = StatusWarning,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateToTab("reports") }
                    )
                    ExecutiveKpiCard(
                        title = "Budget Utilisation",
                        value = "$budgetPct%",
                        subtitle = "${formatNairaCompact(totalSpent)} / ${formatNairaCompact(totalBudget)}",
                        icon = Icons.Filled.Payments,
                        accentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateToTab("operations") }
                    )
                }
            }
        }

        // Interactive 23-LGA Kaduna Map
        item {
            KadunaInteractiveMap(
                selectedLgaName = selectedLgaName,
                incidentCountByLga = incidentCountByLga,
                reportCountByLga = reportCountByLga,
                onSelectLga = { selectedLgaName = it.name }
            )
        }

        // Module 11: Directorate Performance Analytics with Source & Methodology Disclosure
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Analytics, contentDescription = "Analytics", tint = MaterialTheme.colorScheme.primary)
                        Text("Directorate Performance & Analytics", style = MaterialTheme.typography.titleMedium)
                    }
                    if (filteredReports.isEmpty()) {
                        Text(
                            text = "No reports recorded for the selected period yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        filteredReports.groupBy { it.directorate }.forEach { (dir, list) ->
                            val avgAchieved = list.map { it.achievedScore }.average().toInt()
                            val avgTarget = list.map { it.targetScore }.average().toInt()
                            HorizontalScoreBar(label = dir, score = avgAchieved, target = avgTarget)
                        }
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Source & Methodology: Calculated from ${filteredReports.size} Firestore report records " +
                                "(${filteredReports.count { it.dataClassification == "OFFICIAL_VERIFIED" }} Official Verified, " +
                                "${filteredReports.count { it.dataClassification != "OFFICIAL_VERIFIED" }} Demo). " +
                                "Mean Achieved Score vs Mean Target Score per Directorate.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }

        // Critical Operational Alerts
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, ApcRed.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Warning, contentDescription = "Operational Alerts", tint = ApcRed)
                            Text("Critical Operational Alerts (${openIncidents.size})", style = MaterialTheme.typography.titleMedium)
                        }
                        OutlinedButton(onClick = { onNavigateToTab("situation") }) {
                            Text("Situation Room")
                        }
                    }

                    if (openIncidents.isEmpty()) {
                        Text(
                            text = "No active unresolved operational alerts across all 23 LGAs.",
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusVerified
                        )
                    } else {
                        openIncidents.take(3).forEach { inc ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("${inc.referenceCode} • ${inc.lgaName}", style = MaterialTheme.typography.titleSmall)
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            DataClassificationBadge(inc.dataClassification)
                                            StatusPill(inc.severity, statusSemanticColor(inc.severity))
                                        }
                                    }
                                    Text(inc.description, style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        "Status: ${inc.resolutionStatus} • ${inc.resolutionAction}",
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

        // On-Demand Executive Strategic Intelligence (Gemini 4 Carbon with ThinkingLevel.HIGH)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = "Strategic Intelligence", tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text("Executive Decision Intelligence", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Optional deep-reasoning brief • Core offline search & reporting work without AI",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "Synthesise cross-LGA operational risks and immediate executive priorities",
                            "Analyse directorate budget utilisation variance and delayed projects",
                            "Review INEC data completeness and civic readiness gaps across 23 LGAs"
                        ).forEach { preset ->
                            SuggestionChip(
                                onClick = {
                                    aiQuery = preset
                                    onGenerateAiBrief(preset)
                                },
                                label = { Text(preset.take(36) + "…") }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = aiQuery,
                        onValueChange = { aiQuery = it },
                        label = { Text("Ask a complex governance, budget, or operational question") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_brief_input"),
                        minLines = 2,
                        maxLines = 4
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                val prompt = aiQuery.ifBlank {
                                    "Generate a consolidated Governor's Executive Performance Brief covering all active directorates, budget variance, and critical LGA alerts."
                                }
                                onGenerateAiBrief(prompt)
                            },
                            enabled = isOnline && aiBriefState !is AiBriefUiState.Loading && aiBriefState !is AiBriefUiState.Streaming,
                            modifier = Modifier.testTag("generate_ai_brief_button")
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Run Deep Analysis")
                        }
                        if (aiBriefState !is AiBriefUiState.Idle) {
                            OutlinedButton(onClick = onResetAiBrief) {
                                Text("Clear")
                            }
                        }
                    }

                    when (aiBriefState) {
                        is AiBriefUiState.Idle -> Unit
                        is AiBriefUiState.Loading -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                Text(
                                    "Running deep strategic reasoning across Kaduna Command telemetry...",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        is AiBriefUiState.Streaming -> {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = aiBriefState.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                        is AiBriefUiState.Success -> {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = aiBriefState.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                        is AiBriefUiState.Error -> {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = aiBriefState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
