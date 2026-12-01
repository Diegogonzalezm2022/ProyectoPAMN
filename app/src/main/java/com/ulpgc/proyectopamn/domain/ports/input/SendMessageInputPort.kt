package com.ulpgc.proyectopamn.domain.ports.input

import com.ulpgc.proyectopamn.domain.model.ChatMessage

/** Caso de uso: enviar un mensaje en una conversación. */
interface SendMessageInputPort {
    suspend fun execute(chatId: String, text: String): Result<ChatMessage>
}
