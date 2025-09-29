package com.example.a1erparcialarqui.datos

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.example.a1erparcialarqui.datos.bd.StoreContract.DetallePedidoTable
import com.example.a1erparcialarqui.datos.bd.StoreDbHelper

data class DetallePedido(
    val id: Long? = null,
    val pedidoId: Long,
    val productoId: Long,
    val cantidad: Int,
    val precioUnitario: Double
)

class DDetallePedido(context: Context) {
    private val db: SQLiteDatabase = StoreDbHelper(context).writableDatabase

    fun guardarDetalles(items: List<DetallePedido>) {
        db.beginTransaction()
        try {
            val cv = ContentValues()
            for (item in items) {
                cv.clear()
                cv.put(DetallePedidoTable.COL_PEDIDO_ID, item.pedidoId)
                cv.put(DetallePedidoTable.COL_PRODUCTO_ID, item.productoId)
                cv.put(DetallePedidoTable.COL_CANTIDAD, item.cantidad)
                cv.put(DetallePedidoTable.COL_PRECIO_UNIT, item.precioUnitario)
                db.insert(DetallePedidoTable.TABLE, null, cv)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun listaDetalles(pedidoId: Long): List<DetallePedido> {
        val lista = mutableListOf<DetallePedido>()
        val cursor = db.query(
            DetallePedidoTable.TABLE,
            null,
            "${DetallePedidoTable.COL_PEDIDO_ID} = ?",
            arrayOf(pedidoId.toString()),
            null, null,
            "${DetallePedidoTable.COL_ID} ASC"
        )
        while (cursor.moveToNext()) {
            lista += DetallePedido(
                id = cursor.getLong(cursor.getColumnIndexOrThrow(DetallePedidoTable.COL_ID)),
                pedidoId = cursor.getLong(cursor.getColumnIndexOrThrow(DetallePedidoTable.COL_PEDIDO_ID)),
                productoId = cursor.getLong(cursor.getColumnIndexOrThrow(DetallePedidoTable.COL_PRODUCTO_ID)),
                cantidad = cursor.getInt(cursor.getColumnIndexOrThrow(DetallePedidoTable.COL_CANTIDAD)),
                precioUnitario = cursor.getDouble(cursor.getColumnIndexOrThrow(DetallePedidoTable.COL_PRECIO_UNIT))
            )
        }
        cursor.close()
        return lista
    }

    fun eliminarDetallesPorPedido(pedidoId: Long): Int {
        return db.delete(
            DetallePedidoTable.TABLE,
            "${DetallePedidoTable.COL_PEDIDO_ID} = ?",
            arrayOf(pedidoId.toString())
        )
    }
}