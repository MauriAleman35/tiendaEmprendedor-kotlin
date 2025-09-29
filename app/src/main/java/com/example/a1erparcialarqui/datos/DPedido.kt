package com.example.a1erparcialarqui.datos

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.example.a1erparcialarqui.datos.bd.StoreContract.PedidoTable
import com.example.a1erparcialarqui.datos.bd.StoreDbHelper

data class Pedido(
    val id: Long? = null,
    val total: Double,
    val estado: String
)

class DPedido(context: Context) {
    private val db: SQLiteDatabase = StoreDbHelper(context).writableDatabase

    fun crearPedido(pedido: Pedido): Long {
        val cv = ContentValues().apply {
            put(PedidoTable.COL_TOTAL, pedido.total)
            put(PedidoTable.COL_ESTADO, pedido.estado)
        }
        return db.insert(PedidoTable.TABLE, null, cv)
    }

    fun ListaPedidos(): List<Pedido> {
        val lista = mutableListOf<Pedido>()
        val cursor = db.query(
            PedidoTable.TABLE,
            null, null, null, null, null,
            "${PedidoTable.COL_ID} DESC"
        )
        while (cursor.moveToNext()) {
            lista += Pedido(
                id = cursor.getLong(cursor.getColumnIndexOrThrow(PedidoTable.COL_ID)),
                total = cursor.getDouble(cursor.getColumnIndexOrThrow(PedidoTable.COL_TOTAL)),
                estado = cursor.getString(cursor.getColumnIndexOrThrow(PedidoTable.COL_ESTADO))
            )
        }
        cursor.close()
        return lista
    }

    fun actualizarEstado(id: Long, estado: String): Int {
        val cv = ContentValues().apply {
            put(PedidoTable.COL_ESTADO, estado)
        }
        return db.update(
            PedidoTable.TABLE,
            cv,
            "${PedidoTable.COL_ID} = ?",
            arrayOf(id.toString())
        )
    }

    fun eliminarPedido(id: Long): Int {
        return db.delete(
            PedidoTable.TABLE,
            "${PedidoTable.COL_ID} = ?",
            arrayOf(id.toString())
        )
    }

    fun obtenerPedidoPorId(id: Long): Pedido? {
        val cursor = db.query(
            PedidoTable.TABLE,
            null,
            "${PedidoTable.COL_ID} = ?",
            arrayOf(id.toString()),
            null, null, null
        )
        return if (cursor.moveToFirst()) {
            Pedido(
                id = cursor.getLong(cursor.getColumnIndexOrThrow(PedidoTable.COL_ID)),
                total = cursor.getDouble(cursor.getColumnIndexOrThrow(PedidoTable.COL_TOTAL)),
                estado = cursor.getString(cursor.getColumnIndexOrThrow(PedidoTable.COL_ESTADO))
            ).also { cursor.close() }
        } else {
            cursor.close()
            null
        }
    }
}