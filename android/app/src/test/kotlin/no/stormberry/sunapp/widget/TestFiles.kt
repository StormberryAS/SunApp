package no.stormberry.sunapp.widget

import org.junit.Assume.assumeTrue
import java.io.File

/** Files of the repository, found from the module directory the JVM test runs in. */
internal object TestFiles {

    fun find(path: String): File? =
        generateSequence(File("").absoluteFile) { it.parentFile }
            .take(4)
            .map { File(it, path) }
            .firstOrNull { it.exists() }

    fun require(path: String): File {
        val f = find(path)
        assumeTrue("$path not reachable from the test's working directory", f != null)
        return f!!
    }

    const val MAIN = "android/app/src/main"
    const val KOTLIN = "$MAIN/kotlin/no/stormberry/sunapp"
    const val RES = "$MAIN/res"
}
