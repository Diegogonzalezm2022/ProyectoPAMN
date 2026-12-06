package com.ulpgc.proyectopamn.domain.ports.output

/**
 * Dirección de este móvil para los avisos push (el "token") y dónde se apunta cada usuario.
 *
 * Un usuario puede tener varios móviles, así que se guardan todos sus tokens.
 * Interfaz aparte de [AuthOutputPort]: principio I de SOLID.
 */
interface PushTokenOutputPort {
    /** Token de este móvil, o `null` si ahora no se puede saber (sin red, sin Google Play...). */
    suspend fun getDeviceToken(): String?

    suspend fun saveToken(userId: String, token: String)

    suspend fun removeToken(userId: String, token: String)
}
