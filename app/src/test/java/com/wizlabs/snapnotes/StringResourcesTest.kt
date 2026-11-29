package com.wizlabs.snapnotes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Every app language has every string key, plurals, and the same %n$ placeholders as English. */
class StringResourcesTest {
    private val res = listOf(File("src/main/res"), File("app/src/main/res")).first { it.exists() }
    private val locales = listOf("hi", "es", "pt-rBR", "in", "ar", "ru", "tr", "vi", "fr", "de", "bn")

    private fun strings(dir: String): Map<String, String> {
        val text = File(res, "$dir/strings.xml").readText(Charsets.UTF_8)
        return Regex("""<string name="([^"]+)">(.*?)</string>""", RegexOption.DOT_MATCHES_ALL).findAll(text).associate { it.groupValues[1] to it.groupValues[2] }
    }
    private fun placeholders(s: String) = Regex("""%\d\$[sd]""").findAll(s).map { it.value }.sorted().toList()

    @Test fun englishHasStrings() = assertTrue(strings("values").size > 100)

    @Test fun everyLocaleHasEveryKey() {
        val en = strings("values")
        for (l in locales) {
            val t = strings("values-$l")
            val missing = en.keys - t.keys
            assertTrue("$l missing $missing", missing.isEmpty())
        }
    }

    @Test fun placeholdersMatchEnglish() {
        val en = strings("values")
        for (l in locales) {
            val t = strings("values-$l")
            for ((k, v) in en) assertEquals("$l/$k", placeholders(v), placeholders(t.getValue(k)))
        }
    }

    @Test fun pluralsExistEverywhere() {
        for (l in listOf("values") + locales.map { "values-$it" }) {
            val text = File(res, "$l/strings.xml").readText(Charsets.UTF_8)
            assertTrue("$l plurals", text.contains("""<plurals name="ago_years">"""))
        }
    }

    @Test fun noBlankTranslations() {
        for (l in locales) strings("values-$l").forEach { (k, v) -> assertTrue("$l/$k", v.isNotBlank()) }
    }

    @Test fun resourceConfigurationsMatchLocales() {
        val gradle = File(res, "../../../build.gradle.kts").readText()
        for (l in listOf("en") + locales) assertTrue("gradle $l", gradle.contains("\"$l\""))
    }
}
