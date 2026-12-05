package cv.core

/** Outcome of the final fit rule. [fitNotReached] drives the fitNotReached finding wording in the UI. */
class FitOutcome(val result: PdfResult, val fitNotReached: Boolean, val natural: PdfResult, val auto: PdfResult)

/**
 * Final fit rule (architect, contracts after v1.0.20), identical to web:
 * 1. render natural (fit none); 2. render auto at target; 3. auto reached target -> ship auto;
 * 4. not reached but auto pages < natural pages -> ship auto, fitNotReached;
 * 5. not reached and auto pages == natural pages -> ship natural at level 0, fitNotReached.
 * The comparison is against natural, never against the target.
 */
object FitPolicy {
    fun render(engine: PdfEngine, resolved: ResolvedCv, target: Int = 1): FitOutcome {
        val natural = engine.renderPdf(resolved, PdfOptions("none", target))
        val auto = engine.renderPdf(resolved, PdfOptions("auto", target))
        return when {
            auto.fitReached || auto.pageCount <= target -> FitOutcome(auto.withNatural(natural.pageCount), false, natural, auto)
            auto.pageCount < natural.pageCount -> FitOutcome(auto.withNatural(natural.pageCount), true, natural, auto)
            else -> FitOutcome(PdfResult(natural.pdf, natural.pageCount, 0, false, natural.pageCount), true, natural, auto)
        }
    }
}

private fun PdfResult.withNatural(n: Int) = PdfResult(pdf, pageCount, fitLevel, fitReached, n)

/** Pure fit choice, identical to engine v21 chooseFit. pagesByLevel[0] is natural, indexes 1..3 the fit levels. */
class FitChoice(val level: Int, val reached: Boolean)

fun chooseFit(pagesByLevel: List<Int>, target: Int): FitChoice {
    val natural = pagesByLevel[0]
    if (natural <= target) return FitChoice(0, true)
    for (l in 1 until pagesByLevel.size) if (pagesByLevel[l] <= target) return FitChoice(l, true)
    var best = 0
    for (l in 1 until pagesByLevel.size) if (pagesByLevel[l] < natural && (best == 0 || pagesByLevel[l] < pagesByLevel[best])) best = l
    return FitChoice(best, false)
}
