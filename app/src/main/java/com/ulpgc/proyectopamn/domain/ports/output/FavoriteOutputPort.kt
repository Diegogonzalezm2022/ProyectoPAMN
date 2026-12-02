package com.ulpgc.proyectopamn.domain.ports.output

/**
 * Puerto de Salida: dónde se guardan los favoritos de cada usuario.
 *
 * Solo guarda la relación "usuario → id de producto". El producto en sí sigue en
 * [ProductOutputPort]: así no hay copias del producto que se queden desactualizadas.
 * Si algo falla (sin conexión...), las funciones lanzan la excepción y el caso de uso la recoge.
 */
interface FavoriteOutputPort {
    suspend fun isFavorite(userId: String, productId: String): Boolean
    suspend fun add(userId: String, productId: String)
    suspend fun remove(userId: String, productId: String)
    /** Ids de los productos, del añadido más reciente al más antiguo. */
    suspend fun getFavorites(userId: String): List<String>
}
