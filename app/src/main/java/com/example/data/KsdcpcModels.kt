package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties

enum class KsdcpcRole(val wireValue: String, val label: String, val canApprove: Boolean, val canManageFinance: Boolean, val canAudit: Boolean) {
    SUPER_ADMINISTRATOR("SUPER_ADMINISTRATOR", "Super Administrator", true, true, true),
    EXECUTIVE_OFFICE("EXECUTIVE_OFFICE", "Executive Office", true, true, true),
    DIRECTORATE_DIRECTOR("DIRECTORATE_DIRECTOR", "Directorate Director", true, false, false),
    DEPUTY_DIRECTOR("DEPUTY_DIRECTOR", "Deputy Director", false, false, false),
    DIRECTORATE_SECRETARY("DIRECTORATE_SECRETARY", "Directorate Secretary", false, false, false),
    LGA_ADMINISTRATOR("LGA_ADMINISTRATOR", "LGA Administrator", false, false, false),
    WARD_REPORTING_OFFICER("WARD_REPORTING_OFFICER", "Ward Reporting Officer", false, false, false),
    FINANCE_OFFICER("FINANCE_OFFICER", "Finance Officer", false, true, false),
    AUDITOR("AUDITOR", "State Auditor", false, false, true),
    EXECUTIVE_VIEWER("EXECUTIVE_VIEWER", "Read-Only Executive Viewer", false, false, false);

