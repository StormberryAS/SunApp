package no.stormberry.sunapp

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

/**
 * One manifest for both editions (2.0.0). Called EditionTest until 1.1.8.
 *
 * 1.1.7 and 1.1.8 merged `src/edition-play/AndroidManifest.xml` over the main manifest under
 * `-PplayBuild=true` to strip every alarm permission and component from the Google Play package,
 * and compiled `Edition.ALARMS` as false there. 2.0.0 brings the alarms to Play (Marcos,
 * 2026-10-30, full parity; the overlay and the switch deleted in 2.0.0), so the Zapstore APK and
 * the Play bundle are built from the same manifest and the same code, and differ only in the
 * application ID, the signing and the versionCode. This test keeps it so: no overlay, no edition
 * source set, no `Edition` in the code. It also pins what the Play review forms describe (the
 * nine alarm permissions, the systemExempted service) and the widget rules of 1.1.9.
 *
 * It reads source files; tools/check-play-bundle.sh checks the merged manifest of a real bundle.
 */
class ManifestTest {

    private val androidNs = "http://schemas.android.com/apk/res/android"
    private val toolsNs = "http://schemas.android.com/tools"

    private fun find(rel: String): File? =
        generateSequence(File("").absoluteFile) { it.parentFile }
            .flatMap { sequenceOf(File(it, "app/$rel"), File(it, "android/app/$rel")) }
            .firstOrNull { it.exists() }

    /** The app module directory (android/app). */
    private val appDir: File = find("src/main/AndroidManifest.xml")?.parentFile?.parentFile?.parentFile
        ?: error("src/main/AndroidManifest.xml not found above the working directory")

    private fun manifest(file: File): Element {
        val f = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        return f.newDocumentBuilder().parse(file).documentElement
    }

    private val main = manifest(File(appDir, "src/main/AndroidManifest.xml"))

    private fun Element.kids(tag: String): List<Element> =
        (0 until childNodes.length).map { childNodes.item(it) }.filterIsInstance<Element>().filter { it.tagName == tag }

    private fun Element.name(): String = getAttributeNS(androidNs, "name")
    private fun Element.node(): String = getAttributeNS(toolsNs, "node")

    private val components = listOf("activity", "service", "receiver", "provider")

    private fun Element.application(): Element = kids("application").single()

    private fun mainPermissions(): List<String> =
        main.kids("uses-permission").filter { it.node() != "remove" }.map { it.name() }

    private fun mainComponent(name: String): Element =
        components.flatMap { main.application().kids(it) }.single { it.name() == name }

