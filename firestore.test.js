const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_exec_001";
const BOB_UID = "bob_director_002";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

const pastDate = (offsetMs = 5000) => new Date(Date.now() - offsetMs);
const futureDate = () => new Date(Date.now() + 60000);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users are denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("reports").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("personnel").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("audit_logs").get()
  );
});

test("UserProfile: owner create/update succeeds; ghost fields, future timestamps, and cross-user access fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Dr. Amina Bello",
      email: "amina.bello@kaduna.gov.ng",
      assignedRole: "EXECUTIVE_OFFICE",
      directorate: "Office of the Executive Governor",
      lgaScope: "Statewide (23 LGAs)",
      activeEnvironment: "GOVERNMENT",
      mfaEnabled: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update of environment and role succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      activeEnvironment: "CAMPAIGN",
      updatedAt: pastDate(1000),
    })
  );

  // Cross-user read & write fail
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: pastDate(500),
    })
  );

  // Ghost field rejected (Shadow Update Test)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastDate(500),
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Future Time",
      updatedAt: futureDate(),
    })
  );
});

test("ExecutiveReports: create, workflow approval, terminal lock, and @DocumentId id-field guard", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(10000);

  const validReport = {
    reportCode: "KSD-RPT-2026-001",
    title: "Q4 Rural Electrification Progress",
    periodType: "QUARTERLY",
    reportingPeriod: "Q4 2026",
    directorate: "Directorate of Infrastructure & Works",
    lgaName: "Zaria",
    wardName: "Tudun Wada",
    environment: "GOVERNMENT",
    summary: "Completed phase 2 solar mini-grid installations across 14 rural clusters.",
    achievements: "14 mini-grids commissioned on schedule.",
    challenges: "Seasonal access road repairs needed in 2 wards.",
    recommendations: "Release Q1 maintenance tranche early.",
    targetScore: 90,
    achievedScore: 86,
    budgetAllocatedNgn: 450000000,
    budgetUtilisedNgn: 392000000,
    riskLevel: "LOW",
    status: "SUBMITTED",
    version: 1,
    submittedBy: "Engr. Ibrahim Musa",
    dataClassification: "DEMO",
    confidentiality: "EXECUTIVE_CONFIDENTIAL",
    createdAt: created,
    updatedAt: created,
  };

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reports").doc("rpt_001").set(validReport)
  );

  // Owner list query succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reports").get()
  );

  // Cross-user list query fails
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("reports").get()
  );

  // Reject payload containing redundant "id" field (Kotlin @DocumentId guard)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("reports").doc("rpt_bad").set({
      ...validReport,
      id: "rpt_bad",
    })
  );

  // Workflow approval succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reports").doc("rpt_001").update({
      status: "APPROVED",
      approvedBy: "Executive Office",
      version: 2,
      updatedAt: pastDate(1000),
    })
  );

  // Terminal state lock: once APPROVED, non-admin cannot mutate or delete
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("reports").doc("rpt_001").update({
      status: "DRAFT",
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("reports").doc("rpt_001").delete()
  );

  // Spoofed admin email (email_verified: false) is rejected on locked report
  const spoofAdminDb = testEnv
    .authenticatedContext(ALICE_UID, {
      email: "kingdomofanimals37@gmail.com",
      email_verified: false,
    })
    .firestore();
  await assertFails(
    spoofAdminDb.collection("users").doc(ALICE_UID).collection("reports").doc("rpt_001").update({
      status: "UNDER_REVIEW",
      updatedAt: pastDate(500),
    })
  );
});

