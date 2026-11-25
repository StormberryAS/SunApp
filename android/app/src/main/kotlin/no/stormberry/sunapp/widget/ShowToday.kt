package no.stormberry.sunapp.widget

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import no.stormberry.sunapp.MainActivity

/**
 * The widget tap (1.1.9): opens SunApp on the city's today and the Sun times tab, also when
 * the app is already running. The intent names MainActivity explicitly and carries an action of
 * its own, so MainActivity needs no new intent filter and the launcher icon keeps its behaviour
 * (a running app comes forward on whatever date it showed).
 *
 * `CLEAR_TOP or SINGLE_TOP` brings the existing MainActivity (standard launch mode) forward and
 * delivers the intent to `onNewIntent`, so no second instance is stacked. The ring screen and the
 * AlarmClock trampoline have `taskAffinity=""`, so they live in tasks of their own and CLEAR_TOP
 * never closes a ringing alarm. No extras: the action is the whole message.
 */
object ShowToday {

    const val ACTION = "no.stormberry.sunapp.action.SHOW_TODAY"

    /** The PendingIntent's request code; one tap target for every widget. */
    const val REQUEST_CODE = 7

    const val ACTIVITY_FLAGS: Int =
        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP

    const val PENDING_FLAGS: Int = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT

    fun intent(context: Context): Intent =
        Intent(context, MainActivity::class.java).setAction(ACTION).addFlags(ACTIVITY_FLAGS)

    fun pendingIntent(context: Context): PendingIntent =
        PendingIntent.getActivity(context, REQUEST_CODE, intent(context), PENDING_FLAGS)
}
