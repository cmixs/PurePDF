package com.purepdf.app.tools.split

/** Parses page specs such as "1-3, 5, 8-" into 0-based page indices (order kept). */
object PageRanges {

    /** @return 0-based indices, or null if [spec] is blank/invalid or out of 1..[pageCount]. */
    fun parse(spec: String, pageCount: Int): List<Int>? {
        if (spec.isBlank() || pageCount <= 0) return null
        val result = mutableListOf<Int>()
        val parts = spec.replace('，', ',').replace('、', ',').replace('－', '-').replace('–', '-')
            .split(',').map { it.trim() }
        for (part in parts) {
            if (part.isEmpty()) return null
            val bounds = part.split('-').map { it.trim() }
            val range = when (bounds.size) {
                1 -> bounds[0].toIntOrNull()?.let { it..it }
                2 -> {
                    val start = if (bounds[0].isEmpty()) 1 else bounds[0].toIntOrNull()
                    val end = if (bounds[1].isEmpty()) pageCount else bounds[1].toIntOrNull()
                    if (start == null || end == null) null else start..end
                }
                else -> null
            } ?: return null
            if (range.isEmpty() || range.first < 1 || range.last > pageCount) return null
            range.forEach { result += it - 1 }
        }
        return result
    }
}
