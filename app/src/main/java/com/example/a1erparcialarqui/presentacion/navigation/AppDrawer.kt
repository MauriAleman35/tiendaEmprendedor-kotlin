package com.example.a1erparcialarqui.presentacion.navigation

import androidx.compose.material3.DrawerState
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.runtime.Composable

/**
 * Host del Drawer. Usa DrawerContent para las opciones.
 * El cierre/navegación se manejan en NavGraph.
 */
@Composable
fun AppDrawerHost(
    currentRoute: String,
    drawerState: DrawerState,
    onRouteSelected: (String) -> Unit,
    content: @Composable () -> Unit
) {
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            DrawerContent(
                currentRoute = currentRoute,
                onRouteSelected = onRouteSelected
            )
        },
        content = content
    )
}
