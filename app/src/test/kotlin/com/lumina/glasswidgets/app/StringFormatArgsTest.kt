package com.lumina.glasswidgets.app

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

/**
 * A format string that wants more arguments than the call passes throws MissingFormatArgumentException on screen,
 * and lint does not check Compose's stringResource. Only calls naming R.string.x directly are checked.
 */
class StringFormatArgsTest {

    @Test
    fun `every call passes the arguments its string needs`() {
        val spec = Regex("""%(?:(\d+)\$)?[-#+ 0,(]*\d*(?:\.\d+)?[a-zA-Z]""")
        val needed = File("src/main/res").walk().filter { it.name.startsWith("strings") }.flatMap { file ->
            Regex("""<string name="(\w+)"[^>]*>(.*?)</string>""").findAll(file.readText()).map { m ->
                val specs = spec.findAll(m.groupValues[2].replace("%%", "")).toList()
                val highest = specs.mapNotNull { it.groupValues[1].toIntOrNull() }.maxOrNull()
                m.groupValues[1] to (highest ?: specs.size)
            }
        }.toMap()

        val call = Regex("""\b(?:stringResource|getString)\(\s*R\.string\.(\w+)""")
        val short = File("src/main/kotlin").walk().filter { it.extension == "kt" }.flatMap { file ->
            val code = file.readText()
            call.findAll(code).mapNotNull { m ->
                val id = m.groupValues[1]
                val given = argumentsAfter(code, m.range.last + 1)
                if (given < (needed[id] ?: 0)) "${file.name}: $id needs ${needed[id]}, gets $given" else null
            }
        }.toList()

        assertEquals(emptyList<String>(), short)
    }

    /** Top-level commas from [start] up to the call's closing bracket. */
    private fun argumentsAfter(code: String, start: Int): Int {
        var depth = 0
        var count = 0
        for (c in code.substring(start)) when (c) {
            '(', '[', '{' -> depth++
            ')', ']', '}' -> if (depth-- == 0) return count
            ',' -> if (depth == 0) count++
        }
        return count
    }
}
