package no.stormberry.sunapp.widget

import android.app.PendingIntent
import android.content.Intent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The widget tap (1.1.9), the part that runs on the JVM. The tap itself is an emulator check. */
class ShowTodayTest {

    @Test
    fun `an explicit action, the three activity flags, immutable`() {
        assertEquals("no.stormberry.sunapp.action.SHOW_TODAY", ShowToday.ACTION)
        assertEquals(
            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP,
            ShowToday.ACTIVITY_FLAGS,
        )
        assertTrue(ShowToday.PENDING_FLAGS and PendingIntent.FLAG_IMMUTABLE != 0)
        assertTrue(ShowToday.PENDING_FLAGS and PendingIntent.FLAG_UPDATE_CURRENT != 0)
    }

    @Test
    fun `the tap carries no extras, and MainActivity refreshes the widgets on every resume`() {
        val src = TestFiles.require("${TestFiles.KOTLIN}/widget/ShowToday.kt").readText()
        assertFalse(src.contains("putExtra"))
        assertTrue(src.contains("Intent(context, MainActivity::class.java)"))
        val main = TestFiles.require("${TestFiles.KOTLIN}/MainActivity.kt").readText()
        assertTrue(main.contains("override fun onNewIntent(intent: Intent)"))
        assertTrue(main.contains("ShowToday.ACTION"))
        assertTrue(main.contains("FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY"))
        // The widget refresh on resume is unconditional (no edition switch is left since 2.0.0).
        val resume = main.substringAfter("override fun onResume()").substringBefore("\n    }\n")
        val refresh = resume.lines().first { it.contains("SunWidgets.refreshAllAsync") }
        assertFalse(refresh, refresh.contains("if "))
    }
}
