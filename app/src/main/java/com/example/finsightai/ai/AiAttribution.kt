package com.example.finsightai.ai

/**
 * The plain "who wrote this" wording shown under AI text. It never carries an account email or an
 * internal model id, including for text cached by an earlier version that stored `Codex (model-id) · email`.
 */
object AiAttribution {
    /** What a Codex-written text is attributed to. */
    const val CODEX = "Codex"

    /** [by] as shown to the user: Codex text is just "Codex"; anything with an email address loses it. */
    fun plain(by: String): String {
        val name = by.trim()
        return when {
            name == CODEX || name.startsWith("$CODEX ") || name.startsWith("$CODEX(") -> CODEX
            '@' in name -> name.substringBefore(" · ").takeUnless { '@' in it }?.trim().orEmpty().ifBlank { "AI" }
            else -> name
        }
    }
}
