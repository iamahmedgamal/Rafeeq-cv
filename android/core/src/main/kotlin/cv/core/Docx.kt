package cv.core

import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * A CV as a .docx: one linear column of real paragraphs, no look, no page.
 *
 * This is the export an applicant tracking system can read, because the file carries the text as text instead of
 * drawing it on a page: a PDF's text layer can lose an Arabic word (the lam-alef ligature reaches it as separate runs,
 * see delivery/ARABIC-PDF-FINDING.md), and nothing downstream can put it back. A .docx has no such layer.
 *
 * The content is [CvOutline], so the words are the page's words in the page's order, including the tag join. The
 * package is three small XML parts written by hand and zipped with `java.util.zip`, the same library the importer uses
 * to read one back, so there is no dependency and nothing to download on a phone.
 *
 * The package is the OOXML minimum Word accepts: `[Content_Types].xml`, `_rels/.rels` and `word/document.xml`, with
 * formatting carried on each run rather than through a style part, so there is no `pStyle` that could point at a style
 * that does not exist. Zip entry times are fixed, so the same CV produces the same bytes.
 */
object Docx {
    private val ARABIC = Regex("[\u0600-\u06FF\u0750-\u077F\uFB50-\uFDFF\uFE70-\uFEFF]")

    /** Half-points, so a reader gets a hierarchy without a style part to resolve. */
    private fun size(k: CvOutline.Kind): Int = when (k) {
        CvOutline.Kind.NAME -> 36
        CvOutline.Kind.SECTION -> 26
        CvOutline.Kind.HEADLINE, CvOutline.Kind.TITLE -> 22
        CvOutline.Kind.SUBTITLE -> 20
        CvOutline.Kind.CONTACT, CvOutline.Kind.DATE, CvOutline.Kind.META -> 18
        else -> 20
    }

    private fun bold(k: CvOutline.Kind) =
        k == CvOutline.Kind.NAME || k == CvOutline.Kind.SECTION || k == CvOutline.Kind.TITLE

    fun write(r: ResolvedCv): ByteArray {
        val rtlDoc = r.dir == "rtl"
        val body = StringBuilder()
        for (l in CvOutline.of(r)) {
            if (l.text.isEmpty()) continue
            body.append(paragraph(l, rtlDoc))
        }
        val document = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"><w:body>$body<w:sectPr><w:pgSz w:w="11906" w:h="16838"/><w:pgMar w:top="1134" w:right="1134" w:bottom="1134" w:left="1134" w:header="708" w:footer="708" w:gutter="0"/></w:sectPr></w:body></w:document>"""
        val parts = listOf(
            "[Content_Types].xml" to """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/></Types>""",
            "_rels/.rels" to """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/></Relationships>""",
            "word/document.xml" to document,
        )
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { z ->
            for ((name, text) in parts) {
                val e = ZipEntry(name)
                e.time = 315532800000L // 1980-01-01: a fixed stamp, so the same CV writes the same bytes
                z.putNextEntry(e); z.write(text.toByteArray(Charsets.UTF_8)); z.closeEntry()
            }
        }
        return out.toByteArray()
    }

    private fun paragraph(l: CvOutline.Line, rtlDoc: Boolean): String {
        val rtl = rtlDoc || ARABIC.containsMatchIn(l.text)
        val bullet = l.kind == CvOutline.Kind.BULLET
        val p = StringBuilder("<w:p><w:pPr>")
        if (rtl) p.append("<w:bidi/>")
        if (l.kind == CvOutline.Kind.SECTION) p.append("<w:spacing w:before=\"200\" w:after=\"40\"/>") else p.append("<w:spacing w:after=\"40\"/>")
        if (bullet) p.append("<w:ind w:start=\"284\" w:hanging=\"284\"/>")
        // No `w:jc` on a bidi paragraph: in one, `right` means the end edge, which is the left, and it pushes the whole
        // page to the wrong side. The default start alignment already puts RTL text on the right, measured in LibreOffice
        // at x 458-533 of a 595pt page against 56 when `w:jc w:val="right"` was set.
        p.append("</w:pPr><w:r><w:rPr>")
        if (bold(l.kind)) p.append("<w:b/>")
        val sz = size(l.kind)
        p.append("<w:sz w:val=\"").append(sz).append("\"/><w:szCs w:val=\"").append(sz).append("\"/>")
        if (rtl) p.append("<w:rtl/>")
        p.append("</w:rPr><w:t xml:space=\"preserve\">").append(esc(if (bullet) "• " + l.text else l.text)).append("</w:t></w:r></w:p>")
        return p.toString()
    }

    /** XML 1.0: `&`, `<` and `>` are escaped, and the control characters XML cannot carry are dropped. */
    private fun esc(s: String): String {
        val b = StringBuilder(s.length + 8)
        for (ch in s) when {
            ch == '&' -> b.append("&amp;")
            ch == '<' -> b.append("&lt;")
            ch == '>' -> b.append("&gt;")
            ch.code < 0x20 && ch != '\t' && ch != '\n' && ch != '\r' -> Unit
            else -> b.append(ch)
        }
        return b.toString()
    }
}
