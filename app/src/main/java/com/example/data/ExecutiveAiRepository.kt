package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Optional Executive Strategic Intelligence engine backed by Firebase AI Logic.
 * Uses gemini-4-carbon with ThinkingLevel.HIGH (and no maxOutputTokens cap) for
 * complex multi-directorate synthesis, risk assessment, and executive decision briefs.
 * Core search, reporting, and offline operations do NOT depend on this repository.
 */
class ExecutiveAiRepository {

    private val reasoningModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-carbon",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.HIGH
                }
            }
        )
    }

    fun streamExecutiveBrief(
        environmentLabel: String,
        query: String,
        contextSnapshot: String
    ): Flow<String> {
        val prompt = buildString {
            appendLine("You are the Senior Strategic Analytics Brief Engine inside the Kaduna State Digital Command & Performance Centre (KSDCPC).")
            appendLine("Active Environment: $environmentLabel")
            appendLine("Strict Rules:")
            appendLine("1. Base your analysis strictly on the supplied operational snapshot. Never fabricate INEC polling units, voter counts, or personnel records.")
            appendLine("2. Clearly note when metrics come from DEMO records versus OFFICIAL VERIFIED records.")
            appendLine("3. Provide structured, executive-ready headings: Executive Assessment, Performance & Budget Variance, Operational Risks, and Recommended Executive Actions.")
            appendLine("4. State the calculation methodology and data sources explicitly.")
            appendLine()
            appendLine("=== CURRENT OPERATIONAL SNAPSHOT ===")
            appendLine(contextSnapshot)
            appendLine()
            appendLine("=== EXECUTIVE QUERY ===")
            appendLine(query)
        }

        return reasoningModel.generateContentStream(prompt).map { chunk ->
            chunk.text.orEmpty()
        }
    }
}
