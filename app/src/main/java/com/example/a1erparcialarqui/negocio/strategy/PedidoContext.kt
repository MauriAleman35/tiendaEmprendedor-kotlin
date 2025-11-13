package com.example.a1erparcialarqui.negocio.strategy

import com.example.a1erparcialarqui.datos.Pedido
import com.example.a1erparcialarqui.response.Result

/**
 * Contexto que ejecuta la estrategia de procesamiento de pedido.
 * Permite cambiar dinámicamente la estrategia a utilizar.
 */
class PedidoContext {
    private var strategy: PedidoStrategy? = null

    fun setStrategy(strategy: PedidoStrategy) {
        this.strategy = strategy
    }

    suspend fun execute(pedido: Pedido): Result<Unit> {
        val currentStrategy = strategy
            ?: return Result.Error("No se ha definido una estrategia de procesamiento")

        return currentStrategy.apply(pedido)
    }
}

