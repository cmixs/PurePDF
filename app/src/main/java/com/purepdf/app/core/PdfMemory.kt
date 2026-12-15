package com.purepdf.app.core

import android.content.Context
import com.tom_roush.pdfbox.io.MemoryUsageSetting

/** Every PDF load/merge must use temp-file-only buffering to avoid OOM. */
fun tempFileOnlyMemory(context: Context): MemoryUsageSetting =
    MemoryUsageSetting.setupTempFileOnly().setTempDir(context.cacheDir)
