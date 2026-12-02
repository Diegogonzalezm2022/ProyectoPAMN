package com.ulpgc.proyectopamn.domain.ports.input

/** Caso de uso: enviar un mensaje de texto en una conversación. */
interface SendMessageInputPort {
    suspend fun execute(chatId: String, text: String): Result<Unit>
}
