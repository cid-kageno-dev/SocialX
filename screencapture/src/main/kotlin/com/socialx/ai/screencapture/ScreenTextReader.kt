package com.socialx.ai.screencapture

/** Pixel position is needed to tell sender and quoted replies apart. */
data class TextBlock(val text: String, val left: Int, val top: Int, val right: Int, val bottom: Int)

/** Engine intentionally undecided until the OCR gate passes. */
interface ScreenTextReader {
    suspend fun read(image: ByteArray): List<TextBlock>
}
