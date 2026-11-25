package no.stormberry.sunapp.ui

import no.stormberry.sunapp.ui.components.LastUpdate
import no.stormberry.sunapp.widget.TestFiles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 2.0.0 is SunApp's last release (Marcos, 2026-11-17), and the footer says so in one short line,
 * in both editions. The new app that brings SunApp and MoonApp together is Twinlit, at
 * twinlit.stormberry.as (Marcos, 2026-11-17). The line names it and links to that address, gives
 * no date, and promises nothing about it beyond "sun and moon times and alarms in one app".
 * Marcos approved the wording on 2026-11-19.
 */
class LastUpdateNoticeTest {

    @Test fun theLineIsTheDraftWording() {
        assertEquals(
            "This is the last update of SunApp. Twinlit puts sun and moon times and alarms in one app:",
            LastUpdate.SENTENCE,
        )
        assertEquals("twinlit.stormberry.as", LastUpdate.ADDRESS)
        assertEquals(
            "This is the last update of SunApp. Twinlit puts sun and moon times and alarms in one app: " +
                "twinlit.stormberry.as",
            LastUpdate.LINE,
        )
    }

    @Test fun theAddressIsTwinlitsWebHome() {
        assertEquals("https://twinlit.stormberry.as", LastUpdate.URL)
        assertEquals(LastUpdate.URL, "https://" + LastUpdate.ADDRESS)
    }

    @Test fun theLinePromisesOnlySunAndMoonTimesAndAlarmsAndNoDate() {
        val line = LastUpdate.LINE
        assertTrue(line.contains("Twinlit puts sun and moon times and alarms in one app"))
        assertFalse("no year", Regex("""\b20\d\d\b""").containsMatchIn(line))
        for (word in listOf("January", "February", "March", "April", "May", "June", "July", "August",
            "September", "October", "November", "December", "soon", "spring", "summer", "autumn", "winter",
            "will", "theme", "feature", "widget", "more")) {
            assertFalse("the line names no time and no feature: $word", line.contains(word, ignoreCase = true))
        }
        // No store address and no package name: the web home is the only address.
        for (word in listOf("play.google", "zapstore.dev", "no.stormberry.twinlit", "http")) {
            assertFalse("the line carries no store link or package: $word", line.contains(word))
        }
        // The only old app it names is this one.
        val names = Regex("""\b[A-Z][a-z]+App\b""").findAll(line).map { it.value }.toSet()
        assertEquals(setOf("SunApp"), names)
    }

    @Test fun theLineFollowsTheHouseRulesOnDashes() {
        for (c in listOf(LastUpdate.SENTENCE, LastUpdate.LINE)) {
            assertFalse(c, c.contains('—'))
            assertFalse(c, c.contains("--"))
        }
    }

    @Test fun theFooterShowsTheLineAndTheLinkInEveryEdition() {
        val footer = TestFiles.require("${TestFiles.KOTLIN}/ui/components/Footer.kt").readText()
        assertTrue("Footer.kt shows the line", footer.contains("text = lastUpdateLine(open),"))
        val source = TestFiles.require("${TestFiles.KOTLIN}/ui/components/LastUpdate.kt").readText()
        val builder = source.substringAfter("internal fun lastUpdateLine(").substringBefore("\n}\n")
        assertTrue("it starts with the sentence", builder.contains("append(LastUpdate.SENTENCE)"))
        assertTrue(
            "then a space",
            builder.substringAfter("append(LastUpdate.SENTENCE)").trimStart().startsWith("append(\" \")"),
        )
        assertTrue(
            "then the address as a link to Twinlit",
            builder.contains("LastUpdate.URL") && builder.contains("append(LastUpdate.ADDRESS)"),
        )
        // That nothing can hide it behind an edition switch is ManifestTest's job (since B2).
    }
}
