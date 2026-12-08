package com.ulpgc.proyectopamn.adapters.primary.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ulpgc.proyectopamn.R
import com.ulpgc.proyectopamn.adapters.primary.ui.components.AppCardStyle
import com.ulpgc.proyectopamn.adapters.primary.ui.components.UserAvatar
import com.ulpgc.proyectopamn.adapters.primary.ui.components.icon
import com.ulpgc.proyectopamn.adapters.primary.ui.components.labelRes
import com.ulpgc.proyectopamn.adapters.primary.ui.components.softShadow
import com.ulpgc.proyectopamn.domain.model.ProductTag
import com.ulpgc.proyectopamn.ui.theme.ProyectoPAMNTheme

/**
 * Saludo personal arriba del Home ("Hola, luis_perez") con la foto a la derecha.
 * Tocar la foto lleva al perfil: atajo para usuarios frecuentes (regla 2 de Shneiderman).
 */
@Composable
fun HomeGreeting(
    userName: String,
    photoUrl: String?,
    onAvatarClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 12.dp, top = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.home_greeting, userName),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = stringResource(R.string.home_greeting_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        val profileLabel = stringResource(R.string.home_open_profile)
        // 48dp de zona táctil alrededor de la foto de 44dp.
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .clickable(onClickLabel = profileLabel, role = Role.Button, onClick = onAvatarClick)
                .semantics { this.contentDescription = profileLabel },
            contentAlignment = Alignment.Center,
        ) {
            UserAvatar(photoUrl = photoUrl, size = 44.dp)
        }
    }
}

/**
 * Banner para animar a vender. Es un atajo (regla 2 de Shneiderman): publicar un producto
 * desde el Home de un toque, sin tener que ir antes a "Mis productos".
 * Los círculos del fondo son solo decoración (dan profundidad sin añadir información).
 */
@Composable
fun SellBanner(onSellClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .softShadow(shape, elevation = 14.dp)
            .clip(shape)
            // Va de azul a un azul algo más oscuro: el texto blanco mantiene el contraste en todo el banner.
            .background(Brush.linearGradient(listOf(colors.primary, lerp(colors.primary, Color.Black, 0.25f)))),
    ) {
        val ring = colors.onPrimary.copy(alpha = 0.08f)
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(ring, radius = size.height * 0.9f, center = Offset(size.width * 0.95f, -size.height * 0.1f))
            drawCircle(ring, radius = size.height * 0.55f, center = Offset(size.width * 0.78f, size.height * 1.05f))
        }
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.home_sell_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.onPrimary,
                )
                Text(
                    text = stringResource(R.string.home_sell_message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onPrimary.copy(alpha = 0.92f),
                )
                Spacer(Modifier.size(10.dp))
                Button(
                    onClick = onSellClick,
                    modifier = Modifier.heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.surfaceContainerLowest,
                        contentColor = colors.primary,
                    ),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.home_sell_button), fontWeight = FontWeight.SemiBold)
                }
            }
            Box(
                modifier = Modifier
                    .padding(start = 12.dp)
                    .size(64.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.onPrimary.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Sell,
                    contentDescription = null,
                    tint = colors.onPrimary,
                    modifier = Modifier.size(32.dp),
                )
            }
        }
    }
}

/**
 * Categoría como icono circular con su nombre debajo (más visual que un chip).
 * Se marca y desmarca: TalkBack la anuncia como casilla ("Hogar, marcada").
 * Marcada: círculo azul con ✓ — el estado no depende solo del color.
 */
@Composable
fun CategoryTile(tag: ProductTag, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .width(76.dp)
            .clip(MaterialTheme.shapes.medium)
            .toggleable(value = selected, role = Role.Checkbox, onValueChange = { onClick() })
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .softShadow(CircleShape, elevation = 6.dp)
                .clip(CircleShape)
                .background(if (selected) colors.primary else colors.surfaceContainerLowest)
                // En oscuro no hay sombra: borde fino para que el círculo se distinga del fondo.
                .then(AppCardStyle.border()?.let { Modifier.border(it, CircleShape) } ?: Modifier),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (selected) Icons.Filled.Check else tag.icon(),
                contentDescription = null,
                tint = if (selected) colors.onPrimary else colors.primary,
                modifier = Modifier.size(26.dp),
            )
        }
        Spacer(Modifier.size(6.dp))
        Text(
            text = stringResource(tag.labelRes()),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) colors.primary else colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeHeaderPreview() {
    ProyectoPAMNTheme {
        Column {
            HomeGreeting(userName = "luis_perez", photoUrl = null, onAvatarClick = {})
            SellBanner(onSellClick = {}, modifier = Modifier.padding(16.dp))
            Row {
                CategoryTile(ProductTag.HOME, selected = false, onClick = {})
                CategoryTile(ProductTag.SPORTS, selected = true, onClick = {})
            }
        }
    }
}
