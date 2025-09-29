package com.example.a1erparcialarqui.datos
import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.example.a1erparcialarqui.datos.bd.StoreContract.ProductTable
import com.example.a1erparcialarqui.datos.bd.StoreDbHelper

data class Product(
    val id: Long? = null,
    val categoryId: Long,
    val name: String,
    val description: String? = null,
    val price: Double
)



class DProduct(context: Context) {
    private val dbHelper = StoreDbHelper(context)
    private val db: SQLiteDatabase = dbHelper.writableDatabase

    fun crearProducto(product: Product): Long {
        val values = ContentValues().apply {
            put(ProductTable.COL_CATEGORY_ID, product.categoryId)
            put(ProductTable.COL_NAME, product.name)
            put(ProductTable.COL_DESC, product.description)
            put(ProductTable.COL_PRICE, product.price)
        }
        return db.insert(ProductTable.TABLE, null, values)
    }

    fun actualizarProducto(product: Product): Int {
        val values = ContentValues().apply {
            put(ProductTable.COL_CATEGORY_ID, product.categoryId)
            put(ProductTable.COL_NAME, product.name)
            put(ProductTable.COL_DESC, product.description)
            put(ProductTable.COL_PRICE, product.price)
        }
        return db.update(
            ProductTable.TABLE,
            values,
            "${ProductTable.COL_ID} = ?",
            arrayOf(product.id.toString())
        )
    }

    fun eliminarProducto(id: Long): Int {
        return db.delete(
            ProductTable.TABLE,
            "${ProductTable.COL_ID} = ?",
            arrayOf(id.toString())
        )
    }



    fun listaProductos(search: String? = null): List<Product> {
        val products = mutableListOf<Product>()
        val selection = if (search.isNullOrBlank()) null else "${ProductTable.COL_NAME} LIKE ?"
        val selectionArgs = if (search.isNullOrBlank()) null else arrayOf("%$search%")

        val cursor = db.query(
            ProductTable.TABLE,
            null,
            selection,
            selectionArgs,
            null,
            null,
            "${ProductTable.COL_NAME} ASC"
        )

        while (cursor.moveToNext()) {
            products.add(
                Product(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(ProductTable.COL_ID)),
                    categoryId = cursor.getLong(cursor.getColumnIndexOrThrow(ProductTable.COL_CATEGORY_ID)),
                    name = cursor.getString(cursor.getColumnIndexOrThrow(ProductTable.COL_NAME)),
                    description = cursor.getString(cursor.getColumnIndexOrThrow(ProductTable.COL_DESC)),
                    price = cursor.getDouble(cursor.getColumnIndexOrThrow(ProductTable.COL_PRICE))
                )
            )
        }
        cursor.close()
        return products
    }
}
