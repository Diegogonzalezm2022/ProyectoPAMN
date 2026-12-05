package com.ulpgc.proyectopamn.application.usecase

import com.ulpgc.proyectopamn.domain.ports.input.RegisterDeviceInputPort
import com.ulpgc.proyectopamn.domain.ports.output.AuthOutputPort
import com.ulpgc.proyectopamn.domain.ports.output.PushTokenOutputPort

/** Guarda el token de este móvil en el usuario con sesión, para que el servidor sepa dónde avisarle. */
class RegisterDeviceUseCase(
    private val auth: AuthOutputPort,
    private val pushTokens: PushTokenOutputPort,
) : RegisterDeviceInputPort {

    override suspend fun registerDevice() {
        val token = pushTokens.getDeviceToken() ?: return
        onTokenRefreshed(token)
    }

    override suspend fun onTokenRefreshed(token: String) {
        // Sin sesión no se guarda: se hará al entrar.
        val user = auth.getCurrentUser() ?: return
        pushTokens.saveToken(user.id, token)
    }
}