test("Personnel, Incidents, Finance, Logistics, Documents, PollingUnits & Immutable AuditLogs", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(8000);

  // Personnel
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("personnel").doc("per_001").set({
      fullName: "Hajiya Fatima Sani",
      designation: "DIRECTOR",
      portfolio: "Director of Policy & Strategy",
      organisationalUnit: "State Executive Council Secretariat",
      electionCategory: "GOVERNANCE",
      directorate: "Directorate of Policy & Performance",
      committee: "State Performance Review Committee",
      lgaName: "Kaduna North",
      wardName: "Unguwan Rimi",
      environment: "GOVERNMENT",
      sourceRecord: "DEMO-REG-2026-01",
      verificationStatus: "DEMO_SYNTHETIC",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Situation Incident + Terminal Resolution Lock
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("incidents").doc("inc_001").set({
      referenceCode: "INC-KD-001",
      lgaName: "Chikun",
      wardName: "Narayi",
      pollingUnitCode: "18-04-08-001",
      category: "ACCESSIBILITY",
      severity: "MEDIUM",
      description: "Temporary access ramp required at primary school venue entrance.",
      reportingOfficer: "LGA Field Monitor (Chikun)",
      verificationStatus: "VERIFIED",
      resolutionStatus: "OPEN",
      resolutionAction: "Logistics team notified.",
      environment: "GOVERNMENT",
      dataClassification: "DEMO",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("incidents").doc("inc_001").update({
      resolutionStatus: "RESOLVED",
      resolutionAction: "Portable ramp deployed and confirmed accessible.",
      severity: "LOW",
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("incidents").doc("inc_001").update({
      resolutionStatus: "OPEN",
      updatedAt: pastDate(500),
    })
  );

  // Finance Record + Audited Terminal Lock
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("finance_records").doc("fin_001").set({
      referenceCode: "FIN-2026-001",
      directorate: "Directorate of Health & Social Services",
      fiscalYear: "2026",
      category: "EXPENDITURE",
      description: "Primary healthcare cold-chain solar upgrade across 6 LGAs.",
      approvedBudgetNgn: 180000000,
      amountNgn: 142500000,
      approvalStatus: "APPROVED",
      approvedBy: "Director of Finance",
      voucherRef: "PV-KD-2026-109",
      environment: "GOVERNMENT",
      dataClassification: "DEMO",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("finance_records").doc("fin_001").update({
      approvalStatus: "AUDITED",
      approvedBy: "Office of the State Auditor-General",
      voucherRef: "PV-KD-2026-109-AUD",
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("finance_records").doc("fin_001").update({
      approvalStatus: "PENDING",
      updatedAt: pastDate(500),
    })
  );

  // Logistics Asset
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("logistics_assets").doc("log_001").set({
      assetCode: "VEH-KD-014",
      assetName: "Field Monitoring 4x4 Utility Van",
      assetType: "VEHICLE",
      lgaName: "Kachia",
      assignedUnit: "Zone 3 Field Logistics",
      assignedOfficer: "Malam Yusuf Abdullahi",
      quantity: 2,
      allocationStatus: "DELIVERED",
      maintenanceNotes: "Routine service completed Nov 2026.",
      environment: "GOVERNMENT",
      dataClassification: "DEMO",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Official Document
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("documents").doc("doc_001").set({
      documentCode: "CIR-2026-019",
      title: "Q4 Directorate Reporting Compliance Circular",
      docType: "CIRCULAR",
      directorate: "Office of the Secretary to the State Government",
      authorName: "Secretariat Desk",
      summary: "All 23 LGA Administrators and Directorate Directors must submit Q4 consolidated reports.",
      approvalStatus: "APPROVED",
      meetingDate: "2026-12-05",
      confidentiality: "INTERNAL",
      environment: "GOVERNMENT",
      dataClassification: "DEMO",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Aggregate INEC Polling Unit Record
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("polling_units").doc("pu_001").set({
      puCode: "18-10-01-001",
      puName: "Demo Template — LEA Primary School Unguwan Rimi",
      lgaName: "Kaduna North",
      wardName: "Unguwan Rimi",
      senatorialDistrict: "Kaduna Central",
      federalConstituency: "Kaduna North Federal Constituency",
      stateConstituency: "Kaduna North State Constituency",
      locationDesc: "Main School Courtyard",
      latitude: 10.5264,
      longitude: 7.4589,
      registeredVotersAggregate: 0,
      sourceDocument: "Awaiting Official INEC CSV Import",
      verificationDate: "2026-11-28",
      verificationStatus: "DEMO_TEMPLATE",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Immutable Audit Log: create succeeds, update & delete strictly denied
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("audit_logs").doc("aud_001").set({
      actorUid: ALICE_UID,
      actorName: "Dr. Amina Bello",
      actorRole: "EXECUTIVE_OFFICE",
      actionType: "REPORT_APPROVED",
      moduleName: "EXECUTIVE_REPORTING",
      targetRef: "KSD-RPT-2026-001",
      details: "Approved Q4 Rural Electrification Progress report v2.",
      environment: "GOVERNMENT",
      createdAt: created,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("audit_logs").doc("aud_001").update({
      details: "Tampered log",
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("audit_logs").doc("aud_001").delete()
  );
});
