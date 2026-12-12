package com.leotyndale.chatmemory

import com.intellij.ide.BrowserUtil
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages
import com.intellij.ui.LicensingFacade

/**
 * Official JetBrains Marketplace Freemium licensing gate.
 * Free features remain 100% unrestricted; Pro features unlock via JetBrains Marketplace
 * subscription/trial (or local preview flag during development).
 */
object LicenseManager {
    // Official JetBrains Marketplace Freemium product code for plugin 36557.
    const val PRODUCT_CODE = "PCHATMEMORYAIHI"
    const val MARKETPLACE_URL = "https://plugins.jetbrains.com/plugin/36557-chat-memory-ai-history--mcp-"

    fun isProLicensed(): Boolean {
        if (System.getProperty("chatmemory.pro.preview") == "true" ||
            System.getenv("CHAT_MEMORY_PRO_PREVIEW") == "1"
        ) {
            return true
        }
        val facade = LicensingFacade.getInstance() ?: return false
        val stamp = facade.getConfirmationStamp(PRODUCT_CODE)
        return !stamp.isNullOrBlank()
    }

    fun requireProOrPrompt(project: Project?, featureName: String): Boolean {
        if (isProLicensed()) return true
        val choice = Messages.showYesNoDialog(
            project,
            """
            "$featureName" is a Chat Memory Pro feature.

            Pro includes ($3.90/mo or $39/yr Individual; $14.90/seat/mo or $149/seat/yr Organization, 14-day free trial):
            • Deep 50-result cross-IDE search & source filtering (Cursor / Antigravity / Codex / ChatGPT)
            • One-click secret-redacted Markdown knowledge export (incl. GCC PDPL preset)
            • Read-only MCP bridge config & local index health check
            • 100% local-first privacy (zero cloud upload)

            All core Free search & sync features remain free forever.
            Open JetBrains Marketplace to start a 14-day free trial?
            """.trimIndent(),
            "Upgrade to Chat Memory Pro",
            "Start 14-Day Trial",
            "Not Now",
            Messages.getInformationIcon()
        )
        if (choice == Messages.YES) {
            BrowserUtil.browse(MARKETPLACE_URL)
        }
        return false
    }
}
