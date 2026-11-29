package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.ConnectivityObserver
import com.example.data.AuditLogEntry
import com.example.data.ExecutiveAiRepository
import com.example.data.ExecutiveReport
import com.example.data.FinanceRecord
import com.example.data.KadunaGeoCatalog
import com.example.data.KsdcpcRepository
import com.example.data.KsdcpcRole
import com.example.data.LogisticsAsset
import com.example.data.OfficialDocument
import com.example.data.PersonnelRecord
import com.example.data.PollingUnitRecord
import com.example.data.SituationIncident
import com.example.data.SyncedList
import com.example.data.UserProfile
import com.example.ui.theme.BrandEnvironment
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiBriefUiState {
    data object Idle : AiBriefUiState
    data object Loading : AiBriefUiState
    data class Streaming(val text: String) : AiBriefUiState
    data class Success(val text: String) : AiBriefUiState
    data class Error(val message: String) : AiBriefUiState
}

data class CommandCentreData(
    val profile: UserProfile? = null,
    val reports: List<ExecutiveReport> = emptyList(),
    val personnel: List<PersonnelRecord> = emptyList(),
    val incidents: List<SituationIncident> = emptyList(),
    val finance: List<FinanceRecord> = emptyList(),
    val logistics: List<LogisticsAsset> = emptyList(),
    val documents: List<OfficialDocument> = emptyList(),
    val pollingUnits: List<PollingUnitRecord> = emptyList(),
    val auditLogs: List<AuditLogEntry> = emptyList(),
    val hasPendingWrites: Boolean = false,
    val fromCache: Boolean = false
)

