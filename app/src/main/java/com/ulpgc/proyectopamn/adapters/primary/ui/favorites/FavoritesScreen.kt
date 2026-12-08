package com.ulpgc.proyectopamn.adapters.primary.ui.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ulpgc.proyectopamn.R
import com.ulpgc.proyectopamn.adapters.primary.ui.components.AppCardStyle
import com.ulpgc.proyectopamn.adapters.primary.ui.components.softShadow
import com.ulpgc.proyectopamn.adapters.primary.ui.components.EmptyScreen
import com.ulpgc.proyectopamn.adapters.primary.ui.components.ErrorScreen
import com.ulpgc.proyectopamn.adapters.primary.ui.components.LoadingScreen
import com.ulpgc.proyectopamn.adapters.primary.ui.components.ProductImage
import com.ulpgc.proyectopamn.adapters.primary.ui.components.formatPrice
import com.ulpgc.proyectopamn.config.AppDependencyContainer
import com.ulpgc.proyectopamn.domain.model.Product
import com.ulpgc.proyectopamn.domain.model.ProductStatus
import com.ulpgc.proyectopamn.ui.theme.ProyectoPAMNTheme

/**
 * Pestaña de Productos Favoritos.
 *
 * @param userId quien tiene la sesión: cada usuario estrena ViewModel, para no ver favoritos de otro.
 */
@Composable
fun FavoritesScreen(
    userId: String,
    onProductClick: (Product) -> Unit = {},
) {
    val context = LocalContext.current
    val viewModel: FavoritesViewModel = viewModel(
        key = "favorites_$userId",
        factory = AppDependencyContainer.getFavoritesViewModelFactory(context),
    )
    val snackbarHostState = remember { SnackbarHostState() }
    val removedMessage = stringResource(R.string.favorites_removed)
    val undoLabel = stringResource(R.string.undo)
    val errorMessage = stringResource(R.string.detail_favorite_error)

    LaunchedEffect(userId) {
        viewModel.loadFavorites()
    }
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is FavoritesEvent.Removed -> {
                    val result = snackbarHostState.showSnackbar(
                        message = removedMessage,
                        actionLabel = undoLabel,
                        duration = SnackbarDuration.Long,
                    )
                    if (result == SnackbarResult.ActionPerformed) viewModel.onUndoRemove(event.product)
                }
                FavoritesEvent.SaveFailed -> snackbarHostState.showSnackbar(errorMessage)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        FavoritesContent(
            uiState = viewModel.uiState,
            onRetry = viewModel::loadFavorites,
            onProductClick = onProductClick,
            onRemoveFavorite = viewModel::onRemoveFavorite,
        )
        SnackbarHost(snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
fun FavoritesContent(
    uiState: FavoritesUiState,
    onRetry: () -> Unit,
    onProductClick: (Product) -> Unit,
    onRemoveFavorite: (Product) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = stringResource(R.string.favorites_title),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier
                .padding(16.dp)
                .semantics { heading() },
        )
        when (uiState) {
            FavoritesUiState.Loading -> LoadingScreen(R.string.favorites_loading)
            FavoritesUiState.Empty -> EmptyScreen(
                icon = Icons.Outlined.FavoriteBorder,
                titleRes = R.string.favorites_empty_title,
                messageRes = R.string.favorites_empty_message,
            )
            is FavoritesUiState.Success -> LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(uiState.products, key = { it.id }) { product ->
                    FavoriteProductItem(
                        product = product,
                        onClick = { onProductClick(product) },
                        onRemove = { onRemoveFavorite(product) },
                    )
                }
            }
            is FavoritesUiState.Error -> ErrorScreen(uiState.messageRes, onRetry)
        }
    }
}

@Composable
private fun FavoriteProductItem(
    product: Product,
    onClick: () -> Unit,
    onRemove: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .softShadow(MaterialTheme.shapes.medium),
        colors = AppCardStyle.colors(),
        border = AppCardStyle.border(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProductImage(
                imageUrl = product.mainImage,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp)),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = formatPrice(product.priceInCents),
                    style = MaterialTheme.typography.bodyLarge,
                )
                if (product.status == ProductStatus.SOLD) {
                    Text(
                        text = stringResource(R.string.detail_sold),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = stringResource(R.string.favorites_remove, product.title),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FavoritesPreview() {
    ProyectoPAMNTheme {
        FavoritesContent(
            uiState = FavoritesUiState.Success(
                listOf(
                    Product(id = "1", title = "Bicicleta de montaña", priceInCents = 12000),
                    Product(id = "2", title = "Lámpara", priceInCents = 850, status = ProductStatus.SOLD),
                )
            ),
            onRetry = {},
            onProductClick = {},
            onRemoveFavorite = {},
        )
    }
}
