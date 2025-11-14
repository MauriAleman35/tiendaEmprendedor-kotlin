package com.example.a1erparcialarqui.negocio

import android.content.Context
import com.example.a1erparcialarqui.datos.DInventory
import com.example.a1erparcialarqui.datos.Inventory
import com.example.a1erparcialarqui.datos.Product
import com.example.a1erparcialarqui.datos.category
import com.example.a1erparcialarqui.response.Result
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.example.a1erparcialarqui.negocio.memento.InventarioOriginator
import com.example.a1erparcialarqui.negocio.memento.InventarioCaretaker

class NInventory(context: Context) {
    private val dInventory = DInventory(context)
    private val nProducto = NProduct(context)
    private val nCategoria = NCategory(context)

    // Patrón Memento
    private val originator = InventarioOriginator()
    private val caretaker = InventarioCaretaker()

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
            // Guardar estado antes de modificar
            val inventarioActual = dInventory.buscarInventarioPorId(idProducto)
            if (inventarioActual != null) {
                originator.state = inventarioActual
                caretaker.save(originator.createMemento())
            }

            val exito = dInventory.ajustarStock(idProducto, cantidad)
            if (exito) Result.Success(Unit)
            else Result.Error("Stock insuficiente o producto inexistente")
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error al ajustar stock")
        }
    }

    fun incrementarStock(idProducto: Long, cantidad: Int): Result<Unit> {
        return try {
            // Guardar estado antes de modificar
            val inventarioActual = dInventory.buscarInventarioPorId(idProducto)
            if (inventarioActual != null) {
                originator.state = inventarioActual
                caretaker.save(originator.createMemento())
            }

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

    // Métodos del patrón Memento: Deshacer y Rehacer
    fun guardarEstadoActual(inventory: Inventory) {
        try {
            originator.state = inventory
            caretaker.guardar(originator.createMemento())
        } catch (e: Exception) {
            // Log o manejo silencioso si falla
        }
    }

    fun deshacerCambio(): Result<Inventory> {
        return try {
            val memento = caretaker.deshacer() ?: return Result.Error("Nada para deshacer")
            val prevState = memento.getState()
            originator.restoreMemento(memento)
            dInventory.actualizarInventario(prevState)
            Result.Success(prevState)
        } catch (e: Exception) {
            Result.Error("Error al deshacer: ${e.message}")
        }
    }

    fun rehacerCambio(): Result<Inventory> {
        return try {
            val memento = caretaker.rehacer() ?: return Result.Error("Nada para rehacer")
            val nextState = memento.getState()
            originator.restoreMemento(memento)
            dInventory.actualizarInventario(nextState)
            Result.Success(nextState)
        } catch (e: Exception) {
            Result.Error("Error al rehacer: ${e.message}")
        }
    }
}
