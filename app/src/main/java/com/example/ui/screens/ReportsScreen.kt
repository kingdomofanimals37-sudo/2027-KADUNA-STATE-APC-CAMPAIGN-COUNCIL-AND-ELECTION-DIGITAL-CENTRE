package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.core.ReportExportEngine
import com.example.data.ExecutiveReport
import com.example.data.KadunaGeoCatalog
import com.example.data.KsdcpcRole
import com.example.ui.components.DataClassificationBadge
import com.example.ui.components.HorizontalScoreBar
import com.example.ui.components.StatusPill
import com.example.ui.components.formatNairaCompact
import com.example.ui.components.statusSemanticColor
import com.example.ui.theme.BrandEnvironment
import com.example.ui.theme.StatusVerified
import com.example.ui.theme.StatusWarning
import com.example.viewmodel.CommandCentreData

@Composable
fun ReportsScreen(
    data: CommandCentreData,
    environment: BrandEnvironment,
    onSubmitReport: (
        title: String, periodType: String, reportingPeriod: String, directorate: String,
        lgaName: String, wardName: String, summary: String, achievements: String,
        challenges: String, recommendations: String, targetScore: Long, achievedScore: Long,
        budgetAllocatedNgn: Double, budgetUtilisedNgn: Double, riskLevel: String,
        confidentiality: String, attachmentUri: String?
    ) -> Unit,
    onTransitionStatus: (ExecutiveReport, String) -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var showCreateDialog by remember { mutableStateOf(false) }
    var statusFilter by remember { mutableStateOf("ALL") }

    val role = KsdcpcRole.fromWire(data.profile?.assignedRole)
    val signatory = data.profile?.displayName?.ifBlank { "Executive Office" } ?: "Executive Office"

    val filteredReports = remember(data.reports, statusFilter) {
        if (statusFilter == "ALL") data.reports
        else data.reports.filter { it.status == statusFilter }
    }

    val avgScore = if (data.reports.isEmpty()) 0 else data.reports.map { it.achievedScore }.average().toInt()
    val delayedCount = data.reports.count { it.riskLevel == "HIGH" || it.riskLevel == "CRITICAL" || it.achievedScore < 75 }
    val pendingDecisions = data.reports.count { it.status == "SUBMITTED" || it.status == "UNDER_REVIEW" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Governor's Executive Reporting Portal", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Consolidated directorate submissions, approvals & controlled exports",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = { showCreateDialog = true },
                    modifier = Modifier.testTag("submit_report_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Submit report", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Submit")
                }
            }
        }

        // Consolidated Executive Scorecard & Module 15 Controlled Export Bar
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        ScoreMiniMetric("Avg Score", "$avgScore%")
                        ScoreMiniMetric("Pending Decisions", "$pendingDecisions")
                        ScoreMiniMetric("At-Risk / Delayed", "$delayedCount")
                        ScoreMiniMetric("Total Filed", "${data.reports.size}")
                    }

                    // Module 15: Export PDF / Excel (.xls) / CSV
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = {
                                ReportExportEngine.exportExecutiveReportPdf(
                                    context, filteredReports, signatory, environment.displayName
                                ).onSuccess { file ->
                                    ReportExportEngine.shareExportedFile(context, file, "application/pdf", "Export KSDCPC Executive PDF")
                                    onNotify("Generated executive PDF: ${file.name}")
                                }.onFailure { onNotify("PDF export failed: ${it.localizedMessage}") }
                            },
                            modifier = Modifier.testTag("export_pdf_button")
                        ) {
                            Icon(Icons.Filled.PictureAsPdf, contentDescription = "Export PDF", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Export PDF")
                        }
                        FilledTonalButton(
                            onClick = {
                                ReportExportEngine.exportReportsExcelXml(
                                    context, filteredReports, data.finance, signatory
                                ).onSuccess { file ->
                                    ReportExportEngine.shareExportedFile(context, file, "application/vnd.ms-excel", "Export KSDCPC Excel Workbook")
                                    onNotify("Generated Excel workbook: ${file.name}")
                                }.onFailure { onNotify("Excel export failed: ${it.localizedMessage}") }
                            },
                            modifier = Modifier.testTag("export_excel_button")
                        ) {
                            Icon(Icons.Filled.TableChart, contentDescription = "Export Excel", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Excel (.xls)")
                        }
                        OutlinedButton(
                            onClick = {
                                ReportExportEngine.exportReportsCsv(context, filteredReports)
                                    .onSuccess { file ->
                                        ReportExportEngine.shareExportedFile(context, file, "text/csv", "Export KSDCPC CSV")
                                        onNotify("Generated CSV: ${file.name}")
                                    }.onFailure { onNotify("CSV export failed: ${it.localizedMessage}") }
                            },
                            modifier = Modifier.testTag("export_csv_button")
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = "Export CSV", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("CSV")
                        }
                    }

                    Text(
                        text = "Confidentiality Guard: Reports are generated locally for authorised manual download/review and are never auto-transmitted externally.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Status filter strip
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("ALL", "SUBMITTED", "UNDER_REVIEW", "APPROVED", "RETURNED").forEach { st ->
                    FilterChip(
                        selected = statusFilter == st,
                        onClick = { statusFilter = st },
                        label = { Text(st.replace("_", " ")) }
                    )
                }
            }
        }

        items(filteredReports, key = { it.id.ifBlank { it.reportCode } }) { report ->
            ReportCard(
                report = report,
                canApprove = role.canApprove,
                onApprove = { onTransitionStatus(report, "APPROVED") },
                onReview = { onTransitionStatus(report, "UNDER_REVIEW") },
                onReturn = { onTransitionStatus(report, "RETURNED") }
            )
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showCreateDialog) {
        SubmitReportDialog(
            onDismiss = { showCreateDialog = false },
            onConfirm = { title, periodType, period, dir, lga, ward, summary, ach, chal, rec, target, achieved, alloc, util, risk, conf, uri ->
                onSubmitReport(title, periodType, period, dir, lga, ward, summary, ach, chal, rec, target, achieved, alloc, util, risk, conf, uri)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun ScoreMiniMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ReportCard(
    report: ExecutiveReport,
    canApprove: Boolean,
    onApprove: () -> Unit,
    onReview: () -> Unit,
    onReturn: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text("${report.reportCode} • v${report.version}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DataClassificationBadge(report.dataClassification)
                    StatusPill(report.status, statusSemanticColor(report.status))
                }
            }

            Text(report.title, style = MaterialTheme.typography.titleMedium)
            Text(
                "${report.directorate} • ${report.lgaName}${if (report.wardName.isNotBlank()) " (${report.wardName})" else ""} • ${report.periodType} (${report.reportingPeriod})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalScoreBar(
                label = "Target vs Achieved Performance",
                score = report.achievedScore.toInt(),
                target = report.targetScore.toInt()
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    "Budget: ${formatNairaCompact(report.budgetUtilisedNgn)} / ${formatNairaCompact(report.budgetAllocatedNgn)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                StatusPill("Risk: ${report.riskLevel}", statusSemanticColor(report.riskLevel))
            }

            Text(report.summary, style = MaterialTheme.typography.bodyMedium)
            if (report.challenges.isNotBlank()) {
                Text("Challenges: ${report.challenges}", style = MaterialTheme.typography.bodySmall, color = StatusWarning)
            }
            if (report.recommendations.isNotBlank()) {
                Text("Recommendations: ${report.recommendations}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }

            if (!report.attachmentUri.isNullOrBlank()) {
                AsyncImage(
                    model = report.attachmentUri,
                    contentDescription = "Supporting photographic evidence",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "By ${report.submittedBy} • ${report.confidentiality}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (report.status == "APPROVED") {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = StatusVerified, modifier = Modifier.size(14.dp))
                        Text("Approved & Locked", style = MaterialTheme.typography.labelSmall, color = StatusVerified)
                    }
                }
            }

            if (report.status != "APPROVED" && canApprove) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onApprove,
                        modifier = Modifier.testTag("approve_report_${report.reportCode}")
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Approve")
                    }
                    OutlinedButton(onClick = onReview) { Text("Review") }
                    TextButton(onClick = onReturn) { Text("Return") }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubmitReportDialog(
    onDismiss: () -> Unit,
    onConfirm: (
        String, String, String, String, String, String, String, String, String, String,
        Long, Long, Double, Double, String, String, String?
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var periodType by remember { mutableStateOf("MONTHLY") }
    var reportingPeriod by remember { mutableStateOf("Nov 2026") }
    var directorate by remember { mutableStateOf(KadunaGeoCatalog.directorates.first()) }
    var lgaName by remember { mutableStateOf("Kaduna North") }
    var wardName by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var achievements by remember { mutableStateOf("") }
    var challenges by remember { mutableStateOf("") }
    var recommendations by remember { mutableStateOf("") }
    var targetScore by remember { mutableStateOf("90") }
    var achievedScore by remember { mutableStateOf("82") }
    var allocatedNgn by remember { mutableStateOf("150000000") }
    var utilisedNgn by remember { mutableStateOf("118000000") }
    var riskLevel by remember { mutableStateOf("LOW") }
    var confidentiality by remember { mutableStateOf("RESTRICTED") }
    var attachmentUri by remember { mutableStateOf<String?>(null) }

    var dirExpanded by remember { mutableStateOf(false) }
    var lgaExpanded by remember { mutableStateOf(false) }

    // Zero-permission Android Photo Picker per Google Play Policy
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) attachmentUri = uri.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Submit Executive Report") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Report Title *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("report_title_input")
                )

                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("DAILY", "WEEKLY", "MONTHLY", "QUARTERLY", "ANNUAL", "PROJECT", "BUDGET").forEach { pt ->
                        FilterChip(selected = periodType == pt, onClick = { periodType = pt }, label = { Text(pt) })
                    }
                }

                OutlinedTextField(
                    value = reportingPeriod,
                    onValueChange = { reportingPeriod = it },
                    label = { Text("Reporting Period (e.g. Q4 2026)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                ExposedDropdownMenuBox(expanded = dirExpanded, onExpandedChange = { dirExpanded = !dirExpanded }) {
                    OutlinedTextField(
                        value = directorate,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Directorate") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(dirExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = dirExpanded, onDismissRequest = { dirExpanded = false }) {
                        KadunaGeoCatalog.directorates.forEach { d ->
                            DropdownMenuItem(text = { Text(d) }, onClick = { directorate = d; dirExpanded = false })
                        }
                    }
                }

                ExposedDropdownMenuBox(expanded = lgaExpanded, onExpandedChange = { lgaExpanded = !lgaExpanded }) {
                    OutlinedTextField(
                        value = lgaName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Local Government Area") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(lgaExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = lgaExpanded, onDismissRequest = { lgaExpanded = false }) {
                        KadunaGeoCatalog.lgas.forEach { l ->
                            DropdownMenuItem(text = { Text(l.name) }, onClick = { lgaName = l.name; lgaExpanded = false })
                        }
                    }
                }

                OutlinedTextField(value = wardName, onValueChange = { wardName = it }, label = { Text("Ward (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Executive Summary *") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = achievements, onValueChange = { achievements = it }, label = { Text("Key Achievements") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = challenges, onValueChange = { challenges = it }, label = { Text("Challenges") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = recommendations, onValueChange = { recommendations = it }, label = { Text("Recommendations") }, modifier = Modifier.fillMaxWidth())

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = targetScore,
                        onValueChange = { targetScore = it.filter(Char::isDigit) },
                        label = { Text("Target %") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = achievedScore,
                        onValueChange = { achievedScore = it.filter(Char::isDigit) },
                        label = { Text("Achieved %") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = allocatedNgn,
                        onValueChange = { allocatedNgn = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Budget (NGN)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = utilisedNgn,
                        onValueChange = { utilisedNgn = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Utilised (NGN)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("LOW", "MODERATE", "HIGH", "CRITICAL").forEach { r ->
                        FilterChip(selected = riskLevel == r, onClick = { riskLevel = r }, label = { Text("Risk: $r") })
                    }
                }

                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("INTERNAL", "RESTRICTED", "EXECUTIVE_CONFIDENTIAL").forEach { c ->
                        FilterChip(selected = confidentiality == c, onClick = { confidentiality = c }, label = { Text(c.replace("_", " ")) })
                    }
                }

                OutlinedButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.AttachFile, contentDescription = "Attach supporting photo", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (attachmentUri == null) "Attach Supporting Photo" else "Photo Attached (Tap to Change)")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        title.ifBlank { "Directorate Activity Report" },
                        periodType, reportingPeriod, directorate, lgaName, wardName,
                        summary.ifBlank { "Submitted via KSDCPC Reporting Portal." },
                        achievements, challenges, recommendations,
                        targetScore.toLongOrNull() ?: 85L,
                        achievedScore.toLongOrNull() ?: 80L,
                        allocatedNgn.toDoubleOrNull() ?: 0.0,
                        utilisedNgn.toDoubleOrNull() ?: 0.0,
                        riskLevel, confidentiality, attachmentUri
                    )
                },
                enabled = title.trim().length >= 3 && summary.trim().length >= 3
            ) {
                Text("Submit Report")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
