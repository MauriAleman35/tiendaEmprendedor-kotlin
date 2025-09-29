package com.example.a1erparcialarqui.negocio

import android.content.Context
import com.example.a1erparcialarqui.datos.DReporte
import com.example.a1erparcialarqui.datos.ReporteProducto
import com.example.a1erparcialarqui.datos.ReporteTotales
import com.example.a1erparcialarqui.response.Result
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NReporte(context: Context) {
    private val repo = DReporte(context)

    suspend fun ventasPorProducto(productId: Long): Result<ReporteProducto> =
        withContext(Dispatchers.IO) {
            try {
                val r = repo.ventasPorProducto(productId)
                if (r != null) Result.Success(r)
                else Result.Error("Sin ventas para el producto seleccionado")
            } catch (e: Exception) {
                Result.Error("Error obteniendo reporte por producto", e)
            }
        }

    suspend fun ventasTotales(): Result<ReporteTotales> =
        withContext(Dispatchers.IO) {
            try {
                val r = repo.ventasTotales()
                if (r != null) Result.Success(r)
                else Result.Error("Sin ventas registradas")
            } catch (e: Exception) {
                Result.Error("Error obteniendo reporte total", e)
            }
        }
}
