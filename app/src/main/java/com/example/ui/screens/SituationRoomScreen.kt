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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAlert
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.VerifiedUser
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
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.ReportExportEngine
import com.example.data.KadunaGeoCatalog
import com.example.data.PollingUnitRecord
import com.example.data.SituationIncident
import com.example.ui.components.DataClassificationBadge
import com.example.ui.components.KadunaInteractiveMap
import com.example.ui.components.StatusPill
import com.example.ui.components.statusSemanticColor
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusVerified
import com.example.viewmodel.CommandCentreData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SituationRoomScreen(
    data: CommandCentreData,
    onLogIncident: (
        lgaName: String, wardName: String, pollingUnitCode: String,
        category: String, severity: String, description: String, evidenceUri: String?
    ) -> Unit,
    onResolveIncident: (SituationIncident, String, String) -> Unit,
    onImportPollingUnits: (List<PollingUnitRecord>) -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var activeTab by remember { mutableIntStateOf(0) } // 0 = INEC Aggregate Data, 1 = Neutral Operations Situation Room
    var selectedElectionType by remember { mutableStateOf("PRESIDENTIAL") }
    var selectedLgaName by remember { mutableStateOf("Kaduna North") }
    var showLogIncidentDialog by remember { mutableStateOf(false) }

    // Zero-permission SAF Document Picker for Official INEC Aggregate CSV Import
    val csvImportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            ReportExportEngine.parseInecAggregateCsv(context, uri)
                .onSuccess { records -> onImportPollingUnits(records) }
                .onFailure { onNotify(it.localizedMessage ?: "CSV import failed") }
        }
    }

    val verifiedPus = data.pollingUnits.filter { it.verificationStatus == "OFFICIAL_VERIFIED" }
    val totalAggVoters = verifiedPus.sumOf { it.registeredVotersAggregate }
    val coveredLgas = verifiedPus.map { it.lgaName }.distinct().size
    val completenessRatio = (coveredLgas.toFloat() / KadunaGeoCatalog.totalLgaCount.toFloat()).coerceIn(0f, 1f)

    val incidentCountByLga = remember(data.incidents) {
        data.incidents.filter { it.resolutionStatus != "RESOLVED" }.groupingBy { it.lgaName }.eachCount()
    }
    val puCountByLga = remember(data.pollingUnits) {
        data.pollingUnits.groupingBy { it.lgaName }.eachCount()
    }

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
                    Text("Election & Situation Room", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Lawful aggregate INEC intelligence & neutral operational monitoring",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (activeTab == 1) {
                    Button(
                        onClick = { showLogIncidentDialog = true },
                        modifier = Modifier.testTag("log_incident_button")
                    ) {
                        Icon(Icons.Filled.AddAlert, contentDescription = "Log incident", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Log")
                    }
                }
            }
        }

        // Legal & Privacy Compliance Banner (Mandatory for Modules 5 & 6)
        item {
            Surface(
                color = StatusInfo.copy(alpha = 0.12f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, StatusInfo.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.PrivacyTip, contentDescription = "Privacy safeguard", tint = StatusInfo)
                    Text(
                        text = stringResource(R.string.inec_privacy_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2)
                ) { Text("INEC Aggregate (${data.pollingUnits.size})") }
                SegmentedButton(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2)
                ) { Text("Operations Room (${data.incidents.size})") }
            }
        }

        if (activeTab == 0) {
            // Five Election Categories Selector
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "PRESIDENTIAL" to "1. Presidential",
                        "GOVERNORSHIP" to "2. Governorship",
                        "SENATORIAL" to "3. Senatorial (3)",
                        "FEDERAL_REP" to "4. Federal Reps (16)",
                        "STATE_ASSEMBLY" to "5. State Assembly (34)"
                    ).forEach { (code, label) ->
                        FilterChip(
                            selected = selectedElectionType == code,
                            onClick = { selectedElectionType = code },
                            label = { Text(label) }
                        )
                    }
                }
            }

            // Data Completeness & Official INEC CSV Import Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.HowToVote, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("INEC Data Completeness & Verification", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "Jurisdiction Scope: 23 LGAs • 255 Wards • Active Category: ${selectedElectionType.replace("_", " ")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("${verifiedPus.size}", style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMono), color = StatusVerified, fontWeight = FontWeight.Bold)
                                Text("Verified PUs", style = MaterialTheme.typography.labelSmall)
                            }
                            Column {
                                Text("$totalAggVoters", style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMono), fontWeight = FontWeight.Bold)
                                Text("Verified Voter Agg.", style = MaterialTheme.typography.labelSmall)
                            }
                            Column {
                                Text("$coveredLgas / 23", style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMono), fontWeight = FontWeight.Bold)
                                Text("LGAs Reconciled", style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        LinearProgressIndicator(
                            progress = { completenessRatio },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { csvImportLauncher.launch(arrayOf("text/*", "application/csv", "text/comma-separated-values")) },
                                modifier = Modifier.weight(1f).testTag("import_inec_csv_button")
                            ) {
                                Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Import INEC CSV")
                            }
                            OutlinedButton(
                                onClick = {
                                    ReportExportEngine.exportInecCsvTemplate(context).onSuccess { file ->
                                        ReportExportEngine.shareExportedFile(context, file, "text/csv", "Share INEC CSV Template")
                                        onNotify("Exported INEC import template: ${file.name}")
                                    }.onFailure { onNotify("Template export failed: ${it.localizedMessage}") }
                                },
                                modifier = Modifier.weight(1f).testTag("download_inec_template_button")
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("CSV Template")
                            }
                        }
                    }
                }
            }

            item {
                KadunaInteractiveMap(
                    selectedLgaName = selectedLgaName,
                    incidentCountByLga = incidentCountByLga,
                    reportCountByLga = puCountByLga,
                    onSelectLga = { selectedLgaName = it.name }
                )
            }

            // Polling-Unit Directory (Never invented — clearly distinguishing DEMO_TEMPLATE vs OFFICIAL_VERIFIED)
            items(data.pollingUnits, key = { it.id.ifBlank { it.puCode } }) { pu ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(pu.puCode, style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono), fontWeight = FontWeight.Bold)
                            DataClassificationBadge(pu.verificationStatus)
                        }
                        Text(pu.puName, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${pu.lgaName} • ${pu.wardName} Ward • ${pu.senatorialDistrict}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Fed: ${pu.federalConstituency} • State: ${pu.stateConstituency}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                "Reg. Voter Aggregate: ${if (pu.verificationStatus == "OFFICIAL_VERIFIED") pu.registeredVotersAggregate.toString() else "Pending Official Import"}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "GPS: ${pu.latitude}, ${pu.longitude}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            "Source: ${pu.sourceDocument} (${pu.verificationDate})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            // Module 6: Neutral Election Operations Situation Room
            items(data.incidents, key = { it.id.ifBlank { it.referenceCode } }) { inc ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, statusSemanticColor(inc.severity).copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(inc.referenceCode, style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono), fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                DataClassificationBadge(inc.dataClassification)
                                StatusPill(inc.severity, statusSemanticColor(inc.severity))
                            }
                        }
                        Text(
                            "${inc.category.replace("_", " ")} — ${inc.lgaName}${if (inc.wardName.isNotBlank()) " / ${inc.wardName}" else ""}",
                            style = MaterialTheme.typography.titleSmall
                        )
                        if (inc.pollingUnitCode.isNotBlank()) {
                            Text("PU Ref: ${inc.pollingUnitCode}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(inc.description, style = MaterialTheme.typography.bodyMedium)

                        if (!inc.evidenceUri.isNullOrBlank()) {
                            AsyncImage(
                                model = inc.evidenceUri,
                                contentDescription = "Incident evidence attachment",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(130.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusPill("Status: ${inc.resolutionStatus}", statusSemanticColor(inc.resolutionStatus))
                            StatusPill("Verify: ${inc.verificationStatus}", statusSemanticColor(inc.verificationStatus))
                        }
                        Text(
                            "Officer: ${inc.reportingOfficer} • Action: ${inc.resolutionAction}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (inc.resolutionStatus != "RESOLVED") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilledTonalButton(
                                    onClick = { onResolveIncident(inc, "ESCALATED", "Escalated to State Command Operations Desk.") }
                                ) { Text("Escalate") }
                                Button(
                                    onClick = { onResolveIncident(inc, "RESOLVED", "Field resolution verified and closed.") }
                                ) {
                                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Mark Resolved")
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showLogIncidentDialog) {
        LogIncidentDialog(
            onDismiss = { showLogIncidentDialog = false },
            onConfirm = { lga, ward, puCode, cat, sev, desc, uri ->
                onLogIncident(lga, ward, puCode, cat, sev, desc, uri)
                showLogIncidentDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LogIncidentDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String, String, String?) -> Unit
) {
    var lgaName by remember { mutableStateOf("Kaduna North") }
    var wardName by remember { mutableStateOf("") }
    var puCode by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("READINESS") }
    var severity by remember { mutableStateOf("MEDIUM") }
    var description by remember { mutableStateOf("") }
    var evidenceUri by remember { mutableStateOf<String?>(null) }
    var lgaExpanded by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) evidenceUri = uri.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Operational Incident") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Privacy Safeguard: Do not enter names, phone numbers, or personal details of complainants or voters.",
                    style = MaterialTheme.typography.bodySmall,
                    color = StatusInfo
                )
                ExposedDropdownMenuBox(expanded = lgaExpanded, onExpandedChange = { lgaExpanded = !lgaExpanded }) {
                    OutlinedTextField(
                        value = lgaName, onValueChange = {}, readOnly = true, label = { Text("LGA") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(lgaExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = lgaExpanded, onDismissRequest = { lgaExpanded = false }) {
                        KadunaGeoCatalog.lgas.forEach { l ->
                            DropdownMenuItem(text = { Text(l.name) }, onClick = { lgaName = l.name; lgaExpanded = false })
                        }
                    }
                }
                OutlinedTextField(value = wardName, onValueChange = { wardName = it }, label = { Text("Ward") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = puCode, onValueChange = { puCode = it }, label = { Text("Polling Unit Code (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("READINESS", "ACCESSIBILITY", "MATERIAL_DELIVERY", "DISRUPTION", "PUBLIC_SAFETY", "INFRASTRUCTURE", "VERIFICATION").forEach { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c.replace("_", " ")) })
                    }
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("LOW", "MEDIUM", "HIGH", "CRITICAL").forEach { s ->
                        FilterChip(selected = severity == s, onClick = { severity = s }, label = { Text(s) })
                    }
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Neutral Operational Description *") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (evidenceUri == null) "Attach Evidence Photo" else "Evidence Attached")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(lgaName, wardName, puCode, category, severity, description, evidenceUri) },
                enabled = description.trim().length >= 5
            ) { Text("Log Incident") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
