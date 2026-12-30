package io.github.fugeekies.trombine

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Test
import org.w3c.dom.Element

/** The same texts, with the same placeholders, in the five languages. */
class TranslationTest {
    private fun read(folder: String): Map<String, List<String>> {
        val root = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File("src/main/res/$folder/strings.xml")).documentElement
        return (0 until root.childNodes.length).mapNotNull { root.childNodes.item(it) as? Element }
            .filter { it.getAttribute("translatable") != "false" }
            .associate { it.getAttribute("name") to PLACEHOLDER.findAll(it.textContent).map(MatchResult::value).distinct().sorted().toList() }
    }

    @Test fun `every language has every text`() {
        val french = read("values-fr")
        for (folder in listOf("values", "values-de", "values-it", "values-es")) {
            val other = read(folder)
            assertEquals(folder, french.keys, other.keys)
            french.keys.filter { it != "birthday_date_first" }.forEach { assertEquals("$folder/$it", french[it], other[it]) }
        }
    }

    private companion object {
        val PLACEHOLDER = Regex("""%(\d+\$)?0?\d*[sd]""")
    }
}
