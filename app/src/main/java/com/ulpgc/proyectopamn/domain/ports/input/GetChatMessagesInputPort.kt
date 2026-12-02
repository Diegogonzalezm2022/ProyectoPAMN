package com.ulpgc.proyectopamn.domain.ports.input

import com.ulpgc.proyectopamn.domain.model.Conversation
import kotlinx.coroutines.flow.Flow

/** Caso de uso: ver una conversación en tiempo real. Si falla, el Flow termina con la excepción. */
interface GetChatMessagesInputPort {
    fun execute(chatId: String): Flow<Conversation>
}
