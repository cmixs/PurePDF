package com.purepdf.app.core

import android.content.Context
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Lazily initialises PdfBox once, on the IO dispatcher, the first time a tool runs. */
object PdfBoxInitializer {
    @Volatile
    private var initialized = false
    private val mutex = Mutex()

    suspend fun ensure(context: Context) {
        if (initialized) return
        mutex.withLock {
            if (initialized) return
            withContext(Dispatchers.IO) {
                PDFBoxResourceLoader.init(context.applicationContext)
            }
            initialized = true
        }
    }
}
