# Kaduna State Digital Command & Performance Centre (KSDCPC)
## Administrator, Security, Data Import & Offline Operations Guide

### 1. Architecture & Database Schema
KSDCPC runs on an offline-first Cloud Firestore architecture (`PersistentCacheSettings`) with strict per-user multi-tenant isolation under `/users/{userId}` (schema defined in `/firebase-blueprint.json` and enforced by `/firestore.rules`):
- `/users/{userId}` — Operator profile, RBAC role, active environment (`GOVERNMENT` | `CAMPAIGN`), MFA preference.
- `/users/{userId}/reports/{reportId}` — Executive & directorate reports with version history and terminal `APPROVED` locking.
- `/users/{userId}/personnel/{personId}` — Statewide organisational directory across Governance and 5 separated Election Administration structures.
- `/users/{userId}/incidents/{incidentId}` — Neutral Situation Room incident tracking with terminal `RESOLVED` locking and PII-free descriptions.
- `/users/{userId}/finance_records/{financeId}` — Budgets, allocations, expenditure vouchers, and terminal `AUDITED` locking.
- `/users/{userId}/logistics_assets/{assetId}` — Vehicles, equipment, facilities, and materials inventory.
- `/users/{userId}/documents/{docId}` — Circulars, official memos, notices, meeting schedules, and minutes.
- `/users/{userId}/polling_units/{puId}` — Officially imported aggregate INEC polling-unit registry (zero individual voter PII).
- `/users/{userId}/audit_logs/{logId}` — Append-only immutable audit trail (`allow update, delete: if false;`).

### 2. Official INEC Aggregate CSV Data Import Template
Use **Situation -> INEC Aggregate -> CSV Template** inside the app to export the template, or prepare a UTF-8 CSV with these exact columns:
```csv
pu_code,pu_name,lga_name,ward_name,senatorial_district,federal_constituency,state_constituency,location_desc,latitude,longitude,registered_voters_aggregate,source_document,verification_date
18-09-11-001,"LEA Primary School Example","Kaduna North","Unguwan Rimi","Kaduna Central","Kaduna North","Doka/Gabasawa & Kawo","Main Gate Courtyard",10.5264,7.4589,0,"INEC Official Gazette","2026-11-28"
```
**Privacy Guard**: Any CSV containing `vin`, `voter_name`, `phone`, `residential_address`, `bvn`, or `nin` columns is automatically rejected.

### 3. Administrator Setup & Dual Branding Separation
1. Sign in via Google Identity Services (`CredentialManager`) on first launch.
2. Open **Operations -> Security** to configure your active RBAC role across the 10 platform roles (`Super Administrator`, `Executive Office`, `Directorate Director`, `Deputy Director`, `Directorate Secretary`, `LGA Administrator`, `Ward Reporting Officer`, `Finance Officer`, `State Auditor`, `Read-Only Executive Viewer`).
3. Switch between **A. Kaduna State Government Administrative Environment** and **B. APC Campaign Council Administrative Environment** from the top banner or **Operations -> Security**. Official seals and campaign portraits can be attached locally via the zero-permission Android Photo Picker without merging government and partisan branding.

### 4. Offline-First Operations & Synchronisation
- All 23 Kaduna State LGAs and 255 Wards are bundled locally and searchable offline.
- Cloud Firestore persistent disk caching allows reading cached reports, personnel, finance ledgers, logistics, and submitting authorised updates while offline; pending writes display the **Offline Cache / Syncing** telemetry pill and synchronise automatically upon reconnection without bypassing Firestore security rules.
- Normal search, dashboards, and reporting operate without requiring Gemini AI. Optional deep-reasoning executive briefs are available online via Firebase AI Logic.

### 5. Security & Verification Checklist
- [x] Zero-trust Firestore security rules tested against local Firestore emulator (`firestore.test.js`).
- [x] Google Sign-In via Jetpack Credential Manager (no anonymous or weak password fallbacks).
- [x] Firebase App Check initialized in `MainActivity.onCreate()` before UI/ViewModels.
- [x] Immutable append-only audit logs and terminal state locks (`APPROVED`, `RESOLVED`, `AUDITED`).
- [x] Zero broad storage permissions (Android Photo Picker + Storage Access Framework + FileProvider).
- [x] Controlled manual PDF, Excel (`.xls`), and CSV report export (no automatic external transmission).
