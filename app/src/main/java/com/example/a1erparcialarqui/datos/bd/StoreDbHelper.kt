package com.example.a1erparcialarqui.datos.bd

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

private const val DB_NAME = "store.db"
private const val DB_VERSION = 1

class StoreDbHelper(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(StoreContract.CategoryTable.CREATE)
        db.execSQL(StoreContract.ProductTable.CREATE); db.execSQL(StoreContract.ProductTable.CREATE_IDX)
        db.execSQL(StoreContract.InventoryTable.CREATE); db.execSQL(StoreContract.InventoryTable.CREATE_IDX)
        db.execSQL(StoreContract.PedidoTable.CREATE); db.execSQL(StoreContract.PedidoTable.CREATE_IDX)
        db.execSQL(StoreContract.DetallePedidoTable.CREATE)
        db.execSQL(StoreContract.DetallePedidoTable.CREATE_IDX1)
        db.execSQL(StoreContract.DetallePedidoTable.CREATE_IDX2)

    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS ${StoreContract.ProductTable.TABLE}")
        db.execSQL("DROP TABLE IF EXISTS ${StoreContract.CategoryTable.TABLE}")
        onCreate(db)
    }
    fun vaciarBaseDeDatos() {
        val db = this.writableDatabase
        db.execSQL("DELETE FROM ${StoreContract.DetallePedidoTable.TABLE}")
        db.execSQL("DELETE FROM ${StoreContract.PedidoTable.TABLE}")
        db.execSQL("DELETE FROM ${StoreContract.InventoryTable.TABLE}")
        db.execSQL("DELETE FROM ${StoreContract.ProductTable.TABLE}")
        db.execSQL("DELETE FROM ${StoreContract.CategoryTable.TABLE}")
        // Opcional: resetear autoincrement
        db.execSQL("DELETE FROM sqlite_sequence;")
        db.close()
    }
}