class KsdcpcViewModel(
    private val repository: KsdcpcRepository,
    private val aiRepository: ExecutiveAiRepository,
    connectivityObserver: ConnectivityObserver,
    private val currentUserId: String,
    private val userDisplayName: String,
    private val userEmail: String
) : ViewModel() {

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _aiBriefState = MutableStateFlow<AiBriefUiState>(AiBriefUiState.Idle)
    val aiBriefState: StateFlow<AiBriefUiState> = _aiBriefState.asStateFlow()

    // Local session URIs for user-supplied official seal / campaign council media via Photo Picker
    private val _customGovSealUri = MutableStateFlow<String?>(null)
    val customGovSealUri: StateFlow<String?> = _customGovSealUri.asStateFlow()

    private val _customCampaignLogoUri = MutableStateFlow<String?>(null)
    val customCampaignLogoUri: StateFlow<String?> = _customCampaignLogoUri.asStateFlow()

    private val _customLeaderPortraitOneUri = MutableStateFlow<String?>(null)
    val customLeaderPortraitOneUri: StateFlow<String?> = _customLeaderPortraitOneUri.asStateFlow()

    private val _customLeaderPortraitTwoUri = MutableStateFlow<String?>(null)
    val customLeaderPortraitTwoUri: StateFlow<String?> = _customLeaderPortraitTwoUri.asStateFlow()

    val isOnline: StateFlow<Boolean> = connectivityObserver.observeOnlineStatus()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), true)

    private val profileFlow: Flow<UserProfile?> = repository.observeUserProfile(currentUserId)
    private val reportsFlow = repository.observeReports(currentUserId)
    private val personnelFlow = repository.observePersonnel(currentUserId)
    private val incidentsFlow = repository.observeIncidents(currentUserId)
    private val financeFlow = repository.observeFinance(currentUserId)
    private val logisticsFlow = repository.observeLogistics(currentUserId)
    private val documentsFlow = repository.observeDocuments(currentUserId)
    private val pollingUnitsFlow = repository.observePollingUnits(currentUserId)
    private val auditLogsFlow = repository.observeAuditLogs(currentUserId)

    private val corePartFlow = combine(
        profileFlow,
        reportsFlow,
        personnelFlow,
        incidentsFlow,
        financeFlow
    ) { profile, reports, personnel, incidents, finance ->
        CoreBundle(profile, reports, personnel, incidents, finance)
    }

    private val opsPartFlow = combine(
        logisticsFlow,
        documentsFlow,
        pollingUnitsFlow,
        auditLogsFlow
    ) { logistics, documents, pollingUnits, auditLogs ->
        OpsBundle(logistics, documents, pollingUnits, auditLogs)
    }

    val commandState: StateFlow<UiState<CommandCentreData>> = combine(corePartFlow, opsPartFlow) { core, ops ->
        val pending = core.reports.pendingWrites || core.personnel.pendingWrites ||
            core.incidents.pendingWrites || core.finance.pendingWrites ||
            ops.logistics.pendingWrites || ops.documents.pendingWrites || ops.pollingUnits.pendingWrites
        val cached = core.reports.fromCache || core.personnel.fromCache

        UiState.Success(
            CommandCentreData(
                profile = core.profile,
                reports = core.reports.items.sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) },
                personnel = core.personnel.items.sortedBy { it.fullName },
                incidents = core.incidents.items.sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) },
                finance = core.finance.items.sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) },
                logistics = ops.logistics.items.sortedBy { it.assetCode },
                documents = ops.documents.items.sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) },
                pollingUnits = ops.pollingUnits.items.sortedBy { it.puCode },
                auditLogs = ops.auditLogs.items.sortedByDescending { it.createdAt ?: Timestamp(0, 0) },
                hasPendingWrites = pending,
                fromCache = cached
            )
        ) as UiState<CommandCentreData>
    }.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing KSDCPC workspace streams", rootError)
        emit(UiState.Error(rootError.message ?: "Failed to load KSDCPC operational workspace."))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = UiState.Loading
    )

    init {
        viewModelScope.launch {
            repository.ensureProfileInitialized(
                uid = currentUserId,
                displayName = userDisplayName,
                email = userEmail
            ).onFailure {
                _snackbarMessage.value = "Profile sync pending: ${it.localizedMessage}"
            }
            repository.seedDemoWorkspace(
                uid = currentUserId,
                actorName = userDisplayName.ifBlank { "Executive Officer" },
                actorRole = KsdcpcRole.EXECUTIVE_OFFICE.wireValue
            )
        }
    }

    private fun currentActor(): Triple<String, String, String> {
        val data = (commandState.value as? UiState.Success)?.data
        val name = data?.profile?.displayName?.ifBlank { userDisplayName } ?: userDisplayName.ifBlank { "Executive Officer" }
        val role = data?.profile?.assignedRole ?: KsdcpcRole.EXECUTIVE_OFFICE.wireValue
        val env = data?.profile?.activeEnvironment ?: BrandEnvironment.GOVERNMENT.wireValue
        return Triple(name, role, env)
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(message: String) {
        _snackbarMessage.value = message
    }

    fun setCustomGovSealUri(uri: String?) { _customGovSealUri.value = uri }
    fun setCustomCampaignLogoUri(uri: String?) { _customCampaignLogoUri.value = uri }
    fun setCustomLeaderPortraitOneUri(uri: String?) { _customLeaderPortraitOneUri.value = uri }
    fun setCustomLeaderPortraitTwoUri(uri: String?) { _customLeaderPortraitTwoUri.value = uri }

    fun switchEnvironment(environment: BrandEnvironment) {
        val (name, role, currentEnv) = currentActor()
        if (currentEnv == environment.wireValue) return
        viewModelScope.launch {
            repository.updateProfilePreferences(
                uid = currentUserId,
                activeEnvironment = environment.wireValue,
                actorName = name,
                currentRole = role,
                currentEnv = currentEnv
            ).onSuccess {
                _snackbarMessage.value = "Switched to ${environment.displayName} Environment."
            }.onFailure {
                _snackbarMessage.value = "Environment switch failed: ${it.localizedMessage}"
            }
        }
    }

    fun updateRole(newRole: KsdcpcRole) {
        val (name, role, env) = currentActor()
        viewModelScope.launch {
            repository.updateProfilePreferences(
                uid = currentUserId,
                assignedRole = newRole.wireValue,
                actorName = name,
                currentRole = role,
                currentEnv = env
            ).onSuccess {
                _snackbarMessage.value = "Active RBAC Role set to ${newRole.label}."
            }.onFailure {
                _snackbarMessage.value = "Failed to update role: ${it.localizedMessage}"
            }
        }
    }

    fun toggleMfa(enabled: Boolean) {
        val (name, role, env) = currentActor()
        viewModelScope.launch {
            repository.updateProfilePreferences(
                uid = currentUserId,
                mfaEnabled = enabled,
                actorName = name,
                currentRole = role,
                currentEnv = env
            ).onSuccess {
                _snackbarMessage.value = if (enabled) "MFA enforcement enabled." else "MFA enforcement paused."
            }.onFailure {
                _snackbarMessage.value = "Failed to update MFA setting: ${it.localizedMessage}"
            }
        }
    }

    fun submitReport(
        title: String,
        periodType: String,
        reportingPeriod: String,
        directorate: String,
        lgaName: String,
        wardName: String,
        summary: String,
        achievements: String,
        challenges: String,
        recommendations: String,
        targetScore: Long,
        achievedScore: Long,
        budgetAllocatedNgn: Double,
        budgetUtilisedNgn: Double,
        riskLevel: String,
        confidentiality: String,
        attachmentUri: String?
    ) {
        val (name, role, env) = currentActor()
        val code = "KSD-RPT-${System.currentTimeMillis().toString().takeLast(5)}"
        val report = ExecutiveReport(
            reportCode = code,
            title = title.trim().ifBlank { "Executive Activity Report" },
            periodType = periodType,
            reportingPeriod = reportingPeriod.trim().ifBlank { "Current Period" },
            directorate = directorate,
            lgaName = lgaName,
            wardName = wardName.trim(),
            environment = env,
            summary = summary.trim().ifBlank { "Directorate operational submission." },
            achievements = achievements.trim(),
            challenges = challenges.trim(),
            recommendations = recommendations.trim(),
            targetScore = targetScore.coerceIn(0L, 100L),
            achievedScore = achievedScore.coerceIn(0L, 100L),
            budgetAllocatedNgn = budgetAllocatedNgn.coerceAtLeast(0.0),
            budgetUtilisedNgn = budgetUtilisedNgn.coerceAtLeast(0.0),
            riskLevel = riskLevel,
            status = "SUBMITTED",
            version = 1L,
            submittedBy = name,
            attachmentUri = attachmentUri,
            dataClassification = "OFFICIAL_VERIFIED",
            confidentiality = confidentiality
        )
        viewModelScope.launch {
            repository.createReport(currentUserId, report, name, role)
                .onSuccess { _snackbarMessage.value = "Report $code submitted & logged to audit trail." }
                .onFailure { _snackbarMessage.value = "Submission failed: ${it.localizedMessage}" }
        }
    }

    fun transitionReportStatus(report: ExecutiveReport, newStatus: String) {
        val (name, role, _) = currentActor()
        val parsedRole = KsdcpcRole.fromWire(role)
        if (!parsedRole.canApprove) {
            _snackbarMessage.value = "Access Restricted: ${parsedRole.label} cannot approve or return reports."
            return
        }
        viewModelScope.launch {
            repository.updateReportStatus(currentUserId, report, newStatus, name, name, role)
                .onSuccess { _snackbarMessage.value = "Report ${report.reportCode} marked $newStatus (v${report.version + 1})." }
                .onFailure { _snackbarMessage.value = "Status update rejected: ${it.localizedMessage}" }
        }
    }

    fun addPersonnel(
        fullName: String,
        designation: String,
        portfolio: String,
        organisationalUnit: String,
        electionCategory: String,
        directorate: String,
        committee: String,
        lgaName: String,
        wardName: String,
        sourceRecord: String
    ) {
        val (name, role, env) = currentActor()
        val record = PersonnelRecord(
            fullName = fullName.trim(),
            designation = designation,
            portfolio = portfolio.trim().ifBlank { designation },
            organisationalUnit = organisationalUnit.trim().ifBlank { directorate },
            electionCategory = electionCategory,
            directorate = directorate,
            committee = committee,
            lgaName = lgaName,
            wardName = wardName.trim(),
            environment = env,
            sourceRecord = sourceRecord.trim().ifBlank { "OFFICIAL-REG-${System.currentTimeMillis().toString().takeLast(4)}" },
            verificationStatus = "VERIFIED_OFFICIAL"
        )
        viewModelScope.launch {
            repository.createPersonnel(currentUserId, record, name, role)
                .onSuccess { _snackbarMessage.value = "${record.fullName} added to Statewide Directory." }
                .onFailure { _snackbarMessage.value = "Could not add officer: ${it.localizedMessage}" }
        }
    }

    fun logIncident(
        lgaName: String,
        wardName: String,
        pollingUnitCode: String,
        category: String,
        severity: String,
        description: String,
        evidenceUri: String?
    ) {
        val (name, role, env) = currentActor()
        val ref = "INC-KD-${System.currentTimeMillis().toString().takeLast(5)}"
        val incident = SituationIncident(
            referenceCode = ref,
            lgaName = lgaName,
            wardName = wardName.trim(),
            pollingUnitCode = pollingUnitCode.trim(),
            category = category,
            severity = severity,
            description = description.trim(),
            reportingOfficer = name,
            evidenceUri = evidenceUri,
            verificationStatus = "UNVERIFIED",
            resolutionStatus = "OPEN",
            resolutionAction = "Logged at Situation Room; awaiting verification.",
            environment = env,
            dataClassification = "OFFICIAL_VERIFIED"
        )
        viewModelScope.launch {
            repository.createIncident(currentUserId, incident, name, role)
                .onSuccess { _snackbarMessage.value = "Incident $ref logged to Situation Room." }
                .onFailure { _snackbarMessage.value = "Incident log failed: ${it.localizedMessage}" }
        }
    }

    fun resolveIncident(incident: SituationIncident, newStatus: String, resolutionAction: String) {
        val (name, role, _) = currentActor()
        viewModelScope.launch {
            repository.updateIncidentResolution(
                currentUserId, incident, newStatus, resolutionAction, incident.severity, name, role
            ).onSuccess {
                _snackbarMessage.value = "Incident ${incident.referenceCode} updated to $newStatus."
            }.onFailure {
                _snackbarMessage.value = "Incident update failed: ${it.localizedMessage}"
            }
        }
    }

    fun addFinanceRecord(
        directorate: String,
        category: String,
        description: String,
        approvedBudgetNgn: Double,
        amountNgn: Double,
        voucherRef: String
    ) {
        val (name, role, env) = currentActor()
        val parsedRole = KsdcpcRole.fromWire(role)
        if (!parsedRole.canManageFinance) {
            _snackbarMessage.value = "Financial Control: ${parsedRole.label} lacks write permission."
            return
        }
        val ref = "FIN-${System.currentTimeMillis().toString().takeLast(5)}"
        val record = FinanceRecord(
            referenceCode = ref,
            directorate = directorate,
            fiscalYear = "2026",
            category = category,
            description = description.trim(),
            approvedBudgetNgn = approvedBudgetNgn.coerceAtLeast(0.0),
            amountNgn = amountNgn.coerceAtLeast(0.0),
            approvalStatus = "PENDING",
            approvedBy = "",
            voucherRef = voucherRef.trim().ifBlank { "PV-$ref" },
            environment = env,
            dataClassification = "OFFICIAL_VERIFIED"
        )
        viewModelScope.launch {
            repository.createFinanceRecord(currentUserId, record, name, role)
                .onSuccess { _snackbarMessage.value = "Financial entry $ref recorded." }
                .onFailure { _snackbarMessage.value = "Finance save failed: ${it.localizedMessage}" }
        }
    }

    fun updateFinanceStatus(record: FinanceRecord, newStatus: String) {
        val (name, role, _) = currentActor()
        val parsedRole = KsdcpcRole.fromWire(role)
        val allowed = when (newStatus) {
            "AUDITED" -> parsedRole.canAudit
            else -> parsedRole.canManageFinance || parsedRole.canApprove
        }
        if (!allowed) {
            _snackbarMessage.value = "Access Control: ${parsedRole.label} cannot set status to $newStatus."
            return
        }
        viewModelScope.launch {
            repository.updateFinanceApproval(currentUserId, record, newStatus, name, role)
                .onSuccess { _snackbarMessage.value = "${record.referenceCode} marked $newStatus." }
                .onFailure { _snackbarMessage.value = "Approval rejected: ${it.localizedMessage}" }
        }
    }

    fun addLogisticsAsset(
        assetName: String,
        assetType: String,
        lgaName: String,
        assignedUnit: String,
        assignedOfficer: String,
        quantity: Long,
        notes: String
    ) {
        val (name, role, env) = currentActor()
        val code = "${assetType.take(3)}-${System.currentTimeMillis().toString().takeLast(4)}"
        val asset = LogisticsAsset(
            assetCode = code,
            assetName = assetName.trim(),
            assetType = assetType,
            lgaName = lgaName,
            assignedUnit = assignedUnit.trim().ifBlank { "State Logistics Pool" },
            assignedOfficer = assignedOfficer.trim().ifBlank { name },
            quantity = quantity.coerceAtLeast(1L),
            allocationStatus = "ALLOCATED",
            maintenanceNotes = notes.trim(),
            environment = env,
            dataClassification = "OFFICIAL_VERIFIED"
        )
        viewModelScope.launch {
            repository.createLogisticsAsset(currentUserId, asset, name, role)
                .onSuccess { _snackbarMessage.value = "Asset $code registered." }
                .onFailure { _snackbarMessage.value = "Asset save failed: ${it.localizedMessage}" }
        }
    }

    fun cycleLogisticsStatus(asset: LogisticsAsset, newStatus: String) {
        val (name, role, _) = currentActor()
        viewModelScope.launch {
            repository.updateLogisticsStatus(currentUserId, asset, newStatus, name, role)
                .onSuccess { _snackbarMessage.value = "${asset.assetCode} updated to $newStatus." }
                .onFailure { _snackbarMessage.value = "Update failed: ${it.localizedMessage}" }
        }
    }

    fun createOfficialDocument(
        title: String,
        docType: String,
        directorate: String,
        summary: String,
        meetingDate: String,
        confidentiality: String
    ) {
        val (name, role, env) = currentActor()
        val code = "DOC-${System.currentTimeMillis().toString().takeLast(5)}"
        val doc = OfficialDocument(
            documentCode = code,
            title = title.trim(),
            docType = docType,
            directorate = directorate,
            authorName = name,
            summary = summary.trim(),
            approvalStatus = "PENDING_APPROVAL",
            meetingDate = meetingDate.trim(),
            confidentiality = confidentiality,
            environment = env,
            dataClassification = "OFFICIAL_VERIFIED"
        )
        viewModelScope.launch {
            repository.createDocument(currentUserId, doc, name, role)
                .onSuccess { _snackbarMessage.value = "Document $code filed." }
                .onFailure { _snackbarMessage.value = "Document save failed: ${it.localizedMessage}" }
        }
    }

    fun importPollingUnits(records: List<PollingUnitRecord>) {
        val (name, role, env) = currentActor()
        viewModelScope.launch {
            repository.importPollingUnitsBatch(currentUserId, records, name, role, env)
                .onSuccess { count ->
                    _snackbarMessage.value = "Imported $count verified INEC aggregate polling-unit records."
                }
                .onFailure {
                    _snackbarMessage.value = "INEC import failed: ${it.localizedMessage}"
                }
        }
    }

    fun generateExecutiveIntelligenceBrief(query: String) {
        val data = (commandState.value as? UiState.Success)?.data
        val env = BrandEnvironment.fromWire(data?.profile?.activeEnvironment)
        val snapshot = buildOperationalSnapshot(data)

        viewModelScope.launch {
            _aiBriefState.value = AiBriefUiState.Loading
            val accumulated = StringBuilder()
            try {
                withTimeout(60_000L) {
                    aiRepository.streamExecutiveBrief(
                        environmentLabel = env.displayName,
                        query = query,
                        contextSnapshot = snapshot
                    ).collect { chunk ->
                        accumulated.append(chunk)
                        _aiBriefState.value = AiBriefUiState.Streaming(accumulated.toString())
                    }
                }
                if (accumulated.isNotBlank()) {
                    _aiBriefState.value = AiBriefUiState.Success(accumulated.toString())
                } else {
                    _aiBriefState.value = AiBriefUiState.Error("Strategic Intelligence returned an empty brief.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Executive AI Brief timed out", e)
                _aiBriefState.value = AiBriefUiState.Error("Deep reasoning brief timed out after 60 seconds. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Executive AI Brief failed", e)
                _aiBriefState.value = AiBriefUiState.Error(e.localizedMessage ?: "Failed to generate Executive Intelligence Brief.")
            }
        }
    }

    fun resetAiBrief() {
        _aiBriefState.value = AiBriefUiState.Idle
    }

    private fun buildOperationalSnapshot(data: CommandCentreData?): String {
        if (data == null) return "Workspace loading."
        val reports = data.reports
        val avgScore = if (reports.isEmpty()) 0 else reports.map { it.achievedScore }.average().toInt()
        val totalAlloc = data.finance.sumOf { it.approvedBudgetNgn }
        val totalSpent = data.finance.sumOf { it.amountNgn }
        val openIncidents = data.incidents.count { it.resolutionStatus != "RESOLVED" }
        val verifiedPus = data.pollingUnits.count { it.verificationStatus == "OFFICIAL_VERIFIED" }

        return buildString {
            appendLine("Geography: ${KadunaGeoCatalog.totalLgaCount} LGAs, ${KadunaGeoCatalog.totalWardCount} Wards, 3 Senatorial Districts.")
            appendLine("Directorates: ${KadunaGeoCatalog.directorates.size}, Committees: ${KadunaGeoCatalog.committees.size}, Personnel Registered: ${data.personnel.size}.")
            appendLine("Reports: ${reports.size} total (Approved=${reports.count { it.status == "APPROVED" }}, Pending=${reports.count { it.status != "APPROVED" }}), Avg Score=$avgScore%.")
            reports.take(6).forEach {
                appendLine("  - [${it.dataClassification}] ${it.reportCode}: ${it.directorate} (${it.lgaName}) Score=${it.achievedScore}/${it.targetScore}%, Risk=${it.riskLevel}, Status=${it.status}")
            }
            appendLine("Finance: ${data.finance.size} ledger entries, Total Approved Budget=NGN $totalAlloc, Recorded Amount=NGN $totalSpent.")
            appendLine("Situation Room Incidents: ${data.incidents.size} total, $openIncidents active/unresolved.")
            data.incidents.take(5).forEach {
                appendLine("  - [${it.dataClassification}] ${it.referenceCode}: ${it.lgaName} (${it.category}, Severity=${it.severity}, Status=${it.resolutionStatus})")
            }
            appendLine("INEC Polling Units in Database: ${data.pollingUnits.size} total ($verifiedPus OFFICIAL_VERIFIED, ${data.pollingUnits.size - verifiedPus} DEMO_TEMPLATE).")
            appendLine("Logistics Assets: ${data.logistics.size} records; Official Documents: ${data.documents.size}.")
        }
    }

    private data class CoreBundle(
        val profile: UserProfile?,
        val reports: SyncedList<ExecutiveReport>,
        val personnel: SyncedList<PersonnelRecord>,
        val incidents: SyncedList<SituationIncident>,
        val finance: SyncedList<FinanceRecord>
    )

    private data class OpsBundle(
        val logistics: SyncedList<LogisticsAsset>,
        val documents: SyncedList<OfficialDocument>,
        val pollingUnits: SyncedList<PollingUnitRecord>,
        val auditLogs: SyncedList<AuditLogEntry>
    )

    private companion object {
        const val TAG = "KsdcpcVM"
    }
}
