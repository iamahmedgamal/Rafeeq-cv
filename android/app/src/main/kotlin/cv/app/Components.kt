package cv.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable fun minTouch(): Modifier = Modifier.defaultMinSize(minWidth = LocalEnv.current.tokens.touchMinDp.dp, minHeight = LocalEnv.current.tokens.touchMinDp.dp)

@Composable
fun AppIconButton(icon: ImageVector, label: String, onClick: () -> Unit, enabled: Boolean = true) {
    IconButton(onClick = onClick, enabled = enabled, modifier = minTouch().semantics { contentDescription = label }) {
        Icon(icon, contentDescription = null)
    }
}

@Composable
fun SectionCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val tk = LocalEnv.current.tokens
    Surface(
        modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(tk.radiusMd.dp), color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline), tonalElevation = 0.dp,
    ) { Column(Modifier.padding(tk.space("s4").dp), verticalArrangement = Arrangement.spacedBy(tk.space("s2").dp)) { content() } }
}

/**
 * The unboxed counterpart of [SectionCard]: same padding, no border and no surface.
 *
 * When every block is a card, nothing reads as the section it belongs to - the screen becomes a stack of equals. One
 * thing per screen is the main thing and gets this; grouped secondary content keeps the card.
 */
@Composable
fun SectionBlock(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val tk = LocalEnv.current.tokens
    Column(
        modifier.fillMaxWidth().padding(vertical = tk.space("s2").dp),
        verticalArrangement = Arrangement.spacedBy(tk.space("s2").dp),
    ) { content() }
}

/** A hairline between unboxed rows, so a list of them still reads as a list. */
@Composable
fun Hairline(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outline))
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val tk = LocalEnv.current.tokens
    Button(onClick, modifier.defaultMinSize(minHeight = tk.touchMinDp.dp), enabled = enabled, shape = RoundedCornerShape(tk.radiusMd.dp)) { Text(text) }
}

@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val tk = LocalEnv.current.tokens
    OutlinedButton(onClick, modifier.defaultMinSize(minHeight = tk.touchMinDp.dp), enabled = enabled, shape = RoundedCornerShape(tk.radiusMd.dp)) { Text(text) }
}

@Composable
fun DangerButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val tk = LocalEnv.current.tokens
    Button(onClick, modifier.defaultMinSize(minHeight = tk.touchMinDp.dp), shape = RoundedCornerShape(tk.radiusMd.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = LocalEnv.current.colors.surface)) { Text(text) }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun ChipRow(options: List<Pair<String, String>>, selected: String?, onSelect: (String) -> Unit) {
    val tk = LocalEnv.current.tokens
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(tk.space("s2").dp)) {
        for ((value, label) in options) FilterChip(
            selected = value == selected, onClick = { onSelect(value) }, label = { Text(label) },
            modifier = Modifier.defaultMinSize(minHeight = tk.touchMinDp.dp),
        )
    }
}

@Composable
fun LabeledField(
    label: String, value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier,
    multiline: Boolean = false, ltr: Boolean = false, hint: String? = null,
) {
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text(label) }, modifier = modifier.fillMaxWidth(),
        minLines = if (multiline) 3 else 1, singleLine = !multiline,
        supportingText = if (hint != null) ({ Text(hint) }) else null,
    )
}

@Composable
fun RowTitle(text: String, modifier: Modifier = Modifier) {
    // heading(): TalkBack can jump section to section instead of reading the whole screen
    Text(text, style = MaterialTheme.typography.titleMedium, modifier = modifier.semantics { heading() })
}

/** A status line (saved / failed / restored / import error) that screen readers announce when it appears or changes. */
@Composable
fun StatusText(text: String, modifier: Modifier = Modifier, error: Boolean = false) {
    Text(
        text, style = MaterialTheme.typography.bodySmall,
        color = if (error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}

@Composable
fun Muted(text: String, modifier: Modifier = Modifier) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = modifier)
}

@Composable
fun ClickRow(onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    val tk = LocalEnv.current.tokens
    Row(
        modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).defaultMinSize(minHeight = tk.touchMinDp.dp).padding(vertical = tk.space("s2").dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(tk.space("s3").dp),
    ) { content() }
}
