package com.example.finsightai.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class AiAttributionTest {
    @Test fun codexTextIsAttributedToPlainCodex() {
        assertEquals("Codex", AiAttribution.plain("Codex"))
    }

    @Test fun textCachedByAnEarlierVersionLosesTheModelIdAndTheAccountEmail() {
        val stored = "Codex (codex-auto-review) · someone@example.com"
        val shown = AiAttribution.plain(stored)
        assertEquals("Codex", shown)
        assertFalse(shown.contains("@"))
        assertFalse(shown.contains("codex-auto-review"))
        assertEquals("Codex", AiAttribution.plain("Codex · someone@example.com"))
    }

    @Test fun otherBackendsKeepTheirOwnName() {
        assertEquals("Gemma 3 1B", AiAttribution.plain("Gemma 3 1B"))
    }

    @Test fun anyOtherLabelWithAnEmailIsStrippedOfIt() {
        assertEquals("Some Backend", AiAttribution.plain("Some Backend · who@example.com"))
        assertEquals("AI", AiAttribution.plain("who@example.com"))
    }
}
