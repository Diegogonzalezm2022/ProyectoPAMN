package com.ulpgc.proyectopamn.adapters.primary.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ulpgc.proyectopamn.domain.model.Product
import com.ulpgc.proyectopamn.ui.theme.ProyectoPAMNTheme

/**
 * Tarjeta de producto para escaparates (Home, y más adelante Favoritos):
 * foto cuadrada, precio destacado y título.
 *
 * @param onClick qué hacer al pulsarla (normalmente abrir el detalle). Si es `null`, la tarjeta
 *   no parece pulsable: TalkBack no anuncia un botón que no hace nada.
 */
@Composable
fun ProductCard(
    product: Product,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val content: @Composable () -> Unit = {
        Column {
            ProductImage(
                imageUrl = product.mainImage,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f),
            )
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                // El precio primero: es lo que más se mira en una app de compraventa.
                if (product.priceInCents == 0L) {
                    // "Gratis" como etiqueta verde: destaca, y no depende solo del color (lleva texto).
                    Text(
                        text = formatPrice(0L),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.small)
                            .background(MaterialTheme.colorScheme.tertiaryContainer)
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                } else {
                    Text(
                        text = formatPrice(product.priceInCents),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = product.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    // Siempre 2 líneas de alto: todas las tarjetas de una tira miden lo mismo.
                    minLines = 2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                // La categoría con su icono, en pequeño: da contexto sin abrir el producto.
                product.tags.firstOrNull()?.let { tag ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = tag.icon(),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = stringResource(tag.labelRes()),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }

    // Tarjeta blanca con un borde fino en vez de sombra: limpia y se distingue bien del fondo.
    val shape = MaterialTheme.shapes.medium
    val colors = AppCardStyle.colors()
    val border = AppCardStyle.border()
    if (onClick != null) {
        Card(onClick = onClick, modifier = modifier.softShadow(shape), shape = shape, colors = colors, border = border) { content() }
    } else {
        // mergeDescendants: TalkBack lee "12,50 €, Bicicleta" de una vez.
        Card(
            modifier = modifier.softShadow(shape).semantics(mergeDescendants = true) {},
            shape = shape,
            colors = colors,
            border = border,
        ) { content() }
    }
}

@Preview(showBackground = true, widthDp = 160)
@Composable
private fun ProductCardPreview() {
    ProyectoPAMNTheme {
        ProductCard(Product(title = "Bicicleta de montaña con cambios Shimano", priceInCents = 12000))
    }
}
