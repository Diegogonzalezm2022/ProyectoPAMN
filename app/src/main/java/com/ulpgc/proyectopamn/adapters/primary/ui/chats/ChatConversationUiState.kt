package com.ulpgc.proyectopamn.adapters.primary.ui.chats

import androidx.annotation.StringRes
import com.ulpgc.proyectopamn.domain.model.Conversation

/**
 * Estado de la pantalla de conversación individual.
 *
 * @param isBusy se está subiendo una foto, enviando una oferta o contestándola.
 * @param loadErrorRes no se ha podido cargar la conversación.
 * @param actionErrorRes ha fallado algo que ha hecho el usuario (enviar, contestar...).
 */
data class ChatConversationUiState(
    val isLoading: Boolean = true,
    val conversation: Conversation? = null,
    val messageText: String = "",
    val isSendingPhoto: Boolean = false,
    val isBusy: Boolean = false,
    @StringRes val loadErrorRes: Int? = null,
    @StringRes val actionErrorRes: Int? = null,
)
