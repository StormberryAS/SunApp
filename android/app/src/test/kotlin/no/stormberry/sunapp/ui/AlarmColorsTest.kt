package no.stormberry.sunapp.ui

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

/**
 * The text colours of the Alarms tab and the rule editor (2.0.0): every colour the screens draw
 * text in is at least 4.5 to 1 (WCAG AA, normal text) against every surface they draw it on. The
 * place line of an alarm, which now holds the user's own name for the place, was the faintest
 * text on the card at about 2.5 to 1.
 */
class AlarmColorsTest {

    private fun channel(v: Float): Double = v.toDouble().let { if (it <= 0.04045) it / 12.92 else ((it + 0.055) / 1.055).pow(2.4) }

    private fun luminance(c: Color): Double = 0.2126 * channel(c.red) + 0.7152 * channel(c.green) + 0.0722 * channel(c.blue)

    private fun ratio(a: Color, b: Color): Double {
        val (hi, lo) = luminance(a).let { x -> luminance(b).let { y -> if (x >= y) x to y else y to x } }
        return (hi + 0.05) / (lo + 0.05)
    }

    private fun over(top: Color, bottom: Color): Color {
        val a = top.alpha
        return Color(top.red * a + bottom.red * (1 - a), top.green * a + bottom.green * (1 - a), top.blue * a + bottom.blue * (1 - a))
    }

    /** The surfaces text sits on: the page, a field or sheet, a card, and a selected chip or the editor's raised card. */
    private val surfaces = mapOf(
        "Background" to Sun.Background,
        "Surface" to Sun.Surface,
        "Card over Background" to over(Sun.Card, Sun.Background),
        "CardHover over Background" to over(Sun.CardHover, Sun.Background),
        "Card over Surface" to over(Sun.Card, Sun.Surface),
    )

    /** Every colour the alarm screens, the editor, the permission sheet and the shared chrome draw text in. */
    private val texts = mapOf(
        "TextPrimary" to Sun.TextPrimary,
        "TextSecondary" to Sun.TextSecondary,
        "TextMuted" to Sun.TextMuted,
        "Gold" to Sun.Gold,
        "Orange" to Sun.Orange,
        "Rose" to Sun.Rose,
        "Blue" to Sun.Blue,
        "Noon" to Sun.Noon,
    )

    @Test
    fun `every text colour is at least 4_5 to 1 on every surface of the alarm screens`() {
        val low = mutableListOf<String>()
        for ((tn, t) in texts) for ((sn, s) in surfaces) {
            val r = ratio(t, s)
            if (r < 4.5) low += "$tn on $sn: ${"%.2f".format(r)}"
        }
        assertTrue(low.toString(), low.isEmpty())
    }

    @Test
    fun `the place line of an alarm is no longer the faintest text under the rule`() {
        // Measured 2.54 to 1 before (#4A5580 on the card).
        val card = over(Sun.Card, Sun.Background)
        assertTrue(ratio(Sun.TextMuted, card) >= 4.5)
        assertTrue(ratio(Sun.TextMuted, card) < ratio(Sun.TextSecondary, card))
    }

    @Test
    fun `the muted colour keeps its hue family`() {
        fun hue(c: Color): Double {
            val mx = maxOf(c.red, c.green, c.blue)
            val mn = minOf(c.red, c.green, c.blue)
            val d = (mx - mn).toDouble()
            return when (mx) {
                c.red -> 60 * (((c.green - c.blue) / d) % 6)
                c.green -> 60 * (((c.blue - c.red) / d) + 2)
                else -> 60 * (((c.red - c.green) / d) + 4)
            }.let { if (it < 0) it + 360 else it }
        }
        assertEquals(227.0, hue(Sun.TextMuted), 3.0)
        assertEquals(hue(Color(0xFF4A5580)), hue(Sun.TextMuted), 3.0)
    }
}
