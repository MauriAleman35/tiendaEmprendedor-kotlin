package com.example.a1erparcialarqui.presentacion

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.a1erparcialarqui.datos.DetallePedido
import com.example.a1erparcialarqui.datos.Pedido
import com.example.a1erparcialarqui.datos.Product
import com.example.a1erparcialarqui.negocio.NDetallePedido
import com.example.a1erparcialarqui.negocio.NPedido
import com.example.a1erparcialarqui.negocio.NProduct
import com.example.a1erparcialarqui.response.Result
import kotlinx.coroutines.launch
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import com.example.a1erparcialarqui.presentacion.navigation.Routes

class PPedido(context: Context) {

    private val nPedido = NPedido(context)
    private val nDetalle = NDetallePedido(context)
    private val nProduct = NProduct(context)



    suspend fun listaPedidos(): Result<List<Pedido>> =
        nPedido.ListaPedidos()

    suspend fun crearPedidoVendido(p: Pedido, items: List<DetallePedido>): Result<Long> =
        nPedido.crearPedidoVendido(p, items)

    suspend fun actualizarEstado(id: Long, nuevo: String): Result<Unit> =
        nPedido.actualizarEstado(id, nuevo)

    suspend fun eliminarPedido(id: Long): Result<Unit> =
        nPedido.eliminarPedido(id)


    suspend fun listaDetalles(pedidoId: Long): Result<List<DetallePedido>> =
        nDetalle.listaDetalles(pedidoId)

    suspend fun listaProductos(search: String? = null): Result<List<Product>> =
        nProduct.listaProductos(search)
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderListScreen(
    pPedido: PPedido,
    nav: NavController,
    onMenuClick: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var pedidos by remember { mutableStateOf<List<Pedido>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    // --- NUEVO: estado de tab & filtro ---
    val estados = listOf("Vendido", "Cancelado")
    var selectedTab by remember { mutableStateOf(0) }
    val estadoFiltro = estados[selectedTab]

    // --- NUEVO: cache de productos para mostrar nombre rápidamente ---
    var productos by remember { mutableStateOf<List<Product>>(emptyList()) }
    val productName: (Long) -> String = { id ->
        productos.firstOrNull { it.id == id }?.name ?: "Producto #$id"
    }

    fun loadPedidos() {
        loading = true; error = null
        scope.launch {
            when (val r = pPedido.listaPedidos()) {
                is Result.Success -> pedidos = r.data
                is Result.Error   -> error = r.message
            }
            loading = false
        }
    }

    // cargar pedidos + productos para mapear nombres
    LaunchedEffect(Unit) {
        loadPedidos()
        when (val pr = pPedido.listaProductos()) {
            is Result.Success -> productos = pr.data
            is Result.Error   -> { /* no bloquea, igual mostramos IDs si falla */ }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Pedidos") },
                navigationIcon = {
                    IconButton(onClick = onMenuClick) {
                        Icon(Icons.Default.Menu, contentDescription = "menu")
                    }
                },
                actions = {
                    TextButton(onClick = { nav.navigate("pedido_form") }) {
                        Text("Registrar")
                    }
                }
            )
        }
    ) { padding ->

        Column(Modifier.padding(padding).fillMaxSize()) {

            // --- NUEVO: TabRow de filtros ---
            TabRow(selectedTabIndex = selectedTab) {
                estados.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }

            if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp)) }

            // Filtrar por estado seleccionado
            val pedidosFiltrados = remember(pedidos, estadoFiltro) {
                pedidos.filter { it.estado == estadoFiltro }
            }

