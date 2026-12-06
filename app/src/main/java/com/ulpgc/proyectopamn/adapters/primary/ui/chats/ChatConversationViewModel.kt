package com.ulpgc.proyectopamn.adapters.primary.ui.chats

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ulpgc.proyectopamn.R
import com.ulpgc.proyectopamn.domain.model.ChatError
import com.ulpgc.proyectopamn.domain.ports.input.ActiveChatInputPort
import com.ulpgc.proyectopamn.domain.ports.input.AnswerOfferInputPort
import com.ulpgc.proyectopamn.domain.ports.input.CompleteSaleInputPort
import com.ulpgc.proyectopamn.domain.ports.input.ConfirmSaleInputPort
import com.ulpgc.proyectopamn.domain.ports.input.GetChatMessagesInputPort
import com.ulpgc.proyectopamn.domain.ports.input.SendMessageInputPort
import com.ulpgc.proyectopamn.domain.ports.input.SendOfferInputPort
import com.ulpgc.proyectopamn.domain.ports.input.SendPhotoInputPort
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** ViewModel de una conversación. Solo habla con casos de uso (puertos `input`). */
class ChatConversationViewModel(
    private val chatId: String,
    private val getChatMessages: GetChatMessagesInputPort,
    private val sendMessage: SendMessageInputPort,
    private val sendPhoto: SendPhotoInputPort,
    private val sendOffer: SendOfferInputPort,
    private val answerOffer: AnswerOfferInputPort,
    private val activeChat: ActiveChatInputPort,
    private val confirmSale: ConfirmSaleInputPort,
    private val completeSale: CompleteSaleInputPort,
) : ViewModel() {

    var uiState by mutableStateOf(ChatConversationUiState())
        private set

    /** El chat está en pantalla: sus mensajes nuevos no necesitan notificación. */
    fun onScreenVisible() = activeChat.onChatVisible(chatId)

    /** El chat ya no se ve (otra pantalla o app en segundo plano): vuelven los avisos. */
    fun onScreenHidden() = activeChat.onChatHidden(chatId)

    /** Escucha los mensajes en tiempo real. */
    suspend fun observeMessages() = coroutineScope {
        uiState = uiState.copy(isLoading = uiState.conversation == null, loadErrorRes = null)
        val timeout = launch {
            delay(LOADING_TIMEOUT_MS)
            if (uiState.isLoading) showLoadError()
        }
        try {
            getChatMessages.execute(chatId).collect { conversation ->
                uiState = uiState.copy(isLoading = false, conversation = conversation, loadErrorRes = null)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            showLoadError()
        } finally {
            timeout.cancel()
        }
    }

    fun onMessageTextChanged(text: String) {
        uiState = uiState.copy(messageText = text)
    }

    fun onSendMessage() {
        val text = uiState.messageText.trim()
        if (text.isEmpty()) return
        uiState = uiState.copy(messageText = "", actionErrorRes = null)
        viewModelScope.launch {
            sendMessage.execute(chatId, text).onFailure { error ->
                // Si falla, lo escrito vuelve al campo: no se pierde nada.
                val restored = listOf(text, uiState.messageText).filter { it.isNotBlank() }.joinToString("\n")
                uiState = uiState.copy(messageText = restored, actionErrorRes = error.toMessageRes())
            }
        }
    }

    fun onSendPhoto(imageUri: String) {
        if (uiState.isBusy) return
        uiState = uiState.copy(isSendingPhoto = true)
        runAction { sendPhoto.execute(chatId, imageUri) }
    }

    fun onSendOffer(priceInCents: Long) = runAction { sendOffer.execute(chatId, priceInCents) }

    fun onAnswerOffer(messageId: String, accept: Boolean) =
        runAction { answerOffer.execute(chatId, messageId, accept) }

    /** Respuesta del vendedor al aviso de "oferta aceptada". */
    fun onConfirmSale(removeFromSale: Boolean) = runAction { confirmSale.execute(chatId, removeFromSale) }

    /** El vendedor da la venta por terminada: el chat se cierra. */
    fun onCompleteSale() = runAction { completeSale.execute(chatId) }

    /** Una acción cada vez: los botones se bloquean mientras dura, para no repetirla sin querer. */
    private fun runAction(action: suspend () -> Result<Unit>) {
        if (uiState.isBusy) return
        uiState = uiState.copy(isBusy = true, actionErrorRes = null)
        viewModelScope.launch {
            val error = action().exceptionOrNull()
            uiState = uiState.copy(
                isBusy = false,
                isSendingPhoto = false,
                actionErrorRes = error?.toMessageRes(),
            )
        }
    }

    private fun showLoadError() {
        uiState = uiState.copy(isLoading = false, loadErrorRes = R.string.chat_error_load)
    }

    private fun Throwable.toMessageRes(): Int = when (this) {
        ChatError.NotLoggedIn -> R.string.my_products_error_not_logged_in
        ChatError.NotParticipant -> R.string.chat_error_not_participant
        ChatError.OfferClosed -> R.string.chat_error_offer_closed
        ChatError.ChatClosed -> R.string.chat_error_closed
        ChatError.InvalidSaleState -> R.string.chat_error_sale_state
        else -> R.string.chat_error_send
    }

    private companion object {
        const val LOADING_TIMEOUT_MS = 10_000L
    }
}
