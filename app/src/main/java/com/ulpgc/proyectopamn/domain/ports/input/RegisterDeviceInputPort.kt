package com.ulpgc.proyectopamn.domain.ports.input

/** Apuntar este móvil para que le lleguen los avisos del usuario con sesión. */
interface RegisterDeviceInputPort {
    suspend fun registerDevice()

    /** Firebase a veces cambia el token del móvil: hay que guardar el nuevo. */
    suspend fun onTokenRefreshed(token: String)
}
