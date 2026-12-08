package com.ulpgc.proyectopamn.adapters.primary.ui.detail

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ulpgc.proyectopamn.config.AppDependencyContainer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ulpgc.proyectopamn.R
import com.ulpgc.proyectopamn.adapters.primary.ui.components.ProductImage
import com.ulpgc.proyectopamn.adapters.primary.ui.components.TagList
import com.ulpgc.proyectopamn.adapters.primary.ui.components.formatPrice
import com.ulpgc.proyectopamn.adapters.primary.ui.components.softShadow
import com.ulpgc.proyectopamn.domain.model.Product
import com.ulpgc.proyectopamn.domain.model.ProductStatus
import com.ulpgc.proyectopamn.domain.model.ProductTag
import com.ulpgc.proyectopamn.ui.theme.ProyectoPAMNTheme
import java.text.DateFormat
import java.util.Date

/**
 * Detalle de un producto: fotos en grande, precio, título, descripción y botón de chat.
 *
 * El [Product] llega ya cargado desde el Home. El ViewModel solo se ocupa de lo que hay
 * que preguntar a Firebase aparte: si es favorito del usuario.
 */
@Composable
fun ProductDetailScreen(
    product: Product,
    onBack: () -> Unit,
    onChatOpened: (chatId: String) -> Unit = {},
) {
    val context = LocalContext.current
    // Un ViewModel por producto (la key): abrir otro producto no reutiliza el estado del anterior.
    val viewModel: ProductDetailViewModel = viewModel(
        key = "detail_${product.id}",
        factory = AppDependencyContainer.getProductDetailViewModelFactory(context, product),
    )
    LaunchedEffect(product.id) {
        viewModel.loadFavorite()
    }
    LaunchedEffect(viewModel.uiState.openedChatId) {
        viewModel.uiState.openedChatId?.let { chatId ->
            viewModel.onChatOpened()
            onChatOpened(chatId)
        }
    }
    ProductDetailContent(
        product = product,
        state = viewModel.uiState,
        onBack = onBack,
        onFavoriteClick = viewModel::onFavoriteClick,
        onChatClick = viewModel::onChatClick,
    )
}

/** Solo pinta: sin ViewModel, para poder tener previews. */
@Composable
fun ProductDetailContent(
    product: Product,
    state: ProductDetailUiState,
    onBack: () -> Unit,
    onFavoriteClick: () -> Unit,
    onChatClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // El botón "atrás" del sistema hace lo mismo que la flecha: navegación predecible.
    BackHandler(onBack = onBack)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            // Botones redondos blancos que flotan con sombra suave (mismo estilo que las tarjetas).
            // IconButton ya mide 48×48 dp (objetivo táctil mínimo de WCAG).
            IconButton(
                onClick = onBack,
                modifier = Modifier.softShadow(CircleShape, elevation = 6.dp),
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                ),
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.detail_back),
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            // Favorito con un toque (Shneiderman 2: atajos). IconToggleButton hace que TalkBack
            // diga "Favorito, marcado / no marcado", y el icono cambia de forma (relleno o
            // contorno), no solo de color.
            IconToggleButton(
                checked = state.isFavorite,
                onCheckedChange = { onFavoriteClick() },
                enabled = !state.isFavoriteLoading,
                modifier = Modifier.softShadow(CircleShape, elevation = 6.dp),
                colors = IconButtonDefaults.iconToggleButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    checkedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                ),
            ) {
                Icon(
                    imageVector = if (state.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = stringResource(R.string.detail_favorite),
                    tint = if (state.isFavorite) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        state.errorRes?.let { errorRes ->
            Text(
                text = stringResource(errorRes),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
            )
        }

        PhotoPager(product, modifier = Modifier.padding(horizontal = 16.dp))

        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (product.status == ProductStatus.SOLD) {
                // Texto, no solo color: "Vendido" se entiende aunque no se distingan colores.
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                ) {
                    Text(
                        text = stringResource(R.string.detail_sold),
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
            Text(
                text = formatPrice(product.priceInCents),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = product.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics { heading() },
            )
            if (product.tags.isNotEmpty()) TagList(product.tags)
            if (product.createdAt > 0) {
                val date = DateFormat.getDateInstance(DateFormat.LONG).format(Date(product.createdAt))
                Text(
                    text = stringResource(R.string.detail_published, date),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.detail_description_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = product.description.ifBlank { stringResource(R.string.detail_no_description) },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onChatClick,
                enabled = !state.isOpeningChat,
                // Acción principal de la pantalla: grande (56 dp) y a todo el ancho.
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = MaterialTheme.shapes.large,
            ) {
                Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null)
                Spacer(modifier = Modifier.size(8.dp))
                Text(stringResource(if (state.isOpeningChat) R.string.detail_chat_opening else R.string.detail_chat))
            }
        }
    }
}

/** Fotos deslizables de lado, con un contador "2 / 3" para saber cuántas hay. */
@Composable
private fun PhotoPager(product: Product, modifier: Modifier = Modifier) {
    val photos = product.images.filter { it.isNotBlank() }
    // Foto con esquinas grandes y sombra suave: "flota" igual que las tarjetas del Home.
    val shape = MaterialTheme.shapes.extraLarge
    val frame = modifier
        .softShadow(shape)
        .clip(shape)
    if (photos.isEmpty()) {
        ProductImage(
            imageUrl = null,
            modifier = frame
                .fillMaxWidth()
                .aspectRatio(1f),
        )
        return
    }

    val pagerState = rememberPagerState(pageCount = { photos.size })
    Box(modifier = frame) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
        ) { page ->
            val description = stringResource(
                R.string.detail_photo_description, page + 1, photos.size, product.title,
            )
            // Aquí la foto sí informa (es el producto en grande), así que TalkBack la describe.
            ProductImage(
                imageUrl = photos[page],
                modifier = Modifier
                    .fillMaxSize()
                    .semantics { contentDescription = description },
            )
        }
        if (photos.size > 1) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.inverseSurface.copy(alpha = 0.85f),
                contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.detail_photo_counter, pagerState.currentPage + 1, photos.size),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun ProductDetailPreview() {
    ProyectoPAMNTheme {
        ProductDetailContent(
            product = Product(
                title = "Bicicleta de montaña",
                description = "Talla M, 21 velocidades. Frenos revisados hace un mes.",
                priceInCents = 12000,
                images = listOf("a", "b"),
                tags = listOf(ProductTag.SPORTS),
            ),
            state = ProductDetailUiState(isFavorite = true, isFavoriteLoading = false),
            onBack = {},
            onFavoriteClick = {},
            onChatClick = {},
        )
    }
}
