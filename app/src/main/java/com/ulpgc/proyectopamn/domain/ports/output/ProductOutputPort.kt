package com.ulpgc.proyectopamn.domain.ports.output

import com.ulpgc.proyectopamn.domain.model.Product

/**
 * Puerto de Salida para guardar y leer productos.
 *
 * El dominio no sabe si detrás hay Firestore, Room o una lista en memoria.
 */
interface ProductOutputPort {

    /** Crea el producto si no tiene id, o lo actualiza si ya lo tiene. Devuelve el producto guardado (con id). */
    suspend fun save(product: Product): Result<Product>

    suspend fun findById(id: String): Product?

    /**
     * Varios productos de una vez, en el mismo orden que [ids]. Los que ya no existen se omiten.
     * Si falla la conexión, lanza la excepción.
     */
    suspend fun findByIds(ids: List<String>): List<Product>

    suspend fun findBySeller(sellerId: String): List<Product>

    /** Productos **en venta** de todos los vendedores, de más nuevo a más viejo (como mucho [limit]). */
    suspend fun findAvailable(limit: Int): List<Product>
    /** Lo marca como vendido: deja de salir en las búsquedas, pero no se borra. */
    suspend fun markAsSold(productId: String)

    /**
     * Borra los productos **en venta** de un vendedor. Los vendidos se conservan.
     * Se usa al borrar una cuenta.
     */
    suspend fun deleteAvailableBySeller(sellerId: String): Result<Unit>
}
