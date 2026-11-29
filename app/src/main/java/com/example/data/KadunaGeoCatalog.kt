package com.example.data

data class KadunaLgaInfo(
    val code: String,
    val name: String,
    val headquarters: String,
    val senatorialDistrict: String,
    val federalConstituency: String,
    val stateConstituency: String,
    val mapX: Float, // Normalized 0f..1f coordinate for interactive Kaduna State map
    val mapY: Float,
    val wards: List<String>
)

object KadunaGeoCatalog {

    val directorates: List<String> = listOf(
        "Office of the Executive Governor",
        "Directorate of Infrastructure & Works",
        "Directorate of Health & Social Services",
        "Directorate of Education & Human Capital",
        "Directorate of Agriculture & Rural Development",
        "Directorate of Finance & Budget Planning",
        "Directorate of Security & Civic Coordination",
        "Directorate of Digital Economy & Innovation",
        "Directorate of LGA & Chieftaincy Affairs",
        "Directorate of Policy & Performance Monitoring"
    )

    val committees: List<String> = listOf(
        "State Executive Performance Review Committee",
        "Capital Projects & Infrastructure Delivery Committee",
        "Statewide Budget & Fiscal Compliance Committee",
        "Election Logistics & Civic Readiness Committee",
        "Public Safety & Emergency Coordination Committee",
        "Ward Development & Grassroots Liaison Committee"
    )

    val electionCategories: List<Pair<String, String>> = listOf(
        "GOVERNANCE" to "State Governance",
        "PRESIDENTIAL" to "Presidential Election",
        "GOVERNORSHIP" to "Governorship Election",
        "SENATORIAL" to "Senatorial Districts (3)",
        "FEDERAL_REP" to "Federal House of Reps (16)",
        "STATE_ASSEMBLY" to "State House of Assembly (34)"
    )

