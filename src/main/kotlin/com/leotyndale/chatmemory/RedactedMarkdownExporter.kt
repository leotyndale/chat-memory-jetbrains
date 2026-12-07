package com.leotyndale.chatmemory

import java.io.File
import java.security.MessageDigest
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Redaction compliance preset applied during local Markdown export.
 */
enum class RedactionPreset {
    STANDARD,
    GCC_SOVEREIGN_PDPL
}

/**
 * Sanitizes secrets, tokens, emails, and GCC sovereign PII identifiers locally
 * before exporting AI chat search results into Markdown knowledge notes.
 */
object RedactedMarkdownExporter {
    private val standardRules = listOf(
        Regex("""\bsk-[A-Za-z0-9_-]{16,}\b""") to "[REDACTED_API_KEY]",
        Regex("""\bgh[pousr]_[A-Za-z0-9]{20,}\b""") to "[REDACTED_GITHUB_TOKEN]",
        Regex("""\bAIza[0-9A-Za-z\-_]{30,}\b""") to "[REDACTED_GOOGLE_KEY]",
        Regex("""(?i)(bearer\s+)[A-Za-z0-9._\-]{16,}""") to "$1[REDACTED_TOKEN]",
        Regex("""(?i)(password|passwd|secret|api_key|token)\s*[:=]\s*["']?[^\s"']{6,}["']?""") to "$1=[REDACTED]",
        Regex("""\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}\b""") to "[REDACTED_EMAIL]"
    )

    private val saudiIdRegex = Regex("""\b[12]\d{9}\b""")
    private val uaeEmiratesIdRegex = Regex("""\b784-?\d{4}-?\d{7}-?\d\b""")
    private val gccIbanRegex = Regex("""\b(?:SA\d{22}|AE\d{21}|QA\d{2}[A-Z0-9]{4}\d{21}|KW[A-Z0-9]{4}\d{22}|BH[A-Z0-9]{4}\d{14}|OM\d{2}\d{3}\d{16})\b""")
    private val saudiZatcaVatRegex = Regex("""\b3\d{13}3\b""")
    private val gccPhoneRegex = Regex("""(?<!\d)\+(?:966|971|974|965|973|968)[\s-]?\d[\d\s-]{7,10}\b""")

    /**
     * Redacts sensitive tokens and, when [preset] is [RedactionPreset.GCC_SOVEREIGN_PDPL],
     * also redacts validated GCC sovereign identifiers (Saudi National ID/Iqama,
     * UAE Emirates ID, GCC IBANs, Saudi ZATCA VAT IDs, and GCC phone numbers).
     */
    fun redact(raw: String, preset: RedactionPreset = RedactionPreset.GCC_SOVEREIGN_PDPL): String {
        var text = raw
        for ((pattern, replacement) in standardRules) {
            text = pattern.replace(text, replacement)
        }
        if (preset == RedactionPreset.GCC_SOVEREIGN_PDPL) {
            text = redactGccSovereignPii(text)
        }
        return text
    }

    private fun redactGccSovereignPii(input: String): String {
        var text = uaeEmiratesIdRegex.replace(input, "[REDACTED_UAE_EMIRATES_ID]")
        text = gccIbanRegex.replace(text) { match ->
            if (isValidIbanMod97(match.value)) "[REDACTED_GCC_IBAN]" else match.value
        }
        text = saudiZatcaVatRegex.replace(text, "[REDACTED_KSA_ZATCA_VAT]")
        text = gccPhoneRegex.replace(text, "[REDACTED_GCC_PHONE]")
        text = saudiIdRegex.replace(text) { match ->
            if (isValidLuhnMod10(match.value)) "[REDACTED_KSA_ID_IQAMA]" else match.value
        }
        return text
    }

    /**
     * Validates a 10-digit Saudi National ID / Iqama with Luhn Mod-10 to prevent
     * false positives on ordinary 10-digit Unix timestamps.
     */
    internal fun isValidLuhnMod10(digits: String): Boolean {
        if (digits.length != 10 || !digits.all { it.isDigit() }) return false
        var sum = 0
        var doubleDigit = false
        for (i in digits.length - 1 downTo 0) {
            var d = digits[i] - '0'
            if (doubleDigit) {
                d *= 2
                if (d > 9) d -= 9
            }
            sum += d
            doubleDigit = !doubleDigit
        }
        return sum % 10 == 0
    }

    /**
     * Validates an IBAN string using ISO 7064 Mod-97-10.
     */
    internal fun isValidIbanMod97(iban: String): Boolean {
        val clean = iban.replace(" ", "").uppercase()
        if (clean.length < 15 || clean.length > 34) return false
        val rearranged = clean.substring(4) + clean.substring(0, 4)
        var remainder = 0
        for (ch in rearranged) {
            val numeric = when {
                ch in '0'..'9' -> ch - '0'
                ch in 'A'..'Z' -> ch - 'A' + 10
                else -> return false
            }
            remainder = if (numeric >= 10) {
                (remainder * 100 + numeric) % 97
            } else {
                (remainder * 10 + numeric) % 97
            }
        }
        return remainder == 1
    }

    private fun sha256Hex(content: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(content.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun exportToFile(
        baseDir: File,
        query: String,
        sourceFilter: String,
        rawContent: String,
        preset: RedactionPreset = RedactionPreset.GCC_SOVEREIGN_PDPL
    ): File {
        val outDir = File(baseDir, "docs/chat-memory-exports")
        if (!outDir.exists()) outDir.mkdirs()
        val ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"))
        val slug = query.lowercase()
            .replace(Regex("[^a-z0-9\\u4e00-\\u9fa5]+"), "-")
            .trim('-')
            .take(36)
            .ifBlank { "export" }
        val file = File(outDir, "${ts}_${slug}.md")
        val safeBody = redact(rawContent, preset).trim()
        val bodyHash = sha256Hex(safeBody)
        val auditStamp = if (preset == RedactionPreset.GCC_SOVEREIGN_PDPL) {
            "> [Sanitized Locally via Zero-Socket SAFE-MCP | KSA PDPL & UAE DIFC PII Rules Applied | SHA-256: $bodyHash]"
        } else {
            "> [Sanitized Locally via Zero-Socket SAFE-MCP | Standard Secret Rules Applied | SHA-256: $bodyHash]"
        }
        val md = buildString {
            appendLine("# AI Chat Memory Export: $query")
            appendLine()
            appendLine(auditStamp)
            appendLine()
            appendLine("- **Exported At**: ${LocalDateTime.now()}")
            appendLine("- **Source Filter**: $sourceFilter")
            appendLine("- **Privacy Preset**: ${preset.name} (Zero Cloud Upload)")
            appendLine()
            appendLine("---")
            appendLine()
            appendLine("```text")
            appendLine(safeBody)
            appendLine("```")
        }
        file.writeText(md, Charsets.UTF_8)
        return file
    }
}
