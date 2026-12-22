package com.pdaa.crayon.common.strings

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class EmojiFreeStringsTest {

    private val emojiPattern = Regex(
        "[\\x{1F000}-\\x{1FAFF}\\x{2600}-\\x{27BF}\\x{2B50}\\x{2B55}\\x{FE0F}\\x{200D}]",
    )

    private val repoRoot = File("../..").canonicalFile

    private fun stringsFiles(): List<File> = repoRoot.walkTopDown()
        .onEnter { it.name != "build" && it.name != ".git" && it.name != ".gradle" }
        .filter { it.isFile && it.name == "strings.xml" && it.path.contains("src${File.separator}main") }
        .toList()

    @Test
    fun `when string resources are scanned, none should contain emoji`() {
        val offenders = stringsFiles().flatMap { file ->
            file.readLines().mapIndexedNotNull { index, line ->
                if (emojiPattern.containsMatchIn(line)) {
                    "${file.relativeTo(repoRoot)}:${index + 1}: ${line.trim()}"
                } else {
                    null
                }
            }
        }

        assertTrue("Strings with emoji:\n${offenders.joinToString("\n")}", offenders.isEmpty())
    }

    @Test
    fun `when the repository is scanned, string resource files should be found`() {
        assertTrue(stringsFiles().size >= 5)
    }
}
