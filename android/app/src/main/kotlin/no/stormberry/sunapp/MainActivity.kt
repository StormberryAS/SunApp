package no.stormberry.sunapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import no.stormberry.sunapp.alarm.AlarmScheduling
import no.stormberry.sunapp.alarm.AlarmService
import no.stormberry.sunapp.alarm.RingActivity
import no.stormberry.sunapp.ui.Sun
import no.stormberry.sunapp.ui.SunApp
import no.stormberry.sunapp.ui.SunAppTheme
import no.stormberry.sunapp.ui.enableDarkEdgeToEdge
import no.stormberry.sunapp.widget.ShowToday
import no.stormberry.sunapp.widget.SunWidgets

class MainActivity : ComponentActivity() {

    /**
     * How many widget taps (SHOW_TODAY, 1.1.9) reached this running activity. Each new count
     * brings the app back to the city's today on the Sun times tab (App.kt, SunTimesScreen).
     */
    private val showTodayRequests = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableDarkEdgeToEdge()
        super.onCreate(savedInstanceState)
        // 2.0.0, S10. With no soft-input mode set, and a Compose root that is not a scroll view,
        // Android PANS the whole window when the keyboard opens: the screen, padding included,
        // slides up under the status bar, and its first lines (the NAME label in the alarm editor,
        // the sun icon on the Coordinates tab) sit behind the clock. ADJUST_RESIZE hands the
        // keyboard to the app as an inset instead, and imePadding below shortens the content by
        // it, so the top padding stays where it is. The editor, the Sun times screen and the
        // alarm list are vertical scroll columns, so the focused field is brought into view in
        // the shorter window. The manifest is untouched; RingActivity has no text field.
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        // A cold start from a widget already opens on the city's today; the intent is consumed so
        // a later recreation does not read it again.
        if (intent?.action == ShowToday.ACTION) setIntent(Intent(Intent.ACTION_MAIN))
        setContent {
            SunAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Sun.Background,
                ) {
                    SunApp(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.systemBars)
                            .consumeWindowInsets(WindowInsets.systemBars)
                            .imePadding(),
                        showTodayRequests = showTodayRequests.intValue,
                    )
                }
            }
        }

        // 1.1.4, A-1: while this screen is in front, an alarm that rings brings the ring screen:
        // at once on resume when one already rings, and whenever one starts while it is open.
        // With notifications off or the ring channel turned down an alarm rings with nothing on
        // screen to stop it, so opening SunApp has to be a way to stop it (EclipseTracker's
        // showRingScreenIfRinging).
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                snapshotFlow { AlarmService.ringing.value }.collect { showRingScreenIfRinging() }
            }
        }
    }

    /**
     * A widget tap while SunApp is running (CLEAR_TOP or SINGLE_TOP brings this instance forward):
     * back to the city's today and the Sun times tab. Consumed once; a relaunch from Recents
     * (FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) is not a tap. The launcher icon is unchanged.
     */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == ShowToday.ACTION) {
            if (intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY == 0) showTodayRequests.intValue++
            setIntent(Intent(Intent.ACTION_MAIN))
        }
    }

    override fun onResume() {
        super.onResume()
        replanInBackground()
        // The home screen widgets redraw whenever the app comes to the front, which also picks up
        // a new background restriction (2.0.0: the alarm re-plan above runs in both editions).
        SunWidgets.refreshAllAsync(applicationContext)
    }

    /**
     * 1.1.4, A-2: re-plan whenever the app comes to the front. On Android 12 and 12L, switching
     * exact alarms off cancels every exact alarm with no broadcast to say so, and until 1.1.4
     * nothing re-armed them before the next reboot, clock change or rule edit. Off the main
     * thread, as SystemEventReceiver does: the work is small, but it is a JSON parse and a solar
     * evaluation per rule.
     */
    private fun replanInBackground() {
        val appContext = applicationContext
        Thread({
            try {
                AlarmScheduling.replan(appContext)
            } catch (e: RuntimeException) {
                Log.e(TAG, "re-planning on resume failed", e)
            }
        }, "sunapp-resume-replan").start()
    }

    private fun showRingScreenIfRinging() {
        if (AlarmService.current() == null || isFinishing || isDestroyed) return
        try {
            startActivity(Intent(this, RingActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: RuntimeException) {
            Log.w(TAG, "could not open the ring screen", e)
        }
    }

    private companion object {
        const val TAG = "SunMain"
    }
}
