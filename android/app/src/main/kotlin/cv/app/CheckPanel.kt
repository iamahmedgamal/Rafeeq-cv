package cv.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import cv.core.assist.FindingsResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * Check mode: completeness, the keyword gap, findings next to their line.
 *
 * It reads like a to-do list rather than a report. The completeness number is the screen's main thing and it is unboxed;
 * the job text sits above the findings because pasting it changes what the findings are, so it is an input to them and not
 * an appendix after them; and only the three findings that matter are shown, each as one sentence with the one thing to do
 * about it, with everything else behind a single "show all".
 */
@Composable
fun CheckPanel(vm: AppViewModel, cvId: String, openAts: () -> Unit = {}) {
    val env = LocalEnv.current
    val doc by vm.doc.collectAsState()
    val pages by vm.pages.collectAsState()
    var job by remember(cvId) { mutableStateOf("") }          // never persisted
    var dismissed by remember(cvId) { mutableStateOf(setOf<String>()) }
    var expanded by remember(cvId) { mutableStateOf(false) }
    var res by remember { mutableStateOf<Pair<FindingsResult, Map<String, String>>?>(null) }
    var failed by remember { mutableStateOf(false) }
    LaunchedEffect(doc, pages[cvId], job) {
        delay(500)
        failed = false
        try { res = withContext(Dispatchers.Default) { vm.runChecks(cvId, job) } } catch (e: Exception) { failed = true }
    }
    val locale = doc.cvs.firstOrNull { it.id == cvId }?.locale ?: "en"

    fun pathLabel(p: String): String {
        val seg = p.removePrefix("profile.").removePrefix("personal.")
        vm.strings.find(env.lang, "ui.profile.$seg")?.let { return it }
        vm.strings.find(env.lang, "section.$seg")?.let { return it }
        if (seg == "experience.bullets") return vm.strings.find(env.lang, "ui.exp.bullets") ?: seg
        return seg
    }

    Column(Modifier.verticalScroll(rememberScrollState()).padding(env.tokens.space("s3").dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SecondaryButton(env.t("ui.ats.open"), openAts, Modifier.fillMaxWidth())
        val r = res?.first
        if (failed) Muted(env.t("ui.export.failed"))
        // No `return@Column` here: an early return out of a composable lambda leaves the composer's group unbalanced and
        // the screen dies in Stack.pop with an IndexOutOfBoundsException. The harness found it the moment Check mode was
        // drawn before the checks had arrived. The rest of the panel is the else branch.
        if (r == null) {
            if (!failed) Muted("\u2026")
        } else {

        // The main thing, unboxed: how complete the CV is, at the size a number people act on deserves.
        SectionBlock {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    r.completeness.percent.toString() + "%",
                    style = MaterialTheme.typography.displayMedium,
                    modifier = Modifier.semantics { contentDescription = env.t("ui.check.completeness") + " " + r.completeness.percent + "%" },
                )
                Muted(env.t("ui.check.completeness"), Modifier.padding(start = 8.dp, bottom = 6.dp))
            }
            LinearProgressIndicator(
                progress = r.completeness.percent / 100f,
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = env.t("ui.complete.label") + " " + r.completeness.percent + "%" },
            )
            if (r.completeness.missing.isNotEmpty()) Muted(env.t("ui.check.missing") + " " + r.completeness.missing.joinToString("، ".takeIf { env.isRtl } ?: ", ") { pathLabel(it) })
        }

        // The job text is an input to the findings, so it comes before them, not after.
        SectionCard {
            RowTitle(env.t("ui.check.jobText"))
            Muted(env.t("ui.check.jobTextNote"))
            LabeledField(env.t("ui.check.jobText"), job, { job = it }, multiline = true)
            r.keywordGap?.let { g ->
                if (g.present.isNotEmpty()) { RowTitle(env.t("ui.check.keywordsPresent")); Muted(g.present.joinToString(", ")) }
                if (g.missing.isNotEmpty()) { RowTitle(env.t("ui.check.keywordsMissing")); Muted(g.missing.joinToString(", ")) }
            }
        }

        val shown = r.findings.filter { it.id !in dismissed }.sortedBy { rank(it.severity) }
        if (shown.isEmpty()) Muted(env.t("ui.check.empty"))
        val visible = if (expanded) shown else shown.take(3)
        for (f in visible) SectionCard {
            val raw = vm.strings.find(env.lang, f.messageKey)
            val params = f.params.orEmpty().map { (k, v) -> k to v }.toTypedArray()
            Text(if (raw == null) "\u27E6${f.messageKey}\u27E7" else env.t(f.messageKey, *params))
            res?.second?.get(f.id)?.let { Muted(env.t("ui.check.fix") + ": " + it) }
            TextButton({ dismissed = dismissed + f.id }, Modifier.then(minTouch())) { Text(env.t("ui.check.dismiss")) }
        }
        if (shown.size > 3) {
            if (expanded) {
                TextButton({ expanded = false }, Modifier.then(minTouch())) { Text(env.t("ui.check.showLess")) }
            } else {
                TextButton({ expanded = true }, Modifier.then(minTouch())) { Text(env.t("ui.check.showAll", shown.size)) }
            }
        }
        }
    }
}

/** Worst first: an error outranks a warning, and an informational note comes last. */
private fun rank(severity: String): Int = when (severity) {
    "error" -> 0
    "warn", "warning" -> 1
    "info" -> 2
    else -> 3
}
