package com.cvapp.pdf

class RenderOut(val pdf: ByteArray, val pageCount: Int)

class TypstRenderException(message: String) : RuntimeException(message)

object TypstNative {
    init { System.loadLibrary("cvtypst") }

    @JvmStatic
    external fun renderLevel(
        template: String,
        dataJson: String,
        level: Int,
        fonts: Array<ByteArray>,
        tplHash: String?,
    ): RenderOut
}
