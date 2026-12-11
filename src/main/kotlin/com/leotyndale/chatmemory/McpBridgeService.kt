package com.leotyndale.chatmemory

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection

/**
 * Pro-gated helper that verifies the local chat-memory-mcp index off the EDT
 * and copies a read-only stdio MCP server snippet to the system clipboard.
 */
object McpBridgeService {
    fun copyReadOnlyMcpConfig(project: Project?) {
        if (!LicenseManager.requireProOrPrompt(project, "Read-Only MCP Bridge")) return
        ApplicationManager.getApplication().executeOnPooledThread {
            try {
                val status = ChatMemoryCli.run("stats")
                val snippet = """
                    {
                      "mcpServers": {
                        "chat-memory": {
                          "command": "chat-memory-mcp",
                          "args": ["serve", "--no-sync"]
                        }
                      }
                    }
                """.trimIndent()
                ApplicationManager.getApplication().invokeLater {
                    Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(snippet), null)
                    Messages.showInfoMessage(
                        project,
                        "Read-only MCP config copied to clipboard.\n\nLocal index status:\n$status",
                        "Chat Memory Pro — MCP Bridge"
                    )
                }
            } catch (ex: Exception) {
                ApplicationManager.getApplication().invokeLater {
                    Messages.showErrorDialog(
                        project,
                        "Failed to verify chat-memory-mcp: ${ex.message}\n\nInstall binary from: https://github.com/leotyndale/chat-memory-mcp/releases",
                        "Chat Memory Pro — MCP Bridge"
                    )
                }
            }
        }
    }
}
