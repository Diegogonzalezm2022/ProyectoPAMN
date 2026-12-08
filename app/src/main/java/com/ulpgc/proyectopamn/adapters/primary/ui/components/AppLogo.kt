package com.ulpgc.proyectopamn.adapters.primary.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ulpgc.proyectopamn.R

/**
 * El logo de la app, el mismo que el icono del móvil: reutiliza sus dos capas (fondo y dibujo),
 * así si cambiamos el icono cambia también aquí (un solo sitio, consistencia).
 */
@Composable
fun AppLogo(modifier: Modifier = Modifier, size: Dp = 88.dp, decorative: Boolean = false) {
    val description = stringResource(R.string.app_logo_description)
    // Esquinas proporcionales al tamaño: el logo pequeño no se queda casi redondo.
    val corner = RoundedCornerShape(size * 0.28f)
    Box(
        modifier = modifier
            .size(size)
            .clip(corner)
            .then(if (decorative) Modifier else Modifier.semantics { contentDescription = description }),
    ) {
        // Las capas del icono adaptativo traen un margen que el launcher recorta (solo enseña ~2/3).
        // Aquí lo imitamos ampliándolas, para que el dibujo se vea igual de grande que en el móvil.
        val launcherCrop = Modifier
            .fillMaxSize()
            .graphicsLayer { scaleX = 1.45f; scaleY = 1.45f }
        Image(painterResource(R.drawable.ic_launcher_background), contentDescription = null, modifier = launcherCrop)
        Image(painterResource(R.drawable.ic_launcher_foreground), contentDescription = null, modifier = launcherCrop)
    }
}
