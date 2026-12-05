package app.cv.pdf

import android.content.Context
import com.cvapp.pdf.TypstNative
import com.cvapp.pdf.TypstRenderException
import cv.core.PdfEngine

/** Android backend: the native library through JNI (renderLevel). */
object JniBackend : TypstBackend {
    override fun render(template: String, data: String, level: Int, fonts: List<ByteArray>): Pair<ByteArray, Int> {
        val r = try {
            TypstNative.renderLevel(template, data, level, fonts.toTypedArray(), PdfBundle.TEMPLATE_SHA_PREFIX)
        } catch (e: TypstRenderException) { throw IllegalStateException("engine refused the render: " + e.message, e) }
        return NativePost.finish(r.pdf) to r.pageCount
    }
}

object PdfBootstrap {
    fun create(ctx: Context): PdfEngine = try {
        val am = ctx.assets
        Class.forName("com.cvapp.pdf.TypstNative") // loads libcvtypst in its init
        PdfBundle.create({ p -> am.open(p).use { it.readBytes().toString(Charsets.UTF_8) } }, { p -> am.open(p).use { it.readBytes() } }, JniBackend)
    } catch (e: Throwable) { UnavailablePdfEngine(e.message ?: e.javaClass.simpleName) }
}
