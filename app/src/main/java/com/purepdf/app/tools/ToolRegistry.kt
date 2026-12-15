package com.purepdf.app.tools

import com.purepdf.app.tools.merge.MergeTool
import com.purepdf.app.tools.split.SplitTool

object ToolRegistry {
    val tools: List<PdfTool> = listOf(
        MergeTool,
        SplitTool,
    )

    fun find(id: String): PdfTool? = tools.firstOrNull { it.id == id }
}
