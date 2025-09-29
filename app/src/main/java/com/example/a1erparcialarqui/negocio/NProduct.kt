package com.example.a1erparcialarqui.negocio

import android.content.Context
import com.example.a1erparcialarqui.datos.DProduct
import com.example.a1erparcialarqui.datos.Product
import com.example.a1erparcialarqui.datos.DCategory
import com.example.a1erparcialarqui.datos.category
import com.example.a1erparcialarqui.response.Result
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NProduct(context: Context) {
    private val repo = DProduct(context)
    private val categoryRepo = DCategory(context)

    suspend fun listaProductos(search: String? = null): Result<List<Product>> =
        withContext(Dispatchers.IO) {
            try { Result.Success(repo.listaProductos(search)) }
            catch (e: Exception) { Result.Error("Error al listar productos", e) }
        }


    suspend fun crearProducto(p: Product): Result<Long> =
        withContext(Dispatchers.IO) {
            try {
                validarProducto(p)
                Result.Success(repo.crearProducto(p))
            } catch (e: IllegalArgumentException) {
                Result.Error(e.message ?: "Validación fallida")
            } catch (e: Exception) {
                Result.Error("Error al crear producto", e)
            }
        }

    suspend fun actualizarProducto(p: Product): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                requireNotNull(p.id) { "Id requerido para actualizar" }
                validarProducto(p); repo.actualizarProducto(p)
                Result.Success(Unit)
            } catch (e: IllegalArgumentException) {
                Result.Error(e.message ?: "Validación fallida")
            } catch (e: Exception) {
                Result.Error("Error al actualizar producto", e)
            }
        }

    suspend fun eliminarProducto(id: Long): Result<Unit> =
        withContext(Dispatchers.IO) {
            try { repo.eliminarProducto(id); Result.Success(Unit) }
            catch (e: Exception) { Result.Error("No se pudo eliminar", e) }
        }

    private fun validarProducto(p: Product) {
        require(p.name.isNotBlank()) { "Nombre requerido" }
        require(p.price > 0.0) { "Precio debe ser > 0" }
        requireNotNull(categoryRepo.buscarPorId(p.categoryId)) { "Categoría no válida" }
    }
}