            LazyColumn(Modifier.fillMaxSize()) {
                items(pedidosFiltrados, key = { it.id ?: 0L }) { p ->
                    PedidoCardResumen(
                        pedido = p,
                        pPedido = pPedido,
                        productName = productName,
                        onCambiarEstado = { nuevo ->
                            scope.launch {
                                if (p.id != null) {
                                    when (pPedido.actualizarEstado(p.id, nuevo)) {
                                        is Result.Success -> loadPedidos()
                                        is Result.Error   -> error = "Error al cambiar estado"
                                    }
                                }
                            }
                        },
                        onEditar = { nav.navigate("pedido_form/${p.id ?: -1}") },
                        onEliminar = {
                            scope.launch {
                                val id = p.id ?: return@launch
                                when (pPedido.eliminarPedido(id)) {
                                    is Result.Success -> loadPedidos()
                                    is Result.Error   -> error = "Error al eliminar pedido"
                                }
                            }
                        }
                    )
                    Divider()
                }
            }
        }
    }
}
@Composable
private fun PedidoCardResumen(
    pedido: Pedido,
    pPedido: PPedido,
    productName: (Long) -> String,
    onCambiarEstado: (String) -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var detalles by remember { mutableStateOf<List<DetallePedido>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }

    // cargar detalles del pedido
    LaunchedEffect(pedido.id) {
        val id = pedido.id ?: return@LaunchedEffect
        loading = true
        when (val r = pPedido.listaDetalles(id)) {
            is Result.Success -> detalles = r.data
            is Result.Error   -> detalles = emptyList()
        }
        loading = false
    }

    // preparar resumen visual
    val itemsCount = detalles.size
    val first = detalles.firstOrNull()
    val lineResumen = if (first != null) {
        val nombre = productName(first.productoId)
        val cant = first.cantidad
        val subtotal = first.cantidad * first.precioUnitario
        val extra = if (itemsCount > 1) "  ( +${itemsCount - 1} ítem${if (itemsCount > 2) "s" else ""} )" else ""
        "${cant}× $nombre$extra"
    } else {
        "Sin items"
    }

    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        // Título: línea resumen
        Text(lineResumen, style = MaterialTheme.typography.titleMedium)

        // Subtítulo: total y estado
        Text("Total: Bs ${"%.2f".format(pedido.total)}")
        Text("Estado: ${pedido.estado}")

        Spacer(Modifier.height(8.dp))

        // Acciones (solo 2 estados: Vendido / Cancelado)
        var expanded by remember { mutableStateOf(false) }
        val estados = listOf("Vendido", "Cancelado")

        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = { expanded = true }) { Text("Cambiar") }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                estados.forEach { e ->
                    DropdownMenuItem(
                        text = { Text(e) },
                        onClick = { expanded = false; onCambiarEstado(e) }
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))



        if (loading) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderFormScreen(
    pPedido: PPedido,
    nav: NavController
) {
    val scope = rememberCoroutineScope()
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var selectedProductName by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("") }
    var precioUnitario by remember { mutableStateOf("") }
    var productos by remember { mutableStateOf<List<Product>>(emptyList()) }
    var expanded by remember { mutableStateOf(false) }
    var guardando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    // Cargar productos
    LaunchedEffect(Unit) {
        when (val result = pPedido.listaProductos()) {
            is Result.Success -> productos = result.data
            is Result.Error -> error = result.message
        }
    }

    // Calcular total automáticamente
    val total = remember(cantidad, precioUnitario) {
        val cant = cantidad.toIntOrNull() ?: 0
        val precio = precioUnitario.toDoubleOrNull() ?: 0.0
        cant * precio
    }

    fun guardarPedido() {
        if (selectedProduct == null || cantidad.isBlank() || precioUnitario.isBlank()) {
            error = "Complete todos los campos"
            return
        }

        guardando = true; error = null
        scope.launch {
            val pedido = Pedido(
                id = null,
                total = total,
                estado = "Vendido" // <-- directo vendido
            )
            val detalle = DetallePedido(
                id = null,
                pedidoId = -1,
                productoId = selectedProduct!!.id ?: 0L,
                cantidad = cantidad.toIntOrNull() ?: 0,
                precioUnitario = precioUnitario.toDoubleOrNull() ?: 0.0
            )

            when (val result = pPedido.crearPedidoVendido(pedido, listOf(detalle))) {
                is Result.Success -> {
                    // Ir a la lista de pedidos
                    nav.navigate(Routes.PEDIDOS) {
                        popUpTo(Routes.PEDIDOS) { inclusive = true }
                        launchSingleTop = true
                    }
                }
                is Result.Error -> error = result.message
            }
            guardando = false
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Registrar Pedido") },
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Selector de producto
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = selectedProductName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Producto") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    productos.forEach { producto ->
                        DropdownMenuItem(
                            text = { Text("${producto.name} - Bs ${"%.2f".format(producto.price)}") },
                            onClick = {
                                selectedProduct = producto
                                selectedProductName = producto.name
                                precioUnitario = producto.price.toString()
                                expanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = cantidad,
                onValueChange = { cantidad = it },
                label = { Text("Cantidad") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            OutlinedTextField(
                value = precioUnitario,
                onValueChange = { precioUnitario = it },
                label = { Text("Precio Unitario") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            if (total > 0) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Text(
                        "Total: Bs ${"%.2f".format(total)}",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
            }

            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Button(
                onClick = ::guardarPedido,
                enabled = !guardando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (guardando) CircularProgressIndicator(modifier = Modifier.size(16.dp))
                else Text("Agregar Pedido")
            }
        }
    }
}

@Composable
private fun PedidoRow(
    pedido: Pedido,
    onCambiarEstado: (String) -> Unit,
    onVerDetalle: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    // Solo dos estados
    val estados = listOf("Vendido", "Cancelado")

    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        Text("Pedido #${pedido.id ?: "-"}  - Total: Bs ${"%.2f".format(pedido.total)}")
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Estado: ${pedido.estado}", Modifier.weight(1f))
            Button(onClick = { expanded = true }) { Text("Cambiar") }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                estados.forEach { e ->
                    DropdownMenuItem(
                        text = { Text(e) },
                        onClick = { expanded = false; onCambiarEstado(e) }
                    )
                }
            }
        }
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            TextButton(onClick = onEditar) { Text("Editar") }
            TextButton(
                onClick = onEliminar,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) { Text("Eliminar") }
        }
    }
}
