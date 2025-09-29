package com.example.a1erparcialarqui.negocio

import android.content.Context
import com.example.a1erparcialarqui.datos.DDetallePedido
import com.example.a1erparcialarqui.datos.DetallePedido
import com.example.a1erparcialarqui.response.Result
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NDetallePedido(context: Context) {

    private val repoDetalle = DDetallePedido(context)

    suspend fun guardarDetalles(items: List<DetallePedido>): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                repoDetalle.guardarDetalles(items)
                Result.Success(Unit)
            } catch (e: Exception) {
                Result.Error("Error al guardar líneas de pedido", e)
            }
        }

    suspend fun listaDetalles(pedidoId: Long): Result<List<DetallePedido>> =
        withContext(Dispatchers.IO) {
            try {
                Result.Success(repoDetalle.listaDetalles(pedidoId))
            } catch (e: Exception) {
                Result.Error("Error al obtener líneas de pedido", e)
            }
        }

    suspend fun eliminarDetallesPorPedido(pedidoId: Long): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                repoDetalle.eliminarDetallesPorPedido(pedidoId)
                Result.Success(Unit)
            } catch (e: Exception) {
                Result.Error("Error al eliminar líneas de pedido", e)
            }
        }
}