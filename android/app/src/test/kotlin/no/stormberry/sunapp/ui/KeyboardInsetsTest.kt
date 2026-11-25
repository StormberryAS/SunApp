package no.stormberry.sunapp.ui

import no.stormberry.sunapp.widget.TestFiles
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 2.0.0, S10. Text must never sit behind the status bar when the keyboard is open. The cause was
 * the window panning up (no soft-input mode set); the fix is a source property, so it is pinned
 * here, as MoonApp pins its M5. No emulator or device is used by a unit test, so the effect itself
 * is checked by hand on a device.
 */
class KeyboardInsetsTest {

    private fun source(path: String) = TestFiles.require("${TestFiles.KOTLIN}/$path").readText()

    @Test
    fun `the keyboard resizes the content and never pans the window`() {
        val text = source("MainActivity.kt")
        assertTrue(text.contains("window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)"))
        assertTrue(text.contains("import android.view.WindowManager"))
        assertTrue(text.contains(".imePadding()"))
        assertFalse(text.contains("SOFT_INPUT_ADJUST_PAN"))
    }

    @Test
    fun `the content is padded by the system bars before the keyboard`() {
        val text = source("MainActivity.kt")
        val bars = text.indexOf(".windowInsetsPadding(WindowInsets.systemBars)")
        val consume = text.indexOf(".consumeWindowInsets(WindowInsets.systemBars)")
        val ime = text.indexOf(".imePadding()")
        assertTrue(bars in 0 until consume && consume < ime)
    }

    @Test
    fun `the soft input mode is set in code and the manifest is untouched`() {
        val manifest = TestFiles.require("${TestFiles.MAIN}/AndroidManifest.xml").readText()
        assertFalse(manifest.contains("windowSoftInputMode"))
    }

    @Test
    fun `the soft input mode is set after the window exists and before the content`() {
        val text = source("MainActivity.kt")
        val create = text.indexOf("super.onCreate(savedInstanceState)")
        val mode = text.indexOf("window.setSoftInputMode(")
        val content = text.indexOf("setContent {")
        assertTrue(create in 0 until mode && mode < content)
    }

    @Test
    fun `only the main activity hosts a text field, so only it needs the fix`() {
        val withFields = TestFiles.require(TestFiles.KOTLIN).walk()
            .filter { it.isFile && it.extension == "kt" }
            .filter { Regex("""\b(Outlined)?TextField\(""").containsMatchIn(it.readText()) }
            .map { it.name }.toSet()
        // The alarm editor, the city picker and the Sun times screen are all shown inside MainActivity.
        assertTrue(withFields.toString(), withFields == setOf("RuleEditorScreen.kt", "CityPicker.kt", "SunTimesScreen.kt"))
        // The ring screen and the alarm intent trampoline have no field, so no keyboard can open there.
        for (path in listOf("alarm/RingActivity.kt", "alarm/AlarmIntentActivity.kt")) {
            assertFalse(path, Regex("""TextField\(""").containsMatchIn(source(path)))
        }
    }

    @Test
    fun `the screens with a text field scroll, so a focused field is brought into view`() {
        // A text field asks its scrolling parent to bring the caret into view; the editor, the Sun
        // times screen and the alarm list are vertical scroll columns, so the shortened window
        // scrolls the focused field into sight instead of hiding it under the keyboard.
        for (path in listOf("ui/RuleEditorScreen.kt", "ui/SunTimesScreen.kt")) {
            assertTrue(path, source(path).contains(".verticalScroll(rememberScrollState())"))
        }
    }
}
