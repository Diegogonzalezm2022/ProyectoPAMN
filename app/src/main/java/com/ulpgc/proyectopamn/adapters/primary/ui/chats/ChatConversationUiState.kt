package com.ulpgc.proyectopamn.adapters.primary.ui.chats

import com.ulpgc.proyectopamn.domain.model.Chat
import com.ulpgc.proyectopamn.domain.model.ChatMessage

/** Estado de la pantalla de conversación individual. */
data class ChatConversationUiState(
    val isLoading: Boolean = true,
    val chat: Chat? = null,
    val currentUserId: String = "",
    val messages: List<ChatMessage> = emptyList(),
    val messageText: String = "",
    val isSending: Boolean = false,
    val errorRes: Int? = null,
)