    // Official 23 Local Government Areas and 255 Wards of Kaduna State (subject to official INEC reconciliation)
    val lgas: List<KadunaLgaInfo> = listOf(
        KadunaLgaInfo(
            code = "18-01", name = "Birnin Gwari", headquarters = "Birnin Gwari",
            senatorialDistrict = "Kaduna Central", federalConstituency = "Birnin Gwari / Giwa",
            stateConstituency = "Birnin Gwari East / West", mapX = 0.14f, mapY = 0.36f,
            wards = listOf("Dogon Dawa", "Gayam", "Kakangi", "Kazage", "Kutemeshi", "Kuyelo", "Magajin Gari I", "Magajin Gari II", "Magajin Gari III", "Randagi", "Tabanni")
        ),
        KadunaLgaInfo(
            code = "18-02", name = "Chikun", headquarters = "Kujama",
            senatorialDistrict = "Kaduna Central", federalConstituency = "Chikun / Kajuru",
            stateConstituency = "Chikun", mapX = 0.36f, mapY = 0.50f,
            wards = listOf("Chikun", "Gwagwada", "Kakau", "Kujama", "Kunai", "Kuriga", "Narayi", "Nassarawa", "Rido", "Sabo Tasha", "Unguwan Yelwa", "Yelwa")
        ),
        KadunaLgaInfo(
            code = "18-03", name = "Giwa", headquarters = "Giwa",
            senatorialDistrict = "Kaduna Central", federalConstituency = "Birnin Gwari / Giwa",
            stateConstituency = "Giwa East / West", mapX = 0.39f, mapY = 0.24f,
            wards = listOf("Danmahawayi", "Galadimawa", "Gangara", "Giwa", "Idasu", "Kadage", "Kakangi", "Kidandan", "Panhauya", "Shika", "Yakawada")
        ),
        KadunaLgaInfo(
            code = "18-04", name = "Igabi", headquarters = "Turunku",
            senatorialDistrict = "Kaduna Central", federalConstituency = "Igabi",
            stateConstituency = "Igabi East / West", mapX = 0.48f, mapY = 0.38f,
            wards = listOf("Afaka", "Birnin Yero", "Gadan Gayan", "Gwaraji", "Igabi", "Kerawa", "Kwarau", "Rigachikun", "Rigasa", "Sabon Birni", "Turunku", "Zangon Aya")
        ),
        KadunaLgaInfo(
            code = "18-05", name = "Ikara", headquarters = "Ikara",
            senatorialDistrict = "Kaduna North", federalConstituency = "Ikara / Kubau",
            stateConstituency = "Ikara", mapX = 0.72f, mapY = 0.14f,
            wards = listOf("Auchan", "Ikara", "Janfalan", "Kuya", "Kurmin Kogi", "Paki", "Pala", "Rumi", "Saulawa", "Saya-Saya")
        ),
        KadunaLgaInfo(
            code = "18-06", name = "Jaba", headquarters = "Kwoi",
            senatorialDistrict = "Kaduna South", federalConstituency = "Jaba / Zangon Kataf",
            stateConstituency = "Jaba", mapX = 0.50f, mapY = 0.80f,
            wards = listOf("Chori", "Daddu", "Dura/Bitaro", "Fada", "Fai", "Nduyah", "Nok", "Sabchem", "Sabzuro", "Samban")
        ),
        KadunaLgaInfo(
            code = "18-07", name = "Jema'a", headquarters = "Kafanchan",
            senatorialDistrict = "Kaduna South", federalConstituency = "Jema'a / Sanga",
            stateConstituency = "Jema'a", mapX = 0.62f, mapY = 0.82f,
            wards = listOf("Asso", "Atuku", "Barde", "Gidan Waya", "Godogodo", "Jagindi", "Kafanchan A", "Kafanchan B", "Kagoma", "Kaninkon", "Maigizo", "Takau")
        ),
        KadunaLgaInfo(
            code = "18-08", name = "Kachia", headquarters = "Kachia",
            senatorialDistrict = "Kaduna South", federalConstituency = "Kachia / Kagarko",
            stateConstituency = "Kachia", mapX = 0.45f, mapY = 0.66f,
            wards = listOf("Agunu", "Ankwa", "Awon", "Bishini", "Dokwa", "Gidan Tagwai", "Gumel", "Kachia Urban", "Katari", "Kurmin Musa", "Kwaturu", "Sabon Sarki")
        ),
        KadunaLgaInfo(
            code = "18-09", name = "Kaduna North", headquarters = "Doka",
            senatorialDistrict = "Kaduna Central", federalConstituency = "Kaduna North",
            stateConstituency = "Doka/Gabasawa & Kawo", mapX = 0.44f, mapY = 0.44f,
            wards = listOf("Badarawa", "Gabasawa", "Gaji", "Hayin Banki", "Kabala", "Kawo", "Maiburiji", "Shaba", "Unguwan Dosa", "Unguwan Liman", "Unguwan Rimi", "Unguwan Sarki")
        ),
        KadunaLgaInfo(
            code = "18-10", name = "Kaduna South", headquarters = "Makera",
            senatorialDistrict = "Kaduna Central", federalConstituency = "Kaduna South",
            stateConstituency = "Makera & Tudun Wada", mapX = 0.43f, mapY = 0.48f,
            wards = listOf("Badiko", "Barnawa", "Kakuri Gwari", "Kakuri Hausa", "Makera", "Sabon Gari North", "Sabon Gari South", "Television", "Tudun Nupawa", "Tudun Wada North", "Tudun Wada South", "Tudun Wada West", "Unguwan Sanusi")
        ),
        KadunaLgaInfo(
            code = "18-11", name = "Kagarko", headquarters = "Kagarko",
            senatorialDistrict = "Kaduna South", federalConstituency = "Kachia / Kagarko",
            stateConstituency = "Kagarko", mapX = 0.34f, mapY = 0.80f,
            wards = listOf("Aribi", "Iddah", "Jere North", "Jere South", "Kagarko North", "Kagarko South", "Katugal", "Kukui", "Kurmin Jibrin", "Kushe")
        ),
        KadunaLgaInfo(
            code = "18-12", name = "Kajuru", headquarters = "Kajuru",
            senatorialDistrict = "Kaduna Central", federalConstituency = "Chikun / Kajuru",
            stateConstituency = "Kajuru", mapX = 0.56f, mapY = 0.53f,
            wards = listOf("Afogo", "Buda", "Idon", "Kajuru", "Kallah", "Kasuwan Magani", "Kufana", "Maro", "Rimau", "Tantatu")
        ),
        KadunaLgaInfo(
            code = "18-13", name = "Kaura", headquarters = "Kaura",
            senatorialDistrict = "Kaduna South", federalConstituency = "Kaura",
            stateConstituency = "Kaura", mapX = 0.74f, mapY = 0.76f,
            wards = listOf("Agban", "Bondong", "Fada", "Kadarko", "Kaura", "Kpak", "Kukum", "Mallagum", "Manchok", "Zankan")
        ),
        KadunaLgaInfo(
            code = "18-14", name = "Kauru", headquarters = "Kauru",
            senatorialDistrict = "Kaduna South", federalConstituency = "Kauru",
            stateConstituency = "Kauru East / West", mapX = 0.76f, mapY = 0.55f,
            wards = listOf("Badurum Sama", "Bital", "Damakasuwa", "Dawaki", "Geshere", "Kamaru", "Kauru East", "Kauru West", "Kwassam", "Makami", "Pari")
        ),
        KadunaLgaInfo(
            code = "18-15", name = "Kubau", headquarters = "Anchau",
            senatorialDistrict = "Kaduna North", federalConstituency = "Ikara / Kubau",
            stateConstituency = "Kubau", mapX = 0.76f, mapY = 0.25f,
            wards = listOf("Anchau", "Damau", "Dutsen Wai", "Haskiya", "Kargi", "Karreh", "Kubau", "Mah", "Pambegua", "Zabi", "Zuntu")
        ),
        KadunaLgaInfo(
            code = "18-16", name = "Kudan", headquarters = "Hunkuyi",
            senatorialDistrict = "Kaduna North", federalConstituency = "Kudan / Makarfi",
            stateConstituency = "Kudan", mapX = 0.53f, mapY = 0.16f,
            wards = listOf("Doka", "Garu", "Hunkuyi", "Kauran Wali North", "Kauran Wali South", "Kudan", "Likoro", "Sabon Gari Hunkuyi", "Taban Sani", "Zabi")
        ),
        KadunaLgaInfo(
            code = "18-17", name = "Lere", headquarters = "Saminaka",
            senatorialDistrict = "Kaduna North", federalConstituency = "Lere",
            stateConstituency = "Lere East / West", mapX = 0.87f, mapY = 0.42f,
            wards = listOf("Abadawa", "Dan Alhaji", "Gure/Kahugu", "Garun Kurama", "Kayarda", "Lere", "Lazuru", "Ramin Kura", "Sabon Birni", "Saminaka", "Yarkasuwa")
        ),
        KadunaLgaInfo(
            code = "18-18", name = "Makarfi", headquarters = "Makarfi",
            senatorialDistrict = "Kaduna North", federalConstituency = "Kudan / Makarfi",
            stateConstituency = "Makarfi", mapX = 0.62f, mapY = 0.12f,
            wards = listOf("Dandamisa", "Danguzuri", "Gazara", "Gimi", "Gubuchi", "Gwanki", "Makarfi", "Mayere", "Nasarawan Doya", "Tudun Wada")
        ),
        KadunaLgaInfo(
            code = "18-19", name = "Sabon Gari", headquarters = "Dogara",
            senatorialDistrict = "Kaduna North", federalConstituency = "Sabon Gari",
            stateConstituency = "Basawa & Sabon Gari", mapX = 0.56f, mapY = 0.23f,
            wards = listOf("Basawa", "Bomo", "Chikaji", "Dogarawa", "Hanwa", "Jama'a", "Jushin Waje", "Muchia", "Samaru", "Unguwan Gabas", "Zabi")
        ),
        KadunaLgaInfo(
            code = "18-20", name = "Sanga", headquarters = "Gwantu",
            senatorialDistrict = "Kaduna South", federalConstituency = "Jema'a / Sanga",
            stateConstituency = "Sanga", mapX = 0.72f, mapY = 0.90f,
            wards = listOf("Aboro", "Arak", "Ayu", "Bokana", "Fadan Karshi", "Gwantu", "Nandu", "Ninzam North", "Ninzam South", "Ninzam West", "Wasa Station")
        ),
        KadunaLgaInfo(
            code = "18-21", name = "Soba", headquarters = "Maigana",
            senatorialDistrict = "Kaduna North", federalConstituency = "Soba",
            stateConstituency = "Soba", mapX = 0.65f, mapY = 0.30f,
            wards = listOf("Danwata", "Gamagira", "Garu", "Gimban", "Kinkiba", "Kwasallo", "Maigana", "Rahama", "Richifa", "Soba", "Turawa")
        ),
        KadunaLgaInfo(
            code = "18-22", name = "Zangon Kataf", headquarters = "Zonkwa",
            senatorialDistrict = "Kaduna South", federalConstituency = "Jaba / Zangon Kataf",
            stateConstituency = "Zangon Kataf & Zonkwa", mapX = 0.63f, mapY = 0.69f,
            wards = listOf("Gidan Jatau", "Gora", "Ikulu", "Kamantan", "Madakiya", "Unguwan Gaya", "Unguwan Rimi", "Zaman Dabo", "Zango Urban", "Zonkwa", "Zonzon")
        ),
        KadunaLgaInfo(
            code = "18-23", name = "Zaria", headquarters = "Zaria City",
            senatorialDistrict = "Kaduna North", federalConstituency = "Zaria",
            stateConstituency = "Zaria City & Kewaye", mapX = 0.58f, mapY = 0.27f,
            wards = listOf("Damabo", "Dutsen Abba", "Gyallesu", "Kaura", "Kufena", "Kwarbai A", "Kwarbai B", "Limancin Kona", "Tudun Wada", "Tukurtukur", "Unguwan Fatika", "Unguwan Juma", "Wucicciri")
        )
    )

