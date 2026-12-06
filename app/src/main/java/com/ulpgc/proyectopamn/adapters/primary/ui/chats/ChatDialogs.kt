package com.ulpgc.proyectopamn.adapters.primary.ui.chats

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ulpgc.proyectopamn.R
import com.ulpgc.proyectopamn.adapters.primary.ui.components.formatPrice
import com.ulpgc.proyectopamn.adapters.primary.ui.editor.PriceInput
import com.ulpgc.proyectopamn.adapters.primary.ui.utils.rememberImageBitmapFromUri

/** El vendedor escribe el precio de su oferta. "Enviar" solo se activa con un precio válido. */
@Composable
fun OfferDialog(onSend: (priceInCents: Long) -> Unit, onDismiss: () -> Unit) {
    var priceText by rememberSaveable { mutableStateOf("") }
    val price = PriceInput.parse(priceText)
    val hasError = priceText.isNotBlank() && price == null
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.chat_offer_dialog_title)) },
        text = {
            OutlinedTextField(
                value = priceText,
                onValueChange = { priceText = it },
                label = { Text(stringResource(R.string.editor_field_price)) },
                supportingText = {
                    Text(
                        stringResource(
                            if (hasError) R.string.editor_error_price else R.string.chat_offer_dialog_hint
                        )
                    )
                },
                isError = hasError,
                singleLine = true,
                suffix = { Text(stringResource(R.string.editor_price_suffix)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(onClick = { price?.let(onSend) }, enabled = price != null) {
                Text(stringResource(R.string.chat_offer_dialog_send))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}

/** Contestar a una oferta no se puede deshacer: se pregunta antes. */
@Composable
fun AnswerOfferDialog(priceInCents: Long, accept: Boolean, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val price = formatPrice(priceInCents)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(
                    if (accept) R.string.chat_offer_accept_title else R.string.chat_offer_reject_title,
                    price,
                )
            )
        },
        text = { Text(stringResource(R.string.chat_offer_answer_message)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(if (accept) R.string.chat_offer_accept else R.string.chat_offer_reject))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}

/** Ver la foto elegida antes de enviarla, para no mandar otra por error. */
@Composable
fun SendPhotoDialog(imageUri: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val bitmap = rememberImageBitmapFromUri(LocalContext.current, imageUri)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.chat_photo_dialog_title)) },
        text = {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = stringResource(R.string.chat_photo_chosen),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp)
                        .clip(MaterialTheme.shapes.small),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(R.string.chat_photo_dialog_send)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}

/**
 * Aviso al vendedor cuando el comprador acepta su oferta.
 *
 * Pregunta y no decide solo (regla de oro 7: control del usuario): puede tener más unidades iguales.
 * Cerrarlo sin elegir no hace nada: volverá a salir la próxima vez que entre en el chat.
 */
@Composable
fun SaleDecisionDialog(
    buyerName: String,
    priceInCents: Long?,
    onRemoveFromSale: () -> Unit,
    onKeepSelling: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.chat_sale_dialog_title)) },
        text = {
            Text(
                if (priceInCents != null) {
                    stringResource(R.string.chat_sale_dialog_message_price, buyerName, formatPrice(priceInCents))
                } else {
                    stringResource(R.string.chat_sale_dialog_message, buyerName)
                }
            )
        },
        confirmButton = {
            TextButton(onClick = onRemoveFromSale) { Text(stringResource(R.string.chat_sale_dialog_remove)) }
        },
        dismissButton = {
            TextButton(onClick = onKeepSelling) { Text(stringResource(R.string.chat_sale_dialog_keep)) }
        },
    )
}

/** Finalizar la venta cierra el chat para siempre: se pregunta antes. */
@Composable
fun CompleteSaleDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.chat_complete_dialog_title)) },
        text = { Text(stringResource(R.string.chat_complete_dialog_message)) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(R.string.chat_complete_sale)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}
