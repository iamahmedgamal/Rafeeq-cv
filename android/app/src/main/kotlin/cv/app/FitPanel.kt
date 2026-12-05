package cv.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import app.cv.pdf.PdfUnavailableException
import cv.core.PdfOptions
import cv.core.PdfResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Result of measuring the page count with the real engine (never a stand-in). */
private sealed interface Measure { object Busy : Measure; class Done(val r: PdfResult) : Measure; class Unavailable(val why: String) : Measure; object Failed : Measure }

/**
 * Always-visible page counter plus the one-tap fit switch. Page count and level come only from the engine result.
 * Fit line (contract template-spec v1.0.15): nothing when level 0 and reached; otherwise "level N of 3" and the margin only at level 2+; not reached shows the fitNotReached text.
 * Measurement runs off the main thread and is debounced by the key (the resolved CV changes as the user types).
 * UNVERIFIED on a device: needs the real arm64 engine.
 */
@Composable
fun FitPanel(vm: AppViewModel, cvId: String) {
    val env = LocalEnv.current
    val fitOn by vm.fitOn.collectAsState()
    val on = cvId in fitOn
    val doc by vm.doc.collectAsState()
    var m by remember { mutableStateOf<Measure>(Measure.Busy) }
    LaunchedEffect(doc, on) {
        m = Measure.Busy
        kotlinx.coroutines.delay(600) // debounce while typing
        val resolved = vm.resolved(cvId)
        m = try {
            Measure.Done(withContext(Dispatchers.Default) { Engines.pdf.renderPdf(resolved, PdfOptions(if (on) "auto" else "none", 1)) })
        } catch (e: PdfUnavailableException) { Measure.Unavailable(e.message ?: "") } catch (e: Exception) { Measure.Failed }
    }
    SectionCard {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            RowTitle(env.t("ui.fit.title"))
            Switch(on, { vm.setFit(cvId, it) }, Modifier.then(minTouch()).semantics { contentDescription = env.t("ui.fit.title") })
        }
        Muted(env.t("ui.fit.d"))
        when (val x = m) {
            is Measure.Busy -> Muted("\u2026")
            is Measure.Unavailable -> Muted(env.t("ui.export.engineUnavailable"))
            is Measure.Failed -> Muted(env.t("ui.export.failed"))
            is Measure.Done -> {
                val r = x.r
                LaunchedEffect(r.pageCount) { vm.setPages(cvId, r.pageCount) }
                Text(env.t("ui.prev.pages", r.pageCount), modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                UncoveredNote(r.uncoveredChars)
                if (!(r.fitLevel == 0 && r.fitReached)) {
                    if (r.fitLevel > 0) Muted(env.t("ui.fit.level") + ": " + r.fitLevel + " / 3" + if (r.fitLevel >= 2) " (" + env.t("ui.fit.margins") + " 12 " + env.t("ui.fit.mm") + ")" else "")
                    if (!r.fitReached) Muted(env.t("ui.export.fitNotReached"))
                }
            }
        }
    }
}

/** Keeps the live page counter fresh while the preview pane is hidden (Write and Design). Same engine call as FitPanel, debounced. UNVERIFIED on a device. */
@Composable
fun PageMeasure(vm: AppViewModel, cvId: String) {
    val fitOn by vm.fitOn.collectAsState()
    val doc by vm.doc.collectAsState()
    LaunchedEffect(doc, cvId in fitOn) {
        kotlinx.coroutines.delay(900)
        val resolved = vm.resolved(cvId)
        try {
            val r = withContext(Dispatchers.Default) { Engines.pdf.renderPdf(resolved, PdfOptions(if (cvId in fitOn) "auto" else "none", 1)) }
            vm.setPages(cvId, r.pageCount)
        } catch (e: Exception) { /* the counter just stays empty; the export screen shows the named error */ }
    }
}
