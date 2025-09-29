package com.example.a1erparcialarqui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.a1erparcialarqui.datos.bd.StoreDbHelper
import com.example.a1erparcialarqui.presentacion.PInventory
import com.example.a1erparcialarqui.presentacion.navigation.AppNavGraph

class MainActivity : ComponentActivity() {

    private lateinit var container: AppContainer


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        container = AppContainer(applicationContext)

        setContent {
            MaterialTheme {
                Surface {
                    AppNavGraph(
                        pCategory = container.pCategory,
                        pProduct = container.pProduct,
                        pInventory = container.pInventory,
                        pPedido = container.pPedido,
                        pReporte = container.pReporte
                    )
                }
            }
        }
    }
}
