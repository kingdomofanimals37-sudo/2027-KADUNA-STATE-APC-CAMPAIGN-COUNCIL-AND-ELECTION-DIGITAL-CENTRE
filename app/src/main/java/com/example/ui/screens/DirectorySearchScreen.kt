package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.KadunaGeoCatalog
import com.example.data.KadunaLgaInfo
import com.example.data.PersonnelRecord
import com.example.ui.components.DataClassificationBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.statusSemanticColor
import com.example.viewmodel.CommandCentreData

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DirectorySearchScreen(
    data: CommandCentreData,
    onAddPersonnel: (
        fullName: String, designation: String, portfolio: String, organisationalUnit: String,
        electionCategory: String, directorate: String, committee: String,
        lgaName: String, wardName: String, sourceRecord: String
    ) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var activeSegment by remember { mutableIntStateOf(0) } // 0 = Universal Search & Personnel, 1 = 23 LGAs & 255 Wards
    var selectedCategory by remember { mutableStateOf("ALL") }
    var selectedPerson by remember { mutableStateOf<PersonnelRecord?>(null) }
    var selectedLga by remember { mutableStateOf<KadunaLgaInfo?>(null) }
    var showAddPersonDialog by remember { mutableStateOf(false) }

    val q = searchQuery.trim().lowercase()

    // Offline-capable universal search across personnel, directorates, committees, LGAs, wards, and PU codes
    val matchedPersonnel = remember(data.personnel, q, selectedCategory) {
        data.personnel.filter { p ->
            val catOk = selectedCategory == "ALL" || p.electionCategory == selectedCategory
            val qOk = q.isEmpty() ||
                p.fullName.lowercase().contains(q) ||
                p.directorate.lowercase().contains(q) ||
                p.committee.lowercase().contains(q) ||
                p.portfolio.lowercase().contains(q) ||
                p.designation.lowercase().contains(q) ||
                p.lgaName.lowercase().contains(q) ||
                p.wardName.lowercase().contains(q)
            catOk && qOk
        }
    }

    val matchedLgas = remember(q) {
        KadunaGeoCatalog.lgas.filter { lga ->
            q.isEmpty() ||
                lga.name.lowercase().contains(q) ||
                lga.code.lowercase().contains(q) ||
                lga.senatorialDistrict.lowercase().contains(q) ||
                lga.wards.any { it.lowercase().contains(q) }
        }
    }

    val matchedPollingUnits = remember(data.pollingUnits, q) {
        if (q.isEmpty()) emptyList()
        else data.pollingUnits.filter { pu ->
            pu.puCode.lowercase().contains(q) ||
                pu.puName.lowercase().contains(q) ||
                pu.lgaName.lowercase().contains(q) ||
                pu.wardName.lowercase().contains(q)
        }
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
                    Text("Directory, Hierarchy & 23 LGAs", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Universal offline search • Separated election structures • 255 Wards",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = { showAddPersonDialog = true },
                    modifier = Modifier.testTag("add_personnel_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Assign Officer", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Assign")
                }
            }
        }

        // Module 4: Universal Search Engine Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search name, directorate, committee, LGA, ward, or PU code...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("universal_search_input")
            )
        }

        // Instant quick suggestions when search is empty
        if (q.isEmpty()) {
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Kaduna North", "Zaria", "Chikun", "Infrastructure", "Governorship", "Presidential").forEach { suggestion ->
                        AssistChip(onClick = { searchQuery = suggestion }, label = { Text(suggestion) })
                    }
                }
            }
        }

        // Segmented switch between Org Structure & 23 LGAs
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = activeSegment == 0,
                    onClick = { activeSegment = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                ) { Text("Personnel & Org (${matchedPersonnel.size})") }
                SegmentedButton(
                    selected = activeSegment == 1,
                    onClick = { activeSegment = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                ) { Text("23 LGAs & 255 Wards") }
            }
        }

        // Show matching Polling Units inline during universal search
        if (q.isNotEmpty() && matchedPollingUnits.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Matching Polling Units (${matchedPollingUnits.size})", style = MaterialTheme.typography.titleSmall)
                        matchedPollingUnits.take(5).forEach { pu ->
                            Text(
                                "${pu.puCode} — ${pu.puName} (${pu.lgaName} / ${pu.wardName})",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }

        if (activeSegment == 0) {
            // Module 3: Separated Election & Governance Structure Filter
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == "ALL",
                        onClick = { selectedCategory = "ALL" },
                        label = { Text("All Structures") }
                    )
                    KadunaGeoCatalog.electionCategories.forEach { (code, label) ->
                        FilterChip(
                            selected = selectedCategory == code,
                            onClick = { selectedCategory = code },
                            label = { Text(label) }
                        )
                    }
                }
            }

            if (matchedPersonnel.isEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No matching personnel records found. KSDCPC does not fabricate missing records.",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(matchedPersonnel, key = { it.id.ifBlank { it.fullName + it.sourceRecord } }) { person ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedPerson = person }
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text(person.fullName, style = MaterialTheme.typography.titleMedium)
                                }
                                DataClassificationBadge(person.verificationStatus)
                            }
                            Text(
                                "${person.designation.replace("_", " ")} • ${person.portfolio}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                "${person.organisationalUnit} • ${person.lgaName}${if (person.wardName.isNotBlank()) " / ${person.wardName}" else ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatusPill(person.electionCategory, statusSemanticColor("SUBMITTED"))
                                StatusPill(person.environment, MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        } else {
            // Module 7: 23 LGAs & 255 Wards Administrative Directory
            items(matchedLgas, key = { it.code }) { lga ->
                val lgaReports = data.reports.count { it.lgaName.equals(lga.name, ignoreCase = true) }
                val lgaPersonnel = data.personnel.count { it.lgaName.equals(lga.name, ignoreCase = true) }
                val lgaIncidents = data.incidents.count { it.lgaName.equals(lga.name, ignoreCase = true) && it.resolutionStatus != "RESOLVED" }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedLga = lga }
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.LocationCity, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column {
                                    Text("${lga.name} LGA (${lga.code})", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${lga.senatorialDistrict} • HQ: ${lga.headquarters}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            StatusPill("${lga.wards.size} Wards", MaterialTheme.colorScheme.primary)
                        }
                        Text(
                            "Fed. Const: ${lga.federalConstituency} • State Const: ${lga.stateConstituency}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Personnel: $lgaPersonnel", style = MaterialTheme.typography.labelSmall)
                            Text("Reports: $lgaReports", style = MaterialTheme.typography.labelSmall)
                            Text(
                                "Active Alerts: $lgaIncidents",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (lgaIncidents > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    // Complete Personnel Administrative Profile Dialog
    selectedPerson?.let { p ->
        AlertDialog(
            onDismissRequest = { selectedPerson = null },
            icon = { Icon(Icons.Filled.Badge, contentDescription = null) },
            title = { Text(p.fullName) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DataClassificationBadge(p.verificationStatus)
                    Text("Designation: ${p.designation.replace("_", " ")}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text("Portfolio: ${p.portfolio}", style = MaterialTheme.typography.bodyMedium)
                    Text("Organisational Unit: ${p.organisationalUnit}", style = MaterialTheme.typography.bodySmall)
                    Text("Structure Category: ${p.electionCategory}", style = MaterialTheme.typography.bodySmall)
                    Text("Directorate: ${p.directorate}", style = MaterialTheme.typography.bodySmall)
                    if (p.committee.isNotBlank()) Text("Committee: ${p.committee}", style = MaterialTheme.typography.bodySmall)
                    Text("Jurisdiction: ${p.lgaName} LGA${if (p.wardName.isNotBlank()) " • ${p.wardName} Ward" else ""}", style = MaterialTheme.typography.bodySmall)
                    Text("Workspace Environment: ${p.environment}", style = MaterialTheme.typography.bodySmall)
                    Text("Source Record: ${p.sourceRecord}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = { TextButton(onClick = { selectedPerson = null }) { Text("Close") } }
        )
    }

    // LGA Administrative Detail & Ward Directory Dialog (Module 7)
    selectedLga?.let { lga ->
        val lgaReports = data.reports.filter { it.lgaName.equals(lga.name, ignoreCase = true) }
        val lgaOfficers = data.personnel.filter { it.lgaName.equals(lga.name, ignoreCase = true) }
        val lgaPus = data.pollingUnits.filter { it.lgaName.equals(lga.name, ignoreCase = true) }

        AlertDialog(
            onDismissRequest = { selectedLga = null },
            title = { Text("${lga.name} LGA Command Profile") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Code: ${lga.code} • HQ: ${lga.headquarters}\nSenatorial: ${lga.senatorialDistrict}\nFederal: ${lga.federalConstituency}\nState: ${lga.stateConstituency}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text("Summary: ${lgaOfficers.size} Officers • ${lgaReports.size} Reports • ${lgaPus.size} Polling Unit Records", style = MaterialTheme.typography.titleSmall)
                    Text("Ward Directory (${lga.wards.size} Wards — Subject to Official INEC Reconciliation):", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        lga.wards.forEach { ward ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(ward, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { selectedLga = null }) { Text("Close") } }
        )
    }

    if (showAddPersonDialog) {
        AssignPersonnelDialog(
            onDismiss = { showAddPersonDialog = false },
            onConfirm = { name, desig, port, unit, cat, dir, comm, lga, ward, src ->
                onAddPersonnel(name, desig, port, unit, cat, dir, comm, lga, ward, src)
                showAddPersonDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AssignPersonnelDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String, String, String, String, String, String) -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var designation by remember { mutableStateOf("DIRECTOR") }
    var portfolio by remember { mutableStateOf("") }
    var orgUnit by remember { mutableStateOf("State Executive Secretariat") }
    var electionCategory by remember { mutableStateOf("GOVERNANCE") }
    var directorate by remember { mutableStateOf(KadunaGeoCatalog.directorates.first()) }
    var committee by remember { mutableStateOf(KadunaGeoCatalog.committees.first()) }
    var lgaName by remember { mutableStateOf("Kaduna North") }
    var wardName by remember { mutableStateOf("") }
    var sourceRecord by remember { mutableStateOf("") }
    var lgaExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Assign Personnel Officer") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("DIRECTOR", "DEPUTY_DIRECTOR", "SECRETARY", "ASSISTANT_SECRETARY", "COMMITTEE_CHAIR", "MEMBER", "REPORTING_OFFICER", "LGA_ADMIN").forEach { d ->
                        FilterChip(selected = designation == d, onClick = { designation = d }, label = { Text(d.replace("_", " ")) })
                    }
                }
                OutlinedTextField(value = portfolio, onValueChange = { portfolio = it }, label = { Text("Portfolio *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = orgUnit, onValueChange = { orgUnit = it }, label = { Text("Organisational Unit") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    KadunaGeoCatalog.electionCategories.forEach { (code, label) ->
                        FilterChip(selected = electionCategory == code, onClick = { electionCategory = code }, label = { Text(label) })
                    }
                }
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
                OutlinedTextField(value = wardName, onValueChange = { wardName = it }, label = { Text("Ward (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = sourceRecord, onValueChange = { sourceRecord = it }, label = { Text("Official Appointment / Source Reference") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(fullName, designation, portfolio.ifBlank { designation }, orgUnit, electionCategory, directorate, committee, lgaName, wardName, sourceRecord) },
                enabled = fullName.trim().length >= 2
            ) { Text("Save Officer") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
