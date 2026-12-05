package com.leotyndale.chatmemory

import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Sanitizes common secrets/tokens/emails before exporting AI chat search results
 * into clean Markdown knowledge notes.
 */
object RedactedMarkdownExporter {
    private val redactionRules = listOf(
        Regex("""\bsk-[A-Za-z0-9_-]{16,}\b""") to "[REDACTED_API_KEY]",
        Regex("""\bgh[pousr]_[A-Za-z0-9]{20,}\b""") to "[REDACTED_GITHUB_TOKEN]",
        Regex("""\bAIza[0-9A-Za-z\-_]{30,}\b""") to "[REDACTED_GOOGLE_KEY]",
        Regex("""(?i)(bearer\s+)[A-Za-z0-9._\-]{16,}""") to "$1[REDACTED_TOKEN]",
        Regex("""(?i)(password|passwd|secret|api_key|token)\s*[:=]\s*["']?[^\s"']{6,}["']?""") to "$1=[REDACTED]",
        Regex("""\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}\b""") to "[REDACTED_EMAIL]"
    )

    fun redact(raw: String): String {
        var text = raw
        for ((pattern, replacement) in redactionRules) {
            text = pattern.replace(text, replacement)
        }
        return text
    }

    fun exportToFile(baseDir: File, query: String, sourceFilter: String, rawContent: String): File {
        val outDir = File(baseDir, "docs/chat-memory-exports")
        if (!outDir.exists()) outDir.mkdirs()
        val ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"))
        val slug = query.lowercase()
            .replace(Regex("[^a-z0-9\\u4e00-\\u9fa5]+"), "-")
            .trim('-')
            .take(36)
            .ifBlank { "export" }
        val file = File(outDir, "${ts}_${slug}.md")
        val safeBody = redact(rawContent)
        val md = buildString {
            appendLine("# AI Chat Memory Export: $query")
            appendLine()
            appendLine("- **Exported At**: ${LocalDateTime.now()}")
            appendLine("- **Source Filter**: $sourceFilter")
            appendLine("- **Privacy**: Automatically redacted via Chat Memory Pro")
            appendLine()
            appendLine("---")
            appendLine()
            appendLine("```text")
            appendLine(safeBody.trim())
            appendLine("```")
        }
        file.writeText(md, Charsets.UTF_8)
        return file
    }
}
