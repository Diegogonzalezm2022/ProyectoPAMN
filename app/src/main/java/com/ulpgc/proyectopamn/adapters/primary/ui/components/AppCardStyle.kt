package com.ulpgc.proyectopamn.adapters.primary.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Aspecto común de las tarjetas de la app (productos, chats, favoritos, mis productos).
 *
 * Estilo "minimalista suave": tarjeta blanca que flota sobre el fondo gris claro con una sombra
 * muy difusa y un poco azulada (no negra), en vez de un borde. El borde fino daba un aspecto
 * de boceto; la sombra da profundidad sin añadir ruido.
 * En modo oscuro las sombras no se ven, así que ahí se usa un borde sutil.
 */
object AppCardStyle {
    @Composable
    fun colors(): CardColors =
        CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)

    /** Borde solo en modo oscuro (en claro lo sustituye la sombra). */
    @Composable
    fun border(): BorderStroke? =
        if (isDark()) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null

    @Composable
    fun isDark(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f
}

/**
 * Sombra suave y azulada para tarjetas y elementos que "flotan" (buscador, footer...).
 * Va ANTES del fondo/clip en la cadena de modificadores. En modo oscuro no pinta nada.
 */
@Composable
fun Modifier.softShadow(shape: Shape, elevation: Dp = 10.dp): Modifier {
    if (AppCardStyle.isDark()) return this
    val tint = Color(0xFF1B2A5C)
    return this.shadow(
        elevation = elevation,
        shape = shape,
        clip = false,
        ambientColor = tint.copy(alpha = 0.08f),
        spotColor = tint.copy(alpha = 0.16f),
    )
}