    val totalLgaCount: Int get() = lgas.size
    val totalWardCount: Int get() = lgas.sumOf { it.wards.size } // Exactly 255 wards

    fun findLga(name: String): KadunaLgaInfo? =
        lgas.firstOrNull { it.name.equals(name, ignoreCase = true) }

    // Clearly labelled synthetic demonstration seed records for initial workspace exploration
    fun createDemoReports(environment: String): List<ExecutiveReport> = listOf(
        ExecutiveReport(
            reportCode = "KSD-RPT-2026-001",
            title = "Q4 Rural Roads & Solar Mini-Grid Delivery",
            periodType = "QUARTERLY",
            reportingPeriod = "Q4 2026",
            directorate = "Directorate of Infrastructure & Works",
            lgaName = "Zaria",
            wardName = "Tudun Wada",
            environment = environment,
            summary = "[DEMO] Completed 14 feeder road culverts and 6 community solar mini-grid installations across northern corridor.",
            achievements = "88% milestone completion; 6 wards energised on schedule.",
            challenges = "Bridge embankment reinforcement needed prior to peak rains.",
            recommendations = "Approve Q1 preventive maintenance tranche.",
            targetScore = 90L,
            achievedScore = 88L,
            budgetAllocatedNgn = 480_000_000.0,
            budgetUtilisedNgn = 421_500_000.0,
            riskLevel = "LOW",
            status = "APPROVED",
            version = 2L,
            submittedBy = "Engr. Ibrahim Musa (Demo)",
            approvedBy = "Executive Office",
            dataClassification = "DEMO",
            confidentiality = "EXECUTIVE_CONFIDENTIAL"
        ),
        ExecutiveReport(
            reportCode = "KSD-RPT-2026-002",
            title = "Primary Healthcare Cold-Chain & Maternal Readiness",
            periodType = "MONTHLY",
            reportingPeriod = "Nov 2026",
            directorate = "Directorate of Health & Social Services",
            lgaName = "Kaduna North",
            wardName = "Unguwan Rimi",
            environment = environment,
            summary = "[DEMO] Upgraded vaccine cold-chain solar units across 18 Primary Health Centres in Kaduna Central.",
            achievements = "100% uptime verified across 16 of 18 facilities.",
            challenges = "2 backup inverters awaiting spare parts dispatch.",
            recommendations = "Fast-track vendor delivery via Logistics unit.",
            targetScore = 92L,
            achievedScore = 84L,
            budgetAllocatedNgn = 240_000_000.0,
            budgetUtilisedNgn = 198_000_000.0,
            riskLevel = "MODERATE",
            status = "SUBMITTED",
            version = 1L,
            submittedBy = "Dr. Hauwa Abdullahi (Demo)",
            dataClassification = "DEMO",
            confidentiality = "RESTRICTED"
        ),
        ExecutiveReport(
            reportCode = "KSD-RPT-2026-003",
            title = "Agricultural Inputs Distribution — Zone 3",
            periodType = "WEEKLY",
            reportingPeriod = "Week 47, 2026",
            directorate = "Directorate of Agriculture & Rural Development",
            lgaName = "Kachia",
            wardName = "Kachia Urban",
            environment = environment,
            summary = "[DEMO] Verified dry-season fertiliser and certified seed dispatch to cooperative warehouses in Kachia and Jema'a.",
            achievements = "74% ward warehouse receipt confirmation logged.",
            challenges = "Secondary feeder route delay in Bishini ward.",
            recommendations = "Reassign 2 heavy-duty trucks from Zone 2 pool.",
            targetScore = 85L,
            achievedScore = 74L,
            budgetAllocatedNgn = 310_000_000.0,
            budgetUtilisedNgn = 235_400_000.0,
            riskLevel = "HIGH",
            status = "UNDER_REVIEW",
            version = 1L,
            submittedBy = "Mallam Danladi Yakubu (Demo)",
            dataClassification = "DEMO",
            confidentiality = "INTERNAL"
        )
    )

