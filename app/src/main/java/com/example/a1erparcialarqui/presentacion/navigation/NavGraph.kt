package com.example.a1erparcialarqui.presentacion.navigation

import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.a1erparcialarqui.presentacion.CategoryFormScreen
import com.example.a1erparcialarqui.presentacion.CategoryListScreen
import com.example.a1erparcialarqui.presentacion.PCategory
import com.example.a1erparcialarqui.presentacion.ProductFormScreen
import com.example.a1erparcialarqui.presentacion.ProductListScreen
import com.example.a1erparcialarqui.presentacion.PProduct
import com.example.a1erparcialarqui.presentacion.PInventory
import com.example.a1erparcialarqui.presentacion.InventoryScreen
import com.example.a1erparcialarqui.presentacion.InventoryFormScreen
import com.example.a1erparcialarqui.presentacion.PPedido
import com.example.a1erparcialarqui.presentacion.OrderListScreen
import com.example.a1erparcialarqui.presentacion.OrderFormScreen
import com.example.a1erparcialarqui.presentacion.PReporte
import com.example.a1erparcialarqui.presentacion.ReportScreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavGraph(
    pCategory: PCategory,
    pProduct: PProduct,
    pInventory: PInventory,
    pPedido: PPedido,
    pReporte: PReporte
) {
    val nav = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: Routes.PRODUCTS

    val openDrawer: () -> Unit = { scope.launch { drawerState.open() } }
    val selectRoute: (String) -> Unit = { route ->
        scope.launch {
            drawerState.close()
            nav.navigate(route) {
                popUpTo(Routes.PRODUCTS)
                launchSingleTop = true
            }
        }
    }

    AppDrawerHost(
        currentRoute = currentRoute,
        drawerState = drawerState,
        onRouteSelected = selectRoute
    ) {
        NavHost(navController = nav, startDestination = Routes.PRODUCTS) {
            composable(Routes.REPORTS) {
                ReportScreen(
                    pReporte = pReporte,
                    nav = nav,
                    onMenuClick = openDrawer
                )
            }
            // ======= PEDIDOS =======
            composable(Routes.PEDIDOS) {
                OrderListScreen(
                    pPedido = pPedido,
                    nav = nav,
                    onMenuClick = openDrawer
                )
            }
            composable(Routes.PEDIDO_FORM) {
                OrderFormScreen(
                    pPedido = pPedido,
                    nav = nav
                )
            }

            // ======= INVENTARIO =======
            composable(Routes.INVENTORY) {
                val inventoryToEdit = remember { mutableStateOf<com.example.a1erparcialarqui.datos.Inventory?>(null) }
                val showForm = remember { mutableStateOf(false) }
                val reloadTrigger = remember { mutableStateOf(0) }

                InventoryScreen(
                    pInventory = pInventory,
                    onMenuClick = openDrawer,
                    onAdd = { showForm.value = true; inventoryToEdit.value = null },
                    onEdit = { inv -> showForm.value = true; inventoryToEdit.value = inv },
                    onDelete = { inv ->
                        scope.launch {
                            pInventory.eliminarInventario(inv.id ?: return@launch)
                            reloadTrigger.value++
                        }
                    }
                )

                if (showForm.value) {
                    InventoryFormScreen(
                        pInventory = pInventory,
                        inventoryToEdit = inventoryToEdit.value,
                        onSaved = {
                            showForm.value = false
                            reloadTrigger.value++
                        },
                        onCancel = { showForm.value = false }
                    )
                }
            }

            // ======= PRODUCTOS =======
            composable(Routes.PRODUCTS) {
                val productToEdit = remember { mutableStateOf<com.example.a1erparcialarqui.datos.Product?>(null) }
                val showForm = remember { mutableStateOf(false) }
                val reloadTrigger = remember { mutableStateOf(0) }

                fun openForm(product: com.example.a1erparcialarqui.datos.Product? = null) {
                    productToEdit.value = product
                    showForm.value = true
                }

                ProductListScreen(
                    pProduct = pProduct,
                    onMenuClick = openDrawer,
                    onAdd = { openForm(null) }
                )

                if (showForm.value) {
                    ProductFormScreen(
                        pProduct = pProduct,
                        productToEdit = productToEdit.value,
                        onSaved = {
                            showForm.value = false
                            reloadTrigger.value++
                        },
                        onCancel = {
                            showForm.value = false
                        },
                        reload = {}
                    )
                }
            }

            // ======= FORM PRODUCTO =======
            composable(Routes.PRODUCT_FORM) {
                ProductFormScreen(
                    pProduct = pProduct,
                    onSaved = { nav.popBackStack() },
                    onCancel = { nav.popBackStack() },
                    reload = {}
                )
            }

            // ======= CATEGORÍAS =======
            composable(Routes.CATEGORIES) {
                val categoryToEdit = remember { mutableStateOf<com.example.a1erparcialarqui.datos.category?>(null) }
                val showForm = remember { mutableStateOf(false) }
                val reloadTrigger = remember { mutableStateOf(0) }

                val reload: () -> Unit = { reloadTrigger.value++ }

                CategoryListScreen(
                    pCategory = pCategory,
                    onMenuClick = openDrawer,
                    onAdd = {
                        categoryToEdit.value = null
                        showForm.value = true
                    },
                    onEdit = { cat ->
                        categoryToEdit.value = cat
                        showForm.value = true
                    }
                )

                if (showForm.value) {
                    CategoryFormScreen(
                        pCategory = pCategory,
                        categoryToEdit = categoryToEdit.value,
                        onSaved = {
                            showForm.value = false
                        },
                        onCancel = {
                            showForm.value = false
                        },
                        reload = reload
                    )
                }
            }
        }
    }
}
