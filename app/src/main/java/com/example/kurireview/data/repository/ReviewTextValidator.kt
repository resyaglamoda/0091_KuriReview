package com.example.kurireview.data.repository

object ReviewTextValidator {

    private val validWord = Regex("""\p{L}{3,}""")

    const val MESSAGE =
        "Review tidak valid. Tulis komentar yang jelas atau kosongkan jika hanya ingin memberi rating."

    fun error(value: String): String? {
        val text = value.trim()

        if (value.length > 10000) {
            return "Review maksimal 10000 karakter"
        }

        // Komentar kosong diperbolehkan.
        if (text.isEmpty()) {
            return null
        }

        // Minimal ada tiga huruf berurutan.
        if (!validWord.containsMatchIn(text)) {
            return MESSAGE
        }

        return null
    }
}