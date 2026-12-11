package com.leotyndale.chatmemory

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.ComboBox
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.components.JBCheckBox
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.components.JBTextField
import com.intellij.ui.content.ContentFactory
import java.awt.BorderLayout
import java.awt.FlowLayout
import java.io.File
import javax.swing.JButton
import javax.swing.JPanel
import javax.swing.JTextArea

class ChatMemoryToolWindowFactory : ToolWindowFactory {
    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val root = JPanel(BorderLayout(8, 8))
        val header = JPanel(BorderLayout(6, 6))
        val topBar = JPanel(BorderLayout(6, 6))
        val proBar = JPanel(FlowLayout(FlowLayout.LEFT, 6, 2))

        val queryField = JBTextField()
        val btnBar = JPanel(FlowLayout(FlowLayout.RIGHT, 4, 0))
        val searchBtn = JButton("Search")
        val syncBtn = JButton("Sync")

        val sourceBox = ComboBox(arrayOf("All Sources", "cursor", "antigravity", "codex", "chatgpt"))
        val deepCheck = JBCheckBox("Deep Search (50 · Pro)", false)
        val exportBtn = JButton("Export .md (Pro)")
        val mcpBtn = JButton("MCP Bridge (Pro)")

        var lastQuery = ""
        var lastOutput = ""

        val outputArea = JTextArea().apply {
            isEditable = false
            lineWrap = true
            wrapStyleWord = true
            text = "Enter keywords above to search Cursor, Antigravity, Codex & ChatGPT history via chat-memory-mcp.\n\n" +
                "Free: BM25 full-text search (top 15) + 1-click Sync.\n" +
                "Pro: Deep 50-result search, source filtering, secret-redacted Markdown export & read-only MCP bridge."
        }

        fun runAsync(vararg args: String) {
            outputArea.text = "Running chat-memory-mcp ${args.joinToString(" ")}..."
            ApplicationManager.getApplication().executeOnPooledThread {
                val out = try {
                    ChatMemoryCli.run(*args)
                } catch (ex: Exception) {
                    "Error: ${ex.message}\nInstall CLI: https://github.com/leotyndale/chat-memory-mcp/releases"
                }
                ApplicationManager.getApplication().invokeLater {
                    lastOutput = out
                    outputArea.text = out.ifBlank { "Done (no output)." }
                    outputArea.caretPosition = 0
                }
            }
        }

        searchBtn.addActionListener {
            val q = queryField.text.trim()
            if (q.isEmpty()) return@addActionListener
            val source = sourceBox.selectedItem as? String ?: "All Sources"
            val wantsPro = deepCheck.isSelected || source != "All Sources"
            if (wantsPro && !LicenseManager.requireProOrPrompt(project, "Deep Search & Source Filter")) {
                deepCheck.isSelected = false
                sourceBox.selectedIndex = 0
                return@addActionListener
            }
            lastQuery = q
            val limit = if (deepCheck.isSelected) "50" else "15"
            val cmd = mutableListOf("search", q, "--limit", limit)
            if (source != "All Sources") {
                cmd.add("--source")
                cmd.add(source)
            }
            runAsync(*cmd.toTypedArray())
        }

        exportBtn.addActionListener {
            if (!LicenseManager.requireProOrPrompt(project, "Redacted Markdown Knowledge Export")) {
                return@addActionListener
            }
            if (lastOutput.isBlank()) {
                Messages.showInfoMessage(project, "Run a search first before exporting.", "Chat Memory Pro")
                return@addActionListener
            }
            val baseDir = project.basePath?.let { File(it) } ?: File(System.getProperty("user.home"))
            val source = sourceBox.selectedItem as? String ?: "All Sources"
            val exported = RedactedMarkdownExporter.exportToFile(baseDir, lastQuery.ifBlank { "search" }, source, lastOutput)
            Messages.showInfoMessage(
                project,
                "Exported secret-redacted Markdown note to:\n${exported.absolutePath}",
                "Chat Memory Pro Export"
            )
        }

        queryField.addActionListener { searchBtn.doClick() }
        syncBtn.addActionListener { runAsync("sync") }
        mcpBtn.addActionListener { McpBridgeService.copyReadOnlyMcpConfig(project) }

        btnBar.add(searchBtn)
        btnBar.add(syncBtn)
        topBar.add(queryField, BorderLayout.CENTER)
        topBar.add(btnBar, BorderLayout.EAST)

        proBar.add(sourceBox)
        proBar.add(deepCheck)
        proBar.add(exportBtn)
        proBar.add(mcpBtn)

        header.add(topBar, BorderLayout.NORTH)
        header.add(proBar, BorderLayout.SOUTH)

        root.add(header, BorderLayout.NORTH)
        root.add(JBScrollPane(outputArea), BorderLayout.CENTER)

        val content = ContentFactory.getInstance().createContent(root, "", false)
        toolWindow.contentManager.addContent(content)
    }
}
