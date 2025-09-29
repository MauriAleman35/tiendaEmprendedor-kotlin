package com.example.a1erparcialarqui.datos

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.example.a1erparcialarqui.datos.bd.StoreDbHelper
import com.example.a1erparcialarqui.datos.bd.StoreContract


data class Inventory(
    val id: Long? = null,
    val productId: Long,
    val quantity: Int,
    val location: String?
)

class DInventory(context: Context) {
    private val dbHelper = StoreDbHelper(context)
    private val db  = dbHelper.writableDatabase


    fun crearInventario(inventory: Inventory): Long {
        val values = ContentValues().apply {
            put(StoreContract.InventoryTable.COL_PRODUCT_ID, inventory.productId)
            put(StoreContract.InventoryTable.COL_QTY, inventory.quantity)
            put(StoreContract.InventoryTable.COL_LOCATION, inventory.location)
        }
        return db.insert(StoreContract.InventoryTable.TABLE, null, values)
    }




    fun actualizarInventario(inventory: Inventory): Int {
        val values = ContentValues().apply {
            put(StoreContract.InventoryTable.COL_PRODUCT_ID, inventory.productId)
            put(StoreContract.InventoryTable.COL_QTY, inventory.quantity)
            put(StoreContract.InventoryTable.COL_LOCATION, inventory.location)
        }
        return db.update(
            StoreContract.InventoryTable.TABLE,
            values,
            "${StoreContract.InventoryTable.COL_ID}=?",
            arrayOf(inventory.id.toString())
        )
    }


    fun eliminarInventario(id: Long): Int {
        return db.delete(
            StoreContract.InventoryTable.TABLE,
            "${StoreContract.InventoryTable.COL_ID}=?",
            arrayOf(id.toString())
        )
    }


    fun ListaInventario(): List<Inventory> {
        val cursor = db.query(
            StoreContract.InventoryTable.TABLE,
            null, null, null, null, null, null
        )
        val list = mutableListOf<Inventory>()
        while (cursor.moveToNext()) {
            list.add(cursorToInventario(cursor))
        }
        cursor.close()
        return list
    }

    // Filtrar productos por categoría (devuelve lista de productos con inventario)
    fun buscarProductosPorCategoria(categoryId: Long): List<Product> {
        val query = """
            SELECT p.${StoreContract.ProductTable.COL_ID}, p.${StoreContract.ProductTable.COL_CATEGORY_ID}, p.${StoreContract.ProductTable.COL_NAME},
                   p.${StoreContract.ProductTable.COL_DESC}, p.${StoreContract.ProductTable.COL_PRICE}
            FROM ${StoreContract.ProductTable.TABLE} p
            INNER JOIN ${StoreContract.InventoryTable.TABLE} i ON p.${StoreContract.ProductTable.COL_ID} = i.${StoreContract.InventoryTable.COL_PRODUCT_ID}
            WHERE p.${StoreContract.ProductTable.COL_CATEGORY_ID} = ?
        """
        val cursor = db.rawQuery(query, arrayOf(categoryId.toString()))
        val list = mutableListOf<Product>()
        while (cursor.moveToNext()) {
            list.add(
                Product(
                    id = cursor.getLong(0),
                    categoryId = cursor.getLong(1),
                    name = cursor.getString(2),
                    description = cursor.getString(3),
                    price = cursor.getDouble(4)
                )
            )
        }
        cursor.close()
        return list
    }


    private fun cursorToInventario(cursor: Cursor): Inventory {
        return Inventory(
            id = cursor.getLong(cursor.getColumnIndexOrThrow(StoreContract.InventoryTable.COL_ID)),
            productId = cursor.getLong(cursor.getColumnIndexOrThrow(StoreContract.InventoryTable.COL_PRODUCT_ID)),
            quantity = cursor.getInt(cursor.getColumnIndexOrThrow(StoreContract.InventoryTable.COL_QTY)),
            location = cursor.getString(cursor.getColumnIndexOrThrow(StoreContract.InventoryTable.COL_LOCATION))
        )
    }

     fun buscarInventarioPorId(idProducto: Long): Inventory? {
        val cursor = db.query(
            StoreContract.InventoryTable.TABLE,
            null,
            "${StoreContract.InventoryTable.COL_PRODUCT_ID}=?",
            arrayOf(idProducto.toString()),
            null, null, null
        )
        return if (cursor.moveToFirst()) cursorToInventario(cursor) else null

    }

   fun ajustarStock(idProducto:Long, cantidad:Int):Boolean{
        val inv=buscarInventarioPorId(idProducto);
        if (inv!=null && inv.quantity>= cantidad){
            val nuevaCantidad = inv.quantity - cantidad
            val updated = actualizarInventario(inv.copy(quantity = nuevaCantidad))
            return updated > 0
        }
        return false;
    }

    // DInventory.kt
    fun incrementarStock(idProducto: Long, cantidad: Int): Boolean {
        val inv = buscarInventarioPorId(
            idProducto) ?: return false
        val nuevaCantidad = inv.quantity + cantidad
        val updated = actualizarInventario(inv.copy(quantity = nuevaCantidad))
        return updated > 0
    }

}
