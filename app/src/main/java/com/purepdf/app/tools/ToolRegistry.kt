package com.purepdf.app.tools

import com.purepdf.app.tools.merge.MergeTool

object ToolRegistry {
    val tools: List<PdfTool> = listOf(
        MergeTool,
    )

    fun find(id: String): PdfTool? = tools.firstOrNull { it.id == id }
}