    companion object {
        fun fromWire(value: String?): KsdcpcRole =
            entries.firstOrNull { it.wireValue == value } ?: EXECUTIVE_OFFICE
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val assignedRole: String = KsdcpcRole.EXECUTIVE_OFFICE.wireValue,
    val directorate: String = "Office of the Executive Governor",
    val lgaScope: String = "Statewide (23 LGAs)",
    val activeEnvironment: String = "GOVERNMENT",
    val mfaEnabled: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "displayName" to displayName.take(120).ifBlank { "Command Officer" },
        "email" to email.take(200).ifBlank { "officer@kaduna.gov.ng" },
        "assignedRole" to assignedRole,
        "directorate" to directorate.take(140).ifBlank { "Executive Secretariat" },
        "lgaScope" to lgaScope.take(100).ifBlank { "Statewide (23 LGAs)" },
        "activeEnvironment" to activeEnvironment,
        "mfaEnabled" to mfaEnabled,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class ExecutiveReport(
    @DocumentId val id: String = "",
    val reportCode: String = "",
    val title: String = "",
    val periodType: String = "MONTHLY",
    val reportingPeriod: String = "",
    val directorate: String = "",
    val lgaName: String = "Statewide",
    val wardName: String = "",
    val environment: String = "GOVERNMENT",
    val summary: String = "",
    val achievements: String = "",
    val challenges: String = "",
    val recommendations: String = "",
    val targetScore: Long = 85L,
    val achievedScore: Long = 0L,
    val budgetAllocatedNgn: Double = 0.0,
    val budgetUtilisedNgn: Double = 0.0,
    val riskLevel: String = "LOW",
    val status: String = "SUBMITTED",
    val version: Long = 1L,
    val submittedBy: String = "",
    val approvedBy: String? = null,
    val attachmentUri: String? = null,
    val dataClassification: String = "DEMO",
    val confidentiality: String = "INTERNAL",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    @Suppress("UNCHECKED_CAST")
    fun toCreateMap(): Map<String, Any> = mapOf(
        "reportCode" to reportCode.take(48),
        "title" to title.take(180),
        "periodType" to periodType,
        "reportingPeriod" to reportingPeriod.take(64),
        "directorate" to directorate.take(140),
        "lgaName" to lgaName.take(80),
        "wardName" to wardName.take(80),
        "environment" to environment,
        "summary" to summary.take(2000),
        "achievements" to achievements.take(2000),
        "challenges" to challenges.take(1500),
        "recommendations" to recommendations.take(1500),
        "targetScore" to targetScore.coerceIn(0L, 100L),
        "achievedScore" to achievedScore.coerceIn(0L, 100L),
        "budgetAllocatedNgn" to budgetAllocatedNgn.coerceIn(0.0, 1_000_000_000_000.0),
        "budgetUtilisedNgn" to budgetUtilisedNgn.coerceIn(0.0, 1_000_000_000_000.0),
        "riskLevel" to riskLevel,
        "status" to status,
        "version" to version.coerceIn(1L, 999L),
        "submittedBy" to submittedBy.take(120),
        "approvedBy" to approvedBy?.takeIf { it.isNotBlank() }?.take(120),
        "attachmentUri" to attachmentUri?.takeIf { it.isNotBlank() }?.take(600),
        "dataClassification" to dataClassification,
        "confidentiality" to confidentiality,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null } as Map<String, Any>
}

@Keep
@IgnoreExtraProperties
data class PersonnelRecord(
    @DocumentId val id: String = "",
    val fullName: String = "",
    val designation: String = "DIRECTOR",
    val portfolio: String = "",
    val organisationalUnit: String = "",
    val electionCategory: String = "GOVERNANCE",
    val directorate: String = "",
    val committee: String = "",
    val lgaName: String = "Statewide",
    val wardName: String = "",
    val environment: String = "GOVERNMENT",
    val sourceRecord: String = "",
    val verificationStatus: String = "DEMO_SYNTHETIC",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "fullName" to fullName.take(140),
        "designation" to designation,
        "portfolio" to portfolio.take(160),
        "organisationalUnit" to organisationalUnit.take(160),
        "electionCategory" to electionCategory,
        "directorate" to directorate.take(140),
        "committee" to committee.take(140),
        "lgaName" to lgaName.take(80),
        "wardName" to wardName.take(80),
        "environment" to environment,
        "sourceRecord" to sourceRecord.take(180),
        "verificationStatus" to verificationStatus,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class SituationIncident(
    @DocumentId val id: String = "",
    val referenceCode: String = "",
    val lgaName: String = "",
    val wardName: String = "",
    val pollingUnitCode: String = "",
    val category: String = "READINESS",
    val severity: String = "MEDIUM",
    val description: String = "",
    val reportingOfficer: String = "",
    val evidenceUri: String? = null,
    val verificationStatus: String = "UNVERIFIED",
    val resolutionStatus: String = "OPEN",
    val resolutionAction: String = "",
    val environment: String = "GOVERNMENT",
    val dataClassification: String = "DEMO",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    @Suppress("UNCHECKED_CAST")
    fun toCreateMap(): Map<String, Any> = mapOf(
        "referenceCode" to referenceCode.take(48),
        "lgaName" to lgaName.take(80),
        "wardName" to wardName.take(80),
        "pollingUnitCode" to pollingUnitCode.take(48),
        "category" to category,
        "severity" to severity,
        "description" to description.take(2000),
        "reportingOfficer" to reportingOfficer.take(120),
        "evidenceUri" to evidenceUri?.takeIf { it.isNotBlank() }?.take(600),
        "verificationStatus" to verificationStatus,
        "resolutionStatus" to resolutionStatus,
        "resolutionAction" to resolutionAction.take(1000),
        "environment" to environment,
        "dataClassification" to dataClassification,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null } as Map<String, Any>
}

@Keep
@IgnoreExtraProperties
data class FinanceRecord(
    @DocumentId val id: String = "",
    val referenceCode: String = "",
    val directorate: String = "",
    val fiscalYear: String = "2026",
    val category: String = "ALLOCATION",
    val description: String = "",
    val approvedBudgetNgn: Double = 0.0,
    val amountNgn: Double = 0.0,
    val approvalStatus: String = "PENDING",
    val approvedBy: String = "",
    val voucherRef: String = "",
    val environment: String = "GOVERNMENT",
    val dataClassification: String = "DEMO",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "referenceCode" to referenceCode.take(48),
        "directorate" to directorate.take(140),
        "fiscalYear" to fiscalYear.take(16),
        "category" to category,
        "description" to description.take(500),
        "approvedBudgetNgn" to approvedBudgetNgn.coerceIn(0.0, 1_000_000_000_000.0),
        "amountNgn" to amountNgn.coerceIn(0.0, 1_000_000_000_000.0),
        "approvalStatus" to approvalStatus,
        "approvedBy" to approvedBy.take(120),
        "voucherRef" to voucherRef.take(64),
        "environment" to environment,
        "dataClassification" to dataClassification,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class LogisticsAsset(
    @DocumentId val id: String = "",
    val assetCode: String = "",
    val assetName: String = "",
    val assetType: String = "VEHICLE",
    val lgaName: String = "",
    val assignedUnit: String = "",
    val assignedOfficer: String = "",
    val quantity: Long = 1L,
    val allocationStatus: String = "AVAILABLE",
    val maintenanceNotes: String = "",
    val environment: String = "GOVERNMENT",
    val dataClassification: String = "DEMO",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "assetCode" to assetCode.take(48),
        "assetName" to assetName.take(140),
        "assetType" to assetType,
        "lgaName" to lgaName.take(80),
        "assignedUnit" to assignedUnit.take(140),
        "assignedOfficer" to assignedOfficer.take(120),
        "quantity" to quantity.coerceIn(0L, 1_000_000L),
        "allocationStatus" to allocationStatus,
        "maintenanceNotes" to maintenanceNotes.take(600),
        "environment" to environment,
        "dataClassification" to dataClassification,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class OfficialDocument(
    @DocumentId val id: String = "",
    val documentCode: String = "",
    val title: String = "",
    val docType: String = "MEMO",
    val directorate: String = "",
    val authorName: String = "",
    val summary: String = "",
    val approvalStatus: String = "DRAFT",
    val meetingDate: String = "",
    val attachmentUri: String? = null,
    val confidentiality: String = "INTERNAL",
    val environment: String = "GOVERNMENT",
    val dataClassification: String = "DEMO",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    @Suppress("UNCHECKED_CAST")
    fun toCreateMap(): Map<String, Any> = mapOf(
        "documentCode" to documentCode.take(48),
        "title" to title.take(180),
        "docType" to docType,
        "directorate" to directorate.take(140),
        "authorName" to authorName.take(120),
        "summary" to summary.take(2000),
        "approvalStatus" to approvalStatus,
        "meetingDate" to meetingDate.take(64),
        "attachmentUri" to attachmentUri?.takeIf { it.isNotBlank() }?.take(600),
        "confidentiality" to confidentiality,
        "environment" to environment,
        "dataClassification" to dataClassification,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null } as Map<String, Any>
}

@Keep
@IgnoreExtraProperties
data class PollingUnitRecord(
    @DocumentId val id: String = "",
    val puCode: String = "",
    val puName: String = "",
    val lgaName: String = "",
    val wardName: String = "",
    val senatorialDistrict: String = "",
    val federalConstituency: String = "",
    val stateConstituency: String = "",
    val locationDesc: String = "",
    val latitude: Double = 10.52,
    val longitude: Double = 7.44,
    val registeredVotersAggregate: Long = 0L,
    val sourceDocument: String = "",
    val verificationDate: String = "",
    val verificationStatus: String = "DEMO_TEMPLATE",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "puCode" to puCode.take(48),
        "puName" to puName.take(180),
        "lgaName" to lgaName.take(80),
        "wardName" to wardName.take(80),
        "senatorialDistrict" to senatorialDistrict.take(80),
        "federalConstituency" to federalConstituency.take(120),
        "stateConstituency" to stateConstituency.take(120),
        "locationDesc" to locationDesc.take(240),
        "latitude" to latitude.coerceIn(-90.0, 90.0),
        "longitude" to longitude.coerceIn(-180.0, 180.0),
        "registeredVotersAggregate" to registeredVotersAggregate.coerceIn(0L, 100_000L),
        "sourceDocument" to sourceDocument.take(200),
        "verificationDate" to verificationDate.take(40),
        "verificationStatus" to verificationStatus,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class AuditLogEntry(
    @DocumentId val id: String = "",
    val actorUid: String = "",
    val actorName: String = "",
    val actorRole: String = "",
    val actionType: String = "",
    val moduleName: String = "",
    val targetRef: String = "",
    val details: String = "",
    val environment: String = "GOVERNMENT",
    val createdAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "actorUid" to actorUid,
        "actorName" to actorName.take(120).ifBlank { "System Officer" },
        "actorRole" to actorRole.take(64).ifBlank { "EXECUTIVE_OFFICE" },
        "actionType" to actionType.take(80),
        "moduleName" to moduleName.take(80),
        "targetRef" to targetRef.take(120),
        "details" to details.take(600),
        "environment" to environment,
        "createdAt" to FieldValue.serverTimestamp()
    )
}
