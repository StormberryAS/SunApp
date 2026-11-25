package no.stormberry.sunapp.ui

import no.stormberry.sunapp.widget.TestFiles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The status and navigation bars on SunApp's dark background (2.0.0): light icons whatever the
 * phone's own mode is (the default style followed the phone, and drew a dark clock on the dark
 * sky in light mode, as 1.1.8 does), and content kept clear of the bars by window insets.
 */
class SystemBarsTest {

    private fun source(path: String) = TestFiles.require("${TestFiles.KOTLIN}/$path").readText()

    @Test
    fun `both bars use the dark style, so their icons are light, in the helper`() {
        val helper = source("ui/SystemBars.kt")
        assertEquals(2, Regex("""SystemBarStyle\.dark\(Color\.TRANSPARENT\)""").findAll(helper).count())
        assertTrue(helper.contains("statusBarStyle = SystemBarStyle.dark"))
        assertTrue(helper.contains("navigationBarStyle = SystemBarStyle.dark"))
        assertFalse(helper.contains("SystemBarStyle.auto"))
        assertFalse(helper.contains("SystemBarStyle.light"))
    }

    @Test
    fun `the two screens of the app use the helper, and nothing calls the default style`() {
        for (path in listOf("MainActivity.kt", "alarm/RingActivity.kt")) {
            val text = source(path)
            assertTrue(path, text.contains("enableDarkEdgeToEdge()"))
            assertFalse(path, Regex("""\benableEdgeToEdge\(""").containsMatchIn(text))
        }
        val all = TestFiles.require(TestFiles.KOTLIN).walk().filter { it.isFile && it.extension == "kt" && it.name != "SystemBars.kt" }
        for (f in all) assertFalse(f.name, Regex("""\benableEdgeToEdge\(""").containsMatchIn(f.readText()))
    }

    @Test
    fun `the content stays clear of the bars`() {
        // Scrolling content sits inside window insets padding, so no text is drawn behind the transparent bar.
        assertTrue(source("MainActivity.kt").contains(".windowInsetsPadding(WindowInsets.systemBars)"))
        assertTrue(source("alarm/RingActivity.kt").contains(".windowInsetsPadding(WindowInsets.safeDrawing)"))
    }
}
