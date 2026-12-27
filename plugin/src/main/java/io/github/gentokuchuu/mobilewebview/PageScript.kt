package io.github.gentokuchuu.mobilewebview

object PageScript {
    private const val HEX_DIGITS = "0123456789abcdef"
    private val SILENCE_WHILE_HIDDEN = """
        (() => {
            const { play, pause } = HTMLMediaElement.prototype;
            const playing = new Set();
            const waiting = new Map();
            const forget = event => event.target.paused && playing.delete(event.target);
            const wait = sound => {
                if (waiting.has(sound)) return waiting.get(sound).started;
                let start;
                const started = new Promise(resolve => { start = resolve; });
                started.catch(() => {});
                waiting.set(sound, { start, started });
                return started;
            };
            HTMLMediaElement.prototype.play = function () {
                if (document.hidden) return wait(this);
                playing.add(this);
                this.addEventListener('pause', forget);
                return play.call(this);
            };
            HTMLMediaElement.prototype.pause = function () {
                waiting.get(this)?.start(Promise.reject(new DOMException('Stopped before it could play.', 'AbortError')));
                waiting.delete(this);
                return pause.call(this);
            };
            document.addEventListener('visibilitychange', () => {
                if (document.hidden) {
                    const interrupted = [...playing].filter(sound => !sound.paused);
                    interrupted.forEach(sound => { pause.call(sound); wait(sound); });
                } else {
                    const returning = [...waiting];
                    waiting.clear();
                    returning.forEach(([sound, { start }]) => start(sound.play()));
                }
            });
        })();
    """.trimIndent()
    private val START_OF_PAGE =
        Regex("""^(?:\u00EF\u00BB\u00BF)?\s*(?:<!--.*?-->\s*)*<!doctype[^>]*>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))

    val INSERTED = "<script>$SILENCE_WHILE_HIDDEN</script>"

    fun insertInto(page: ByteArray): ByteArray {
        val place = START_OF_PAGE.find(String(page, Charsets.ISO_8859_1))?.range?.last?.plus(1) ?: 0
        return page.copyOfRange(0, place) + INSERTED.toByteArray() + page.copyOfRange(place, page.size)
    }

    fun deliver(message: String): String =
        "document.dispatchEvent(new CustomEvent('message', { detail: ${quote(message)} }));"

    fun quote(text: String): String = buildString {
        append('"')
        for (character in text) {
            when {
                character == '"' || character == '\\' -> append('\\').append(character)
                character < ' ' || character == '\u2028' || character == '\u2029' || character.isSurrogate() ->
                    appendCode(character)
                else -> append(character)
            }
        }
        append('"')
    }

    private fun StringBuilder.appendCode(character: Char) {
        append("\\u")
        for (shift in 12 downTo 0 step 4) append(HEX_DIGITS[(character.code shr shift) and 0xF])
    }
}
