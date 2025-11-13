package com.example.a1erparcialarqui.negocio.strategy

import com.example.a1erparcialarqui.datos.DetallePedido
import com.example.a1erparcialarqui.datos.Pedido
import com.example.a1erparcialarqui.negocio.NInventory
import com.example.a1erparcialarqui.response.Result

/**
 * Estrategia para cancelar un pedido.
 * Devuelve el stock de los productos que fueron vendidos.
 */
class CancelarPedidoStrategy(
    private val inventoryService: NInventory,
    private val detalles: List<DetallePedido>
) : PedidoStrategy {

    override suspend fun apply(pedido: Pedido): Result<Unit> {
        // Incrementar stock por cada detalle del pedido
        for (detalle in detalles) {
            when (val result = inventoryService.incrementarStock(detalle.productoId, detalle.cantidad)) {
                is Result.Success -> Unit
                is Result.Error -> return Result.Error(
                    "No se pudo devolver stock del producto ${detalle.productoId}: ${result.message}",
                    result.cause
                )
            }
        }
        return Result.Success(Unit)
    }
}

