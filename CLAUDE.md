# PurePDF — 開發指引

完全離線的 Android PDF 工具箱（`com.purepdf.app`，minSdk 26 / target 35）。

## 架構
- Kotlin + Jetpack Compose + Material 3；PDF 引擎 pdfbox-android；檔案一律走 SAF。
- 外掛式：`tools/PdfTool` 介面，每個工具獨立成檔（`tools/<name>/`），註冊於 `tools/ToolRegistry`。
- 工具畫面一律套用 `ui/components/ToolScreenScaffold`；首頁 `ui/home/HomeScreen`。
- `core/`：`PdfBoxInitializer`（延遲初始化，IO 執行一次）、`tempFileOnlyMemory()`。

## Material 3 規範
- enableEdgeToEdge + 正確處理 Insets；Dynamic Color + 深淺色。
- 禁止寫死色碼，只用 `MaterialTheme.colorScheme` / `typography`（靜態色盤僅限 `Color.kt`）。

## 輕量化紅線
- 禁用 material-icons-extended、Hilt、RxJava；圖示用 icons-core 或 `PureIcons`。
- 載入/合併 PDF 必傳 `MemoryUsageSetting.setupTempFileOnly()`。
- 串流與 PDDocument 用 `.use {}`；暫存檔於 `finally` 刪除。

## 已實作工具
- 合併 PDF（`MergeTool`）
- 分割 PDF（`SplitTool`）：選 1 個 PDF，輸入頁碼範圍（如 `1-3, 5`，解析於 `PageRanges`），以 `PdfSplitter` 擷取成新 PDF

**每次新增功能，必須同步更新本檔的「已實作工具」與相關章節。**
