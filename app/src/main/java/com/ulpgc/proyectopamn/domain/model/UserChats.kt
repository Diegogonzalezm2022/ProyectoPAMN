package com.ulpgc.proyectopamn.domain.model

/** Un chat en la lista, junto con la persona al otro lado (`null` si no se ha podido cargar). */
data class ChatPreview(
    val chat: Chat,
    val otherUser: UserProfile?,
)

/** Los chats de un usuario, separados según su papel. */
data class UserChats(
    val buying: List<ChatPreview>,
    val selling: List<ChatPreview>,
)
