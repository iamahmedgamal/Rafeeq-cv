package cv.app

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import cv.core.assist.FindingsResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** Check mode: completeness, findings next to their line, keyword gap from pasted job text (kept in memory only). */
@Composable
fun CheckPanel(vm: AppViewModel, cvId: String, openAts: () -> Unit = {}) {
    val env = LocalEnv.current
    val doc by vm.doc.collectAsState()
    val pages by vm.pages.collectAsState()
    var job by remember(cvId) { mutableStateOf("") }          // never persisted
    var dismissed by remember(cvId) { mutableStateOf(setOf<String>()) }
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
        if (r == null) { if (!failed) Muted("\u2026"); return@Column }
        SectionCard {
            RowTitle(env.t("ui.check.completeness") + ": " + r.completeness.percent + "%")
            LinearProgressIndicator(
                progress = r.completeness.percent / 100f,
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = env.t("ui.complete.label") + " " + r.completeness.percent + "%" },
            )
            if (r.completeness.missing.isNotEmpty()) Muted(env.t("ui.check.missing") + " " + r.completeness.missing.joinToString("، ".takeIf { env.isRtl } ?: ", ") { pathLabel(it) })
        }
        val shown = r.findings.filter { it.id !in dismissed }
        if (shown.isEmpty()) Muted(env.t("ui.check.empty"))
        for (f in shown) SectionCard {
            val raw = vm.strings.find(env.lang, f.messageKey)
            val params = f.params.orEmpty().map { (k, v) -> k to v }.toTypedArray()
            Text(if (raw == null) "\u27E6${f.messageKey}\u27E7" else env.t(f.messageKey, *params))
            res?.second?.get(f.id)?.let { Muted(it) }
            TextButton({ dismissed = dismissed + f.id }, Modifier.then(minTouch())) { Text(env.t("ui.check.dismiss")) }
        }
        SectionCard {
            RowTitle(env.t("ui.check.jobText"))
            Muted(env.t("ui.check.jobTextNote"))
            LabeledField(env.t("ui.check.jobText"), job, { job = it }, multiline = true)
            r.keywordGap?.let { g ->
                if (g.present.isNotEmpty()) { RowTitle(env.t("ui.check.keywordsPresent")); Muted(g.present.joinToString(", ")) }
                if (g.missing.isNotEmpty()) { RowTitle(env.t("ui.check.keywordsMissing")); Muted(g.missing.joinToString(", ")) }
            }
        }
    }
}
