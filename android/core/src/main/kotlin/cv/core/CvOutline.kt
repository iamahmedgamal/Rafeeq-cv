package cv.core

/**
 * A CV as ordered lines, each with the role it plays, independent of any page or look.
 *
 * This is the one source the machine-readable exports read (plain text, DOCX), so they cannot drift from each other,
 * and it reproduces the line rules the renderer prints rather than inventing its own: a pure tag section is one joined
 * keyword line per group, never one line per tag, and a group's label is its own line ending in a colon.
 * [Resolver.expectedLines] is the same walk for the PDF text layer, and `CorpusTest` already holds that to the corpus
 * goldens, so this outline is held to the same lines by `CvOutlineTest`.
 *
 * The text is the resolved model's own text: harakat and direction survive, and only the bidi controls a renderer adds
 * are removed. A writer that needs one paragraph per line skips the lines whose text is empty.
 */
object CvOutline {
    /** What the line is for. A writer decides the shape: [TITLE] is a heading, [BULLET] a list item, [META] a quiet line. */
    enum class Kind { NAME, HEADLINE, CONTACT, SECTION, TITLE, SUBTITLE, DATE, META, BODY, BULLET, TAGLINE, GROUPLABEL }

    data class Line(val kind: Kind, val text: String)

    private val BIDI = Regex("[\u2066-\u2069\u200E\u200F\u202A-\u202E\u061C]")
    private const val JOIN = "  ·  "

    private fun text(runs: List<Run>) = runs.joinToString("") { it.text }.replace(BIDI, "").trim()

    private fun kind(role: String) = when (role) {
        "title" -> Kind.TITLE
        "subtitle" -> Kind.SUBTITLE
        "date" -> Kind.DATE
        "meta" -> Kind.META
        "bullet" -> Kind.BULLET
        "tag" -> Kind.TAGLINE
        else -> Kind.BODY
    }

    fun of(r: ResolvedCv): List<Line> {
        val out = ArrayList<Line>()
        out.add(Line(Kind.NAME, text(r.header.name)))
        r.header.headline?.let { out.add(Line(Kind.HEADLINE, text(it))) }
        for (c in r.header.contacts) out.add(Line(Kind.CONTACT, text(c.runs)))
        for (s in r.sections) {
            out.add(Line(Kind.SECTION, s.title.text.replace(BIDI, "").trim()))
            val tags = s.items.isNotEmpty() && s.items.all { it.lines.size == 1 && it.lines[0].role == "tag" }
            if (tags) {
                fun tag(i: ResolvedItem) = text(i.lines[0].runs)
                fun group(i: ResolvedItem) = i.lines[0].group?.let { g -> text(g) }
                val ungrouped = s.items.filter { group(it) == null }
                if (ungrouped.isNotEmpty()) out.add(Line(Kind.TAGLINE, ungrouped.joinToString(JOIN) { tag(it) }))
                // A label opens a group that runs until the next label line, so a label that comes back later opens a
                // second group and prints again (contracts v1.0.63, corpus case 12: A, B, A).
                val groups = ArrayList<Pair<String, ArrayList<ResolvedItem>>>()
                for (i in s.items) {
                    val g = group(i) ?: continue
                    if (groups.isEmpty() || groups.last().first != g) groups.add(g to ArrayList())
                    groups.last().second.add(i)
                }
                for ((g, items) in groups) {
                    out.add(Line(Kind.GROUPLABEL, g + ":"))
                    out.add(Line(Kind.TAGLINE, items.joinToString(JOIN) { tag(it) }))
                }
            } else for (i in s.items) for (ln in i.lines) out.add(Line(kind(ln.role), text(ln.runs)))
        }
        return out
    }
}
