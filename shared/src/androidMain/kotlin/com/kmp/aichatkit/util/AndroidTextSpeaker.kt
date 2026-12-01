package com.kmp.aichatkit.util

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class AndroidTextSpeaker(context: Context) : TextSpeaker {

    private var isReady = false
    private var pendingText: String? = null

    private var tts: TextToSpeech? = null

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                // Locale.getDefault()
                val result = tts?.setLanguage(Locale("ru", "RU"))
                isReady = result != TextToSpeech.LANG_MISSING_DATA &&
                        result != TextToSpeech.LANG_NOT_SUPPORTED

                pendingText?.let { text ->
                    speak(text, flush = true)
                    pendingText = null
                }
            }
        }
    }

    override fun speak(text: String, flush: Boolean) {
        val cleanText = text.leanMarkdown()
        if (cleanText.isBlank()) return

        if (!isReady) {
            pendingText = cleanText
            return
        }

        val engine = tts ?: return
        val maxSpeechInputLength = TextToSpeech.getMaxSpeechInputLength()
            .takeIf { it > 0 }
            ?: DEFAULT_MAX_SPEECH_INPUT_LENGTH

        val chunks = cleanText.splitForSpeech(maxSpeechInputLength)
        if (chunks.isEmpty()) return

        val baseUtteranceId = cleanText.hashCode().toString()

        for ((index, chunk) in chunks.withIndex()) {
            val queueMode = if (index == 0 && flush) {
                TextToSpeech.QUEUE_FLUSH
            } else {
                TextToSpeech.QUEUE_ADD
            }

            val result = engine.speak(
                chunk,
                queueMode,
                null,
                "$baseUtteranceId-$index"
            )

            if (result == TextToSpeech.ERROR) {
                engine.stop()
                return
            }
        }
    }

    /**
     * Android TTS ограничивает длину одной озвучки [TextToSpeech.getMaxSpeechInputLength].
     * Разбиваем длинный текст на очередь коротких частей, стараясь не резать слова.
     */
    private fun String.splitForSpeech(maxLength: Int): List<String> {
        if (maxLength <= 0) return emptyList()
        if (length <= maxLength) return listOf(this)

        val chunks = mutableListOf<String>()
        var start = 0

        while (start < length) {
            var end = minOf(start + maxLength, length)

            if (end < length) {
                val minBoundary = start + maxLength / 2
                val boundary = (end - 1 downTo minBoundary).firstOrNull { index ->
                    index > start && this[index].isWhitespace()
                }
                if (boundary != null) {
                    end = boundary
                }
            }

            if (
                end < length &&
                end - start > 1 &&
                Character.isHighSurrogate(this[end - 1]) &&
                Character.isLowSurrogate(this[end])
            ) {
                end--
            }

            val chunk = substring(start, end).trim()
            if (chunk.isNotEmpty()) {
                chunks += chunk
            }

            start = end
            while (start < length && this[start].isWhitespace()) {
                start++
            }
        }

        return chunks
    }

    private companion object {
        const val DEFAULT_MAX_SPEECH_INPUT_LENGTH = 4000
    }

    override fun stop() {
        pendingText = null
        if (isReady) {
            tts?.stop()
        }
    }

    override fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
