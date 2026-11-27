package com.kmp.ollamechat

import com.kmp.ollamechat.chat.model.ChatMessageUi
import com.kmp.ollamechat.domain.model.ChatRole
import kotlin.test.Test
import kotlin.test.assertEquals

class SharedCommonTest {

    @Test
    fun example() {
        assertEquals(3, 1 + 2)
    }

    @Test
    fun testChatMessageUiCreation() {
        val message = ChatMessageUi(
            id = 1L,
            role = ChatRole.USER,
            content = "Hello",
            thinking = null,
            imageFile = null
        )
        assertEquals(1L, message.id)
        assertEquals(ChatRole.USER, message.role)
        assertEquals("Hello", message.content)
        assertEquals(null, message.thinking)
        assertEquals(null, message.imageFile)
    }
}
