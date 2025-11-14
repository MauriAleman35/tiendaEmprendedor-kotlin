package com.example.a1erparcialarqui.negocio.memento

import com.example.a1erparcialarqui.datos.Inventory

/**
 * Originator: mantiene el estado actual de Inventory y crea/restaura mementos
 */
class InventarioOriginator {
    var state: Inventory? = null

    fun createMemento(): InventarioMemento {
        return InventarioMemento(state ?: throw IllegalStateException("Estado no inicializado"))
    }

    fun restoreMemento(memento: InventarioMemento) {
        state = memento.getState()
    }
}

