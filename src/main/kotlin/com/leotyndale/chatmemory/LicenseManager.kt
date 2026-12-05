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
    // Replace with the exact product code assigned by JetBrains Marketplace when Paid/Freemium SKU is enabled.
    const val PRODUCT_CODE = "PCHATMEMORY"
    const val MARKETPLACE_URL = "https://plugins.jetbrains.com/vendor/5cabccf2-2c7c-4ea4-86e7-afdd99659b7e"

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

            Pro includes ($2.90/mo or $24/yr, 14-day free trial):
            • Deep 50-result cross-IDE search & source filtering (Cursor / Antigravity / Codex / ChatGPT)
            • One-click secret-redacted Markdown knowledge export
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
