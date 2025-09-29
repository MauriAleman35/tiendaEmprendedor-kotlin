package com.example.a1erparcialarqui.presentacion.navigation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DrawerContent(
    currentRoute: String,
    onRouteSelected: (String) -> Unit
) {
    Column(Modifier.padding(16.dp)) {
        Text("Menú", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))

        listOf(
            Routes.PEDIDOS    to "Pedidos",      // NUEVO
            Routes.INVENTORY  to "Inventario",
            Routes.PRODUCTS   to "Productos",
            Routes.CATEGORIES to "Categorías",
            Routes.REPORTS to "Reportes Ventas"
        ).forEach { (route, label) ->
            Text(
                text = label,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onRouteSelected(route) }
                    .padding(vertical = 8.dp),
                color = if (currentRoute == route)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
