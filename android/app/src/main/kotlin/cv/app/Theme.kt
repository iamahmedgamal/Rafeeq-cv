package cv.app

import android.content.Context
import android.graphics.Typeface
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.Typeface as ComposeTypeface
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp

/**
 * The UI face and the document-preview faces.
 *
 * UI: IBM Plex Sans Arabic, Regular and Bold, from res/font, one family for both languages and every role, headings
 * included (ruling of 2026-12-05). Cairo is gone; the Latin UI uses the same file, whose Latin letters are part of it.
 * The licence travels with it in assets/fonts/licenses/OFL-IBMPlexSansArabic.txt, and the files are unmodified: the OFL
 * reserves the name "Plex", so an edited copy could not carry it.
 *
 * Document preview: bundled Noto/Inter files from assets/fonts, unchanged. The PDF engine's own font pack (assets/pdf,
 * checked against fonts.lock.json) is a different thing and is not touched here.
 */
class AppFonts(private val ctx: Context) {
    private fun fam(vararg files: String): FontFamily {
        for (f in files) try { return FontFamily(ComposeTypeface(Typeface.createFromAsset(ctx.assets, "fonts/$f"))) } catch (_: Exception) {}
        return FontFamily.Default
    }
    /** The UI face: two real weights, so a bold heading is the Bold file and not a synthesised one. */
    val ui = FontFamily(
        Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
        Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold),
    )
    val docArab = fam("NotoNaskhArabic-Regular.ttf", "NotoSansArabic-Regular.ttf")
    val docArabBold = fam("NotoNaskhArabic-Bold.ttf", "NotoNaskhArabic-Regular.ttf")
    val docLatn = fam("Inter-Regular.ttf")
    val docLatnBold = fam("Inter-Bold.ttf", "Inter-Regular.ttf")
}

class Env(val vm: AppViewModel, val fonts: AppFonts, val lang: String, val tokens: Tokens, val colors: ThemeColors, val dark: Boolean) {
    fun t(key: String, vararg a: Any) = vm.strings.get(lang, key, *a)
    val isRtl get() = vm.dirOf(lang) == "rtl"
}
val LocalEnv = staticCompositionLocalOf<Env> { error("no env") }

@Composable
fun AppTheme(vm: AppViewModel, fonts: AppFonts, lang: String, themeMode: String, content: @Composable () -> Unit) {
    val dark = when (themeMode) { "dark" -> true; "light" -> false; else -> isSystemInDarkTheme() }
    val tk = vm.tokens
    val c = if (dark) tk.dark else tk.light
    val scheme: ColorScheme = (if (dark) darkColorScheme() else lightColorScheme()).copy(
        primary = c.primary, onPrimary = c.onPrimary, background = c.surfaceDim, onBackground = c.ink,
        surface = c.surface, onSurface = c.ink, surfaceVariant = c.surfaceDim, onSurfaceVariant = c.muted,
        outline = c.rule, outlineVariant = c.rule, error = c.danger,
        primaryContainer = c.surfaceDim, onPrimaryContainer = c.primary,
        secondaryContainer = c.surfaceDim, onSecondaryContainer = c.ink, surfaceTint = c.primary,
    )
    val family = fonts.ui
    fun st(role: String): TextStyle { val r = tk.role(role); return TextStyle(fontFamily = family, fontSize = r.sizeSp.sp, lineHeight = r.lineSp.sp, fontWeight = FontWeight(r.weight)) }
    val typo = Typography(
        displayLarge = st("display"), displayMedium = st("display"), displaySmall = st("title1"),
        headlineLarge = st("title1"), headlineMedium = st("title1"), headlineSmall = st("title2"),
        titleLarge = st("title2"), titleMedium = st("title3"), titleSmall = st("bodyStrong"),
        bodyLarge = st("body"), bodyMedium = st("body"), bodySmall = st("bodySmall"),
        labelLarge = st("label"), labelMedium = st("label"), labelSmall = st("caption"),
    )
    val env = Env(vm, fonts, lang, tk, c, dark)
    val dir = if (vm.dirOf(lang) == "rtl") LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalEnv provides env, LocalLayoutDirection provides dir) {
        MaterialTheme(colorScheme = scheme, typography = typo, content = content)
    }
}
