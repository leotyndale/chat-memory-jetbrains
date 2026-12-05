# Chat Memory Pro — JetBrains Marketplace 收费上线清单（3 分钟激活）

`v0.2.0` 已完整实现官方 `LicensingFacade` 鉴权与两大 Pro 增量能力（免费功能 100% 不砍），打包产物位于 `build/distributions/chat-memory-jetbrains-0.2.0.zip`。

## 推荐定价（Freemium）
- **个人月付**：\$2.90 / 月（14 天免费试用）
- **个人年付**：\$24.00 / 年（14 天免费试用）
- **税务与收单**：由 JetBrains Marketplace 作为官方 Merchant of Record 代扣全球 VAT/销售税并直接美元结汇，个人零税务摩擦。

## 本人仅需操作的 3 步（系统无法代办 KYC/银行卡）
1. 登录 [JetBrains Marketplace Vendor Portal](https://plugins.jetbrains.com/vendor/5cabccf2-2c7c-4ea4-86e7-afdd99659b7e) → **Sales & Payouts**，绑定个人收款银行账户并完成税务表格（W-8BEN）。
2. 进入 `Chat Memory (AI History & MCP)` 插件设置 → **Pricing** → 开启 **Freemium**，填入定价（\$2.90/mo，\$24/yr，14-day trial），记录系统分配的 **Product Code**（若与代码默认 `PCHATMEMORY` 不同，改一行 `LicenseManager.kt` 重新构建即可）。
3. 上传 `build/distributions/chat-memory-jetbrains-0.2.0.zip`（或打 tag `v0.2.0` 走 GitHub Actions 自动发版），顺手在其余 5 款插件详情页底部加上 `https://tools.imuxuan.com` 工具站入口。
