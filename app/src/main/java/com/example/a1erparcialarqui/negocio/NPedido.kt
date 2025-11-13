package com.example.a1erparcialarqui.negocio

import android.content.Context
import com.example.a1erparcialarqui.datos.DPedido
import com.example.a1erparcialarqui.datos.DetallePedido
import com.example.a1erparcialarqui.datos.Pedido
import com.example.a1erparcialarqui.datos.Product
import com.example.a1erparcialarqui.negocio.strategy.CancelarPedidoStrategy
import com.example.a1erparcialarqui.negocio.strategy.PedidoContext
import com.example.a1erparcialarqui.negocio.strategy.RegistrarPedidoStrategy
import com.example.a1erparcialarqui.response.Result
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NPedido(context: Context) {

    private val repoPedido = DPedido(context)
    private val detalleService = NDetallePedido(context)
    private val inventoryService = NInventory(context)
    private val productService = NProduct(context)
    private val pedidoContext = PedidoContext()

    suspend fun ListaPedidos(): Result<List<Pedido>> =
        withContext(Dispatchers.IO) {
            try { Result.Success(repoPedido.ListaPedidos()) }
            catch (e: Exception) { Result.Error("Error al obtener pedidos", e) }
        }

    suspend fun listaDetalles(pedidoId: Long): Result<List<DetallePedido>> =
        detalleService.listaDetalles(pedidoId)

    suspend fun listaProductos(search: String? = null): Result<List<Product>> =
        productService.listaProductos(search)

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

    /** Flujo de venta: usa RegistrarPedidoStrategy para restar stock,
     *  luego persiste el pedido. Si falla, compensa devolviendo el stock.
     */
    suspend fun crearPedidoVendido(p: Pedido, detalles: List<DetallePedido>): Result<Long> =
        withContext(Dispatchers.IO) {
            try {
                val cabecera = p.copy(estado = "Vendido")

                // 1) Configurar estrategia de registro (restar stock)
                val registrarStrategy = RegistrarPedidoStrategy(inventoryService, detalles)
                pedidoContext.setStrategy(registrarStrategy)

                // 2) Ejecutar estrategia
                when (val strategyResult = pedidoContext.execute(cabecera)) {
                    is Result.Error -> return@withContext strategyResult
                    else -> Unit
                }

                // 3) Persistir cabecera+detalles
                val res = crearPedido(cabecera, detalles)
                if (res is Result.Success) return@withContext res

                // 4) Si falló la persistencia, compensar usando estrategia de cancelación
                val compensarStrategy = CancelarPedidoStrategy(inventoryService, detalles)
                pedidoContext.setStrategy(compensarStrategy)
                pedidoContext.execute(cabecera) // devolver stock

                Result.Error("No se pudo crear el pedido")
            } catch (e: Exception) {
                // Compensación por si hubo excepción después de restar stock
                try {
                    val compensarStrategy = CancelarPedidoStrategy(inventoryService, detalles)
                    pedidoContext.setStrategy(compensarStrategy)
                    pedidoContext.execute(p)
                } catch (_: Exception) {}
                Result.Error("Error al crear pedido vendido", e)
            }
        }

    /** Cambia estado entre Vendido <-> Cancelado usando las estrategias correspondientes. */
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

                // Determinar qué estrategia usar según el cambio de estado
                val strategy = when {
                    previo.estado == "Vendido" && nuevo == "Cancelado" ->
                        CancelarPedidoStrategy(inventoryService, det)
                    previo.estado == "Cancelado" && nuevo == "Vendido" ->
                        RegistrarPedidoStrategy(inventoryService, det)
                    else -> return@withContext Result.Error("Transición de estado no válida")
                }

                // Aplicar estrategia
                pedidoContext.setStrategy(strategy)
                when (val strategyResult = pedidoContext.execute(previo)) {
                    is Result.Error -> return@withContext strategyResult
                    else -> Unit
                }

                // Actualizar estado en BD
                repoPedido.actualizarEstado(id, nuevo)
                Result.Success(Unit)
            } catch (e: Exception) {
                Result.Error("Error al cambiar estado", e)
            }
        }

    /** Elimina pedido + detalles. Si estaba "Vendido", usa CancelarPedidoStrategy para devolver stock. */
    suspend fun eliminarPedido(id: Long): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val pedido = repoPedido.obtenerPedidoPorId(id) ?: return@withContext Result.Error("Pedido no encontrado")

                val detalles = when (val r = detalleService.listaDetalles(id)) {
                    is Result.Success -> r.data
                    is Result.Error   -> return@withContext Result.Error("No se pudieron leer detalles del pedido", r.cause)
                }

                // Si estaba vendido, devolver stock usando estrategia
                if (pedido.estado == "Vendido") {
                    val cancelarStrategy = CancelarPedidoStrategy(inventoryService, detalles)
                    pedidoContext.setStrategy(cancelarStrategy)

                    when (val strategyResult = pedidoContext.execute(pedido)) {
                        is Result.Error -> return@withContext strategyResult
                        else -> Unit
                    }
                }

                // Borrar detalles y luego cabecera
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