    private fun expectedPermissions(): Set<String> =
        File(appDir.parentFile, "expected-permissions.txt").readLines()
            .map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("#") }.toSet()

    // ---- One edition ------------------------------------------------------------------------

    @Test fun thereIsNoEditionSourceSetAndNoManifestOverlay() {
        for (dir in listOf("src/edition-play", "src/edition-sovereign", "src/play")) {
            assertFalse("$dir must not come back", File(appDir, dir).exists())
        }
        // Every manifest in the module: main only (no instrumentation tests in this app).
        val manifests = File(appDir, "src").walkTopDown().filter { it.name == "AndroidManifest.xml" }
            .map { it.relativeTo(appDir).invariantSeparatorsPath }.toSet()
        assertEquals(setOf("src/main/AndroidManifest.xml"), manifests)
    }

    @Test fun theBuildChangesOnlyTheIdTheSigningTheCodeTheGuardsAndTheName() {
        // The code only: the comments tell the history of the switch and may name it.
        val gradle = File(appDir, "build.gradle.kts").readLines().joinToString("\n") { it.substringBefore("//") }
        assertFalse("no manifest overlay is attached", gradle.contains("manifest.srcFile"))
        assertFalse("no edition source directory", gradle.contains("editionDir") || gradle.contains("edition-"))
        assertFalse("no BuildConfig field", gradle.contains("buildConfigField"))
        assertFalse("no PLAY_BUILD", gradle.contains("PLAY_BUILD"))
        assertTrue("BuildConfig is not generated", Regex("""buildConfig\s*=\s*false""").containsMatchIn(gradle))
        assertFalse("no product flavours", gradle.contains("productFlavors") || gradle.contains("flavorDimensions"))
        assertFalse("no lint check is switched off for Play", gradle.contains("NotificationPermission"))
        assertTrue(gradle.contains("""applicationId = if (playBuild) "no.stormberry.sunapp.play" else "no.stormberry.sunapp""""))
        assertTrue(gradle.contains("versionCode = playVersionCodeOffset + versionCode!!"))
    }

    @Test fun noSourceAsksWhichEditionItIs() {
        val hits = File(appDir, "src").walkTopDown()
            .filter { it.isFile && it.extension == "kt" && !it.path.contains("${File.separator}test${File.separator}") }
            .filter { f ->
                f.readLines().filterNot { it.trim().startsWith("*") || it.trim().startsWith("//") || it.trim().startsWith("/*") }
                    .joinToString("\n").let { Regex("""\bEdition\b|BuildConfig|PLAY_BUILD""").containsMatchIn(it) }
            }
            .map { it.relativeTo(appDir).path }
            .toList()
        assertEquals("no app source reads an edition switch", emptyList<String>(), hits)
    }

    // ---- What the Play review forms describe ------------------------------------------------

    @Test fun mainAsksForExactlyTheNineAlarmPermissions() {
        assertEquals(
            setOf(
                "android.permission.USE_EXACT_ALARM", "android.permission.SCHEDULE_EXACT_ALARM",
                "android.permission.POST_NOTIFICATIONS", "android.permission.RECEIVE_BOOT_COMPLETED",
                "android.permission.WAKE_LOCK", "android.permission.VIBRATE",
                "android.permission.USE_FULL_SCREEN_INTENT", "android.permission.FOREGROUND_SERVICE",
                "android.permission.FOREGROUND_SERVICE_SYSTEM_EXEMPTED",
            ),
            mainPermissions().toSet(),
        )
        assertEquals(9, mainPermissions().size)
        // The machine's copy of the list, which CI diffs against the built APK and the Play
        // manifest check reads, is the same nine.
        assertEquals(mainPermissions().toSet(), expectedPermissions())
    }

    @Test fun scheduleExactAlarmStopsAtAndroid12L() {
        val p = main.kids("uses-permission").single { it.name() == "android.permission.SCHEDULE_EXACT_ALARM" }
        assertEquals("32", p.getAttributeNS(androidNs, "maxSdkVersion"))
    }

    @Test fun theRingServiceIsSystemExempted() {
        val service = mainComponent(".alarm.AlarmService")
        assertEquals("service", service.tagName)
        assertEquals("systemExempted", service.getAttributeNS(androidNs, "foregroundServiceType"))
        assertEquals("false", service.getAttributeNS(androidNs, "exported"))
    }

    @Test fun theFiveAlarmComponentsAreDeclared() {
        for (name in listOf(
            ".alarm.AlarmIntentActivity", ".alarm.RingActivity", ".alarm.AlarmService",
            ".alarm.AlarmFireReceiver", ".alarm.SystemEventReceiver",
        )) mainComponent(name)
    }

    @Test fun theInternetAndTheLocationStayRemoved() {
        for (p in listOf(
            "android.permission.INTERNET", "android.permission.ACCESS_NETWORK_STATE",
            "android.permission.ACCESS_COARSE_LOCATION", "android.permission.ACCESS_FINE_LOCATION",
        )) {
            assertTrue("$p stays tools:node=\"remove\"", main.kids("uses-permission").any { it.name() == p && it.node() == "remove" })
        }
    }

    @Test fun theAppPrivatePermissionIsStillRemovedInMain() {
        // SunApp removes androidx's DYNAMIC_RECEIVER permission in main already (both halves), so
        // the Play bundle needs no prefix replacement: the check script lists none for it.
        val removedDeclared = main.kids("permission").filter { it.node() == "remove" }.map { it.name() }
        val removedUses = main.kids("uses-permission").filter { it.node() == "remove" }.map { it.name() }
        assertTrue(removedDeclared.toString(), removedDeclared.contains("\${applicationId}.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"))
        assertTrue(removedUses.toString(), removedUses.contains("\${applicationId}.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"))
    }

    // ---- The home screen widgets (1.1.9), the same in both editions ---------------------------

    private val widgetReceivers = listOf(
        ".widget.SunWidgetSmall", ".widget.SunWidgetMedium", ".widget.SunWidgetLarge", ".widget.WidgetEventReceiver",
    )

    private val widgetProviders = listOf(".widget.SunWidgetSmall", ".widget.SunWidgetMedium", ".widget.SunWidgetLarge")

    @Test fun theWidgetsNeedNoPermission() {
        // Actions only a receiver holding a permission may get; none may reach a widget receiver.
        val needPermission = setOf(
            "android.intent.action.BOOT_COMPLETED",
            "android.intent.action.LOCKED_BOOT_COMPLETED",
            "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED",
        )
        for (name in widgetReceivers) {
            val receiver = mainComponent(name)
            assertEquals("$name is a receiver", "receiver", receiver.tagName)
            assertEquals("$name must not require a permission", "", receiver.getAttributeNS(androidNs, "permission"))
            val actions = receiver.kids("intent-filter").flatMap { it.kids("action") }.map { it.name() }
            for (a in actions) assertFalse("$name listens for $a, which needs a permission", a in needPermission)
        }
    }

    /**
     * No widget receiver is exported (the system's broadcasts reach them anyway), so no other app
     * can drive a refresh loop; and the clock receiver is off until a widget is placed, so the
     * system never starts the app for TIME_SET when there is no widget.
     */
    @Test fun theWidgetReceiversAreNotExportedAndTheClockReceiverStartsDisabled() {
        for (name in widgetReceivers) {
            assertEquals("$name must not be exported", "false", mainComponent(name).getAttributeNS(androidNs, "exported"))
        }
        assertEquals(
            ".widget.WidgetEventReceiver must be disabled in the manifest",
            "false",
            mainComponent(".widget.WidgetEventReceiver").getAttributeNS(androidNs, "enabled"),
        )
        for (name in widgetProviders) {
            assertEquals("$name must be enabled", "", mainComponent(name).getAttributeNS(androidNs, "enabled"))
        }
    }

    @Test fun everyWidgetProviderHasItsInfo() {
        for (name in widgetProviders) {
            val receiver = mainComponent(name)
            val meta = receiver.kids("meta-data").singleOrNull { it.name() == "android.appwidget.provider" }
            assertTrue("$name has no android.appwidget.provider meta-data", meta != null)
            assertTrue("$name points at no provider info", meta!!.getAttributeNS(androidNs, "resource").startsWith("@xml/widget_"))
            val actions = receiver.kids("intent-filter").flatMap { it.kids("action") }.map { it.name() }
            assertEquals("$name filters APPWIDGET_UPDATE only", listOf("android.appwidget.action.APPWIDGET_UPDATE"), actions)
        }
    }
}
