package com.example.a1erparcialarqui.datos

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.example.a1erparcialarqui.datos.bd.StoreDbHelper
import com.example.a1erparcialarqui.datos.bd.StoreContract.DetallePedidoTable
import com.example.a1erparcialarqui.datos.bd.StoreContract.PedidoTable
import com.example.a1erparcialarqui.datos.bd.StoreContract.ProductTable

data class ReporteProducto(
    val productId: Long,
    val nombre: String,
    val cantidadVendida: Int,
    val totalBs: Double
)

data class ReporteTotales(
    val itemsVendidos: Int,
    val pedidosVendidos: Int,
    val totalBs: Double
)

class DReporte(context: Context) {
    private val db: SQLiteDatabase = StoreDbHelper(context).readableDatabase

    fun ventasPorProducto(productId: Long): ReporteProducto? {
        val sql = """
            SELECT 
                p.${ProductTable.COL_ID}     AS pid,
                p.${ProductTable.COL_NAME}   AS nombre,
                SUM(d.${DetallePedidoTable.COL_CANTIDAD}) AS cant,
                SUM(d.${DetallePedidoTable.COL_CANTIDAD} * d.${DetallePedidoTable.COL_PRECIO_UNIT}) AS total
            FROM ${DetallePedidoTable.TABLE} d
            INNER JOIN ${PedidoTable.TABLE} pe 
                ON pe.${PedidoTable.COL_ID} = d.${DetallePedidoTable.COL_PEDIDO_ID}
            INNER JOIN ${ProductTable.TABLE} p
                ON p.${ProductTable.COL_ID} = d.${DetallePedidoTable.COL_PRODUCTO_ID}
            WHERE d.${DetallePedidoTable.COL_PRODUCTO_ID} = ? 
              AND pe.${PedidoTable.COL_ESTADO} = 'Vendido'
            GROUP BY p.${ProductTable.COL_ID}, p.${ProductTable.COL_NAME}
        """.trimIndent()

        db.rawQuery(sql, arrayOf(productId.toString())).use { c ->
            return if (c.moveToFirst()) {
                ReporteProducto(
                    productId     = c.getLong(c.getColumnIndexOrThrow("pid")),
                    nombre        = c.getString(c.getColumnIndexOrThrow("nombre")),
                    cantidadVendida = c.getInt(c.getColumnIndexOrThrow("cant")),
                    totalBs       = c.getDouble(c.getColumnIndexOrThrow("total"))
                )
            } else null
        }
    }

    fun ventasTotales(): ReporteTotales? {
        val sql = """
            SELECT
                COALESCE(SUM(d.${DetallePedidoTable.COL_CANTIDAD}), 0) AS items,
                COUNT(DISTINCT pe.${PedidoTable.COL_ID})              AS pedidos,
                COALESCE(SUM(d.${DetallePedidoTable.COL_CANTIDAD} * d.${DetallePedidoTable.COL_PRECIO_UNIT}), 0.0) AS total
            FROM ${DetallePedidoTable.TABLE} d
            INNER JOIN ${PedidoTable.TABLE} pe 
                ON pe.${PedidoTable.COL_ID} = d.${DetallePedidoTable.COL_PEDIDO_ID}
            WHERE pe.${PedidoTable.COL_ESTADO} = 'Vendido'
        """.trimIndent()

        db.rawQuery(sql, emptyArray()).use { c ->
            return if (c.moveToFirst()) {
                ReporteTotales(
                    itemsVendidos   = c.getInt(c.getColumnIndexOrThrow("items")),
                    pedidosVendidos = c.getInt(c.getColumnIndexOrThrow("pedidos")),
                    totalBs         = c.getDouble(c.getColumnIndexOrThrow("total"))
                )
            } else null
        }
    }
}
