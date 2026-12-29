package com.danielsapps.airmile1337.util

import android.graphics.Paint

object PdfReportBuilder {

    /**
     * Wraps text across multiple lines to fit within [maxWidthPt] without truncating characters.
     */
    fun wrapTextToWidth(
        text: String,
        paint: Paint,
        maxWidthPt: Float,
        fallbackMaxCharsPerLine: Int = 30
    ): List<String> {
        val clean = text.trim()
        if (clean.isEmpty()) return listOf("")
        val measuredTotal = paint.measureText(clean)
        val usePaintMeasure = measuredTotal > 0f && paint.measureText("M") > 2f
        val safeFallbackChars = fallbackMaxCharsPerLine.coerceAtLeast(4)

        fun fits(candidate: String): Boolean {
            return if (usePaintMeasure) {
                paint.measureText(candidate) <= maxWidthPt && candidate.length <= safeFallbackChars
            } else {
                candidate.length <= safeFallbackChars
            }
        }

        if (fits(clean) && !clean.contains('\n')) return listOf(clean)

        val result = mutableListOf<String>()
        val paragraphs = clean.split('\n')
        for (para in paragraphs) {
            val trimmedPara = para.trim()
            if (trimmedPara.isEmpty()) {
                result.add("")
                continue
            }
            var currentLine = ""
            var start = 0
            val len = trimmedPara.length
            while (start < len) {
                while (start < len && trimmedPara[start].isWhitespace()) {
                    start++
                }
                if (start >= len) break
                var end = start
                while (end < len && !trimmedPara[end].isWhitespace()) {
                    end++
                }
                val w = trimmedPara.substring(start, end)
                start = end

                val candidate = if (currentLine.isEmpty()) w else "$currentLine $w"
                if (fits(candidate)) {
                    currentLine = candidate
                } else {
                    if (currentLine.isNotEmpty()) {
                        result.add(currentLine)
                    }
                    if (fits(w)) {
                        currentLine = w
                    } else {
                        var rem = w
                        while (rem.isNotEmpty()) {
                            var take = rem.length
                            while (take > 0 && !fits(rem.substring(0, take))) {
                                take--
                            }
                            if (take == 0) take = 1
                            result.add(rem.substring(0, take))
                            rem = rem.substring(take)
                        }
                        currentLine = ""
                    }
                }
            }
            if (currentLine.isNotEmpty()) {
                result.add(currentLine)
            }
        }
        return if (result.isEmpty()) listOf("") else result
    }
}
