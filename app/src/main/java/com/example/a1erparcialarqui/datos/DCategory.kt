package com.example.a1erparcialarqui.datos

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.example.a1erparcialarqui.datos.bd.StoreContract
import com.example.a1erparcialarqui.datos.bd.StoreDbHelper


data class category(
    val id: Long? = null,
    val name: String
)


class DCategory(context: Context) {
    private val dbHelper = StoreDbHelper(context)
    private val db = dbHelper.writableDatabase

    fun crearCategoria(category: category): Long {
        val values = ContentValues().apply {
            put(StoreContract.CategoryTable.COL_NAME, category.name)
        }
        return db.insert(StoreContract.CategoryTable.TABLE, null, values)
    }

    fun actualizarCategoria(category: category): Int {
        val values = ContentValues().apply {
            put(StoreContract.CategoryTable.COL_NAME, category.name)
        }
        return db.update(
            StoreContract.CategoryTable.TABLE,
            values,
            "${StoreContract.CategoryTable.COL_ID} = ?",
            arrayOf(category.id.toString())
        )
    }

    fun eliminarCategoria(id: Long): Int {
        return db.delete(
            StoreContract.CategoryTable.TABLE,
            "${StoreContract.CategoryTable.COL_ID} = ?",
            arrayOf(id.toString())
        )
    }

    fun buscarPorId(id: Long): category? {
        val cursor: Cursor = db.query(
            StoreContract.CategoryTable.TABLE,
            null,
            "${StoreContract.CategoryTable.COL_ID} = ?",
            arrayOf(id.toString()),
            null, null, null
        )
        return if (cursor.moveToFirst()) {
            val cat = category(
                id = cursor.getLong(cursor.getColumnIndexOrThrow(StoreContract.CategoryTable.COL_ID)),
                name = cursor.getString(cursor.getColumnIndexOrThrow(StoreContract.CategoryTable.COL_NAME))
            )
            cursor.close()
            cat
        } else {
            cursor.close()
            null
        }
    }

    fun  listaCategorias(search: String? = null): List<category> {
        val categories = mutableListOf<category>()
        val selection = if (!search.isNullOrEmpty()) "${StoreContract.CategoryTable.COL_NAME} LIKE ?" else null
        val selectionArgs = if (!search.isNullOrEmpty()) arrayOf("%$search%") else null
        val cursor: Cursor = db.query(
            StoreContract.CategoryTable.TABLE,
            null,
            selection,
            selectionArgs,
            null, null, null
        )
        while (cursor.moveToNext()) {
            categories.add(
                category(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(StoreContract.CategoryTable.COL_ID)),
                    name = cursor.getString(cursor.getColumnIndexOrThrow(StoreContract.CategoryTable.COL_NAME))
                )
            )
        }
        cursor.close()
        return categories
    }
}