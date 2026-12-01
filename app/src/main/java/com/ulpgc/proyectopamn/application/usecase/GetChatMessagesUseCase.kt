package com.ulpgc.proyectopamn.application.usecase

import com.ulpgc.proyectopamn.domain.model.Chat
import com.ulpgc.proyectopamn.domain.model.ChatMessage
import com.ulpgc.proyectopamn.domain.ports.input.GetChatMessagesInputPort
import com.ulpgc.proyectopamn.domain.ports.output.ChatOutputPort

/** Caso de uso para obtener los mensajes de una conversación. */
class GetChatMessagesUseCase(
    private val chatOutputPort: ChatOutputPort,
) : GetChatMessagesInputPort {

    override suspend fun execute(chatId: String): Result<Pair<Chat?, List<ChatMessage>>> = runCatching {
        val chat = chatOutputPort.getChatById(chatId)
        val messages = chatOutputPort.getMessages(chatId)
        Pair(chat, messages)
    }
}
