package com.purepdf.app.tools

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector

/** Plug-in contract: each tool lives in its own file and is registered in [ToolRegistry]. */
interface PdfTool {
    val id: String
    @get:StringRes val titleRes: Int
    @get:StringRes val descriptionRes: Int
    val icon: ImageVector

    @Composable
    fun Screen(onBack: () -> Unit)
}
