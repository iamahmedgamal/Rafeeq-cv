package cv.core

import java.io.File
import kotlin.test.*
import kotlinx.serialization.json.*

/** Scripted engine: page counts per (fit mode); level reported for auto. */
private class Scripted(val natural: Int, val auto: Int, val autoLevel: Int = 3) : PdfEngine {
    override fun render(resolved: ResolvedCv, template: String) = ByteArray(0)
    override fun renderPdf(resolved: ResolvedCv, opts: PdfOptions): PdfResult =
        if (opts.fit == "auto") PdfResult(byteArrayOf(2), auto, autoLevel, auto <= opts.target)
        else PdfResult(byteArrayOf(1), natural, 0, natural <= opts.target)
}

class FitPolicyTest {
    private val dir = System.getProperty("contractsDir")
    private val resolved: ResolvedCv by lazy {
        val loc = Codec.parseLocales(File(dir, "locales.json").readText())
        val cat = Catalogs(File(dir, "i18n").listFiles { f -> f.extension == "json" && !f.name.startsWith("ui") }!!.associate { it.nameWithoutExtension to Codec.parseCatalog(it.readText()) })
        val el = Json.parseToJsonElement(File(dir, "corpus/cases/05-ar-minimal.json").readText())
        val docEl = el.jsonObject["doc"] ?: el
        val doc = Codec.json.decodeFromJsonElement(CvDocument.serializer(), docEl)
        Resolver.resolve(doc, doc.cvs[0].id, loc, cat)
    }
    @Test fun branch3_autoReachesTarget() {
        val o = FitPolicy.render(Scripted(2, 1, 2), resolved)
        assertEquals(1, o.result.pageCount); assertEquals(2, o.result.fitLevel); assertFalse(o.fitNotReached)
    }
    @Test fun branch4_autoShorterButNotTarget() { // H06-ar: 4 natural, 3 compressed
        val o = FitPolicy.render(Scripted(4, 3), resolved)
        assertEquals(3, o.result.pageCount); assertEquals(3, o.result.fitLevel); assertTrue(o.fitNotReached)
    }
    @Test fun branch5_compressionShortensNothing_shipsNaturalLevel0() { // 06-ar, H06-en: 3 and 3
        val o = FitPolicy.render(Scripted(3, 3), resolved)
        assertEquals(3, o.result.pageCount); assertEquals(0, o.result.fitLevel); assertTrue(o.fitNotReached)
        assertContentEquals(byteArrayOf(1), o.result.pdf)
    }
    @Test fun naturalAlreadyFits() {
        val o = FitPolicy.render(Scripted(1, 1, 0), resolved)
        assertFalse(o.fitNotReached); assertEquals(0, o.result.fitLevel)
    }

    /** The six measured cases from engine v18 fit-rule-test.mjs: 06 and H06-en 3/3, H06-ar 4/3, targets 3 and 2. */
    private fun scripted(nat: Int, comp: Int, t: Int): FitOutcome {
        // engine stops at the first level whose pages <= target; compressed count only drops at the last level
        val level = if (nat <= t) 0 else if (comp <= t) 1 else 3
        return FitPolicy.render(Scripted(nat, if (nat <= t) nat else comp, level), resolved, t)
    }
    @Test fun sixMeasuredCases() {
        val a = scripted(3, 3, 3); assertEquals(3, a.result.pageCount); assertEquals(0, a.result.fitLevel); assertFalse(a.fitNotReached)
        val b = scripted(3, 3, 2); assertEquals(3, b.result.pageCount); assertEquals(0, b.result.fitLevel); assertTrue(b.fitNotReached); assertEquals(3, b.result.naturalPages)
        val c = scripted(4, 3, 3); assertEquals(3, c.result.pageCount); assertEquals(1, c.result.fitLevel); assertFalse(c.fitNotReached); assertEquals(4, c.result.naturalPages)
        val d = scripted(4, 3, 2); assertEquals(3, d.result.pageCount); assertEquals(3, d.result.fitLevel); assertTrue(d.fitNotReached)
    }

    @Test fun chooseFitMatchesEngineV21() {
        fun c(vararg p: Int, t: Int) = chooseFit(p.toList(), t).let { it.level to it.reached }
        assertEquals(0 to true, c(1, 1, 1, 1, t = 1))
        assertEquals(1 to true, c(2, 1, 1, 1, t = 1))                 // H02-en: reaches 1 at level 1, lowest level wins
        assertEquals(0 to false, c(2, 2, 2, 2, t = 1))                // H02-ar: nothing reached, nothing shorter, ship natural
        assertEquals(3 to true, c(4, 4, 4, 3, t = 3))                 // H06-ar target 3 now level 3
        assertEquals(0 to false, c(3, 3, 3, 3, t = 2))                // 06 / H06-en target 2
        assertEquals(2 to false, c(5, 5, 4, 4, t = 2))                // strictly below natural, lowest level on ties
    }
}
