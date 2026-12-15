package com.purepdf.app.tools.split

import android.content.Context
import android.net.Uri
import com.purepdf.app.core.PdfBoxInitializer
import com.purepdf.app.core.tempFileOnlyMemory
import com.tom_roush.pdfbox.pdmodel.PDDocument
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

object PdfSplitter {

    private fun copyToTemp(context: Context, uri: Uri): File {
        val temp = File.createTempFile("split_", ".pdf", context.cacheDir)
        try {
            (context.contentResolver.openInputStream(uri) ?: throw IOException("Cannot open $uri"))
                .use { input -> temp.outputStream().use { input.copyTo(it) } }
        } catch (e: Exception) {
            temp.delete()
            throw e
        }
        return temp
    }

    suspend fun pageCount(context: Context, input: Uri): Int = withContext(Dispatchers.IO) {
        PdfBoxInitializer.ensure(context)
        val temp = copyToTemp(context, input)
        try {
            PDDocument.load(temp, tempFileOnlyMemory(context)).use { it.numberOfPages }
        } finally {
            temp.delete()
        }
    }

    /** Extracts the 0-based [pageIndices] of [input] into a new PDF written to [output]. */
    suspend fun extract(context: Context, input: Uri, pageIndices: List<Int>, output: Uri) =
        withContext(Dispatchers.IO) {
            PdfBoxInitializer.ensure(context)
            val temp = copyToTemp(context, input)
            try {
                PDDocument.load(temp, tempFileOnlyMemory(context)).use { source ->
                    PDDocument(tempFileOnlyMemory(context)).use { target ->
                        pageIndices.forEach { target.importPage(source.getPage(it)) }
                        (context.contentResolver.openOutputStream(output, "w")
                            ?: throw IOException("Cannot write $output")).use { target.save(it) }
                    }
                }
            } finally {
                temp.delete()
            }
        }
}
