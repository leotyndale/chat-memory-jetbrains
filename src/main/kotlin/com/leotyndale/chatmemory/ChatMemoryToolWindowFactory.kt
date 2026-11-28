package com.leotyndale.chatmemory

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.components.JBTextField
import com.intellij.ui.content.ContentFactory
import java.awt.BorderLayout
import java.awt.FlowLayout
import javax.swing.JButton
import javax.swing.JPanel
import javax.swing.JTextArea

class ChatMemoryToolWindowFactory : ToolWindowFactory {
    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val root = JPanel(BorderLayout(8, 8))
        val topBar = JPanel(BorderLayout(6, 6))
        val queryField = JBTextField()
        val btnBar = JPanel(FlowLayout(FlowLayout.RIGHT, 4, 0))
        val searchBtn = JButton("Search")
        val syncBtn = JButton("Sync")

        val outputArea = JTextArea().apply {
            isEditable = false
            lineWrap = true
            wrapStyleWord = true
            text = "Enter keywords above to search Cursor, Antigravity, Codex & ChatGPT history via chat-memory-mcp."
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
                    outputArea.text = out.ifBlank { "Done (no output)." }
                    outputArea.caretPosition = 0
                }
            }
        }

        searchBtn.addActionListener {
            val q = queryField.text.trim()
            if (q.isNotEmpty()) runAsync("search", q, "--limit", "15")
        }
        queryField.addActionListener { searchBtn.doClick() }
        syncBtn.addActionListener { runAsync("sync") }

        btnBar.add(searchBtn)
        btnBar.add(syncBtn)
        topBar.add(queryField, BorderLayout.CENTER)
        topBar.add(btnBar, BorderLayout.EAST)

        root.add(topBar, BorderLayout.NORTH)
        root.add(JBScrollPane(outputArea), BorderLayout.CENTER)

        val content = ContentFactory.getInstance().createContent(root, "", false)
        toolWindow.contentManager.addContent(content)
    }
}
