package com.purepdf.app.tools.merge

import android.content.Context
import android.net.Uri
import com.purepdf.app.core.PdfBoxInitializer
import com.purepdf.app.core.tempFileOnlyMemory
import com.tom_roush.pdfbox.multipdf.PDFMergerUtility
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

object PdfMerger {

    /** Merges [inputs] in order and writes the result to the SAF [output] Uri. */
    suspend fun merge(context: Context, inputs: List<Uri>, output: Uri) =
        withContext(Dispatchers.IO) {
            PdfBoxInitializer.ensure(context)
            val resolver = context.contentResolver
            val tempFiles = mutableListOf<File>()
            try {
                val merger = PDFMergerUtility()
                inputs.forEachIndexed { index, uri ->
                    val temp = File.createTempFile("merge_${index}_", ".pdf", context.cacheDir)
                    tempFiles += temp
                    (resolver.openInputStream(uri) ?: throw IOException("Cannot open $uri")).use { input ->
                        temp.outputStream().use { out -> input.copyTo(out) }
                    }
                    merger.addSource(temp)
                }
                (resolver.openOutputStream(output, "w") ?: throw IOException("Cannot write $output")).use { out ->
                    merger.destinationStream = out
                    merger.mergeDocuments(tempFileOnlyMemory(context))
                }
            } finally {
                tempFiles.forEach { it.delete() }
            }
        }
}
