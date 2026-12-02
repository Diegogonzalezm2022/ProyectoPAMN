package com.ulpgc.proyectopamn.domain.ports.input

/** Caso de uso: enviar una foto en una conversación. */
interface SendPhotoInputPort {
    suspend fun execute(chatId: String, imageUri: String): Result<Unit>
}
