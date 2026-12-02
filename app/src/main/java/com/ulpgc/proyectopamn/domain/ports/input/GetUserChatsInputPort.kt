package com.ulpgc.proyectopamn.domain.ports.input

import com.ulpgc.proyectopamn.domain.model.UserChats
import kotlinx.coroutines.flow.Flow

/** Caso de uso: ver en tiempo real los chats del usuario (comprando y vendiendo). */
interface GetUserChatsInputPort {
    fun execute(): Flow<UserChats>
}
