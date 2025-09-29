package com.example.a1erparcialarqui.presentacion

import android.content.Context
import com.example.a1erparcialarqui.datos.category
import com.example.a1erparcialarqui.negocio.NCategory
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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
class PCategory(context: Context) {
    private val service = NCategory(context)

    suspend fun listaCategorias(search: String? = null): Result<List<category>> =
        withContext(Dispatchers.IO) { service.listaCategorias(search) }

    suspend fun crearCategoria(name: String): Result<category> =
        withContext(Dispatchers.IO) { service.crearCategoria(name) }

    suspend fun actualizarCategoria(cat: category): Result<category> =
        withContext(Dispatchers.IO) { service.actualizarCategoria(cat) }

    suspend fun eliminarCategoria(id: Long): Result<Unit> =
        withContext(Dispatchers.IO) { service.eliminarCategoria(id) }

    suspend fun buscarPorId(id: Long): Result<category> =
        withContext(Dispatchers.IO) { service.buscarPorId(id) }
}






@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryListScreen(
    pCategory: PCategory,
    onMenuClick: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (category) -> Unit
) {
    val scope = rememberCoroutineScope()
    var items   by remember { mutableStateOf<List<category>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error   by remember { mutableStateOf<String?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var categoryToEdit by remember { mutableStateOf<category?>(null) }
    val reloadTrigger = remember { mutableStateOf(0) }

    fun load() {
        loading = true; error = null
        scope.launch {
            when (val res = pCategory.listaCategorias()) {
                is Result.Success -> items = res.data
                is Result.Error   -> error = res.message
            }
            loading = false
        }
    }

    LaunchedEffect(reloadTrigger.value) { load() }

    fun deleteCategory(id: Long) {
        scope.launch {
            pCategory.eliminarCategoria(id)
            reloadTrigger.value++
        }
    }

    fun openForm(category: category? = null) {
        categoryToEdit = category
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
                title = { Text("Categorías") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { openForm(null) }) {
                Icon(Icons.Default.Add, contentDescription = "Agregar categoría")
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            if (loading) LinearProgressIndicator(Modifier.fillMaxSize())
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp)) }

            LazyColumn(Modifier.fillMaxSize()) {
                items(items, key = { it.id ?: 0L }) { cat ->
                    ListItem(
                        headlineContent = { Text(cat.name) },
                        trailingContent = {
                            Row {
                                IconButton(onClick = { openForm(cat) }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Editar")
                                }
                                IconButton(onClick = { deleteCategory(cat.id ?: return@IconButton) }) {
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
            CategoryFormScreen(
                pCategory = pCategory,
                categoryToEdit = categoryToEdit,
                onSaved = {
                    showForm = false
                    reloadTrigger.value++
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
fun CategoryFormScreen(
    pCategory: PCategory,
    categoryToEdit: category? = null,
    onSaved: () -> Unit,
    onCancel: () -> Unit,
    reload: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var name   by remember { mutableStateOf(categoryToEdit?.name ?: "") }
    var error  by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }

    fun save() {
        saving = true
        scope.launch {
            val res = if (categoryToEdit == null) {
                pCategory.crearCategoria(name.trim())
            } else {
                pCategory.actualizarCategoria(categoryToEdit.copy(name = name.trim()))
            }
            when (res) {
                is Result.Success -> {
                    onSaved()
                    reload()
                }
                is Result.Error   -> error = res.message
            }
            saving = false
        }
    }

    Scaffold(topBar = { TopAppBar(title = { Text(if (categoryToEdit == null) "Nueva categoría" else "Editar categoría") }) }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre") },
                modifier = Modifier.fillMaxWidth()
            )
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp)) }
            Spacer(Modifier.height(16.dp))
            Row {
                Button(onClick = ::save, enabled = !saving) { Text("Guardar") }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(onClick = onCancel, enabled = !saving) { Text("Cancelar") }
            }
        }
    }
}
