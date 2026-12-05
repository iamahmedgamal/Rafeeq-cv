package cv.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cv.core.Edit

@Composable
fun HomeScreen(vm: AppViewModel, go: (Screen) -> Unit) {
    val env = LocalEnv.current
    val doc by vm.doc.collectAsState()
    val save by vm.saveState.collectAsState()
    var confirmDelete by remember { mutableStateOf<String?>(null) }
    var newName by remember { mutableStateOf<Boolean>(false) }
    Page(env.t("ui.home.title"), null, actions = {
        SaveBadge(save)
        AppIconButton(Icons.Default.Settings, env.t("ui.settings.title"), { go(Screen.Settings) })
    }) { pad ->
        ListPage(pad) {
            item {
                SectionCard {
                    RowTitle(env.t("ui.home.profileCard"))
                    Muted(env.t("ui.home.profileHint"))
                    SecondaryButton(env.t("ui.home.editProfile"), { go(Screen.Profile) }, Modifier.fillMaxWidth())
                }
            }
            items(doc.cvs, key = { it.id }) { cv ->
                SectionCard {
                    RowTitle(cv.name)
                    // The template's human name in the UI language, never the internal look id: ids do not reach users.
                    val langName = vm.strings.locales.firstOrNull { it.code == cv.locale }?.name ?: cv.locale
                    val lookName = vm.strings.find(env.lang, "ui.template.${cv.templateId}")
                    Muted(if (lookName != null) env.t("ui.home.cvMeta", langName, lookName) else langName)
                    // At a large system font the pair cannot share one line at phone width in every language:
                    // the primary would be squeezed under its label's width and break inside a word. Stack instead.
                    val duplicate = @Composable {
                        SecondaryButton(env.t("ui.home.duplicate"), {
                            vm.edit(null) { d -> Edit.duplicateCv(d, cv.id, env.t("ui.home.copyName", cv.name)).first }
                        })
                    }
                    if (LocalDensity.current.fontScale >= 1.3f) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            PrimaryButton(env.t("ui.home.open"), { go(Screen.CvEditor(cv.id)) }, Modifier.fillMaxWidth())
                            duplicate()
                            if (doc.cvs.size > 1) DangerButton(env.t("ui.home.delete"), { confirmDelete = cv.id }, Modifier.fillMaxWidth())
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            PrimaryButton(env.t("ui.home.open"), { go(Screen.CvEditor(cv.id)) }, Modifier.weight(1f))
                            duplicate()
                            if (doc.cvs.size > 1) AppIconButton(Icons.Default.Delete, env.t("ui.home.delete"), { confirmDelete = cv.id })
                        }
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryButton(env.t("ui.home.newCv"), { newName = true }, Modifier.fillMaxWidth())
                    SecondaryButton(env.t("ui.home.import"), { go(Screen.ImportCv) }, Modifier.fillMaxWidth())
                    SecondaryButton(env.t("ui.home.coverLetters"), { go(Screen.CoverList) }, Modifier.fillMaxWidth())
                    SecondaryButton(env.t("ui.home.website"), { go(Screen.Website) }, Modifier.fillMaxWidth())
                }
            }
        }
    }
    if (newName) {
        var name by remember { mutableStateOf("") }
        var loc by remember { mutableStateOf(vm.uiLang.value) }
        AlertDialog(
            onDismissRequest = { newName = false },
            title = { Text(env.t("ui.home.newCv")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LabeledField(env.t("ui.home.cvName"), name, { name = it })
                    Muted(env.t("ui.home.cvLanguage"))
                    ChipRow(vm.strings.locales.filter { it.tier <= 2 }.map { it.code to it.name!! }, loc) { loc = it }
                }
            },
            confirmButton = {
                TextButton({
                    var id = ""
                    vm.edit(null) { d -> val (nd, i) = Edit.addCv(d, name.ifBlank { env.t("ui.home.firstCvName") }, loc); id = i; nd }
                    newName = false; go(Screen.CvEditor(id))
                }, Modifier.defaultMinSizeTouch()) { Text(env.t("ui.common.create")) }
            },
            dismissButton = { TextButton({ newName = false }) { Text(env.t("ui.common.cancel")) } },
        )
    }
    confirmDelete?.let { id ->
        AlertDialog(
            onDismissRequest = { confirmDelete = null },
            title = { Text(env.t("ui.home.deleteTitle")) }, text = { Text(env.t("ui.home.deleteBody")) },
            confirmButton = { TextButton({ vm.deleteCv(id); confirmDelete = null }) { Text(env.t("ui.home.delete"), color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton({ confirmDelete = null }) { Text(env.t("ui.common.cancel")) } },
        )
    }
}

@Composable fun Modifier.defaultMinSizeTouch(): Modifier = this.then(minTouch())
