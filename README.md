<p align="center">
  <a href="https://github.com/leotyndale/chat-memory-jetbrains/actions"><img src="https://img.shields.io/github/actions/workflow/status/leotyndale/chat-memory-jetbrains/release.yml?style=flat-square" alt="Build"></a>
  <img src="https://img.shields.io/badge/Android_Studio_%7C_IntelliJ-2024.2%2B-F97316?style=flat-square" alt="JetBrains Platform">
  <img src="https://img.shields.io/badge/license-MIT-10B981?style=flat-square" alt="MIT License">
  <a href="README_CN.md"><img src="https://img.shields.io/badge/docs-中文文档-6366F1?style=flat-square" alt="中文文档"></a>
  <a href="https://m8ven.ai/mcp/leotyndale-chat-memory-jetbrains-tv4kf4?s=readme"><img src="https://m8ven.ai/badge/mcp/leotyndale-chat-memory-jetbrains-tv4kf4?v=7f90feee6eaca738ef7976b7f6462c0b" alt="M8ven Score"></a>
</p>

# Chat Memory (JetBrains / Android Studio Plugin)

**Search and sync your Cursor, Antigravity, Codex, and ChatGPT history directly inside Android Studio & IntelliJ IDEA.**

Built by [leotyndale](https://plugins.jetbrains.com/vendor/5cabccf2-2c7c-4ea4-86e7-afdd99659b7e) (61,800+ JetBrains Marketplace downloads across 6 Android/Kotlin developer plugins), powered by [`chat-memory-mcp`](https://github.com/leotyndale/chat-memory-mcp).

> **MIT Open-Source Core vs. Production & Enterprise Sanitization Kit**
> - **MIT Open-Source Core (This Plugin)**: Local-first ToolWindow search, `Ctrl+Alt+M` quick lookup, and 1-click sync—free forever.
> - **Production & Enterprise Sanitization Kit**: Need scheduled lock-free IDE backups, 40+ deterministic secret/PII redaction rules for safe bug-report exports, and an OpenSSF SAFE-MCP audit checklist? Explore the [Local-First AI Coding Privacy & Sanitization Kit](https://tools.imuxuan.com/chat-memory/?utm_source=github&utm_medium=readme&utm_campaign=chat-memory-jetbrains).
> - **B2B 72h Async Architecture & SAFE-MCP Audit**: Need an independent written architecture review covering AI Coding secret-leak gates, on-device inference, or mobile/cross-platform bottlenecks (non-compete teams only)? See [me.imuxuan.com/audit](https://me.imuxuan.com/audit/).

---

## Features

- **Side ToolWindow (`Chat Memory`)**: Instant Chinese & English BM25 full-text search and 1-click `Sync`.
- **Quick Action (`Ctrl+Alt+M` / `Tools → Search AI Chat Memory...`)**: Search historical solutions without leaving Android Studio or IntelliJ.
- **Zero Cloud Upload**: Calls the local Rust `chat-memory-mcp` binary (`SQLite FTS5` + `jieba-rs`).

## Related Free Local-First Developer Tools

- [Imuxuan DevTools (`tools.imuxuan.com`)](https://tools.imuxuan.com/) — Privacy-first browser-only calculators:
  - [DeepSeek-R1 & V3 VRAM Calculator](https://tools.imuxuan.com/deepseek-vram-calculator/) & [Open-Weight LLM VRAM Hub](https://tools.imuxuan.com/vram-calculator/) (KV cache math + `vLLM`/`llama.cpp`/`Ollama` CLI flags)
  - [AI Token Counter & API Cost Calculator](https://tools.imuxuan.com/ai-token-calculator/)
  - [Android DP / SP / PX Converter](https://tools.imuxuan.com/android-dp-converter/) & [AWS VPC CIDR Calculator](https://tools.imuxuan.com/aws-vpc-cidr-calculator/)

## Build Locally

```bash
gradle buildPlugin
```

Or download the ready-to-install `.zip` from [Releases](https://github.com/leotyndale/chat-memory-jetbrains/releases) (`Settings → Plugins → ⚙️ → Install Plugin from Disk...`).

## License

MIT © [leotyndale](https://github.com/leotyndale)
