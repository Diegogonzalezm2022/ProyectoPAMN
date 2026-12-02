package com.ulpgc.proyectopamn.application.usecase

import com.ulpgc.proyectopamn.domain.model.Chat
import com.ulpgc.proyectopamn.domain.model.ChatError
import com.ulpgc.proyectopamn.domain.model.ChatPreview
import com.ulpgc.proyectopamn.domain.model.UserChats
import com.ulpgc.proyectopamn.domain.model.UserProfile
import com.ulpgc.proyectopamn.domain.ports.input.GetUserChatsInputPort
import com.ulpgc.proyectopamn.domain.ports.output.AuthOutputPort
import com.ulpgc.proyectopamn.domain.ports.output.ChatOutputPort
import com.ulpgc.proyectopamn.domain.ports.output.UserProfileOutputPort
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

/** Caso de uso para ver los chats del usuario diferenciando comprador y vendedor. */
class GetUserChatsUseCase(
    private val authOutputPort: AuthOutputPort,
    private val chatOutputPort: ChatOutputPort,
    private val userProfileOutputPort: UserProfileOutputPort,
) : GetUserChatsInputPort {

    override fun execute(): Flow<UserChats> = flow {
        val user = authOutputPort.getCurrentUser() ?: throw ChatError.NotLoggedIn
        // Cada perfil se lee una sola vez, aunque lleguen muchos mensajes.
        val profiles = mutableMapOf<String, UserProfile>()

        suspend fun List<Chat>.toPreviews(): List<ChatPreview> =
            // Un chat sin mensajes (se abrió y no se escribió nada) no se enseña.
            filter { it.hasMessages }.map { chat ->
                val otherId = chat.otherParticipantId(user.id)
                val other = profiles[otherId]
                    ?: runCatching { userProfileOutputPort.findById(otherId) }.getOrNull()
                        ?.also { profiles[otherId] = it }
                ChatPreview(chat, other)
            }

        emitAll(
            combine(
                chatOutputPort.observeBuyerChats(user.id),
                chatOutputPort.observeSellerChats(user.id),
            ) { buying, selling -> UserChats(buying.toPreviews(), selling.toPreviews()) }
        )
    }
}
