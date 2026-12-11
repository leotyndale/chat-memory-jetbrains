# Chat Memory Pro — JetBrains Marketplace 收费上线清单（含 GCC PDPL 企业合规档）

`v1.0.1` 已实现官方 `LicensingFacade` 鉴权（`PCHATMEMORYAIHI`）、异步只读 MCP 桥接（`McpBridgeService.kt`），并在 `RedactedMarkdownExporter.kt` 中升级内置 **GCC Sovereign PDPL** 本地脱敏预设（沙特 National ID/Iqama Luhn 校验、阿联酋 Emirates ID、GCC 六国 IBAN ISO 7064 Mod-97 校验、沙特 ZATCA 15 位税号、海湾手机号与离线 SHA-256 审计印章）。

## 推荐定价（Freemium + Organization Compliance）
- **Community（永久免费）**：单 IDE 本地检索、基础历史浏览
- **Individual Pro**：**\$3.90 / 月** 或 **\$35.00 / 年**（14 天免费试用）
- **Organization / Sovereign Compliance**：**\$14.90 / 席位 / 月** 或 **\$149.00 / 席位 / 年**（面向沙特 KSA PDPL / NCA、阿联酋 DIFC / ADGM 研发与金融科技团队，提供官方商业 VAT 发票）
- **税务与收单**：由 JetBrains Marketplace 作为官方 Merchant of Record 代扣全球 VAT/销售税并直接美元结汇，个人零税务摩擦。

## Marketplace 英文上架补充文案与 Tags（直接复制）
- **Tags**: `KSA PDPL`, `UAE DIFC`, `PII Redaction`, `Sovereign Local MCP`, `AI History`, `Zero Cloud`
- **Compliance Positioning**:
  > **Built for Regulated Engineering Teams (KSA PDPL · UAE DIFC · EU AI Act):** Zero-socket local SQLite FTS5 indexing with deterministic in-memory PII sanitization before anything touches disk or Git—covering API keys, Saudi National ID / Iqama (Luhn-verified), UAE Emirates ID, GCC IBANs (ISO 7064 Mod-97), and ZATCA VAT numbers, stamped with an offline SHA-256 audit header.

## 本人仅需操作的 3 步
1. 登录 [JetBrains Marketplace Vendor Portal](https://plugins.jetbrains.com/vendor/5cabccf2-2c7c-4ea4-86e7-afdd99659b7e) → **Sales & Payouts**，绑定个人收款银行账户并完成税务表格（W-8BEN）。
2. 进入 `Chat Memory (AI History & MCP)` 插件设置 → **Pricing** → 开启 **Freemium**，填入个人档（\$3.90/mo，\$35/yr）与组织合规档（\$14.90/mo，\$149/yr），核对 **Product Code** 与 `LicenseManager.kt` 一致。
3. 提交变更并打 `v1.0.1` tag 走 GitHub Actions 自动构建发版（或本机安装 Gradle 后运行 `gradle clean buildPlugin` 生成新包并手动上传），顺手在其余 5 款插件详情页底部加上 `https://tools.imuxuan.com` 工具站入口。
