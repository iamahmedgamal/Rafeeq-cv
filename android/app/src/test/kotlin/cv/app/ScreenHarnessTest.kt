package cv.app

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import cv.core.Codec
import cv.core.PdfEngine
import cv.core.PdfOptions
import cv.core.PdfResult
import cv.core.ResolvedCv
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.test.assertTrue

/**
 * The screenshot harness: every screen of the app drawn to an image inside a test, on the host JVM (Robolectric +
 * Compose, native graphics), at 320dp in both UI languages.
 *
 * This is the only way a visual change can be seen without a device, and the CV app is judged on how it looks. The
 * frames land in `build/harness/<lang>/<screen>.png`; CI uploads that directory as an artifact, so a change can be
 * compared before and after by looking at two runs.
 *
 * What it is not: a device run, a golden-image comparison, or engine output. The PDF engine is a stub that reports a
 * fixed page count, so the fit panel and the check panel show their real layout with invented numbers. Roborazzi-style
 * golden diffing can be layered on top of the same files later; the capture itself does not depend on it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "w320dp-h1400dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ScreenHarnessTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    /** The engine, replaced: a fixed page count and fit level, so the panels that report them have something to say. */
    private class StubPdf(private val pages: Int, private val level: Int) : PdfEngine {
        override fun render(resolved: ResolvedCv, template: String) = ByteArray(0)
        override fun renderPdf(resolved: ResolvedCv, opts: PdfOptions) =
            PdfResult(ByteArray(64), pages, level, pages <= opts.target, pages)
    }

    private fun shootAll(lang: String, tag: String = "", fontScale: Float = 1.0f, pages: Int = 2, level: Int = 1) {
        val app = RuntimeEnvironment.getApplication()
        Settings.of(app).uiLang = lang
        val corpus = File(System.getProperty("contractsDir") ?: "../../contracts", "corpus/cases/01-ar-experienced.json")
        val seeded = Codec.parseDocument(corpus.readText())
        FileCvStore(File(app.filesDir, "cv")).save(seeded, seeded.cvs.first().id)
        Engines.pdf = StubPdf(pages, level)
        val vm = AppViewModel(app)
        val fonts = AppFonts(app)
        val cvId = seeded.cvs.first().id
        vm.setPages(cvId, pages)
        vm.setFit(cvId, true)
        runBlocking { vm.measure(cvId) }

        val noGo: (Screen) -> Unit = {}
        val screens: List<Pair<String, @Composable () -> Unit>> = listOf(
            "home" to { HomeScreen(vm, noGo) },
            "settings" to { SettingsScreen(vm, noGo) {} },
            "profile" to { ProfileHub(vm, noGo) {} },
            "editor" to { CvEditorScreen(vm, cvId, noGo) {} },
            "export" to { ExportScreen(vm, cvId) {} },
            "ats" to { AtsScreen(vm, cvId) {} },
            "versions" to { VersionsScreen(vm, cvId) {} },
            "snapshots" to { SnapshotsScreen(vm, cvId) {} },
            "trash" to { TrashScreen(vm) {} },
            "covers" to { CoverListScreen(vm, noGo) {} },
            "website" to { WebsiteScreen(vm) {} },
            "backup" to { BackupScreen(vm) {} },
            "import" to { ImportScreen(vm, noGo) {} },
            // Check mode on its own, with a page count set: this is the surface the findings work is about.
            "check" to { Box(Modifier.fillMaxSize()) { CheckPanel(vm, cvId) } },
            // The fit panel on its own. In the editor frame it sits below the fold, and it is the app's promise.
            "fit" to { Box(Modifier.fillMaxSize().padding(12.dp)) { FitPanel(vm, cvId) } },
        )

        var current by mutableStateOf<@Composable () -> Unit>({})
        rule.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale)) {
                AppTheme(vm, fonts, lang, "light") {
                    Box(Modifier.fillMaxSize()) { current() }
                }
            }
        }
        val outDir = File("build/harness/$lang$tag").apply { mkdirs() }
        for ((name, screen) in screens) {
            current = screen
            rule.waitForIdle()
            // Check mode runs its checks on Dispatchers.Default behind a 500ms delay, so waitForIdle alone captures the
            // ellipsis. Give it time to land, then let the main looper deliver the state.
            if (name == "check") {
                Thread.sleep(2_000)
                rule.waitForIdle()
            }
            val view = rule.activity.window.decorView
            val bmp = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            view.draw(Canvas(bmp))
            val f = File(outDir, "$name.png")
            f.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            println("harness: ${f.absolutePath} ${bmp.width}x${bmp.height} ${f.length()} bytes")
            assertTrue(f.length() > 1000, "png written for $name")
        }
    }

    @Test fun everyScreenEnglish() = shootAll("en")

    @Test fun everyScreenArabic() = shootAll("ar")

    /** The two fit-panel states the design work is about: a CV that fits one page, and one that does not. */
    @Test fun fitPanelOnePage() = shootAll("en", tag = "-onepage", pages = 1, level = 0)

    @Test fun fitPanelNotReached() = shootAll("ar", tag = "-notreached", pages = 2, level = 3)

    /** The largest system font scale, where Arabic labels wrap and the layouts have to hold. */
    @Test fun everyScreenAtLargestFont() = shootAll("ar", tag = "-fs2", fontScale = 2.0f)
}
