package com.leotyndale.chatmemory

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.ui.Messages
import java.io.BufferedReader
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets

object ChatMemoryCli {
    fun run(vararg args: String): String {
        val cmd = listOf("chat-memory-mcp") + args.toList()
        val proc = ProcessBuilder(cmd)
            .redirectErrorStream(true)
            .start()
        val output = BufferedReader(InputStreamReader(proc.inputStream, StandardCharsets.UTF_8))
            .readText()
        val exit = proc.waitFor()
        if (exit != 0) {
            throw RuntimeException(output.ifBlank { "Exit code $exit" })
        }
        return output
    }
}

class SearchChatMemoryAction : AnAction() {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project
        val query = Messages.showInputDialog(
            project,
            "Enter search keywords (Chinese or English):",
            "Search AI Chat Memory",
            Messages.getQuestionIcon()
        )?.trim()

        if (query.isNullOrEmpty()) return

        ApplicationManager.getApplication().executeOnPooledThread {
            val resultText = try {
                ChatMemoryCli.run("search", query, "--limit", "10")
            } catch (ex: Exception) {
                "Failed to run chat-memory-mcp: ${ex.message}\n\nInstall binary from: https://github.com/leotyndale/chat-memory-mcp/releases"
            }
            ApplicationManager.getApplication().invokeLater {
                Messages.showInfoMessage(project, resultText.take(2500), "Chat Memory Results")
            }
        }
    }
}
