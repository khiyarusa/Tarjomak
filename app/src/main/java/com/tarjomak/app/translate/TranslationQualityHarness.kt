package com.tarjomak.app.translate

import kotlin.math.max
import kotlin.math.min

data class QualityCase(
    val id: String,
    val input: String,
    val reference: String,
    val requiredTokens: List<String> = emptyList(),
)

data class QualityReport(
    val caseCount: Int,
    val nonEmptyRatio: Double,
    val persianScriptRatio: Double,
    val exactMatchRatio: Double,
    val meanCharF1: Double,
    val requiredTokensPreservedRatio: Double,
)

/** Quality regression harness v1 (signals only; human adequacy remains the gate). */
object TranslationQualityHarness {
    fun evaluate(translator: Translator, cases: List<QualityCase>): QualityReport =
        evaluateStringCases(translator, TranslationDirection.EN_FA, cases)

    fun evaluateStringCases(
        translator: Translator,
        direction: TranslationDirection,
        cases: List<QualityCase>,
    ): QualityReport {
        if (cases.isEmpty()) {
            return QualityReport(0, 0.0, 0.0, 0.0, 0.0, 0.0)
        }
        var nonEmpty = 0
        var exact = 0
        var scriptSum = 0.0
        var f1Sum = 0.0
        var tokenTotal = 0
        var tokenKept = 0
        for (case in cases) {
            val outcome = translator.translate(case.input, direction)
            val output = when (outcome) {
                is TranslationOutcome.Success -> outcome.translatedText
                is TranslationOutcome.Failure -> ""
            }
            if (output.isNotBlank()) nonEmpty += 1
            if (output.trim() == case.reference.trim()) exact += 1
            if (direction.targetLang == "fa") scriptSum += persianScriptRatio(output) else scriptSum += 1.0
            f1Sum += charF1(output, case.reference)
            for (token in case.requiredTokens) {
                tokenTotal += 1
                if (output.contains(token)) tokenKept += 1
            }
        }
        return QualityReport(
            caseCount = cases.size,
            nonEmptyRatio = nonEmpty.toDouble() / cases.size,
            persianScriptRatio = scriptSum / cases.size,
            exactMatchRatio = exact.toDouble() / cases.size,
            meanCharF1 = f1Sum / cases.size,
            requiredTokensPreservedRatio = if (tokenTotal == 0) 1.0 else tokenKept.toDouble() / tokenTotal,
        )
    }

    fun persianScriptRatio(text: String): Double {
        val letters = text.filter { it.isLetter() }
        if (letters.isEmpty()) return 0.0
        val persian = letters.count { it in '\u0600'..'\u06FF' }
        return persian.toDouble() / letters.length
    }

    fun charF1(candidate: String, reference: String): Double {
        if (candidate == reference) return 1.0
        if (candidate.isEmpty() || reference.isEmpty()) return 0.0
        val a = ngrams(candidate.trim().lowercase(), 2)
        val b = ngrams(reference.trim().lowercase(), 2)
        if (a.isEmpty() || b.isEmpty()) return 0.0
        val overlap = a.intersect(b).size.toDouble()
        val precision = overlap / a.size
        val recall = overlap / b.size
        if (precision + recall == 0.0) return 0.0
        return 2 * precision * recall / (precision + recall)
    }

    private fun ngrams(text: String, n: Int): Set<String> {
        if (text.length < n) return setOf(text)
        return (0..text.length - n).map { text.substring(it, it + n) }.toSet()
    }
}
