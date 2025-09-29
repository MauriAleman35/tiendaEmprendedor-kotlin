package com.example.a1erparcialarqui.presentacion

import android.content.Context
import androidx.compose.foundation.background
import com.example.a1erparcialarqui.datos.Inventory
import com.example.a1erparcialarqui.datos.Product
import com.example.a1erparcialarqui.negocio.NInventory
import com.example.a1erparcialarqui.negocio.NCategory
import com.example.a1erparcialarqui.negocio.NProduct
import com.example.a1erparcialarqui.response.Result
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.a1erparcialarqui.datos.category
import kotlinx.coroutines.launch

class PInventory(context: Context) {
    private val service = NInventory(context)
    private val categoryService = NCategory(context)
    private val productService = NProduct(context)

    suspend fun listaInventario(): Result<List<Inventory>> =
        withContext(Dispatchers.IO) { service.listasInventarios() }

    suspend fun crearInventario(inv: Inventory): Result<Long> =
        withContext(Dispatchers.IO) { service.crearInventario(inv) }

    suspend fun actualizarInventario(inv: Inventory): Result<Int> =
        withContext(Dispatchers.IO) { service.actualizarInventario(inv) }

    suspend fun eliminarInventario(id: Long): Result<Int> =
        withContext(Dispatchers.IO) { service.eliminarInventario(id) }

    suspend fun buscarInventarioPorId(id: Long): Result<Inventory> =
        withContext(Dispatchers.IO) { service.buscarInventarioPorId(id) }

    suspend fun buscarProductosPorCategoria(categoryId: Long): Result<List<Product>> =
        withContext(Dispatchers.IO) { service.buscarProductosPorCategoria(categoryId) }

    suspend fun listaCategorias(): Result<List<category>> =
        withContext(Dispatchers.IO) { categoryService.listaCategorias() }

    suspend fun listaProductos(): Result<List<Product>> =
        withContext(Dispatchers.IO) { productService.listaProductos() }
}




