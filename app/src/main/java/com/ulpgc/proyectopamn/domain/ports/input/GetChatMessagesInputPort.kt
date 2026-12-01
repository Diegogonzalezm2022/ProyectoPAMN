package com.ulpgc.proyectopamn.domain.ports.input

import com.ulpgc.proyectopamn.domain.model.Chat
import com.ulpgc.proyectopamn.domain.model.ChatMessage

/** Caso de uso: cargar la información de un chat y su historial de mensajes. */
interface GetChatMessagesInputPort {
    suspend fun execute(chatId: String): Result<Pair<Chat?, List<ChatMessage>>>
}
