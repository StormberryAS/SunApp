package no.stormberry.sunapp.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import no.stormberry.sunapp.ui.Sun

/**
 * The last-update line of the footer (2.0.0), in both editions.
 *
 * SunApp 2.0.0 is the last release (Marcos, 2026-11-17:
 * "mention this is the last update"). The new app that brings SunApp and MoonApp together is
 * Twinlit, at twinlit.stormberry.as (Marcos, 2026-11-17), and 2.0.0 ships only after Twinlit is
 * live on Zapstore and Google Play. One short line: [SENTENCE], a space, then [ADDRESS] as a link
 * to [URL]. It promises nothing about Twinlit beyond "sun and moon times and alarms in one app",
 * and names no date, no store and no package. The website keeps its footer as it is: the page
 * itself is not being retired.
 *
 * This lives in a file of its own, apart from `Footer.kt`, so that the notice is a separate
 * change from the alarms on Google Play: if Play refused the alarms, a Play-only 2.0.0 would still
 * carry this line, and the commit that adds it touches nothing the parity commit changed in code.
 */
internal object LastUpdate {
    const val SENTENCE =
        "This is the last update of SunApp. Twinlit puts sun and moon times and alarms in one app:"

    /** The link label: the address of [URL] without its scheme. */
    const val ADDRESS = "twinlit.stormberry.as"

    /** The web home of Twinlit. The address only: no store link and no package name. */
    const val URL = "https://twinlit.stormberry.as"

    /** The whole line as a reader sees it. */
    const val LINE = "$SENTENCE $ADDRESS"
}

/**
 * [LastUpdate.SENTENCE], a space, then the address of Twinlit as a real link, in the app's blue and
 * underlined like the other footer links, so colour alone is not what marks it.
 */
internal fun lastUpdateLine(open: (String) -> Unit): AnnotatedString {
    val link = TextLinkStyles(
        SpanStyle(color = Sun.Blue, textDecoration = TextDecoration.Underline),
    )
    return buildAnnotatedString {
        append(LastUpdate.SENTENCE)
        append(" ")
        withLink(LinkAnnotation.Clickable(tag = LastUpdate.URL, styles = link) { open(LastUpdate.URL) }) {
            append(LastUpdate.ADDRESS)
        }
    }
}
