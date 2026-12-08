package com.ulpgc.proyectopamn.adapters.primary.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Chair
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ulpgc.proyectopamn.R
import com.ulpgc.proyectopamn.domain.model.ProductTag
import com.ulpgc.proyectopamn.ui.theme.ProyectoPAMNTheme

/** El dominio solo sabe que existe la etiqueta; cómo se llama en pantalla es cosa de la UI. */
@StringRes
fun ProductTag.labelRes(): Int = when (this) {
    ProductTag.ELECTRONICS -> R.string.tag_electronics
    ProductTag.FASHION -> R.string.tag_fashion
    ProductTag.HOME -> R.string.tag_home
    ProductTag.SPORTS -> R.string.tag_sports
    ProductTag.BOOKS -> R.string.tag_books
    ProductTag.VEHICLES -> R.string.tag_vehicles
    ProductTag.TOYS -> R.string.tag_toys
    ProductTag.MUSIC -> R.string.tag_music
    ProductTag.COLLECTIBLES -> R.string.tag_collectibles
    ProductTag.OTHER -> R.string.tag_other
}

/** Icono de cada categoría: se reconoce de un vistazo sin leer (reduce carga de memoria). */
fun ProductTag.icon(): ImageVector = when (this) {
    ProductTag.ELECTRONICS -> Icons.Outlined.Smartphone
    ProductTag.FASHION -> Icons.Outlined.Checkroom
    ProductTag.HOME -> Icons.Outlined.Chair
    ProductTag.SPORTS -> Icons.Outlined.SportsSoccer
    ProductTag.BOOKS -> Icons.Outlined.MenuBook
    ProductTag.VEHICLES -> Icons.Outlined.DirectionsCar
    ProductTag.TOYS -> Icons.Outlined.SmartToy
    ProductTag.MUSIC -> Icons.Outlined.Headphones
    ProductTag.COLLECTIBLES -> Icons.Outlined.StarOutline
    ProductTag.OTHER -> Icons.Outlined.Category
}

/**
 * Etiqueta que se puede marcar y desmarcar. Marcada lleva un ✓: se distingue sin depender del color.
 */
@Composable
fun SelectableTag(tag: ProductTag, selected: Boolean, onClick: () -> Unit, enabled: Boolean = true) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        enabled = enabled,
        label = { Text(stringResource(tag.labelRes())) },
        // Sin marcar: icono de la categoría. Marcada: ✓ (el estado no depende solo del color).
        leadingIcon = {
            Icon(
                imageVector = if (selected) Icons.Filled.Check else tag.icon(),
                contentDescription = null,
                modifier = Modifier.size(FilterChipDefaults.IconSize),
            )
        },
    )
}

/** Etiquetas solo para leer (en el detalle). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TagList(tags: List<ProductTag>) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        tags.forEach { tag ->
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ) {
                Text(
                    text = stringResource(tag.labelRes()),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TagsPreview() {
    ProyectoPAMNTheme { TagList(listOf(ProductTag.SPORTS, ProductTag.VEHICLES)) }
}
