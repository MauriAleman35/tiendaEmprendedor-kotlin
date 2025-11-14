package com.example.a1erparcialarqui.negocio.memento

import com.example.a1erparcialarqui.datos.Inventory

/**
 * Memento: almacena de forma inmutable el estado de Inventory
 */
class InventarioMemento(state: Inventory) {
    private val storedState: Inventory = state.copy()
    fun getState(): Inventory = storedState.copy()
}