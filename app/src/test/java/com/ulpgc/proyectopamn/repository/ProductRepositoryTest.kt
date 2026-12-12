package com.ulpgc.proyectopamn.repository

import com.ulpgc.proyectopamn.adapters.secondary.persistence.mock.InMemoryProductRepository
import com.ulpgc.proyectopamn.domain.model.Product
import com.ulpgc.proyectopamn.domain.model.ProductStatus
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ProductRepositoryTest {

    private lateinit var repository: InMemoryProductRepository

    @Before
    fun setUp() {
        repository = InMemoryProductRepository()
    }

    @Test
    fun `save and find product by id`() = runTest {
        val product = Product(id = "p1", title = "Teclado Mecánico", priceInCents = 7500L, sellerId = "s1")
        repository.save(product)

        val fetched = repository.findById("p1")
        assertNotNull(fetched)
        assertEquals("Teclado Mecánico", fetched?.title)
        assertEquals(7500L, fetched?.priceInCents)
    }

    @Test
    fun `mark product as sold`() = runTest {
        val product = Product(id = "p2", title = "Ratón Inalámbrico", priceInCents = 2500L, sellerId = "s1")
        repository.save(product)

        repository.markAsSold("p2")
        val updated = repository.findById("p2")
        assertEquals(ProductStatus.SOLD, updated?.status)
    }

    @Test
    fun `find products by seller`() = runTest {
        val p1 = Product(id = "p1", title = "Móvil", priceInCents = 20000L, sellerId = "seller_A")
        val p2 = Product(id = "p2", title = "Tablet", priceInCents = 15000L, sellerId = "seller_A")
        val p3 = Product(id = "p3", title = "Funda", priceInCents = 1000L, sellerId = "seller_B")

        repository.save(p1)
        repository.save(p2)
        repository.save(p3)

        val sellerAProducts = repository.findBySeller("seller_A")
        assertEquals(2, sellerAProducts.size)
        assertTrue(sellerAProducts.any { it.id == "p1" })
        assertTrue(sellerAProducts.any { it.id == "p2" })
    }
}
