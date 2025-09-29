package com.example.a1erparcialarqui.presentacion

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Menu

import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.a1erparcialarqui.datos.Product
import com.example.a1erparcialarqui.datos.category
import com.example.a1erparcialarqui.negocio.NCategory
import com.example.a1erparcialarqui.negocio.NProduct
import com.example.a1erparcialarqui.response.Result
import kotlinx.coroutines.launch

class PProduct(context: Context) {
    val nProduct = NProduct(context)
    val nCategory = NCategory(context)
    suspend fun listaProductos(search: String? = null): Result<List<Product>> =
        nProduct.listaProductos(search)

    suspend fun crearProducto(product: Product): Result<Long> =
        nProduct.crearProducto(product)

    suspend fun actualizarProducto(product: Product): Result<Unit> =
        nProduct.actualizarProducto(product)

    suspend fun eliminarProducto(id: Long): Result<Unit> =
        nProduct.eliminarProducto(id)

    suspend fun listaCategoria(search: String? = null): Result<List<category>> =
        nCategory.listaCategorias(search)
}







@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    pProduct: PProduct,
    onMenuClick: () -> Unit,
    onAdd: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var items   by remember { mutableStateOf<List<Product>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error   by remember { mutableStateOf<String?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var productToEdit by remember { mutableStateOf<Product?>(null) }
    val reloadTrigger = remember { mutableStateOf(0) }

    fun load() {
        loading = true; error = null
        scope.launch {
            when (val res = pProduct.listaProductos()) {
                is Result.Success -> items = res.data
                is Result.Error   -> error = res.message
            }
            loading = false
        }
    }

    LaunchedEffect(reloadTrigger.value) { load() }

    fun deleteProduct(id: Long) {
        scope.launch {
            pProduct.eliminarProducto(id)
            reloadTrigger.value++
        }
    }

    fun openForm(product: Product? = null) {
        productToEdit = product
        showForm = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onMenuClick) {
                        Icon(Icons.Default.Menu, contentDescription = "Menú")
                    }
                },
                title = { Text("Productos") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { openForm(null) }) {
                Icon(Icons.Default.Add, contentDescription = "Agregar producto")
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            if (loading) LinearProgressIndicator(Modifier.fillMaxSize())
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp)) }

            LazyColumn(Modifier.fillMaxSize()) {
                items(items, key = { it.id ?: 0L }) { p ->
                    ListItem(
                        headlineContent   = { Text(p.name) },
                        supportingContent = { Text("Bs ${"%.2f".format(p.price)}") },

                        trailingContent = {
                            Row {
                                IconButton(onClick = { openForm(p) }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Editar")
                                }
                                IconButton(onClick = { deleteProduct(p.id ?: return@IconButton) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                                }
                            }
                        }
                    )
                    Divider()
                }
            }
        }
        if (showForm) {
            ProductFormScreen(
                pProduct = pProduct,
                productToEdit = productToEdit,
                onSaved = {
                    showForm = false
                    reloadTrigger.value++ // Recarga al guardar (crear o editar)
                },
                onCancel = {
                    showForm = false
                },
                reload = {}
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductFormScreen(
    pProduct: PProduct,
    productToEdit: Product? = null,
    onSaved: () -> Unit,
    onCancel: () -> Unit,
    reload: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf(productToEdit?.name ?: "") }
    var description by remember { mutableStateOf(productToEdit?.description ?: "") }
    var price by remember { mutableStateOf(productToEdit?.price?.toString() ?: "") }
    var expanded by remember { mutableStateOf(false) }
    var selectedCategoryName by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<Long?>(productToEdit?.categoryId) }
    val categories = remember { mutableStateListOf<category>() }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        categories.clear()
        categories.addAll(pProduct.listaCategoria().let {
            when (it) {
                is Result.Success -> it.data
                is Result.Error -> emptyList()
            }
        })
        if (productToEdit != null) {
            val cat = categories.find { it.id == productToEdit.categoryId }
            selectedCategoryName = cat?.name ?: ""
        }
    }

    fun save() {
        saving = true
        scope.launch {
            val prod = Product(
                id = productToEdit?.id,
                categoryId = selectedCategoryId ?: 0L,
                name = name.trim(),
                description = description.trim(),
                price = price.toDoubleOrNull() ?: 0.0
            )
            val res = if (productToEdit == null) {
                pProduct.crearProducto(prod)
            } else {
                pProduct.actualizarProducto(prod)
            }
            when (res) {
                is Result.Success -> {
                    onSaved()
                    reload()
                }
                is Result.Error -> error = "Error al guardar"
            }
            saving = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = {
                Text(if (productToEdit == null) "Crear Producto" else "Editar Producto")
            })
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
            Card(
                modifier = Modifier
                    .widthIn(max = 400.dp)
                    .padding(16.dp),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nombre") },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Descripción") },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                    )
                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it },
                        label = { Text("Precio") },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = selectedCategoryName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Categoría") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            categories.forEach { category ->
                                DropdownMenuItem(
                                    text = { Text(category.name) },
                                    onClick = {
                                        selectedCategoryName = category.name
                                        selectedCategoryId = category.id
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp)) }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Button(
                            onClick = ::save,
                            enabled = !saving && selectedCategoryId != null && name.isNotBlank() && price.isNotBlank(),
                        ) {
                            Text("Guardar")
                        }
                        Spacer(Modifier.width(8.dp))
                        OutlinedButton(onClick = onCancel, enabled = !saving) { Text("Cancelar") }
                    }
                }
            }
        }
    }
}