    fun createDemoPersonnel(): List<PersonnelRecord> = listOf(
        PersonnelRecord(
            fullName = "Dr. Amina Bello (Demo)",
            designation = "DIRECTOR",
            portfolio = "Director of Executive Performance & Policy",
            organisationalUnit = "State Executive Secretariat",
            electionCategory = "GOVERNANCE",
            directorate = "Directorate of Policy & Performance Monitoring",
            committee = "State Executive Performance Review Committee",
            lgaName = "Kaduna North",
            wardName = "Unguwan Rimi",
            environment = "GOVERNMENT",
            sourceRecord = "DEMO-GOV-DIR-001 (Demonstration Seed)",
            verificationStatus = "DEMO_SYNTHETIC"
        ),
        PersonnelRecord(
            fullName = "Engr. Ibrahim Musa (Demo)",
            designation = "DIRECTOR",
            portfolio = "Director of Capital Infrastructure",
            organisationalUnit = "Ministry of Public Works",
            electionCategory = "GOVERNANCE",
            directorate = "Directorate of Infrastructure & Works",
            committee = "Capital Projects & Infrastructure Delivery Committee",
            lgaName = "Zaria",
            wardName = "Tudun Wada",
            environment = "GOVERNMENT",
            sourceRecord = "DEMO-GOV-DIR-002 (Demonstration Seed)",
            verificationStatus = "DEMO_SYNTHETIC"
        ),
        PersonnelRecord(
            fullName = "Barr. Samuel Tanko (Demo)",
            designation = "COMMITTEE_CHAIR",
            portfolio = "Governorship Election Coordination Chair",
            organisationalUnit = "Governorship Election Administration Desk",
            electionCategory = "GOVERNORSHIP",
            directorate = "Directorate of Security & Civic Coordination",
            committee = "Election Logistics & Civic Readiness Committee",
            lgaName = "Chikun",
            wardName = "Sabo Tasha",
            environment = "CAMPAIGN",
            sourceRecord = "DEMO-CMP-GOV-003 (Demonstration Seed)",
            verificationStatus = "DEMO_SYNTHETIC"
        ),
        PersonnelRecord(
            fullName = "Hajiya Zainab Garba (Demo)",
            designation = "SECRETARY",
            portfolio = "Presidential Operations Administration Secretary",
            organisationalUnit = "Presidential Election Administration Desk",
            electionCategory = "PRESIDENTIAL",
            directorate = "Directorate of LGA & Chieftaincy Affairs",
            committee = "Ward Development & Grassroots Liaison Committee",
            lgaName = "Kaduna South",
            wardName = "Barnawa",
            environment = "CAMPAIGN",
            sourceRecord = "DEMO-CMP-PRE-004 (Demonstration Seed)",
            verificationStatus = "DEMO_SYNTHETIC"
        ),
        PersonnelRecord(
            fullName = "Alhaji Sani Kudan (Demo)",
            designation = "LGA_ADMIN",
            portfolio = "Kaduna North Senatorial Zone Coordinator",
            organisationalUnit = "Kaduna North Senatorial Administration",
            electionCategory = "SENATORIAL",
            directorate = "Directorate of LGA & Chieftaincy Affairs",
            committee = "Ward Development & Grassroots Liaison Committee",
            lgaName = "Sabon Gari",
            wardName = "Samaru",
            environment = "GOVERNMENT",
            sourceRecord = "DEMO-SEN-005 (Demonstration Seed)",
            verificationStatus = "DEMO_SYNTHETIC"
        ),
        PersonnelRecord(
            fullName = "Hon. Grace Bitrus (Demo)",
            designation = "REPORTING_OFFICER",
            portfolio = "Zone 3 Federal Constituency Reporting Lead",
            organisationalUnit = "Jema'a / Sanga Federal Constituency Desk",
            electionCategory = "FEDERAL_REP",
            directorate = "Directorate of Digital Economy & Innovation",
            committee = "Election Logistics & Civic Readiness Committee",
            lgaName = "Jema'a",
            wardName = "Kafanchan A",
            environment = "GOVERNMENT",
            sourceRecord = "DEMO-FED-006 (Demonstration Seed)",
            verificationStatus = "DEMO_SYNTHETIC"
        )
    )

