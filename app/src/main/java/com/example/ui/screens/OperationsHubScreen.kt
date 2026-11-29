package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.FinanceRecord
import com.example.data.KadunaGeoCatalog
import com.example.data.KsdcpcRole
import com.example.data.LogisticsAsset
import com.example.ui.components.DataClassificationBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.formatNairaCompact
import com.example.ui.components.statusSemanticColor
import com.example.ui.theme.ApcGreen
import com.example.ui.theme.ApcRed
import com.example.ui.theme.BrandEnvironment
import com.example.ui.theme.GovCeremonialGold
import com.example.ui.theme.GovDeepEmerald
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.StatusVerified
import com.example.viewmodel.CommandCentreData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OperationsHubScreen(
    data: CommandCentreData,
    environment: BrandEnvironment,
    customGovSealUri: String?,
    customCampaignLogoUri: String?,
    customLeaderOneUri: String?,
    customLeaderTwoUri: String?,
    onSetCustomGovSeal: (String?) -> Unit,
    onSetCustomCampaignLogo: (String?) -> Unit,
    onSetCustomLeaderOne: (String?) -> Unit,
    onSetCustomLeaderTwo: (String?) -> Unit,
    onAddFinance: (String, String, String, Double, Double, String) -> Unit,
    onUpdateFinanceStatus: (FinanceRecord, String) -> Unit,
    onAddLogistics: (String, String, String, String, String, Long, String) -> Unit,
    onCycleLogisticsStatus: (LogisticsAsset, String) -> Unit,
    onCreateDocument: (String, String, String, String, String, String) -> Unit,
    onSwitchEnvironment: (BrandEnvironment) -> Unit,
    onUpdateRole: (KsdcpcRole) -> Unit,
    onToggleMfa: (Boolean) -> Unit,
    onSignOut: () -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0=Finance, 1=Logistics, 2=Docs, 3=Access & Branding
    var showAddFinance by remember { mutableStateOf(false) }
    var showAddLogistics by remember { mutableStateOf(false) }
    var showAddDoc by remember { mutableStateOf(false) }

    val role = KsdcpcRole.fromWire(data.profile?.assignedRole)
    val totalBudget = data.finance.sumOf { it.approvedBudgetNgn }
    val totalSpent = data.finance.sumOf { it.amountNgn }
    val variance = totalBudget - totalSpent
    val utilFraction = if (totalBudget > 0) (totalSpent / totalBudget).toFloat().coerceIn(0f, 1f) else 0f

    // Zero-permission Photo Pickers for authorized branding media slots
    val govSealPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onSetCustomGovSeal(uri.toString())
    }
    val campaignLogoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onSetCustomCampaignLogo(uri.toString())
    }
    val leaderOnePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onSetCustomLeaderOne(uri.toString())
    }
    val leaderTwoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onSetCustomLeaderTwo(uri.toString())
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
                    Text("Operations, Finance & Security", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Budget control • Logistics • Documents • RBAC & Dual Branding",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                when (activeTab) {
                    0 -> Button(onClick = { showAddFinance = true }, modifier = Modifier.testTag("add_finance_button")) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Ledger")
                    }
                    1 -> Button(onClick = { showAddLogistics = true }, modifier = Modifier.testTag("add_logistics_button")) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Asset")
                    }
                    2 -> Button(onClick = { showAddDoc = true }, modifier = Modifier.testTag("add_document_button")) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Memo")
                    }
                }
            }
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                listOf("Finance", "Logistics", "Docs", "Security").forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = activeTab == idx,
                        onClick = { activeTab = idx },
                        shape = SegmentedButtonDefaults.itemShape(idx, 4)
                    ) { Text(label, maxLines = 1) }
                }
            }
        }

        when (activeTab) {
            // MODULE 8: FINANCE & BUDGET MANAGEMENT
            0 -> {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text("FY 2026 Budget & Variance Control", style = MaterialTheme.typography.titleMedium)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text(formatNairaCompact(totalBudget), style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono), fontWeight = FontWeight.Bold)
                                    Text("Approved Budget", style = MaterialTheme.typography.labelSmall)
                                }
                                Column {
                                    Text(formatNairaCompact(totalSpent), style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                    Text("Disbursed / Spent", style = MaterialTheme.typography.labelSmall)
                                }
                                Column {
                                    Text(formatNairaCompact(variance), style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono), color = StatusVerified, fontWeight = FontWeight.Bold)
                                    Text("Variance Balance", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            LinearProgressIndicator(
                                progress = { utilFraction },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                            )
                        }
                    }
                }

                items(data.finance, key = { it.id.ifBlank { it.referenceCode } }) { rec ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${rec.referenceCode} • ${rec.category}", style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono), fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    DataClassificationBadge(rec.dataClassification)
                                    StatusPill(rec.approvalStatus, statusSemanticColor(rec.approvalStatus))
                                }
                            }
                            Text(rec.directorate, style = MaterialTheme.typography.titleSmall)
                            Text(rec.description, style = MaterialTheme.typography.bodySmall)
                            Text(
                                "Amount: ${formatNairaCompact(rec.amountNgn)} / Budget: ${formatNairaCompact(rec.approvedBudgetNgn)} • Voucher: ${rec.voucherRef}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (rec.approvalStatus != "AUDITED") {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (rec.approvalStatus == "PENDING") {
                                        FilledTonalButton(onClick = { onUpdateFinanceStatus(rec, "APPROVED") }) { Text("Approve") }
                                    }
                                    if (rec.approvalStatus == "APPROVED") {
                                        Button(onClick = { onUpdateFinanceStatus(rec, "AUDITED") }) { Text("Audit & Lock") }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // MODULE 9: LOGISTICS & RESOURCE MANAGEMENT
            1 -> {
                items(data.logistics, key = { it.id.ifBlank { it.assetCode } }) { asset ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Filled.LocalShipping, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Text("${asset.assetCode} • ${asset.assetType}", style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono), fontWeight = FontWeight.Bold)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    DataClassificationBadge(asset.dataClassification)
                                    StatusPill(asset.allocationStatus, statusSemanticColor(asset.allocationStatus))
                                }
                            }
                            Text("${asset.assetName} (Qty: ${asset.quantity})", style = MaterialTheme.typography.titleSmall)
                            Text("${asset.lgaName} LGA • ${asset.assignedUnit} • Officer: ${asset.assignedOfficer}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (asset.maintenanceNotes.isNotBlank()) {
                                Text("Notes: ${asset.maintenanceNotes}", style = MaterialTheme.typography.bodySmall)
                            }
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("ALLOCATED", "IN_TRANSIT", "DELIVERED", "MAINTENANCE").forEach { st ->
                                    if (st != asset.allocationStatus) {
                                        OutlinedButton(onClick = { onCycleLogisticsStatus(asset, st) }) {
                                            Text("Set ${st.replace("_", " ")}")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // MODULE 10: COMMUNICATION & DOCUMENT MANAGEMENT
            2 -> {
                items(data.documents, key = { it.id.ifBlank { it.documentCode } }) { doc ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.AutoMirrored.Filled.Article, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Text("${doc.documentCode} • ${doc.docType}", style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono), fontWeight = FontWeight.Bold)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    DataClassificationBadge(doc.dataClassification)
                                    StatusPill(doc.approvalStatus, statusSemanticColor(doc.approvalStatus))
                                }
                            }
                            Text(doc.title, style = MaterialTheme.typography.titleSmall)
                            Text("${doc.directorate} • By ${doc.authorName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(doc.summary, style = MaterialTheme.typography.bodyMedium)
                            if (doc.meetingDate.isNotBlank()) {
                                Text("Schedule / Effective Date: ${doc.meetingDate} • ${doc.confidentiality}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }

            // MODULES 12 & 14: REMOTE ACCESS, RBAC, DUAL BRANDING SEPARATION & AUDIT TRAIL
            3 -> {
                // Module 14: Dual Branding Separation Panel
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.GppGood, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text("Module 14: Separated Branding Environments", style = MaterialTheme.typography.titleMedium)
                            }
                            Text(
                                "Government administrative functions and APC Campaign Council administration are strictly separated. Never merge seals or imply government endorsement of partisan activities.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onSwitchEnvironment(BrandEnvironment.GOVERNMENT) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (environment == BrandEnvironment.GOVERNMENT) GovDeepEmerald else MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = if (environment == BrandEnvironment.GOVERNMENT) Color.White else MaterialTheme.colorScheme.onSurface
                                    ),
                                    modifier = Modifier.weight(1f).testTag("env_government_button")
                                ) { Text("A. Government") }

                                Button(
                                    onClick = { onSwitchEnvironment(BrandEnvironment.CAMPAIGN) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (environment == BrandEnvironment.CAMPAIGN) ApcGreen else MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = if (environment == BrandEnvironment.CAMPAIGN) Color.White else MaterialTheme.colorScheme.onSurface
                                    ),
                                    modifier = Modifier.weight(1f).testTag("env_campaign_button")
                                ) { Text("B. APC Campaign") }
                            }

                            // Authorised Official Media Slots (Zero-permission Photo Picker)
                            if (environment == BrandEnvironment.GOVERNMENT) {
                                Surface(
                                    color = GovDeepEmerald.copy(alpha = 0.08f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        if (customGovSealUri != null) {
                                            AsyncImage(
                                                model = customGovSealUri,
                                                contentDescription = "Authorised Kaduna State Government Seal",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.size(56.dp).clip(CircleShape)
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier.size(56.dp).clip(CircleShape).background(GovCeremonialGold.copy(alpha = 0.25f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = GovDeepEmerald)
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Kaduna State Government Official Seal", style = MaterialTheme.typography.titleSmall)
                                            Text("Attach authorised official seal asset for government PDF headers.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        OutlinedButton(onClick = { govSealPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                                            Text("Upload")
                                        }
                                    }
                                }
                            } else {
                                Surface(
                                    color = ApcRed.copy(alpha = 0.07f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, ApcRed.copy(alpha = 0.25f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text(
                                            "APC Campaign Council Identity Assets (Subject to Official Authorisation)",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = ApcGreen
                                        )
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            BrandMediaSlotCard(
                                                label = "APC Logo",
                                                uri = customCampaignLogoUri,
                                                onPick = { campaignLogoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                                modifier = Modifier.weight(1f)
                                            )
                                            BrandMediaSlotCard(
                                                label = "President B. A. Tinubu",
                                                uri = customLeaderOneUri,
                                                onPick = { leaderOnePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                                modifier = Modifier.weight(1f)
                                            )
                                            BrandMediaSlotCard(
                                                label = "H.E. Sen. Uba Sani",
                                                uri = customLeaderTwoUri,
                                                onPick = { leaderTwoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Module 12: Role-Based Access Control & Session Security
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text("Access Control & Session Security", style = MaterialTheme.typography.titleMedium)
                            }
                            Text(
                                "Operator: ${data.profile?.displayName ?: "Authenticated Officer"} (${data.profile?.email ?: ""})",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Filled.Security, contentDescription = null, tint = StatusVerified)
                                    Column {
                                        Text("Multi-Factor Enforcement", style = MaterialTheme.typography.titleSmall)
                                        Text("TLS Encrypted Cloud Firestore + Offline Persistence", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Switch(
                                    checked = data.profile?.mfaEnabled ?: true,
                                    onCheckedChange = onToggleMfa
                                )
                            }

                            Text("Active RBAC Role (${role.label}):", style = MaterialTheme.typography.titleSmall)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                KsdcpcRole.entries.forEach { candidate ->
                                    FilterChip(
                                        selected = candidate == role,
                                        onClick = { onUpdateRole(candidate) },
                                        label = { Text(candidate.label) }
                                    )
                                }
                            }

                            Text(
                                "Permissions: Approve Reports=${role.canApprove} • Manage Finance=${role.canManageFinance} • Audit Lock=${role.canAudit}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )

                            OutlinedButton(
                                onClick = onSignOut,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier.fillMaxWidth().testTag("sign_out_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign out", modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Revoke Session & Sign Out")
                            }
                        }
                    }
                }

                // Immutable Audit Trail Viewer
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Immutable Audit Trail (${data.auditLogs.size})", style = MaterialTheme.typography.titleMedium)
                    }
                }

                items(data.auditLogs.take(25), key = { it.id.ifBlank { it.actionType + it.targetRef + (it.createdAt?.seconds ?: 0L) } }) { log ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(log.actionType, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text("${log.moduleName} • ${log.environment}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(log.details, style = MaterialTheme.typography.bodySmall)
                            Text("Actor: ${log.actorName} (${log.actorRole}) • Ref: ${log.targetRef}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showAddFinance) {
        AddFinanceDialog(
            onDismiss = { showAddFinance = false },
            onConfirm = { dir, cat, desc, budget, amount, voucher ->
                onAddFinance(dir, cat, desc, budget, amount, voucher)
                showAddFinance = false
            }
        )
    }

    if (showAddLogistics) {
        AddLogisticsDialog(
            onDismiss = { showAddLogistics = false },
            onConfirm = { name, type, lga, unit, officer, qty, notes ->
                onAddLogistics(name, type, lga, unit, officer, qty, notes)
                showAddLogistics = false
            }
        )
    }

    if (showAddDoc) {
        AddDocumentDialog(
            onDismiss = { showAddDoc = false },
            onConfirm = { title, type, dir, summary, date, conf ->
                onCreateDocument(title, type, dir, summary, date, conf)
                showAddDoc = false
            }
        )
    }
}

@Composable
private fun BrandMediaSlotCard(
    label: String,
    uri: String?,
    onPick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (uri != null) {
                AsyncImage(
                    model = uri,
                    contentDescription = label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(48.dp).clip(CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier.size(48.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = label, modifier = Modifier.size(20.dp))
                }
            }
            Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 2)
            TextButton(onClick = onPick) { Text("Select") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddFinanceDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, Double, Double, String) -> Unit
) {
    var directorate by remember { mutableStateOf(KadunaGeoCatalog.directorates.first()) }
    var category by remember { mutableStateOf("EXPENDITURE") }
    var description by remember { mutableStateOf("") }
    var approvedBudget by remember { mutableStateOf("100000000") }
    var amount by remember { mutableStateOf("45000000") }
    var voucherRef by remember { mutableStateOf("") }
    var dirExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Budget / Expenditure") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ExposedDropdownMenuBox(expanded = dirExpanded, onExpandedChange = { dirExpanded = !dirExpanded }) {
                    OutlinedTextField(
                        value = directorate, onValueChange = {}, readOnly = true, label = { Text("Directorate") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(dirExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = dirExpanded, onDismissRequest = { dirExpanded = false }) {
                        KadunaGeoCatalog.directorates.forEach { d ->
                            DropdownMenuItem(text = { Text(d) }, onClick = { directorate = d; dirExpanded = false })
                        }
                    }
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("ALLOCATION", "EXPENDITURE", "PAYMENT_VOUCHER").forEach { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c.replace("_", " ")) })
                    }
                }
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = approvedBudget, onValueChange = { approvedBudget = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Approved Budget (NGN)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = amount, onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Transaction Amount (NGN)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(value = voucherRef, onValueChange = { voucherRef = it }, label = { Text("Payment Voucher Ref") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(directorate, category, description, approvedBudget.toDoubleOrNull() ?: 0.0, amount.toDoubleOrNull() ?: 0.0, voucherRef) },
                enabled = description.trim().length >= 3
            ) { Text("Record Entry") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddLogisticsDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String, Long, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("VEHICLE") }
    var lgaName by remember { mutableStateOf("Kaduna North") }
    var unit by remember { mutableStateOf("State Logistics Command") }
    var officer by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf("1") }
    var notes by remember { mutableStateOf("") }
    var lgaExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Register Logistics Asset") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Asset Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("VEHICLE", "EQUIPMENT", "FACILITY", "MATERIAL").forEach { t ->
                        FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t) })
                    }
                }
                ExposedDropdownMenuBox(expanded = lgaExpanded, onExpandedChange = { lgaExpanded = !lgaExpanded }) {
                    OutlinedTextField(
                        value = lgaName, onValueChange = {}, readOnly = true, label = { Text("Assigned LGA") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(lgaExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = lgaExpanded, onDismissRequest = { lgaExpanded = false }) {
                        KadunaGeoCatalog.lgas.forEach { l ->
                            DropdownMenuItem(text = { Text(l.name) }, onClick = { lgaName = l.name; lgaExpanded = false })
                        }
                    }
                }
                OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Assigned Unit") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = officer, onValueChange = { officer = it }, label = { Text("Assigned Officer") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = qty, onValueChange = { qty = it.filter(Char::isDigit) }, label = { Text("Quantity") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Maintenance / Dispatch Notes") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, type, lgaName, unit, officer, qty.toLongOrNull() ?: 1L, notes) },
                enabled = name.trim().length >= 2
            ) { Text("Register") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddDocumentDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var docType by remember { mutableStateOf("MEMO") }
    var directorate by remember { mutableStateOf(KadunaGeoCatalog.directorates.first()) }
    var summary by remember { mutableStateOf("") }
    var meetingDate by remember { mutableStateOf("2026-12-10") }
    var confidentiality by remember { mutableStateOf("INTERNAL") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("File Official Document / Memo") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("NOTICE", "MEMO", "CORRESPONDENCE", "MEETING_SCHEDULE", "MEETING_MINUTES", "CIRCULAR").forEach { t ->
                        FilterChip(selected = docType == t, onClick = { docType = t }, label = { Text(t.replace("_", " ")) })
                    }
                }
                OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Summary / Content *") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = meetingDate, onValueChange = { meetingDate = it }, label = { Text("Date / Schedule") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("PUBLIC", "INTERNAL", "CONFIDENTIAL").forEach { c ->
                        FilterChip(selected = confidentiality == c, onClick = { confidentiality = c }, label = { Text(c) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(title, docType, directorate, summary, meetingDate, confidentiality) },
                enabled = title.trim().length >= 3 && summary.trim().length >= 3
            ) { Text("File Document") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
