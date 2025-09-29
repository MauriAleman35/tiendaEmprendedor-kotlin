package com.example.a1erparcialarqui.negocio

import android.content.Context
import com.example.a1erparcialarqui.datos.DPedido
import com.example.a1erparcialarqui.datos.DetallePedido
import com.example.a1erparcialarqui.datos.Pedido
import com.example.a1erparcialarqui.response.Result
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NPedido(context: Context) {

    private val repoPedido = DPedido(context)
    private val detalleService = NDetallePedido(context)
    private val inventoryService = NInventory(context)

    suspend fun ListaPedidos(): Result<List<Pedido>> =
        withContext(Dispatchers.IO) {
            try { Result.Success(repoPedido.ListaPedidos()) }
            catch (e: Exception) { Result.Error("Error al obtener pedidos", e) }
        }


    suspend fun crearPedido(p: Pedido, detalles: List<DetallePedido>): Result<Long> =
        withContext(Dispatchers.IO) {
            try {
                val newId = repoPedido.crearPedido(p)
                val detallesConId = detalles.map { it.copy(pedidoId = newId) }
                when (val r = detalleService.guardarDetalles(detallesConId)) {
                    is Result.Success -> Result.Success(newId)
                    is Result.Error   -> Result.Error("Error al guardar líneas de pedido", r.cause)
                }
            } catch (e: Exception) { Result.Error("Error al crear pedido", e) }
        }

    /** Flujo de venta: resta stock y, si todo OK, crea el pedido en estado "Vendido".
     *  Si la persistencia falla, revierte el stock (compensación).
     */
    suspend fun crearPedidoVendido(p: Pedido, detalles: List<DetallePedido>): Result<Long> =
        withContext(Dispatchers.IO) {
            try {
                // 1) Restar stock por cada ítem
                for (d in detalles) {
                    when (val r = inventoryService.ajustarStock(d.productoId, d.cantidad)) {
                        is Result.Success -> Unit
                        is Result.Error   -> return@withContext Result.Error(r.message, r.cause)
                    }
                }

                // 2) Persistir cabecera+detalles (forzamos estado Vendido)
                val cabecera = p.copy(estado = "Vendido")
                val res = crearPedido(cabecera, detalles)
                if (res is Result.Success) return@withContext res

                // 3) Si falló la persistencia, devolvemos stock (compensación)
                for (d in detalles) {
                    inventoryService.incrementarStock(d.productoId, d.cantidad)
                }
                Result.Error("No se pudo crear el pedido")
            } catch (e: Exception) {
                // Compensación por si hubo excepción después de restar stock
                try { detalles.forEach { inventoryService.incrementarStock(it.productoId, it.cantidad) } }
                catch (_: Exception) {}
                Result.Error("Error al crear pedido vendido", e)
            }
        }

    /** Cambia estado entre Vendido <-> Cancelado y mueve stock en consecuencia. */
    suspend fun actualizarEstado(id: Long, nuevo: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val permitido = setOf("Vendido", "Cancelado")
                if (nuevo !in permitido) return@withContext Result.Error("Estado inválido. Solo 'Vendido' o 'Cancelado'.")

                val previo = repoPedido.obtenerPedidoPorId(id) ?: return@withContext Result.Error("Pedido no encontrado")
                if (previo.estado == nuevo) return@withContext Result.Success(Unit)

                val det = when (val r = detalleService.listaDetalles(id)) {
                    is Result.Success -> r.data
                    is Result.Error   -> return@withContext Result.Error("No se pudo leer detalles del pedido", r.cause)
                }

                val sumar  = (previo.estado == "Vendido"   && nuevo == "Cancelado")
                val restar = (previo.estado == "Cancelado" && nuevo == "Vendido")

                if (sumar) {
                    for (d in det) when (val r = inventoryService.incrementarStock(d.productoId, d.cantidad)) {
                        is Result.Success -> Unit
                        is Result.Error   -> return@withContext Result.Error("No se pudo devolver stock del producto ${d.productoId}", r.cause)
                    }
                } else if (restar) {
                    for (d in det) when (val r = inventoryService.ajustarStock(d.productoId, d.cantidad)) {
                        is Result.Success -> Unit
                        is Result.Error   -> return@withContext Result.Error("No se pudo restar stock del producto ${d.productoId}", r.cause)
                    }
                }

                repoPedido.actualizarEstado(id, nuevo)
                Result.Success(Unit)
            } catch (e: Exception) {
                Result.Error("Error al cambiar estado", e)
            }
        }

    // Elimina pedido + detalles. Si estaba "Vendido", primero devuelve el stock.
    suspend fun eliminarPedido(id: Long): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val pedido = repoPedido.obtenerPedidoPorId(id) ?: return@withContext Result.Error("Pedido no encontrado")

                // 1) Traer detalles
                val detalles = when (val r = detalleService.listaDetalles(id)) {
                    is Result.Success -> r.data
                    is Result.Error   -> return@withContext Result.Error("No se pudieron leer detalles del pedido", r.cause)
                }

                // 2) Si estaba vendido, devolver stock antes de borrar
                if (pedido.estado == "Vendido") {
                    for (d in detalles) {
                        when (val r = inventoryService.incrementarStock(d.productoId, d.cantidad)) {
                            is Result.Success -> Unit
                            is Result.Error   -> return@withContext Result.Error("No se pudo devolver stock del producto ${d.productoId}", r.cause)
                        }
                    }
                }

                // 3) Borrar detalles y luego cabecera
                when (val delDet = detalleService.eliminarDetallesPorPedido(id)) {
                    is Result.Error -> return@withContext Result.Error("No se pudieron eliminar los detalles del pedido", delDet.cause)
                    else -> Unit
                }
                repoPedido.eliminarPedido(id)

                Result.Success(Unit)
            } catch (e: Exception) {
                Result.Error("Error al eliminar pedido", e)
            }
        }





    suspend fun obtenerPedidoPorId(id: Long): Result<Pedido?> =
        withContext(Dispatchers.IO) {
            try { Result.Success(repoPedido.obtenerPedidoPorId(id)) }
            catch (e: Exception) { Result.Error("Error al obtener pedido", e) }
        }
}
