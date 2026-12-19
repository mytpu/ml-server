package ru.tpu.ml

import ru.tpu.ml.api.ChatMessage
import ru.tpu.ml.api.ChatRequest
import ru.tpu.ml.pii.MaskSession
import ru.tpu.ml.pii.PiiMasker
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PiiMaskerTest {
    @Test
    fun `маскирует личные данные во всех ролях сообщений`() {
        val request = ChatRequest(
            model = "tpu-assistant",
            messages = listOf(
                ChatMessage(role = "system", content = "system@example.org"),
                ChatMessage(role = "assistant", content = "assistant@example.org"),
                ChatMessage(role = "user", content = "user@example.org"),
                ChatMessage(role = "tool", content = "tool@example.org"),
            ),
        )
        val session = MaskSession()

        val masked = PiiMasker.maskRequest(request, session)

        assertTrue(masked.messages.all { it.content!!.contains("⟦EMAIL_") })
        assertFalse(masked.messages.any { it.content!!.contains("@example.org") })
        assertTrue(session.hasReplacements())
    }
}
