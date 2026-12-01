package com.ulpgc.proyectopamn.domain.ports.input

import com.ulpgc.proyectopamn.domain.model.Chat

/** Caso de uso: obtener las dos secciones de chats del usuario (comprador y vendedor). */
interface GetUserChatsInputPort {
    suspend fun getBuyerChats(): Result<List<Chat>>
    suspend fun getSellerChats(): Result<List<Chat>>
}
