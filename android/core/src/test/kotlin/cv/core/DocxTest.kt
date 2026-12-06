package cv.core

import java.io.ByteArrayInputStream
import java.io.File
import java.io.StringReader
import java.util.zip.ZipInputStream
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.*
import org.xml.sax.InputSource

/**
 * The DOCX is the export an ATS reads, so these tests are about what survives into the file rather than about the
 * writer's shape: the page's lines in the page's order, the three Arabic words the PDF text layer loses, and a package
 * that is well-formed OOXML rather than a zip with the right extension.
 */
class DocxTest {
    private val dir = File(System.getProperty("contractsDir")!!)
    private val locales by lazy { Codec.parseLocales(File(dir, "locales.json").readText()) }
    private val catalogs by lazy {
        Catalogs(File(dir, "i18n").listFiles { f -> f.extension == "json" && !f.name.startsWith("ui") }!!
            .associate { it.nameWithoutExtension to Codec.parseCatalog(it.readText()) })
    }

    private fun resolved(prefix: String): ResolvedCv {
        val c = File(dir, "corpus/cases").listFiles { f -> f.extension == "json" }!!.sortedBy { it.name }.first { it.name.startsWith(prefix) }
        val d = Codec.parseDocument(c.readText())
        return Resolver.resolve(d, d.cvs[0].id, locales, catalogs)
    }

    private fun part(b: ByteArray, name: String): String {
        ZipInputStream(ByteArrayInputStream(b)).use { z ->
            while (true) {
                val e = z.nextEntry ?: break
                if (e.name == name) return z.readBytes().toString(Charsets.UTF_8)
            }
        }
        fail("the package has no $name")
        error("unreachable")
    }

    /** Paragraph text in document order, with the bullet marker the writer adds in front of a list item. */
    private fun paragraphs(xml: String): List<String> =
        Regex("<w:t[^>]*>(.*?)</w:t>", RegexOption.DOT_MATCHES_ALL).findAll(xml)
            .map { it.groupValues[1].replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&") }
            .toList()

    @Test fun carriesEveryLineThePagePrints() {
        for (prefix in listOf("01", "02", "11")) {
            val r = resolved(prefix)
            val xml = part(Docx.write(r), "word/document.xml")
            val want = CvOutline.of(r).filter { it.text.isNotEmpty() }
                .map { if (it.kind == CvOutline.Kind.BULLET) "• " + it.text else it.text }
            assertEquals(want, paragraphs(xml), "the document must hold the CV's lines in reading order")
        }
    }

    /**
     * The words the PDF loses. The text layer stores العملاء as اءلالعم because the lam-alef ligature reaches it as
     * separate runs, and حسابًا loses its mark to the render projection. A .docx carries them as text, in order, which
     * is the whole reason this export exists.
     */
    @Test fun keepsTheWordsTheArabicPdfLosesInOrder() {
        val text = paragraphs(part(Docx.write(resolved("01")), "word/document.xml")).joinToString("\n")
        val a = text.indexOf("العملاء"); val b = text.indexOf("حسابًا"); val c = text.indexOf("خلال")
        assertTrue(a >= 0, "العملاء must be in the file")
        assertTrue(b >= 0, "حسابًا must be in the file, marks and all")
        assertTrue(c >= 0, "خلال must be in the file")
        assertTrue(a < b && b < c, "the words must be in the CV's order: العملاء, then حسابًا, then خلال")
    }

    @Test fun marksArabicBidirectionalAndLeavesEnglishAlone() {
        val ar = part(Docx.write(resolved("01")), "word/document.xml")
        val en = part(Docx.write(resolved("02")), "word/document.xml")
        assertTrue(ar.contains("<w:bidi/>"), "an Arabic document marks its paragraphs bidirectional")
        assertTrue(ar.contains("<w:rtl/>"), "an Arabic document marks its runs right-to-left")
        assertFalse(en.contains("<w:bidi/>"), "an English document must not be forced right-to-left")
        assertFalse(en.contains("<w:rtl/>"), "an English document must not mark its runs right-to-left")
    }

    @Test fun isAWellFormedPackageWordCanOpen() {
        val bytes = Docx.write(resolved("01"))
        val types = part(bytes, "[Content_Types].xml")
        val rels = part(bytes, "_rels/.rels")
        val document = part(bytes, "word/document.xml")
        assertTrue(types.contains("wordprocessingml.document.main+xml"), "the content types part declares a Word main document")
        assertTrue(rels.contains("Target=\"word/document.xml\""), "the package relationship points at the main document")
        val f = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        for ((_, xml) in listOf("[Content_Types].xml" to types, "_rels/.rels" to rels, "word/document.xml" to document)) {
            f.newDocumentBuilder().parse(InputSource(StringReader(xml))) // throws on anything malformed
        }
        assertTrue(document.startsWith("<?xml"), "the document part starts with its XML declaration")
    }
}
