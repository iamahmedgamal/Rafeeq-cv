package app.cv.pdf

import cv.core.Codec
import cv.core.PdfEngine
import cv.core.chooseFit
import cv.core.PdfPatch
import cv.core.PdfOptions
import cv.core.PdfResult
import cv.core.ResolvedCv
import java.security.MessageDigest
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** Low-level renderer seam so JVM tests and the device share the same fit logic. Returns (pdf, pageCount). */
fun interface TypstBackend { fun render(template: String, data: String, level: Int, fonts: List<ByteArray>): Pair<ByteArray, Int> }

/** Fonts from lane G, each file checked against fonts.lock.json sha256 before use. */
object FontPack {
    val REQUIRED = listOf("NotoSans-Regular.ttf", "NotoSans-Bold.ttf", "NotoNaskhArabic-Regular.ttf", "NotoNaskhArabic-Bold.ttf", "NotoEmoji-Regular.ttf")
    fun sha256(b: ByteArray) = MessageDigest.getInstance("SHA-256").digest(b).joinToString("") { "%02x".format(it) }
    /** [read] returns the bytes of a bundled font file by name. Throws if the hash differs from the lock. */
    fun verified(lockJson: String, read: (String) -> ByteArray, names: List<String> = REQUIRED): List<ByteArray> {
        val lock = Codec.json.parseToJsonElement(lockJson).jsonObject["fonts"]!!.jsonArray.associate {
            val o = it.jsonObject; o["file"]!!.jsonPrimitive.content to o["sha256"]!!.jsonPrimitive.content
        }
        return names.map { n ->
            val b = try { read(n) } catch (e: Exception) { error("font $n missing from the bundle") }; val want = lock[n] ?: error("font $n not in fonts.lock.json")
            check(sha256(b) == want) { "font $n sha256 mismatch" }
            b
        }
    }
}

/** The render projection: combining marks dropped from every string in the resolved model. Model untouched. */
fun projectForRender(e: kotlinx.serialization.json.JsonElement): kotlinx.serialization.json.JsonElement = when (e) {
    is kotlinx.serialization.json.JsonPrimitive -> if (e.isString) kotlinx.serialization.json.JsonPrimitive(cv.core.Resolver.stripMarks(e.content)) else e
    is kotlinx.serialization.json.JsonArray -> kotlinx.serialization.json.JsonArray(e.map { projectForRender(it) })
    is kotlinx.serialization.json.JsonObject -> kotlinx.serialization.json.JsonObject(e.mapValues { projectForRender(it.value) })
}

/** Android PdfEngine: Typst compiled to a native library. [template] is lane A's template.typ (all templates, chosen by resolved.templateId). */
class TypstPdfEngine(private val template: String, private val fonts: List<ByteArray>, private val backend: TypstBackend) : PdfEngine {
    private val coverage = cv.core.FontCoverage(fonts)
    /** Characters no bundled PDF font covers (engine v26 definition). A warning only; never blocks an export. */
    fun uncovered(r: ResolvedCv): List<String> = cv.core.Uncovered.find(Codec.resolvedToElement(r) as kotlinx.serialization.json.JsonObject, coverage)
    /**
     * contracts 1.0.63 render projection (engine-pdf/web/project.mjs): every string in the resolved model is stripped of
     * combining marks (U+064B..U+065F, U+0670) before typesetting. This compiler draws a base+mark cluster as two glyphs
     * that each carry the cluster's text, so a marked word reaches every extractor broken and duplicated. The model is
     * not touched - the editor, the JSON Resume export and the stored data keep every mark; only the typeset page and its
     * text layer carry the unmarked form, and the export screen discloses it (ui.export.marks).
     */
    private fun data(r: ResolvedCv): String {
        // A block that is present must be complete: the contract refuses a partial block rather than filling a missing
        // value with a default (contracts/resolved-cv.schema.json, $defs/Render). Refused here, before any compile, so the
        // screen shows a reason instead of a document rendered from half a snapshot.
        r.render?.let { b ->
            val missing = cv.core.RenderSnapshot.problems(b)
            if (missing.isNotEmpty()) throw PdfUnavailableException("render block incomplete: " + missing.joinToString())
        }
        return Codec.json.encodeToString(
            kotlinx.serialization.json.JsonElement.serializer(), projectForRender(Codec.resolvedToElement(r)),
        )
    }

