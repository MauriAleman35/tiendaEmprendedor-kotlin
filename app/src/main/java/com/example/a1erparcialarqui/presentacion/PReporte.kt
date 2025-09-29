package com.example.a1erparcialarqui.presentacion

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.a1erparcialarqui.datos.Product
import com.example.a1erparcialarqui.datos.ReporteProducto
import com.example.a1erparcialarqui.datos.ReporteTotales
import com.example.a1erparcialarqui.negocio.NProduct
import com.example.a1erparcialarqui.negocio.NReporte
import com.example.a1erparcialarqui.response.Result
import kotlinx.coroutines.launch

class PReporte(context: Context) {
    private val nReporte = NReporte(context)
    private val nProduct = NProduct(context)

    suspend fun ventasPorProducto(productId: Long) = nReporte.ventasPorProducto(productId)
    suspend fun ventasTotales() = nReporte.ventasTotales()
    suspend fun listarProductos(search: String? = null) = nProduct.listaProductos(search)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    pReporte: PReporte,
    nav: NavController,
    onMenuClick: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var productos by remember { mutableStateOf<List<Product>>(emptyList()) }
    var selected by remember { mutableStateOf<Product?>(null) }
    var expanded by remember { mutableStateOf(false) }

    var repProd by remember { mutableStateOf<ReporteProducto?>(null) }
    var repTotal by remember { mutableStateOf<ReporteTotales?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        when (val r = pReporte.listarProductos()) {
            is Result.Success -> productos = r.data
            is Result.Error   -> error = r.message
        }
        // carga inicial de totales
        when (val t = pReporte.ventasTotales()) {
            is Result.Success -> repTotal = t.data
            is Result.Error   -> error = t.message
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Reportes") },
                navigationIcon = {
                    IconButton(onClick = onMenuClick) { Icon(Icons.Default.Menu, contentDescription = "menu") }
                }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {

            // ====== Ventas por producto ======
            Card {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Ventas por producto", style = MaterialTheme.typography.titleMedium)

                    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                        OutlinedTextField(
                            value = selected?.name ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Producto") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            productos.forEach { p ->
                                DropdownMenuItem(
                                    text = { Text(p.name) },
                                    onClick = { selected = p; expanded = false }
                                )
                            }
                        }
                    }

                    Button(
                        enabled = selected != null && !loading,
                        onClick = {
                            val id = selected?.id ?: return@Button
                            loading = true; error = null
                            scope.launch {
                                when (val r = pReporte.ventasPorProducto(id)) {
                                    is Result.Success -> repProd = r.data
                                    is Result.Error   -> { repProd = null; error = r.message }
                                }
                                loading = false
                            }
                        }
                    ) { Text("Calcular") }

                    if (repProd != null) {
                        val rp = repProd!!
                        Divider()
                        Text("Producto: ${rp.nombre}")
                        Text("Cantidad vendida: ${rp.cantidadVendida}")
                        Text("Total vendido: Bs ${"%.2f".format(rp.totalBs)}")
                    }
                }
            }

            // ====== Reporte total ======
            Card {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Ventas totales", style = MaterialTheme.typography.titleMedium)
                    if (repTotal != null) {
                        Text("Items vendidos: ${repTotal!!.itemsVendidos}")
                        Text("Pedidos vendidos: ${repTotal!!.pedidosVendidos}")
                        Text("Total vendido: Bs ${"%.2f".format(repTotal!!.totalBs)}")
                    } else {
                        Text("Sin datos.")
                    }
                }
            }

            if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
    }
}