    fun createDemoIncidents(): List<SituationIncident> = listOf(
        SituationIncident(
            referenceCode = "INC-KD-2026-01",
            lgaName = "Chikun",
            wardName = "Narayi",
            pollingUnitCode = "TEMPLATE-18-02-07",
            category = "ACCESSIBILITY",
            severity = "MEDIUM",
            description = "[DEMO] Temporary wheelchair accessibility ramp requested for public school entrance prior to civic exercise.",
            reportingOfficer = "Field Monitor #14 (Chikun)",
            verificationStatus = "VERIFIED",
            resolutionStatus = "IN_PROGRESS",
            resolutionAction = "Portable ramp dispatched from Kaduna South depot.",
            environment = "GOVERNMENT",
            dataClassification = "DEMO"
        ),
        SituationIncident(
            referenceCode = "INC-KD-2026-02",
            lgaName = "Birnin Gwari",
            wardName = "Dogon Dawa",
            pollingUnitCode = "TEMPLATE-18-01-01",
            category = "INFRASTRUCTURE",
            severity = "HIGH",
            description = "[DEMO] Solar power backup battery bank at ward collation hall requires replacement.",
            reportingOfficer = "LGA Operations Desk (Birnin Gwari)",
            verificationStatus = "VERIFIED",
            resolutionStatus = "ESCALATED",
            resolutionAction = "Escalated to Infrastructure & Logistics emergency unit.",
            environment = "GOVERNMENT",
            dataClassification = "DEMO"
        )
    )

