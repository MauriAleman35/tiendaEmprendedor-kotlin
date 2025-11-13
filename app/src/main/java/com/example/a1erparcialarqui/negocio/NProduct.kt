package com.example.a1erparcialarqui.negocio

import android.content.Context
import com.example.a1erparcialarqui.datos.DProduct
import com.example.a1erparcialarqui.datos.Product
import com.example.a1erparcialarqui.response.Result
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NProduct(context: Context) {
    private val repo = DProduct(context)
    private val categoryService = NCategory(context)

    suspend fun listaProductos(search: String? = null): Result<List<Product>> =
        withContext(Dispatchers.IO) {
            try { Result.Success(repo.listaProductos(search)) }
            catch (e: Exception) { Result.Error("Error al listar productos", e) }
        }

    suspend fun crearProducto(p: Product): Result<Long> =
        withContext(Dispatchers.IO) {
            try {
                when (val validation = validarProducto(p)) {
                    is Result.Error -> return@withContext validation
                    else -> Unit
                }
                Result.Success(repo.crearProducto(p))
            } catch (e: Exception) {
                Result.Error("Error al crear producto", e)
            }
        }

    suspend fun actualizarProducto(p: Product): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                if (p.id == null) return@withContext Result.Error("Id requerido para actualizar")
                when (val validation = validarProducto(p)) {
                    is Result.Error -> return@withContext validation
                    else -> Unit
                }
                repo.actualizarProducto(p)
                Result.Success(Unit)
            } catch (e: Exception) {
                Result.Error("Error al actualizar producto", e)
            }
        }

    suspend fun eliminarProducto(id: Long): Result<Unit> =
        withContext(Dispatchers.IO) {
            try { repo.eliminarProducto(id); Result.Success(Unit) }
            catch (e: Exception) { Result.Error("No se pudo eliminar", e) }
        }

    private suspend fun validarProducto(p: Product): Result<Unit> {
        if (p.name.isBlank()) return Result.Error("Nombre requerido")
        if (p.price <= 0.0) return Result.Error("Precio debe ser > 0")

        // Validar que la categoría existe usando NCategory
        return when (categoryService.buscarPorId(p.categoryId)) {
            is Result.Success -> Result.Success(Unit)
            is Result.Error -> Result.Error("Categoría no válida")
        }
    }
}