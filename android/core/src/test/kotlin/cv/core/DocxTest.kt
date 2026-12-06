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

    private fun names(b: ByteArray): List<String> {
        val out = mutableListOf<String>()
        ZipInputStream(ByteArrayInputStream(b)).use { z -> while (true) { val e = z.nextEntry ?: break; out += e.name } }
        return out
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

    /**
     * The photo is a picture part, and the file a CV exports is a file with a face in it: an Egyptian CV is expected to
     * carry one. The bytes here are a PNG header with a 400 x 300 size, not a picture to look at, because the assertion
     * is about the package the writer builds; the rendered proof of the same shape is the lane's LibreOffice frame.
     */
    @Test fun carriesThePhotoAsAPicturePartAndNoWords() {
        val png = byteArrayOf(
            0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, // signature
            0, 0, 0, 13, 0x49, 0x48, 0x44, 0x52, // IHDR, 13 bytes
            0, 0, 0x01, 0x90.toByte(), // width 400
            0, 0, 0x01, 0x2C, // height 300
            8, 2, 0, 0, 0, // depth, colour type, compression, filter, interlace
        )
        val r = resolved("01")
        val without = Docx.write(r)
        val with = Docx.write(r, png)
        val xml = part(with, "word/document.xml")
        assertTrue("word/media/image1.png" in names(with), "the picture is a part of the package")
        assertTrue(part(with, "[Content_Types].xml").contains("<Default Extension=\"png\" ContentType=\"image/png\"/>"))
        assertTrue(part(with, "word/_rels/document.xml.rels").contains("Target=\"media/image1.png\""))
        assertTrue(xml.contains("<w:drawing"), "the photo is a drawing, not a word")
        assertTrue(xml.contains("r:embed=\"rId2\""), "the drawing points at the image part")
        // 400 x 300 cropped to a square loses 12.5% of the width on each side and nothing of the height: a crop, not a squash
        assertTrue(xml.contains("<a:srcRect l=\"12500\" t=\"0\" r=\"12500\" b=\"0\"/>"))
        val extent = Regex("<wp:extent cx=\"(\\d+)\" cy=\"(\\d+)\"/>").find(xml)!!.groupValues
        assertEquals(extent[1], extent[2], "the photo box is square")
        assertEquals(864000, extent[1].toInt(), "24 mm is 864000 EMU")
        assertEquals(paragraphs(part(without, "word/document.xml")), paragraphs(xml), "a photo adds no word to the document")
        // Anything that is not a PNG or a JPEG is left out, so a stray file never becomes a broken picture part.
        assertFalse(part(Docx.write(r, ByteArray(40)), "word/document.xml").contains("<w:drawing"))
        assertFalse("word/media/image1.png" in names(Docx.write(r, ByteArray(40))))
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
