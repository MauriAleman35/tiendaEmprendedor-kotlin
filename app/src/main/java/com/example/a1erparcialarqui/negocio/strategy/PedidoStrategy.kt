package com.example.a1erparcialarqui.negocio.strategy

import com.example.a1erparcialarqui.datos.Pedido
import com.example.a1erparcialarqui.response.Result

/**
 * Interfaz que define la estrategia para procesar un pedido.
 * Diferentes implementaciones manejarán el stock de forma distinta
 * (registrar venta, cancelar venta, etc.)
 */
interface PedidoStrategy {
    suspend fun apply(pedido: Pedido): Result<Unit>
}

