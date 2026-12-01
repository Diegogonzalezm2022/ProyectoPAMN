package com.ulpgc.proyectopamn.adapters.primary.ui.chats

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ulpgc.proyectopamn.domain.ports.input.GetChatMessagesInputPort
import com.ulpgc.proyectopamn.domain.ports.input.SendMessageInputPort
import com.ulpgc.proyectopamn.domain.ports.output.AuthOutputPort
import kotlinx.coroutines.launch

/** ViewModel para enviar y cargar los mensajes de un chat específico. */
class ChatConversationViewModel(
    private val chatId: String,
    private val authOutputPort: AuthOutputPort,
    private val getChatMessages: GetChatMessagesInputPort,
    private val sendMessage: SendMessageInputPort,
) : ViewModel() {

    var uiState by mutableStateOf(ChatConversationUiState())
        private set

    init {
        viewModelScope.launch {
            val currentUser = authOutputPort.getCurrentUser()
            uiState = uiState.copy(currentUserId = currentUser?.id ?: "")
        }
    }

    fun loadMessages() {
        uiState = uiState.copy(isLoading = true, errorRes = null)
        viewModelScope.launch {
            val currentUser = authOutputPort.getCurrentUser()
            getChatMessages.execute(chatId).fold(
                onSuccess = { (chat, messages) ->
                    uiState = uiState.copy(
                        isLoading = false,
                        currentUserId = currentUser?.id ?: "",
                        chat = chat,
                        messages = messages
                    )
                },
                onFailure = {
                    uiState = uiState.copy(isLoading = false)
                }
            )
        }
    }

    fun onMessageTextChanged(text: String) {
        uiState = uiState.copy(messageText = text)
    }

    fun onSendMessage() {
        val text = uiState.messageText.trim()
        if (text.isBlank() || uiState.isSending) return

        uiState = uiState.copy(isSending = true, messageText = "")
        viewModelScope.launch {
            sendMessage.execute(chatId, text).fold(
                onSuccess = {
                    loadMessages()
                    uiState = uiState.copy(isSending = false)
                },
                onFailure = {
                    uiState = uiState.copy(isSending = false)
                }
            )
        }
    }
}
