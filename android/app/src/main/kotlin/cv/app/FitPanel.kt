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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics

/**
 * Always-visible page counter plus the one-tap fit switch. Page count and level come only from the engine result.
 * The measurement itself lives in AppViewModel.measure: one compile per document change, shared with PageMeasure, and a
 * native failure (an OutOfMemoryError is an Error, not an Exception) becomes a message instead of closing the app.
 * Fit line (contract template-spec v1.0.15): nothing when level 0 and reached; otherwise "level N of 3" and the margin
 * only at level 2+; not reached shows the fitNotReached text.
 * UNVERIFIED on a device: needs the real arm64 engine.
 */
@Composable
fun FitPanel(vm: AppViewModel, cvId: String) {
    val env = LocalEnv.current
    val fitOn by vm.fitOn.collectAsState()
    val on = cvId in fitOn
    val doc by vm.doc.collectAsState()
    val states by vm.measure.collectAsState()
    val m = states[cvId] ?: AppViewModel.MeasureState.Busy
    LaunchedEffect(doc, on) {
        kotlinx.coroutines.delay(600) // debounce while typing
        vm.measure(cvId)
    }
    SectionCard {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            RowTitle(env.t("ui.fit.title"))
            Switch(on, { vm.setFit(cvId, it) }, Modifier.then(minTouch()).semantics { contentDescription = env.t("ui.fit.title") })
        }
        Muted(env.t("ui.fit.d"))
        when (m) {
            is AppViewModel.MeasureState.Busy -> Muted("\u2026")
            is AppViewModel.MeasureState.Unavailable -> Muted(env.t("ui.export.engineUnavailable"))
            is AppViewModel.MeasureState.Failed -> Muted(env.t("ui.export.failed"))
            is AppViewModel.MeasureState.Done -> {
                val r = m
                Text(env.t("ui.prev.pages", r.pageCount), modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                UncoveredNote(r.uncovered)
                if (!(r.fitLevel == 0 && r.fitReached)) {
                    if (r.fitLevel > 0) Muted(env.t("ui.fit.level") + ": " + r.fitLevel + " / 3" + if (r.fitLevel >= 2) " (" + env.t("ui.fit.margins") + " 12 " + env.t("ui.fit.mm") + ")" else "")
                    if (!r.fitReached) Muted(env.t("ui.export.fitNotReached"))
                }
            }
        }
    }
}

/** Keeps the live page counter fresh while the preview pane is hidden (Write and Design). Same shared measurement. */
@Composable
fun PageMeasure(vm: AppViewModel, cvId: String) {
    val fitOn by vm.fitOn.collectAsState()
    val doc by vm.doc.collectAsState()
    LaunchedEffect(doc, cvId in fitOn) {
        kotlinx.coroutines.delay(900)
        vm.measure(cvId)
    }
}