    fun createDemoFinance(): List<FinanceRecord> = listOf(
        FinanceRecord(
            referenceCode = "FIN-KD-2026-01",
            directorate = "Directorate of Infrastructure & Works",
            fiscalYear = "2026",
            category = "ALLOCATION",
            description = "[DEMO] Q4 Rural Roads & Mini-Grid Capital Allocation",
            approvedBudgetNgn = 480_000_000.0,
            amountNgn = 421_500_000.0,
            approvalStatus = "APPROVED",
            approvedBy = "Director of Finance",
            voucherRef = "PV-KD-2026-401",
            environment = "GOVERNMENT",
            dataClassification = "DEMO"
        ),
        FinanceRecord(
            referenceCode = "FIN-KD-2026-02",
            directorate = "Directorate of Health & Social Services",
            fiscalYear = "2026",
            category = "EXPENDITURE",
            description = "[DEMO] PHC Cold-Chain Solar Upgrade Disbursement",
            approvedBudgetNgn = 240_000_000.0,
            amountNgn = 198_000_000.0,
            approvalStatus = "AUDITED",
            approvedBy = "State Auditor-General Desk",
            voucherRef = "PV-KD-2026-418",
            environment = "GOVERNMENT",
            dataClassification = "DEMO"
        ),
        FinanceRecord(
            referenceCode = "FIN-KD-2026-03",
            directorate = "Directorate of Digital Economy & Innovation",
            fiscalYear = "2026",
            category = "PAYMENT_VOUCHER",
            description = "[DEMO] Statewide Command Centre Offline Sync Gateways",
            approvedBudgetNgn = 95_000_000.0,
            amountNgn = 42_000_000.0,
            approvalStatus = "PENDING",
            approvedBy = "",
            voucherRef = "PV-KD-2026-455",
            environment = "GOVERNMENT",
            dataClassification = "DEMO"
        )
    )

