package com.ulpgc.proyectopamn.domain.ports.input

import com.ulpgc.proyectopamn.domain.model.Product
import com.ulpgc.proyectopamn.domain.model.ProductTag

/** Caso de uso: editar título, descripción y precio de uno de mis productos. */
interface UpdateProductInputPort {
    suspend fun execute(
        productId: String,
        title: String,
        description: String,
        priceInCents: Long,
        tags: List<ProductTag>,
        images: List<String> = emptyList()
    ): Result<Product>
}