@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    pInventory: PInventory,
    onMenuClick: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (Inventory) -> Unit,
    onDelete: (Inventory) -> Unit
) {
    val scope = rememberCoroutineScope()
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<Long?>(null) }
    var categories by remember { mutableStateOf<List<com.example.a1erparcialarqui.datos.category>>(emptyList()) }
    var products by remember { mutableStateOf<List<Product>>(emptyList()) }
    var items by remember { mutableStateOf<List<Triple<Product, com.example.a1erparcialarqui.datos.category?, Inventory>>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var reloadTrigger by remember { mutableStateOf(0) }

    // Cargar categorías y datos del inventario
    LaunchedEffect(reloadTrigger, selectedCategory) {
        loading = true
        error = null

        try {

            val catRes = pInventory.listaCategorias()
            categories = if (catRes is Result.Success) catRes.data else emptyList()


            val prodRes = if (selectedCategory != null) {
                pInventory.buscarProductosPorCategoria(selectedCategory!!)
            } else {
                pInventory.listaProductos()
            }
            products = if (prodRes is Result.Success) prodRes.data else emptyList()


            val invRes = pInventory.listaInventario()
            val invList = if (invRes is Result.Success) invRes.data else emptyList()


            items = invList.mapNotNull { inv ->
                val prod = products.find { it.id == inv.productId }
                val cat = categories.find { it.id == prod?.categoryId }
                if (prod != null) {
                    Triple(prod, cat, inv)
                } else null
            }
        } catch (e: Exception) {
            error = "Error al cargar los datos: ${e.message}"
        } finally {
            loading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inventario") },
                navigationIcon = { // <--- Este bloque es clave
                    IconButton(onClick = onMenuClick) {
                        Icon(Icons.Default.Menu, contentDescription = "Menú")
                    }
                },
                actions = {
                    IconButton(onClick = onAdd) {
                        Icon(Icons.Default.Add, contentDescription = "Agregar inventario")
                    }
                }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Search for products") },
                modifier = Modifier.fillMaxWidth().padding(8.dp)
            )
            CategoryFilterDropdown(categories, selectedCategory) {
                selectedCategory = it
                reloadTrigger++
            }
            Spacer(Modifier.height(8.dp))
            if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            error?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )
            }
            LazyColumn(Modifier.fillMaxSize()) {
                items(
                    items.filter { it.first.name.contains(search, ignoreCase = true) },
                    key = { it.third.id ?: 0L }
                ) { (product, category, inventory) ->
                    InventoryListItem(
                        product = product,
                        inventory = inventory,
                        category = category?.name ?: "",
                        onEdit = { onEdit(inventory) },
                        onDelete = { onDelete(inventory) }
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryFilterDropdown(
    categories: List<com.example.a1erparcialarqui.datos.category>,
    selectedCategory: Long?,
    onCategorySelected: (Long?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text(if (selectedCategory == null) "All categories" else categories.find { it.id == selectedCategory }?.name ?: "")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(text = { Text("All categories") }, onClick = { onCategorySelected(null); expanded = false })
            categories.forEach { cat ->
                DropdownMenuItem(text = { Text(cat.name) }, onClick = { onCategorySelected(cat.id); expanded = false })
            }
        }
    }
}

@Composable
fun InventoryListItem(
    product: Product,
    inventory: Inventory,
    category: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            // Icono placeholder
            Box(
                Modifier
                    .size(48.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), shape = MaterialTheme.shapes.medium),
                contentAlignment = Alignment.Center
            ) {
                Text(product.name.take(1), style = MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(product.name, style = MaterialTheme.typography.titleMedium)
                Text(category, style = MaterialTheme.typography.bodySmall)
                val stockColor = if (inventory.quantity < 10) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                Text(
                    "${inventory.quantity} in stock",
                    color = stockColor,
                    style = MaterialTheme.typography.bodyMedium
                )
                if (inventory.quantity < 10) Text("Low stock", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Row {
                IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Editar") }
                IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Eliminar") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryFormScreen(
    pInventory: PInventory,
    inventoryToEdit: Inventory? = null,
    onSaved: () -> Unit,
    onCancel: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var quantity by remember { mutableStateOf(inventoryToEdit?.quantity?.toString() ?: "") }
    var location by remember { mutableStateOf(inventoryToEdit?.location ?: "") }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    var products by remember { mutableStateOf<List<Product>>(emptyList()) }
    var productsLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        productsLoading = true
        val res = pInventory.listaProductos()
        products = if (res is Result.Success) res.data else emptyList()
        productsLoading = false
        if (inventoryToEdit != null) {
            selectedProduct = products.find { it.id == inventoryToEdit.productId }
        }
    }

    fun save() {
        saving = true
        scope.launch {
            val inv = Inventory(
                id = inventoryToEdit?.id,
                productId = selectedProduct?.id ?: 0L,
                quantity = quantity.toIntOrNull() ?: 0,
                location = location
            )
            val res = if (inventoryToEdit == null) {
                pInventory.crearInventario(inv)
            } else {
                pInventory.actualizarInventario(inv)
            }
            when (res) {
                is Result.Success -> onSaved()
                is Result.Error -> error = res.message
            }
            saving = false
        }
    }

    Scaffold(topBar = { TopAppBar(title = { Text(if (inventoryToEdit == null) "Agregar Inventario" else "Editar Inventario") }) }) { padding ->
        Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
            Card(modifier = Modifier.widthIn(max = 400.dp).padding(16.dp), elevation = CardDefaults.cardElevation(8.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Producto", style = MaterialTheme.typography.labelMedium)
                    if (productsLoading) {
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                    } else {
                        var expanded by remember { mutableStateOf(false) }
                        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                            Text(selectedProduct?.name ?: "Selecciona un producto")
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            products.forEach { prod ->
                                DropdownMenuItem(text = { Text(prod.name) }, onClick = {
                                    selectedProduct = prod
                                    expanded = false
                                })
                            }
                        }
                    }
                    OutlinedTextField(
                        value = quantity,
                        onValueChange = { quantity = it },
                        label = { Text("Cantidad") },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                    )
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("Ubicación") },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                    )
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp)) }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Button(onClick = ::save, enabled = !saving && selectedProduct != null) { Text("Guardar") }
                        Spacer(Modifier.width(8.dp))
                        OutlinedButton(onClick = onCancel, enabled = !saving) { Text("Cancelar") }
                    }
                }
            }
        }
    }
}