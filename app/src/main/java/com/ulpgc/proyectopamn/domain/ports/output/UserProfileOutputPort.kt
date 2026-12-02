package com.ulpgc.proyectopamn.domain.ports.output

import com.ulpgc.proyectopamn.domain.model.UserProfile

/**
 * Puerto de Salida: leer el perfil de otra persona.
 *
 * Es aparte de [AuthOutputPort] (Interface Segregation): quien solo necesita un nombre
 * y una foto no tiene por qué depender de login, registro o borrar cuentas.
 */
interface UserProfileOutputPort {
    /** `null` si no existe. Si falla la conexión, lanza la excepción. */
    suspend fun findById(userId: String): UserProfile?
}
