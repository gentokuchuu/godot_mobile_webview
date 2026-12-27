package io.github.gentokuchuu.mobilewebview

data class ByteRange(val first: Long, val last: Long, val total: Long) {
    val contentRange: String get() = "bytes $first-$last/$total"

    companion object {
        private val PATTERN = Regex("""bytes=(\d*)-(\d*)""")

        fun parse(header: String, total: Long): ByteRange? {
            val (from, to) = PATTERN.matchEntire(header.trim())?.destructured ?: return null
            val start = from.toLongOrNull()
            val end = to.toLongOrNull()
            val range = when {
                start != null -> ByteRange(start, minOf(end ?: (total - 1), total - 1), total)
                end != null && end > 0 -> ByteRange(maxOf(total - end, 0), total - 1, total)
                else -> return null
            }
            return range.takeIf { it.first <= it.last }
        }
    }
}
