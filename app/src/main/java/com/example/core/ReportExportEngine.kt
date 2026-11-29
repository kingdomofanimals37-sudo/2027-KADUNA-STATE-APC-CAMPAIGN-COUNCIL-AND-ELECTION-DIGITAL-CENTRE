package com.example.core

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.ExecutiveReport
import com.example.data.FinanceRecord
import com.example.data.PollingUnitRecord
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReportExportEngine {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm 'WAT'", Locale.US)
    private val fileStampFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)

    private fun getExportDir(context: Context): File {
        val dir = File(context.cacheDir, "exports")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun exportExecutiveReportPdf(
        context: Context,
        reports: List<ExecutiveReport>,
        signatory: String,
        environmentLabel: String
    ): Result<File> = runCatching {
        val pdf = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas

        val headerBg = Paint().apply { color = Color.parseColor("#064B30") }
        val goldAccent = Paint().apply { color = Color.parseColor("#C69A3A") }
        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 15f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val subtitlePaint = Paint().apply {
            color = Color.parseColor("#E5EEE9")
            textSize = 9.5f
            isAntiAlias = true
        }
        val sectionPaint = Paint().apply {
            color = Color.parseColor("#064B30")
            textSize = 11.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#1F2937")
            textSize = 9.5f
            isAntiAlias = true
        }
        val metaPaint = Paint().apply {
            color = Color.parseColor("#4B5563")
            textSize = 8.5f
            isAntiAlias = true
        }
        val dividerPaint = Paint().apply {
            color = Color.parseColor("#D1D5DB")
            strokeWidth = 1f
        }

        // Official Header Band
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 86f, headerBg)
        canvas.drawRect(0f, 86f, pageWidth.toFloat(), 90f, goldAccent)
        canvas.drawText("KADUNA STATE DIGITAL COMMAND & PERFORMANCE CENTRE", 32f, 34f, titlePaint)
        canvas.drawText("Environment: $environmentLabel  |  Consolidated Executive Performance Brief", 32f, 54f, subtitlePaint)
        canvas.drawText("Generated: ${dateFormat.format(Date())}  |  Signatory: $signatory", 32f, 72f, subtitlePaint)

        var y = 116f
        val avgScore = if (reports.isEmpty()) 0 else reports.map { it.achievedScore }.average().toInt()
        val totalAlloc = reports.sumOf { it.budgetAllocatedNgn }
        val totalUtil = reports.sumOf { it.budgetUtilisedNgn }
        val utilPct = if (totalAlloc > 0) ((totalUtil / totalAlloc) * 100).toInt() else 0
        val ngnFmt = NumberFormat.getCurrencyInstance(Locale("en", "NG"))

        canvas.drawText("EXECUTIVE CONSOLIDATION SUMMARY", 32f, y, sectionPaint)
        y += 18f
        canvas.drawText(
            "Total Reports: ${reports.size}   |   Avg Performance: $avgScore%   |   Budget Utilisation: $utilPct%",
            32f, y, bodyPaint
        )
        y += 14f
        canvas.drawText(
            "Allocated: ${ngnFmt.format(totalAlloc)}   |   Utilised: ${ngnFmt.format(totalUtil)}",
            32f, y, bodyPaint
        )
        y += 12f
        canvas.drawLine(32f, y, pageWidth - 32f, y, dividerPaint)
        y += 20f

        canvas.drawText("DIRECTORATE & LGA SUBMISSIONS", 32f, y, sectionPaint)
        y += 18f

        reports.take(12).forEach { report ->
            if (y > pageHeight - 90) return@forEach
            val badge = if (report.dataClassification == "OFFICIAL_VERIFIED") "[VERIFIED]" else "[DEMO]"
            canvas.drawText("${report.reportCode} $badge — ${report.title.take(62)}", 32f, y, sectionPaint.apply { textSize = 10f })
            y += 13f
            canvas.drawText(
                "Directorate: ${report.directorate.take(40)} | LGA: ${report.lgaName} | Period: ${report.reportingPeriod}",
                32f, y, metaPaint
            )
            y += 12f
            canvas.drawText(
                "Status: ${report.status} (v${report.version}) | Score: ${report.achievedScore}/${report.targetScore}% | Risk: ${report.riskLevel} | Class: ${report.confidentiality}",
                32f, y, metaPaint
            )
            y += 12f
            canvas.drawText("Summary: ${report.summary.replace("\n", " ").take(88)}", 32f, y, bodyPaint)
            y += 18f
        }

        // Confidentiality Footer
        canvas.drawLine(32f, pageHeight - 48f, pageWidth - 32f, pageHeight - 48f, dividerPaint)
        canvas.drawText(
            "CONFIDENTIAL — Controlled Manual Export Only. KSDCPC does not auto-transmit executive records externally.",
            32f, pageHeight - 30f, metaPaint
        )

        pdf.finishPage(page)
        val outFile = File(getExportDir(context), "KSDCPC_Executive_Report_${fileStampFormat.format(Date())}.pdf")
        FileOutputStream(outFile).use { pdf.writeTo(it) }
        pdf.close()
        outFile
    }

    fun exportReportsCsv(context: Context, reports: List<ExecutiveReport>): Result<File> = runCatching {
        val sb = StringBuilder()
        sb.appendLine("ReportCode,Title,PeriodType,ReportingPeriod,Directorate,LGA,Ward,Environment,TargetScore,AchievedScore,BudgetAllocatedNGN,BudgetUtilisedNGN,RiskLevel,Status,Version,SubmittedBy,ApprovedBy,DataClassification,Confidentiality")
        reports.forEach { r ->
            sb.appendLine(
                listOf(
                    r.reportCode, r.title, r.periodType, r.reportingPeriod, r.directorate,
                    r.lgaName, r.wardName, r.environment, r.targetScore.toString(), r.achievedScore.toString(),
                    r.budgetAllocatedNgn.toString(), r.budgetUtilisedNgn.toString(), r.riskLevel,
                    r.status, r.version.toString(), r.submittedBy, r.approvedBy ?: "", r.dataClassification, r.confidentiality
                ).joinToString(",") { csvEscape(it) }
            )
        }
        val outFile = File(getExportDir(context), "KSDCPC_Reports_${fileStampFormat.format(Date())}.csv")
        outFile.writeText(sb.toString())
        outFile
    }

    // Generates an Excel-compatible SpreadsheetML (.xls) workbook opening natively in Microsoft Excel & LibreOffice
    fun exportReportsExcelXml(
        context: Context,
        reports: List<ExecutiveReport>,
        finance: List<FinanceRecord>,
        signatory: String
    ): Result<File> = runCatching {
        val sb = StringBuilder()
        sb.appendLine("""<?xml version="1.0"?>""")
        sb.appendLine("""<?mso-application progid="Excel.Sheet"?>""")
        sb.appendLine("""<Workbook xmlns="urn:schemas-microsoft-com:office:spreadsheet" xmlns:ss="urn:schemas-microsoft-com:office:spreadsheet">""")
        sb.appendLine("""<Worksheet ss:Name="ExecutiveReports"><Table>""")
        sb.appendLine(xmlRow(listOf("KSDCPC Executive Consolidation", "Generated: ${dateFormat.format(Date())}", "Signatory: $signatory")))
        sb.appendLine(xmlRow(listOf("Code", "Title", "Directorate", "LGA", "Period", "Target %", "Achieved %", "Status", "Risk", "Classification")))
        reports.forEach { r ->
            sb.appendLine(xmlRow(listOf(r.reportCode, r.title, r.directorate, r.lgaName, r.reportingPeriod, "${r.targetScore}", "${r.achievedScore}", r.status, r.riskLevel, r.dataClassification)))
        }
        sb.appendLine("""</Table></Worksheet>""")
        sb.appendLine("""<Worksheet ss:Name="FinanceLedger"><Table>""")
        sb.appendLine(xmlRow(listOf("Reference", "Directorate", "FiscalYear", "Category", "ApprovedBudgetNGN", "AmountNGN", "Status", "VoucherRef", "Classification")))
        finance.forEach { f ->
            sb.appendLine(xmlRow(listOf(f.referenceCode, f.directorate, f.fiscalYear, f.category, "${f.approvedBudgetNgn}", "${f.amountNgn}", f.approvalStatus, f.voucherRef, f.dataClassification)))
        }
        sb.appendLine("""</Table></Worksheet></Workbook>""")

        val outFile = File(getExportDir(context), "KSDCPC_Workbook_${fileStampFormat.format(Date())}.xls")
        outFile.writeText(sb.toString())
        outFile
    }

    fun exportInecCsvTemplate(context: Context): Result<File> = runCatching {
        val sb = StringBuilder()
        sb.appendLine("pu_code,pu_name,lga_name,ward_name,senatorial_district,federal_constituency,state_constituency,location_desc,latitude,longitude,registered_voters_aggregate,source_document,verification_date")
        sb.appendLine("18-09-11-001,\"LEA Primary School Example (Replace with Official INEC Record)\",\"Kaduna North\",\"Unguwan Rimi\",\"Kaduna Central\",\"Kaduna North\",\"Doka/Gabasawa & Kawo\",\"Main Gate Courtyard\",10.5264,7.4589,0,\"INEC Official Gazette 2023\",\"2026-11-28\"")
        val outFile = File(getExportDir(context), "KSDCPC_INEC_Aggregate_Import_Template.csv")
        outFile.writeText(sb.toString())
        outFile
    }

    // Parses an officially supplied INEC aggregate polling-unit CSV file (strictly aggregate only, rejects PII columns)
    fun parseInecAggregateCsv(context: Context, uri: Uri): Result<List<PollingUnitRecord>> = runCatching {
        val records = mutableListOf<PollingUnitRecord>()
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BufferedReader(InputStreamReader(stream)).use { reader ->
                val headerLine = reader.readLine() ?: error("Empty CSV file")
                val headerLower = headerLine.lowercase(Locale.US)
                // Hard privacy safeguard: refuse files containing individual voter PII columns
                val forbiddenColumns = listOf("vin", "voter_name", "phone", "residential_address", "bvn", "nin")
                require(forbiddenColumns.none { headerLower.contains(it) }) {
                    "Import rejected: KSDCPC prohibits individual voter PII (VIN, names, phone numbers, addresses). Upload aggregate polling-unit statistics only."
                }
                var line = reader.readLine()
                var count = 0
                while (line != null && count < 200) {
                    val cols = parseCsvLine(line)
                    if (cols.size >= 11 && cols[0].isNotBlank()) {
                        records.add(
                            PollingUnitRecord(
                                puCode = cols[0].trim(),
                                puName = cols[1].trim().ifBlank { "Unnamed Polling Unit" },
                                lgaName = cols[2].trim().ifBlank { "Kaduna North" },
                                wardName = cols[3].trim().ifBlank { "Unspecified Ward" },
                                senatorialDistrict = cols[4].trim().ifBlank { "Kaduna Central" },
                                federalConstituency = cols[5].trim().ifBlank { "Unspecified" },
                                stateConstituency = cols[6].trim().ifBlank { "Unspecified" },
                                locationDesc = cols[7].trim(),
                                latitude = cols[8].trim().toDoubleOrNull() ?: 10.52,
                                longitude = cols[9].trim().toDoubleOrNull() ?: 7.44,
                                registeredVotersAggregate = cols[10].trim().toLongOrNull()?.coerceAtLeast(0L) ?: 0L,
                                sourceDocument = cols.getOrNull(11)?.trim().orEmpty().ifBlank { "Official INEC CSV Upload" },
                                verificationDate = cols.getOrNull(12)?.trim().orEmpty().ifBlank { dateFormat.format(Date()).take(10) },
                                verificationStatus = "OFFICIAL_VERIFIED"
                            )
                        )
                        count++
                    }
                    line = reader.readLine()
                }
            }
        } ?: error("Unable to read selected file")
        require(records.isNotEmpty()) { "No valid polling-unit rows found in CSV." }
        records
    }

    fun shareExportedFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, file.name)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    private fun csvEscape(value: String): String {
        val clean = value.replace("\"", "\"\"").replace("\n", " ")
        return "\"$clean\""
    }

    private fun xmlEscape(value: String): String = value
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")

    private fun xmlRow(cells: List<String>): String =
        "<Row>" + cells.joinToString("") { "<Cell><Data ss:Type=\"String\">${xmlEscape(it)}</Data></Cell>" } + "</Row>"

    private fun parseCsvLine(line: String): List<String> {
        val out = mutableListOf<String>()
        val cur = StringBuilder()
        var inQuotes = false
        for (ch in line) {
            when {
                ch == '"' -> inQuotes = !inQuotes
                ch == ',' && !inQuotes -> {
                    out.add(cur.toString())
                    cur.clear()
                }
                else -> cur.append(ch)
            }
        }
        out.add(cur.toString())
        return out
    }
}
