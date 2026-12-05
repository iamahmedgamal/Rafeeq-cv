package cv.app

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import cv.core.assist.FindingsResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Check mode: completeness, the keyword gap, findings next to their line.
 *
 * It reads like a to-do list rather than a report. The completeness number is the screen's main thing and it is unboxed;
 * the job text sits above the findings because pasting it changes what the findings are, so it is an input to them and not
 * an appendix after them; and only the three findings that matter are shown, each as one sentence with the one thing to do
 * about it, with everything else behind a single "show all".
 */
@Composable
fun CheckPanel(vm: AppViewModel, cvId: String, openAts: () -> Unit = {}, onOpenField: (String) -> Unit = {}) {
    val env = LocalEnv.current
    val doc by vm.doc.collectAsState()
    val pages by vm.pages.collectAsState()
    var job by remember(cvId) { mutableStateOf("") }          // never persisted
    var dismissed by remember(cvId) { mutableStateOf(setOf<String>()) }
    var expanded by remember(cvId) { mutableStateOf(false) }
    var openGroup by remember(cvId) { mutableStateOf<String?>(null) }
    var res by remember { mutableStateOf<Pair<FindingsResult, Map<String, String>>?>(null) }
    var failed by remember { mutableStateOf(false) }
    var attempt by remember(cvId) { mutableStateOf(0) }
    LaunchedEffect(doc, pages[cvId], job, attempt) {
        res = null
        failed = false
        delay(500)
        // A check that neither returns nor throws used to leave the panel on a bare ellipsis with no end: the failure
        // it could not see was an engine that never answers, not one that throws. Past this budget the panel says so
        // in words and offers a way out, so no user can sit in front of a placeholder forever.
        val out = withTimeoutOrNull(CHECKS_BUDGET_MS) {
            try { withContext(Dispatchers.Default) { vm.runChecks(cvId, job) } } catch (e: Exception) { null }
        }
        if (out == null) failed = true else res = out
    }
    val locale = doc.cvs.firstOrNull { it.id == cvId }?.locale ?: "en"

    fun pathLabel(p: String): String {
        val seg = p.removePrefix("profile.").removePrefix("personal.")
        vm.strings.find(env.lang, "ui.profile.$seg")?.let { return it }
        vm.strings.find(env.lang, "section.$seg")?.let { return it }
        if (seg == "experience.bullets") return vm.strings.find(env.lang, "ui.exp.bullets") ?: seg
        return seg
    }

    /**
     * What a finding is about, in words. The engine reports a path, and a path is not a place a person can look: the
     * SECTION_EMPTY finding said "this section is shown but has no content" and named no section at all. The subject is
     * the section's own name when the path points at a section (its override first, then the kind), and the field label
     * pathLabel() already knows otherwise. Null when neither resolves, rather than printing a raw path at a user.
     */
    fun findingSubject(p: String): String? {
        val cv = doc.cvs.firstOrNull { it.id == cvId }
        // Most findings point inside a section rather than at one ("...experience.exp1.bullets.b2"), so the section is
        // found by the kind token in the path. Without this the card stayed unnamed for every repeated-word and
        // first-person finding, which is most of them.
        val kinds = listOf(
            "summary", "experience", "education", "skills", "languages", "certifications", "projects",
            "courses", "volunteer", "awards", "references", "personal",
        )
        val kind = kinds.firstOrNull { p == it || p.contains(".$it.") || p.endsWith(".$it") }
        if (kind != null) {
            cv?.sections?.firstOrNull { it.kind == kind }?.titleOverride?.get(locale)?.takeIf { it.isNotBlank() }?.let { return it }
            vm.strings.find(env.lang, "section.$kind")?.let { return it }
        }
        val secId = p.substringAfter(".sections.", "").takeIf { it.isNotEmpty() && !it.contains('.') }
        if (secId != null && cv != null) {
            val sec = cv.sections.firstOrNull { it.id == secId }
            if (sec != null) {
                sec.titleOverride?.get(cv.locale)?.takeIf { it.isNotBlank() }?.let { return it }
                vm.strings.find(env.lang, "section.${sec.kind}")?.let { return it }
            }
        }
        return pathLabel(p).takeIf { it.isNotBlank() && it != p && !it.contains('.') }
    }

    Column(Modifier.verticalScroll(rememberScrollState()).padding(env.tokens.space("s3").dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SecondaryButton(env.t("ui.ats.open"), openAts, Modifier.fillMaxWidth())
        val r = res?.first
        // No `return@Column` here: an early return out of a composable lambda leaves the composer's group unbalanced and
        // the screen dies in Stack.pop with an IndexOutOfBoundsException. The harness found it the moment Check mode was
        // drawn before the checks had arrived. The panel is a chain of branches instead.
        if (failed) {
            // The checks could not run. Say it in words, say that nothing was changed, and give a way out: a placeholder
            // is not an answer, and neither is a dead end.
            SectionCard {
                RowTitle(env.t("ui.check.failed"))
                Muted(env.t("ui.check.failedNote"))
                SecondaryButton(env.t("ui.check.retry"), { attempt++ }, Modifier.fillMaxWidth())
            }
        } else if (r == null) {
            Muted(env.t("ui.check.running"))
        } else {

        // The missing list is what the user came to act on, so it is the screen's list; the completeness number says how
        // far along they are and is sized to be read, not to shout. One meter drawing only, and always the tracked bar:
        // at 100% an untracked bar turns into a bare rule and stops reading as a meter at all.
        SectionBlock {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    r.completeness.percent.toString() + "%",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.testTag("check.percent").semantics { contentDescription = env.t("ui.check.completeness") + " " + r.completeness.percent + "%" },
                )
                Text(
                    env.t("ui.check.completeness"),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
            LinearProgressIndicator(
                progress = r.completeness.percent / 100f,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = env.t("ui.complete.label") + " " + r.completeness.percent + "%" },
            )
            if (r.completeness.missing.isNotEmpty()) {
                RowTitle(env.t("ui.check.missing"))
                for (p in r.completeness.missing) {
                    ClickRow({ onOpenField(p) }) {
                        Text(pathLabel(p), Modifier.weight(1f))
                        Chevron()
                    }
                }
            }
        }

        // The job text is an input to the findings, so it comes before them, not after.
        SectionCard {
            RowTitle(env.t("ui.check.jobText"))
            Muted(env.t("ui.check.jobTextNote"))
            LabeledField(env.t("ui.check.jobText"), job, { job = it }, multiline = true)
            r.keywordGap?.let { g ->
                // The engine reports normalised tokens, so a comma sentence read like debug output ("kotlin, postgresql").
                // Tokens are set as tokens instead: a chip claims nothing about spelling, and the row scrolls rather than
                // clipping a long list.
                Column(Modifier.testTag("check.keywords")) {
                    if (g.present.isNotEmpty()) { RowTitle(env.t("ui.check.keywordsPresent")); TokenChips(g.present) }
                    if (g.missing.isNotEmpty()) { RowTitle(env.t("ui.check.keywordsMissing")); TokenChips(g.missing) }
                }
            }
        }

        val shown = r.findings.filter { it.id !in dismissed }.sortedBy { rank(it.severity) }
        if (shown.isEmpty()) Text(env.t("ui.check.empty"), style = MaterialTheme.typography.titleMedium)
        // One card per problem, not per occurrence. Eighteen findings were three problems said six times each, and a
        // screen of identical cards reads as noise. Findings that say the same thing and want the same fix are one
        // card carrying the count, and the card opens to the places it was found in.
        val groups = shown.groupBy { f -> f.messageKey + "\u0000" + (res?.second?.get(f.id) ?: "") }.values.toList()
        val visible = if (expanded) groups else groups.take(3)
        for (g in visible) {
            val f = g.first()
            SectionCard {
                // The card leads with what it is about: a sentence about an unnamed part of the CV is not a finding.
                findingSubject(f.path)?.let { RowTitle(it) }
                val raw = vm.strings.find(env.lang, f.messageKey)
                val params = f.params.orEmpty().map { (k, v) -> k to v }.toTypedArray()
                Text(if (raw == null) "\u27E6${f.messageKey}\u27E7" else env.t(f.messageKey, *params))
                if (g.size > 1) Muted(env.t("ui.check.occurs", g.size))
                res?.second?.get(f.id)?.let { Muted(env.t("ui.check.fix") + ": " + it) }
                if (g.size > 1) {
                    TextButton(
                        { openGroup = if (openGroup == f.id) null else f.id },
                        Modifier.then(minTouch()),
                    ) { Text(if (openGroup == f.id) env.t("ui.check.placesHide") else env.t("ui.check.places", g.size)) }
                    if (openGroup == f.id) {
                        for (x in g) {
                            ClickRow({ onOpenField(x.path) }) {
                                Text(pathLabel(x.path), Modifier.weight(1f))
                                Chevron()
                            }
                        }
                    }
                }
                TextButton({ dismissed = dismissed + g.map { it.id } }, Modifier.then(minTouch())) { Text(env.t("ui.check.dismiss")) }
            }
        }
        if (groups.size > 3) {
            if (expanded) {
                TextButton({ expanded = false }, Modifier.then(minTouch())) { Text(env.t("ui.check.showLess")) }
            } else {
                TextButton({ expanded = true }, Modifier.then(minTouch())) { Text(env.t("ui.check.showAll", groups.size)) }
            }
        }
        }
    }
}

/** How long the panel waits for the checks before it says they could not run. */
private const val CHECKS_BUDGET_MS = 20_000L

/** Worst first: an error outranks a warning, and an informational note comes last. */
private fun rank(severity: String): Int = when (severity) {
    "error" -> 0
    "warn", "warning" -> 1
    "info" -> 2
    else -> 3
}

/** Read-only tokens: a keyword the engine found or missed, set as a token rather than as prose. */
@Composable
private fun TokenChips(tokens: List<String>) {
    val tk = LocalEnv.current.tokens
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(tk.space("s2").dp),
    ) {
        for (t in tokens) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Text(t, Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
