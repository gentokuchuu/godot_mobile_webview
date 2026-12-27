package io.github.gentokuchuu.mobilewebview

import java.io.InputStream

class FilePart(private val file: InputStream, private val range: ByteRange) : InputStream() {
    private var place = 0L

    override fun available(): Int = (range.last + 1 - place).coerceIn(0, Int.MAX_VALUE.toLong()).toInt()

    override fun skip(count: Long): Long {
        val skipped = file.skip(minOf(count, range.last + 1 - place))
        place += skipped
        return skipped
    }

    override fun read(): Int {
        val single = ByteArray(1)
        return if (read(single, 0, 1) == 1) single[0].toInt() and 0xFF else -1
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
        while (place < range.first) if (skip(range.first - place) <= 0) return -1
        if (length == 0) return 0
        val left = range.last + 1 - place
        if (left <= 0) return -1
        val count = file.read(buffer, offset, minOf(length.toLong(), left).toInt())
        if (count > 0) place += count
        return count
    }

    override fun close() = file.close()
}
