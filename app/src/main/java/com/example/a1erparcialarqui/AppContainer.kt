package com.example.a1erparcialarqui

import android.content.Context
import com.example.a1erparcialarqui.datos.bd.StoreDbHelper
import com.example.a1erparcialarqui.presentacion.PCategory
import com.example.a1erparcialarqui.presentacion.PProduct
import com.example.a1erparcialarqui.presentacion.PInventory
import com.example.a1erparcialarqui.presentacion.PPedido
import com.example.a1erparcialarqui.presentacion.PReporte

class AppContainer(context: Context) {

    private val db = StoreDbHelper(context).writableDatabase

    val pReporte  = PReporte(context)

    val pCategory = PCategory(context)
    val pProduct = PProduct(context)
    val pInventory = PInventory(context)

    val pPedido   = PPedido(context)
}