    fun createDemoLogistics(): List<LogisticsAsset> = listOf(
        LogisticsAsset(
            assetCode = "VEH-KD-014",
            assetName = "Field Command 4x4 Utility Fleet",
            assetType = "VEHICLE",
            lgaName = "Kaduna North",
            assignedUnit = "State Command Logistics Pool",
            assignedOfficer = "Malam Yusuf Abdullahi (Demo)",
            quantity = 12L,
            allocationStatus = "ALLOCATED",
            maintenanceNotes = "[DEMO] Preventive maintenance completed Nov 2026.",
            environment = "GOVERNMENT",
            dataClassification = "DEMO"
        ),
        LogisticsAsset(
            assetCode = "EQP-KD-089",
            assetName = "Solar Hybrid Field Power Kits",
            assetType = "EQUIPMENT",
            lgaName = "Kachia",
            assignedUnit = "Zone 3 Ward Operations",
            assignedOfficer = "Engr. Peter Bulus (Demo)",
            quantity = 28L,
            allocationStatus = "IN_TRANSIT",
            maintenanceNotes = "[DEMO] En route to Kachia & Jema'a ward hubs.",
            environment = "GOVERNMENT",
            dataClassification = "DEMO"
        )
    )

    fun createDemoDocuments(): List<OfficialDocument> = listOf(
        OfficialDocument(
            documentCode = "CIR-KD-2026-019",
            title = "Q4 Consolidated Directorate Performance Reporting Circular",
            docType = "CIRCULAR",
            directorate = "Office of the Executive Governor",
            authorName = "Cabinet Secretariat (Demo)",
            summary = "[DEMO] All 10 Directorates and 23 LGA Administrators are directed to reconcile Q4 expenditure and project milestones.",
            approvalStatus = "APPROVED",
            meetingDate = "2026-12-04",
            confidentiality = "INTERNAL",
            environment = "GOVERNMENT",
            dataClassification = "DEMO"
        ),
        OfficialDocument(
            documentCode = "MTG-KD-2026-042",
            title = "Executive Command Review — Infrastructure & Civic Readiness",
            docType = "MEETING_SCHEDULE",
            directorate = "Directorate of Policy & Performance Monitoring",
            authorName = "Secretariat Desk (Demo)",
            summary = "[DEMO] Agenda covers Zone 1-3 LGA compliance scorecard, budget variance review, and offline field readiness.",
            approvalStatus = "PENDING_APPROVAL",
            meetingDate = "2026-12-09 10:00 WAT",
            confidentiality = "CONFIDENTIAL",
            environment = "GOVERNMENT",
            dataClassification = "DEMO"
        )
    )

