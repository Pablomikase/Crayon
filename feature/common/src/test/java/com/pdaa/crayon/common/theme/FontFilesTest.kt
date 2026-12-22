package com.pdaa.crayon.common.theme

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class FontFilesTest {
    private val fontDir = File("src/main/res/font")

    @Test
    fun `every bundled font file is a real font and not a failed download`() {
        val fonts = fontDir.listFiles { file -> file.extension == "ttf" }.orEmpty()

        assertTrue("No font files found in $fontDir", fonts.isNotEmpty())
        fonts.forEach { font ->
            val header = font.inputStream().use { stream -> ByteArray(4).also { stream.read(it) } }
            assertTrue("${font.name} is not a TrueType font", header.isTrueTypeHeader())
        }
    }

    private fun ByteArray.isTrueTypeHeader(): Boolean =
        contentEquals(byteArrayOf(0x00, 0x01, 0x00, 0x00)) || contentEquals("true".toByteArray())
}
