package no.stormberry.sunapp.ui

import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge

/**
 * Edge to edge on SunApp's dark background, with LIGHT status and navigation bar icons (2.0.0).
 *
 * `enableEdgeToEdge()` with no style picks the icon colour from the phone's own light or dark
 * mode, so a phone in light mode drew a dark clock and dark icons on SunApp's dark sky (1.1.8
 * does the same). The app is dark only ([SunAppTheme]), so the bars are always the dark style:
 * transparent, light icons. The screens keep their content below and above the bars with
 * window insets padding (MainActivity, RingActivity), so no text sits behind a bar.
 */
fun ComponentActivity.enableDarkEdgeToEdge() {
    enableEdgeToEdge(
        statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
    )
}