    // Clearly tagged DEMO TEMPLATE records — zero fabricated official INEC registered-voter counts (set to 0 pending official CSV import)
    fun createDemoPollingUnitTemplates(): List<PollingUnitRecord> = listOf(
        PollingUnitRecord(
            puCode = "TEMPLATE-18-09-11-001",
            puName = "[DEMO TEMPLATE] Awaiting Official INEC Import — Unguwan Rimi Ward",
            lgaName = "Kaduna North",
            wardName = "Unguwan Rimi",
            senatorialDistrict = "Kaduna Central",
            federalConstituency = "Kaduna North",
            stateConstituency = "Doka/Gabasawa & Kawo",
            locationDesc = "Import verified INEC CSV to populate official PU location & voter aggregate",
            latitude = 10.5264,
            longitude = 7.4589,
            registeredVotersAggregate = 0L,
            sourceDocument = "DEMO TEMPLATE — Awaiting Official INEC Dataset",
            verificationDate = "Pending Verification",
            verificationStatus = "DEMO_TEMPLATE"
        ),
        PollingUnitRecord(
            puCode = "TEMPLATE-18-23-09-001",
            puName = "[DEMO TEMPLATE] Awaiting Official INEC Import — Tudun Wada Zaria",
            lgaName = "Zaria",
            wardName = "Tudun Wada",
            senatorialDistrict = "Kaduna North",
            federalConstituency = "Zaria",
            stateConstituency = "Zaria City & Kewaye",
            locationDesc = "Import verified INEC CSV to populate official PU location & voter aggregate",
            latitude = 11.0855,
            longitude = 7.7199,
            registeredVotersAggregate = 0L,
            sourceDocument = "DEMO TEMPLATE — Awaiting Official INEC Dataset",
            verificationDate = "Pending Verification",
            verificationStatus = "DEMO_TEMPLATE"
        ),
        PollingUnitRecord(
            puCode = "TEMPLATE-18-07-07-001",
            puName = "[DEMO TEMPLATE] Awaiting Official INEC Import — Kafanchan A Ward",
            lgaName = "Jema'a",
            wardName = "Kafanchan A",
            senatorialDistrict = "Kaduna South",
            federalConstituency = "Jema'a / Sanga",
            stateConstituency = "Jema'a",
            locationDesc = "Import verified INEC CSV to populate official PU location & voter aggregate",
            latitude = 9.5813,
            longitude = 8.2926,
            registeredVotersAggregate = 0L,
            sourceDocument = "DEMO TEMPLATE — Awaiting Official INEC Dataset",
            verificationDate = "Pending Verification",
            verificationStatus = "DEMO_TEMPLATE"
        )
    )
}