    /** Low-level: no fitting. A document with a block renders at the level the block was measured at; without one, level 0. */
    override fun render(resolved: ResolvedCv, template: String): ByteArray =
        backend.render(this.template, data(resolved), cv.core.RenderSnapshot.levelOf(resolved.render) ?: 0, fonts).first

    override fun renderPdf(resolved: ResolvedCv, opts: PdfOptions): PdfResult {
        val d = data(resolved)
        val unc = uncovered(resolved)
        // A document that carries a block renders at the level it was measured at: its stored values are the ones for that
        // level, so an export never re-derives them at level 0. A fit sweep still probes 0..3 and the template uses the
        // stored values only at the level they were computed for, so the sweep can still find a level that fits.
        val stored = cv.core.RenderSnapshot.levelOf(resolved.render)
        if (opts.fit != "auto") {
            val at = backend.render(template, d, stored ?: 0, fonts)
            return PdfResult(at.first, at.second, stored ?: 0, at.second <= opts.target, at.second, unc)
        }
        val natural = backend.render(template, d, 0, fonts)
        val runs = arrayListOf(natural)
        if (natural.second > opts.target) for (l in 1..3) runs.add(backend.render(template, d, l, fonts))
        val pick = chooseFit(runs.map { it.second }, opts.target)
        val r = runs[pick.level]
        return PdfResult(r.first, r.second, pick.level, pick.reached, natural.second, unc)
    }
}

/** Thrown by [UnavailablePdfEngine]. The export screen shows a visible error; there is never a stand-in PDF. */
class PdfUnavailableException(reason: String) : RuntimeException(reason)

/** Used when the template, native library or a font hash check failed. Every render fails loudly; the rest of the app keeps working. */
class UnavailablePdfEngine(val reason: String) : PdfEngine {
    override fun render(resolved: ResolvedCv, template: String): ByteArray = throw PdfUnavailableException(reason)
    override fun renderPdf(resolved: ResolvedCv, opts: PdfOptions): PdfResult = throw PdfUnavailableException(reason)
}


/** Post-processing every native render goes through: patch /Suspects, then refuse anything that is not a sane PDF carrying the template hash. */
object NativePost {
    fun finish(raw: ByteArray): ByteArray {
        val pdf = PdfPatch.stripSuspects(raw)
        val bad = PdfPatch.sanity(pdf)
        check(bad.isEmpty()) { "pdf sanity failed: " + bad.joinToString() }
        check(String(pdf, Charsets.ISO_8859_1).contains("/Keywords (tpl-" + PdfBundle.TEMPLATE_SHA_PREFIX + ")")) { "pdf does not carry the template hash" }
        return pdf
    }
}

/** Builds the Typst-backed engine from bundled assets, or an [UnavailablePdfEngine] carrying the reason. Never a fake PDF. */
object PdfBundle {
    /** Template of engine v22 to v26 (lane A). Changing the template asset requires a contract bump and a new prefix here. */
    const val TEMPLATE_SHA_PREFIX = "fe61c11aed0a" // contracts 1.0.65 template that reads the render block (STYLE-SURFACE-SPEC 6a)

    fun create(text: (String) -> String, bytes: (String) -> ByteArray, backend: TypstBackend): PdfEngine = try {
        val template = text("pdf/template.typ")
        check(FontPack.sha256(template.toByteArray(Charsets.UTF_8)).startsWith(TEMPLATE_SHA_PREFIX)) { "template hash mismatch" }
        val fonts = FontPack.verified(text("pdf/fonts.lock.json"), { n -> bytes("pdf/$n") })
        TypstPdfEngine(template, fonts, backend)
    } catch (e: Throwable) { UnavailablePdfEngine(e.message ?: e.javaClass.simpleName) }
}
