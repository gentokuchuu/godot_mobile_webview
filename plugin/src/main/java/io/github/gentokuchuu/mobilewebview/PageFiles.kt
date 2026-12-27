package io.github.gentokuchuu.mobilewebview

import java.io.InputStream

fun interface PageFiles {
    fun open(path: String): InputStream?
}
