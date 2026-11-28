<p align="center">
  <a href="https://github.com/leotyndale/chat-memory-jetbrains/actions"><img src="https://img.shields.io/github/actions/workflow/status/leotyndale/chat-memory-jetbrains/release.yml?style=flat-square" alt="Build"></a>
  <img src="https://img.shields.io/badge/Android_Studio_%7C_IntelliJ-2024.2%2B-F97316?style=flat-square" alt="JetBrains Platform">
  <img src="https://img.shields.io/badge/license-MIT-10B981?style=flat-square" alt="MIT License">
  <a href="README_CN.md"><img src="https://img.shields.io/badge/docs-中文文档-6366F1?style=flat-square" alt="中文文档"></a>
</p>

# Chat Memory (JetBrains / Android Studio Plugin)

**Search and sync your Cursor, Antigravity, Codex, and ChatGPT history directly inside Android Studio & IntelliJ IDEA.**

Built by [leotyndale](https://plugins.jetbrains.com/vendor/5cabccf2-2c7c-4ea4-86e7-afdd99659b7e) (61,584+ JetBrains Marketplace downloads across 5 Android/Kotlin developer plugins), powered by [`chat-memory-mcp`](https://github.com/leotyndale/chat-memory-mcp).

---

## Features

- **Side ToolWindow (`Chat Memory`)**: Instant Chinese & English BM25 full-text search and 1-click `Sync`.
- **Quick Action (`Ctrl+Alt+M` / `Tools → Search AI Chat Memory...`)**: Search historical solutions without leaving Android Studio or IntelliJ.
- **Zero Cloud Upload**: Calls the local Rust `chat-memory-mcp` binary (`SQLite FTS5` + `jieba-rs`).

## Build Locally

```bash
gradle buildPlugin
```

Or download the ready-to-install `.zip` from [Releases](https://github.com/leotyndale/chat-memory-jetbrains/releases) (`Settings → Plugins → ⚙️ → Install Plugin from Disk...`).

## License

MIT © [leotyndale](https://github.com/leotyndale)
