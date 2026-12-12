package com.ulpgc.proyectopamn.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductMappingTest {

    @Test
    fun `product mapping contains expected values`() {
        val product = Product(
            id = "prod_123",
            title = "Bicicleta",
            description = "De montaña",
            priceInCents = 15000L,
            sellerId = "seller_99",
            images = listOf("https://img1.jpg", "https://img2.jpg"),
            tags = listOf(ProductTag.SPORTS, ProductTag.VEHICLES),
            status = ProductStatus.AVAILABLE,
            createdAt = 1700000000000L
        )

        assertEquals("Bicicleta", product.title)
        assertEquals("De montaña", product.description)
        assertEquals(15000L, product.priceInCents)
        assertEquals("seller_99", product.sellerId)
        assertEquals(ProductStatus.AVAILABLE, product.status)
        assertEquals(2, product.tags.size)
    }

    @Test
    fun `tag deserialization safely ignores unknown tags`() {
        val rawTags = listOf("SPORTS", "UNKNOWN_FUTURE_TAG", "ELECTRONICS")
        val validTags = rawTags.mapNotNull { name -> ProductTag.entries.find { it.name == name } }

        assertEquals(2, validTags.size)
        assertTrue(validTags.contains(ProductTag.SPORTS))
        assertTrue(validTags.contains(ProductTag.ELECTRONICS))
    }
}
