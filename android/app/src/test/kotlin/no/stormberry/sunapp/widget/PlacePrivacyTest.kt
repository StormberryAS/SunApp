package no.stormberry.sunapp.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.math.abs

/**
 * The privacy rule of the 1.1.9 widget work, as a test: examples, tests, previews and strings use
 * catalogue cities (WidgetTestPlaces) and nothing else.
 *
 * It is an ALLOWLIST, so it holds no private value: every decimal literal with two or more
 * fraction digits between -180 and 180 in the files this work adds must be a coordinate of
 * [WidgetTestPlaces] or a number listed in [NOT_COORDINATES]. The files it only changes (an import,
 * a call) already held numbers of their own; for each of those the test pins how many unknown
 * literals it holds, so a new one fails the test without the old values being copied here.
 * The private values themselves are never written into the repository, so this test cannot name
 * them; each commit's changes and message are checked against them separately, before the commit.
 */
class PlacePrivacyTest {

    /** Numbers in the new files that are not coordinates, each with what it is. */
    private val NOT_COORDINATES = mapOf(
        -0.833 to "the sunrise and sunset altitude in degrees",
        35.216 to "Longyearbyen's noon altitude on 21 June 2026 (degrees)",
        11.661 to "Longyearbyen's nadir altitude on 21 June 2026 (degrees)",
        0.001 to "a test tolerance",
        0.0001 to "a test tolerance",
        0.01 to "a test tolerance",
        1.15 to "LargeLayout.scaleFor(1.3)",
        1.25 to "LargeLayout.scaleFor(1.5)",
        0.36 to "WidgetFit.LABEL_SHARE",
        0.32 to "WidgetFit.VALUE_SHARE",
        0.42 to "WidgetFit.WIDE_LEFT",
        0.25 to "TextFit.STEP",
        0.45 to "WidgetFit.DATE_SHARE",
        0.04045 to "the sRGB transfer threshold (WCAG relative luminance)",
        12.92 to "the sRGB transfer divisor (WCAG relative luminance)",
        0.055 to "the sRGB transfer offset (WCAG relative luminance)",
        1.055 to "the sRGB transfer divisor (WCAG relative luminance)",
        0.2126 to "the WCAG luminance weight of red",
        0.7152 to "the WCAG luminance weight of green",
        0.0722 to "the WCAG luminance weight of blue",
        0.05 to "the WCAG contrast ratio offset",
        0.85 to "a font scale",
        89.99 to "the synthetic near-pole latitude",
        -89.99 to "the synthetic near-pole latitude",
    )

    /** Files this work only changes: the count of unknown literals each held at `main` (52b3b59). */
    private val CHANGED_FILES = mapOf(
        "${TestFiles.KOTLIN}/MainActivity.kt" to 0,
        "${TestFiles.KOTLIN}/ui/App.kt" to 0,
        "${TestFiles.KOTLIN}/ui/SunTimesScreen.kt" to 4,
        "${TestFiles.KOTLIN}/ui/AlarmsScreen.kt" to 0,
        "${TestFiles.KOTLIN}/ui/RuleEditorScreen.kt" to 0,
        "${TestFiles.KOTLIN}/data/Settings.kt" to 1,
        "android/app/src/test/kotlin/no/stormberry/sunapp/ui/SunTimesScreenTest.kt" to 22,
        "android/app/src/test/kotlin/no/stormberry/sunapp/ManifestTest.kt" to 0,
        "${TestFiles.MAIN}/AndroidManifest.xml" to 0,
        "${TestFiles.RES}/values/colors.xml" to 0,
        "${TestFiles.RES}/values/strings.xml" to 0,
        "${TestFiles.RES}/xml/backup_rules.xml" to 0,
        "${TestFiles.RES}/xml/data_extraction_rules.xml" to 0,
        "android/tools/check-play-bundle.sh" to 0,
    )

    /** Files and folders this work adds. */
    private fun newFiles(): List<File> {
        val dirs = listOf(
            "${TestFiles.KOTLIN}/widget",
            "android/app/src/test/kotlin/no/stormberry/sunapp/widget",
        ).flatMap { d -> TestFiles.require(d).walk().filter { it.isFile }.toList() }
        val res = TestFiles.require(TestFiles.RES).walk().filter {
            it.isFile && (it.name.startsWith("widget_") || it.parentFile.name in setOf("values-v26", "values-v31") || it.name == "dimens.xml")
        }.toList()
        val single = listOf(
            "${TestFiles.KOTLIN}/solar/PlaceDay.kt",
            "${TestFiles.KOTLIN}/solar/SunDay.kt",
            "${TestFiles.KOTLIN}/solar/SunCrossings.kt",
            "android/app/src/test/kotlin/no/stormberry/sunapp/solar/PlaceDayTest.kt",
            "android/app/src/test/kotlin/no/stormberry/sunapp/solar/SunCrossingsTest.kt",
            "android/app/src/test/kotlin/no/stormberry/sunapp/data/BackupRulesTest.kt",
        ).map { TestFiles.require(it) }
        return dirs + res + single
    }

    private val literal = Regex("""(?<![\w.])-?\d{1,3}\.\d{2,}[fFdD]?(?![\w.])""")

    private val allowed: List<Double> by lazy {
        WidgetTestPlaces.ALL.flatMap { listOf(it.latDeg, it.lonDeg) } + NOT_COORDINATES.keys
    }

    private fun unknown(f: File): List<String> =
        literal.findAll(f.readText()).map { it.value }.filter { v ->
            val x = v.trimEnd('f', 'F', 'd', 'D').toDouble()
            x in -180.0..180.0 && allowed.none { abs(it - x) < 1e-9 }
        }.toList()

    @Test
    fun `the new files hold no coordinate but the test places'`() {
        val files = newFiles()
        assertTrue(files.size >= 30)
        val bad = files.associateWith { unknown(it) }.filterValues { it.isNotEmpty() }
        assertTrue("unknown decimal literals: " + bad.map { (f, v) -> "${f.name}: $v" }, bad.isEmpty())
    }

    @Test
    fun `the changed files hold no more unknown numbers than they did`() {
        for ((path, pinned) in CHANGED_FILES) assertEquals(path, pinned, unknown(TestFiles.require(path)).size)
    }

    @Test
    fun `the place labels in the previews are the test places' cities, and the large one is Oslo`() {
        val cities = WidgetTestPlaces.ALL.map { WidgetText.cityOnly(it.label) }.toSet()
        val previews = TestFiles.require("${TestFiles.RES}/layout").listFiles { f -> f.name.endsWith("_preview.xml") }!!
        var seen = 0
        for (f in previews) {
            for (m in Regex("""android:id="@\+id/header_place"[^>]*android:text="([^"]*)"""", RegexOption.DOT_MATCHES_ALL).findAll(f.readText())) {
                seen++
                assertTrue("${f.name}: ${m.groupValues[1]}", m.groupValues[1] in cities)
                assertEquals("Oslo", m.groupValues[1])
            }
        }
        assertEquals(1, seen)
    }
}
