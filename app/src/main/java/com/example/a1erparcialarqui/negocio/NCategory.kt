package com.example.a1erparcialarqui.negocio

import android.content.Context
import com.example.a1erparcialarqui.datos.DCategory
import com.example.a1erparcialarqui.datos.category
import com.example.a1erparcialarqui.response.Result
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NCategory(context: Context) {
    private val repo = DCategory(context)

    suspend fun listaCategorias(search: String? = null): Result<List<category>> =
        withContext(Dispatchers.IO) {
            return@withContext try {
                val all = repo.listaCategorias(search)
                Result.Success(all)
            } catch (e: Exception) {
                Result.Error("Error al listar categorías: ${e.message}")
            }
        }

    suspend fun crearCategoria(name: String): Result<category> =
        withContext(Dispatchers.IO) {
            return@withContext try {
                val toInsert = category(name = name)
                val id = repo.crearCategoria(toInsert)
                Result.Success(toInsert.copy(id = id))
            } catch (e: Exception) {
                Result.Error("Error al crear categoría: ${e.message}")
            }
        }

    suspend fun actualizarCategoria(cat: category): Result<category> =
        withContext(Dispatchers.IO) {
            return@withContext try {
                val rows = repo.actualizarCategoria(cat)
                if (rows > 0) Result.Success(cat)
                else Result.Error("No se encontró categoría con id=${cat.id}")
            } catch (e: Exception) {
                Result.Error("Error al actualizar categoría: ${e.message}")
            }
        }

    suspend fun eliminarCategoria(id: Long): Result<Unit> =
        withContext(Dispatchers.IO) {
            return@withContext try {
                val rows = repo.eliminarCategoria(id)
                if (rows > 0) Result.Success(Unit)
                else Result.Error("No se encontró categoría con id=$id")
            } catch (e: Exception) {
                Result.Error("Error al eliminar categoría: ${e.message}")
            }
        }

    suspend fun buscarPorId(id: Long): Result<category> =
        withContext(Dispatchers.IO) {
            return@withContext try {
                val cat = repo.buscarPorId(id)
                if (cat != null) Result.Success(cat)
                else Result.Error("No se encontró categoría con id=$id")
            } catch (e: Exception) {
                Result.Error("Error al buscar categoría: ${e.message}")
            }
        }
}
