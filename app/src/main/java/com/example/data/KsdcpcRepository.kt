package com.example.data

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

data class SyncedList<T>(
    val items: List<T> = emptyList(),
    val pendingWrites: Boolean = false,
    val fromCache: Boolean = false
)

class KsdcpcRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        createOfflineEnabledFirestore(context)
    )

    companion object {
        fun createOfflineEnabledFirestore(context: Context): FirebaseFirestore {
            val databaseId = context.applicationContext.getString(R.string.firestore_database_id)
            val instance = FirebaseFirestore.getInstance(databaseId)
            try {
                instance.firestoreSettings = FirebaseFirestoreSettings.Builder()
                    .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                    .build()
            } catch (_: IllegalStateException) {
                // Settings already applied on this Firestore instance
            }
            return instance
        }
    }

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        check(!uid.isNullOrBlank()) { "User must be signed in with Google before accessing Firestore." }
        return uid
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        val path = "users/$uid"
        emitAll(
            userDoc(uid).snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    logStreamError(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    fun observeReports(uid: String): Flow<SyncedList<ExecutiveReport>> =
        observeSubcollection(uid, "reports", ExecutiveReport::class.java)

    fun observePersonnel(uid: String): Flow<SyncedList<PersonnelRecord>> =
        observeSubcollection(uid, "personnel", PersonnelRecord::class.java)

    fun observeIncidents(uid: String): Flow<SyncedList<SituationIncident>> =
        observeSubcollection(uid, "incidents", SituationIncident::class.java)

    fun observeFinance(uid: String): Flow<SyncedList<FinanceRecord>> =
        observeSubcollection(uid, "finance_records", FinanceRecord::class.java)

    fun observeLogistics(uid: String): Flow<SyncedList<LogisticsAsset>> =
        observeSubcollection(uid, "logistics_assets", LogisticsAsset::class.java)

    fun observeDocuments(uid: String): Flow<SyncedList<OfficialDocument>> =
        observeSubcollection(uid, "documents", OfficialDocument::class.java)

    fun observePollingUnits(uid: String): Flow<SyncedList<PollingUnitRecord>> =
        observeSubcollection(uid, "polling_units", PollingUnitRecord::class.java)

    fun observeAuditLogs(uid: String): Flow<SyncedList<AuditLogEntry>> =
        observeSubcollection(uid, "audit_logs", AuditLogEntry::class.java)

    private fun <T : Any> observeSubcollection(
        uid: String,
        collectionName: String,
        clazz: Class<T>
    ): Flow<SyncedList<T>> = flow {
        val path = "users/$uid/$collectionName"
        emitAll(
            userDoc(uid).collection(collectionName)
                .snapshots()
                .map { snapshot ->
                    val list = snapshot.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    SyncedList(
                        items = list,
                        pendingWrites = snapshot.metadata.hasPendingWrites(),
                        fromCache = snapshot.metadata.isFromCache
                    )
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    private fun logStreamError(error: Throwable, op: OperationType, path: String, uid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }

    suspend fun ensureProfileInitialized(
        uid: String,
        displayName: String,
        email: String
    ): Result<Unit> = runFirestoreWrite(OperationType.CREATE, "users/$uid") {
        val signedInUid = requireUserId()
        check(signedInUid == uid)
        val snap = userDoc(uid).get().await()
        if (!snap.exists()) {
            val profile = UserProfile(
                userId = uid,
                displayName = displayName.ifBlank { "Executive Officer" },
                email = email.ifBlank { "officer@kaduna.gov.ng" },
                assignedRole = KsdcpcRole.EXECUTIVE_OFFICE.wireValue,
                directorate = "Office of the Executive Governor",
                lgaScope = "Statewide (23 LGAs)",
                activeEnvironment = "GOVERNMENT",
                mfaEnabled = true
            )
            userDoc(uid).set(profile.toCreateMap()).await()
            appendAuditLogInternal(
                uid = uid,
                actorName = profile.displayName,
                actorRole = profile.assignedRole,
                actionType = "WORKSPACE_INITIALIZED",
                moduleName = "ACCESS_CONTROL",
                targetRef = uid,
                details = "Initialised KSDCPC command profile via Google Identity.",
                environment = "GOVERNMENT"
            )
        }
    }

    suspend fun seedDemoWorkspace(
        uid: String,
        actorName: String,
        actorRole: String
    ): Result<Unit> = runFirestoreWrite(OperationType.WRITE, "users/$uid") {
        check(requireUserId() == uid)
        val existingReports = userDoc(uid).collection("reports").limit(1).get().await()
        if (!existingReports.isEmpty) return@runFirestoreWrite

        val batch = db.batch()
        KadunaGeoCatalog.createDemoReports("GOVERNMENT").forEachIndexed { idx, r ->
            batch.set(userDoc(uid).collection("reports").document("demo_rpt_0${idx + 1}"), r.toCreateMap())
        }
        KadunaGeoCatalog.createDemoPersonnel().forEachIndexed { idx, p ->
            batch.set(userDoc(uid).collection("personnel").document("demo_per_0${idx + 1}"), p.toCreateMap())
        }
        KadunaGeoCatalog.createDemoIncidents().forEachIndexed { idx, inc ->
            batch.set(userDoc(uid).collection("incidents").document("demo_inc_0${idx + 1}"), inc.toCreateMap())
        }
        KadunaGeoCatalog.createDemoFinance().forEachIndexed { idx, fin ->
            batch.set(userDoc(uid).collection("finance_records").document("demo_fin_0${idx + 1}"), fin.toCreateMap())
        }
        KadunaGeoCatalog.createDemoLogistics().forEachIndexed { idx, log ->
            batch.set(userDoc(uid).collection("logistics_assets").document("demo_log_0${idx + 1}"), log.toCreateMap())
        }
        KadunaGeoCatalog.createDemoDocuments().forEachIndexed { idx, doc ->
            batch.set(userDoc(uid).collection("documents").document("demo_doc_0${idx + 1}"), doc.toCreateMap())
        }
        KadunaGeoCatalog.createDemoPollingUnitTemplates().forEachIndexed { idx, pu ->
            batch.set(userDoc(uid).collection("polling_units").document("demo_pu_0${idx + 1}"), pu.toCreateMap())
        }
        val audit = AuditLogEntry(
            actorUid = uid,
            actorName = actorName,
            actorRole = actorRole,
            actionType = "DEMO_SEED_LOADED",
            moduleName = "SYSTEM_ADMIN",
            targetRef = "DEMO-BASELINE",
            details = "Loaded clearly labelled demonstration dataset across KSDCPC modules.",
            environment = "GOVERNMENT"
        )
        batch.set(userDoc(uid).collection("audit_logs").document("demo_aud_01"), audit.toCreateMap())
        batch.commit().await()
    }

    suspend fun updateProfilePreferences(
        uid: String,
        assignedRole: String? = null,
        activeEnvironment: String? = null,
        mfaEnabled: Boolean? = null,
        actorName: String,
        currentRole: String,
        currentEnv: String
    ): Result<Unit> = runFirestoreWrite(OperationType.UPDATE, "users/$uid") {
        check(requireUserId() == uid)
        val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
        if (assignedRole != null) updates["assignedRole"] = assignedRole
        if (activeEnvironment != null) updates["activeEnvironment"] = activeEnvironment
        if (mfaEnabled != null) updates["mfaEnabled"] = mfaEnabled
        userDoc(uid).update(updates).await()

        appendAuditLogInternal(
            uid = uid,
            actorName = actorName,
            actorRole = assignedRole ?: currentRole,
            actionType = if (activeEnvironment != null) "ENVIRONMENT_SWITCHED" else "ACCESS_PREFS_UPDATED",
            moduleName = "ACCESS_CONTROL",
            targetRef = activeEnvironment ?: assignedRole ?: "MFA",
            details = "Updated operator configuration (Env=${activeEnvironment ?: currentEnv}, Role=${assignedRole ?: currentRole}).",
            environment = activeEnvironment ?: currentEnv
        )
    }

    suspend fun createReport(
        uid: String,
        report: ExecutiveReport,
        actorName: String,
        actorRole: String
    ): Result<Unit> = runFirestoreWrite(OperationType.CREATE, "users/$uid/reports") {
        check(requireUserId() == uid)
        val docRef = userDoc(uid).collection("reports").document()
        docRef.set(report.toCreateMap()).await()
        appendAuditLogInternal(
            uid, actorName, actorRole, "REPORT_SUBMITTED", "EXECUTIVE_REPORTING",
            report.reportCode, "Submitted ${report.periodType} report '${report.title}' (${report.lgaName}).", report.environment
        )
    }

    suspend fun updateReportStatus(
        uid: String,
        report: ExecutiveReport,
        newStatus: String,
        approvedBy: String,
        actorName: String,
        actorRole: String
    ): Result<Unit> = runFirestoreWrite(OperationType.UPDATE, "users/$uid/reports/${report.id}") {
        check(requireUserId() == uid)
        require(report.id.isNotBlank())
        val updates = mapOf(
            "status" to newStatus,
            "approvedBy" to approvedBy.take(120),
            "version" to (report.version + 1L).coerceAtMost(999L),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        userDoc(uid).collection("reports").document(report.id).update(updates).await()
        appendAuditLogInternal(
            uid, actorName, actorRole, "REPORT_$newStatus", "EXECUTIVE_REPORTING",
            report.reportCode, "Transitioned ${report.reportCode} to $newStatus (v${report.version + 1}).", report.environment
        )
    }

    suspend fun createPersonnel(
        uid: String,
        record: PersonnelRecord,
        actorName: String,
        actorRole: String
    ): Result<Unit> = runFirestoreWrite(OperationType.CREATE, "users/$uid/personnel") {
        check(requireUserId() == uid)
        userDoc(uid).collection("personnel").document().set(record.toCreateMap()).await()
        appendAuditLogInternal(
            uid, actorName, actorRole, "PERSONNEL_ASSIGNED", "ORG_STRUCTURE",
            record.fullName, "Assigned ${record.designation} to ${record.organisationalUnit} (${record.lgaName}).", record.environment
        )
    }

    suspend fun createIncident(
        uid: String,
        incident: SituationIncident,
        actorName: String,
        actorRole: String
    ): Result<Unit> = runFirestoreWrite(OperationType.CREATE, "users/$uid/incidents") {
        check(requireUserId() == uid)
        userDoc(uid).collection("incidents").document().set(incident.toCreateMap()).await()
        appendAuditLogInternal(
            uid, actorName, actorRole, "INCIDENT_LOGGED", "SITUATION_ROOM",
            incident.referenceCode, "Logged ${incident.severity} ${incident.category} incident in ${incident.lgaName}.", incident.environment
        )
    }

    suspend fun updateIncidentResolution(
        uid: String,
        incident: SituationIncident,
        resolutionStatus: String,
        resolutionAction: String,
        severity: String,
        actorName: String,
        actorRole: String
    ): Result<Unit> = runFirestoreWrite(OperationType.UPDATE, "users/$uid/incidents/${incident.id}") {
        check(requireUserId() == uid)
        require(incident.id.isNotBlank())
        userDoc(uid).collection("incidents").document(incident.id).update(
            mapOf(
                "resolutionStatus" to resolutionStatus,
                "resolutionAction" to resolutionAction.take(1000),
                "severity" to severity,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        appendAuditLogInternal(
            uid, actorName, actorRole, "INCIDENT_$resolutionStatus", "SITUATION_ROOM",
            incident.referenceCode, "Updated ${incident.referenceCode} -> $resolutionStatus.", incident.environment
        )
    }

    suspend fun createFinanceRecord(
        uid: String,
        record: FinanceRecord,
        actorName: String,
        actorRole: String
    ): Result<Unit> = runFirestoreWrite(OperationType.CREATE, "users/$uid/finance_records") {
        check(requireUserId() == uid)
        userDoc(uid).collection("finance_records").document().set(record.toCreateMap()).await()
        appendAuditLogInternal(
            uid, actorName, actorRole, "FINANCE_RECORDED", "FINANCE_BUDGET",
            record.referenceCode, "Recorded ${record.category} (${record.directorate}) NGN ${record.amountNgn}.", record.environment
        )
    }

    suspend fun updateFinanceApproval(
        uid: String,
        record: FinanceRecord,
        newStatus: String,
        actorName: String,
        actorRole: String
    ): Result<Unit> = runFirestoreWrite(OperationType.UPDATE, "users/$uid/finance_records/${record.id}") {
        check(requireUserId() == uid)
        require(record.id.isNotBlank())
        userDoc(uid).collection("finance_records").document(record.id).update(
            mapOf(
                "approvalStatus" to newStatus,
                "approvedBy" to actorName.take(120),
                "voucherRef" to record.voucherRef.ifBlank { "PV-${record.referenceCode}" }.take(64),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        appendAuditLogInternal(
            uid, actorName, actorRole, "FINANCE_$newStatus", "FINANCE_BUDGET",
            record.referenceCode, "Updated financial record ${record.referenceCode} to $newStatus.", record.environment
        )
    }

    suspend fun createLogisticsAsset(
        uid: String,
        asset: LogisticsAsset,
        actorName: String,
        actorRole: String
    ): Result<Unit> = runFirestoreWrite(OperationType.CREATE, "users/$uid/logistics_assets") {
        check(requireUserId() == uid)
        userDoc(uid).collection("logistics_assets").document().set(asset.toCreateMap()).await()
        appendAuditLogInternal(
            uid, actorName, actorRole, "ASSET_REGISTERED", "LOGISTICS",
            asset.assetCode, "Registered ${asset.quantity}x ${asset.assetName} for ${asset.lgaName}.", asset.environment
        )
    }

    suspend fun updateLogisticsStatus(
        uid: String,
        asset: LogisticsAsset,
        newStatus: String,
        actorName: String,
        actorRole: String
    ): Result<Unit> = runFirestoreWrite(OperationType.UPDATE, "users/$uid/logistics_assets/${asset.id}") {
        check(requireUserId() == uid)
        require(asset.id.isNotBlank())
        userDoc(uid).collection("logistics_assets").document(asset.id).update(
            mapOf(
                "allocationStatus" to newStatus,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        appendAuditLogInternal(
            uid, actorName, actorRole, "LOGISTICS_$newStatus", "LOGISTICS",
            asset.assetCode, "Updated asset ${asset.assetCode} status to $newStatus.", asset.environment
        )
    }

    suspend fun createDocument(
        uid: String,
        document: OfficialDocument,
        actorName: String,
        actorRole: String
    ): Result<Unit> = runFirestoreWrite(OperationType.CREATE, "users/$uid/documents") {
        check(requireUserId() == uid)
        userDoc(uid).collection("documents").document().set(document.toCreateMap()).await()
        appendAuditLogInternal(
            uid, actorName, actorRole, "DOCUMENT_FILED", "DOCUMENTS",
            document.documentCode, "Filed ${document.docType}: ${document.title}.", document.environment
        )
    }

    suspend fun importPollingUnitsBatch(
        uid: String,
        records: List<PollingUnitRecord>,
        actorName: String,
        actorRole: String,
        environment: String
    ): Result<Int> = runFirestoreWrite(OperationType.WRITE, "users/$uid/polling_units") {
        check(requireUserId() == uid)
        val batch = db.batch()
        records.forEach { pu ->
            val sanitizedId = "pu_${pu.puCode.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")}".take(100)
            batch.set(userDoc(uid).collection("polling_units").document(sanitizedId), pu.toCreateMap())
        }
        val audit = AuditLogEntry(
            actorUid = uid,
            actorName = actorName,
            actorRole = actorRole,
            actionType = "INEC_CSV_IMPORTED",
            moduleName = "INEC_SITUATION_ROOM",
            targetRef = "BATCH-${records.size}",
            details = "Imported ${records.size} official aggregate polling-unit records via verified CSV.",
            environment = environment
        )
        batch.set(userDoc(uid).collection("audit_logs").document(), audit.toCreateMap())
        batch.commit().await()
        records.size
    }

    private suspend fun appendAuditLogInternal(
        uid: String,
        actorName: String,
        actorRole: String,
        actionType: String,
        moduleName: String,
        targetRef: String,
        details: String,
        environment: String
    ) {
        val entry = AuditLogEntry(
            actorUid = uid,
            actorName = actorName,
            actorRole = actorRole,
            actionType = actionType,
            moduleName = moduleName,
            targetRef = targetRef,
            details = details,
            environment = environment
        )
        userDoc(uid).collection("audit_logs").document().set(entry.toCreateMap()).await()
    }

    private suspend fun <T> runFirestoreWrite(
        op: OperationType,
        path: String,
        block: suspend () -> T
    ): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, op, path)
        Result.failure(e)
    }
}
