package com.example.a1erparcialarqui.negocio

import android.content.Context
import com.example.a1erparcialarqui.datos.DInventory
import com.example.a1erparcialarqui.datos.Inventory
import com.example.a1erparcialarqui.datos.Product
import com.example.a1erparcialarqui.datos.category
import com.example.a1erparcialarqui.response.Result
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NInventory(context: Context) {
    private val dInventory = DInventory(context)
    private val nProducto = NProduct(context)
    private val nCategoria = NCategory(context)

    fun crearInventario(inventory: Inventory): Result<Long> {
        return try {
            val id = dInventory.crearInventario(inventory)
            if (id > 0) Result.Success(id)
            else Result.Error("No se pudo crear el inventario")
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido")
        }
    }

    fun buscarInventarioPorId(id: Long): Result<Inventory> {
        return try {
            val inv = dInventory.buscarInventarioPorId(id)
            if (inv != null) Result.Success(inv)
            else Result.Error("Inventario no encontrado")
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido")
        }
    }

    fun actualizarInventario(inventory: Inventory): Result<Int> {
        return try {
            val rows = dInventory.actualizarInventario(inventory)
            if (rows > 0) Result.Success(rows)
            else Result.Error("No se pudo actualizar el inventario")
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido")
        }
    }

    fun eliminarInventario(id: Long): Result<Int> {
        return try {
            val rows = dInventory.eliminarInventario(id)
            if (rows > 0) Result.Success(rows)
            else Result.Error("No se pudo eliminar el inventario")
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido")
        }
    }

    fun listasInventarios(): Result<List<Inventory>> {
        return try {
            Result.Success(dInventory.ListaInventario())
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido")
        }
    }

    fun buscarProductosPorCategoria(idCategoria: Long): Result<List<Product>> {
        return try {
            Result.Success(dInventory.buscarProductosPorCategoria(idCategoria))
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error desconocido")
        }
    }

    fun ajustarStock(idProducto: Long, cantidad: Int): Result<Unit> {
        return try {
            val exito = dInventory.ajustarStock(idProducto, cantidad)
            if (exito) Result.Success(Unit)
            else Result.Error("Stock insuficiente o producto inexistente")
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al ajustar stock")
        }
    }

    fun incrementarStock(idProducto: Long, cantidad: Int): Result<Unit> {
        return try {
            val ok = dInventory.incrementarStock(idProducto, cantidad)
            if (ok) Result.Success(Unit) else Result.Error("No se pudo sumar stock (producto inexistente)")
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al sumar stock")
        }
    }

    // Métodos de delegación para que PInventory solo dependa de NInventory
    suspend fun listaProductos(search: String? = null): Result<List<Product>> =
        withContext(Dispatchers.IO) {
            nProducto.listaProductos(search)
        }

    suspend fun listaCategorias(search: String? = null): Result<List<category>> =
        withContext(Dispatchers.IO) {
            nCategoria.listaCategorias(search)
        }
}
