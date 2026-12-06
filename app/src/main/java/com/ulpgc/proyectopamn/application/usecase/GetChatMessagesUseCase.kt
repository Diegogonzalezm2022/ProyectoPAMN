package com.ulpgc.proyectopamn.application.usecase

import com.ulpgc.proyectopamn.domain.model.Conversation
import com.ulpgc.proyectopamn.domain.ports.input.GetChatMessagesInputPort
import com.ulpgc.proyectopamn.domain.ports.output.ChatOutputPort
import com.ulpgc.proyectopamn.domain.ports.output.UserProfileOutputPort
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

/** Caso de uso para ver una conversación en tiempo real. */
class GetChatMessagesUseCase(
    private val chatAccess: ChatAccess,
    private val chatOutputPort: ChatOutputPort,
    private val userProfileOutputPort: UserProfileOutputPort,
) : GetChatMessagesInputPort {

    override fun execute(chatId: String): Flow<Conversation> = flow {
        val (userId, chat) = chatAccess.require(chatId)
        // El nombre y la foto son un extra: si no se pueden cargar, el chat funciona igual.
        val otherUser = runCatching {
            userProfileOutputPort.findById(chat.otherParticipantId(userId))
        }.getOrNull()
        // Se escuchan el chat y sus mensajes: si cambia el estado (venta confirmada, chat cerrado...)
        // la pantalla se entera sola, igual que con un mensaje nuevo.
        emitAll(
            combine(chatOutputPort.observeChat(chatId), chatOutputPort.observeMessages(chatId)) { current, messages ->
                Conversation(current, userId, otherUser, messages)
            }
        )
    }
}
