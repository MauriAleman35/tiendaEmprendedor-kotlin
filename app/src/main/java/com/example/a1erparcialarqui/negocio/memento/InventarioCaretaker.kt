package com.example.a1erparcialarqui.negocio.memento

/**
 * Caretaker: guarda y navega por la lista de mementos (undo/redo)
 */
class InventarioCaretaker {
    private val history: MutableList<InventarioMemento> = mutableListOf()
    private var currentIndex: Int = -1

    fun save(memento: InventarioMemento) {
        // Si estamos en medio del historial, eliminar todo lo que está adelante
        if (currentIndex < history.size - 1) {
            history.subList(currentIndex + 1, history.size).clear()
        }
        history.add(memento)
        currentIndex = history.size - 1
    }

    fun deshacer(): InventarioMemento? {
        if (currentIndex <= 0) return null
        currentIndex--
        return history[currentIndex]
    }

    fun guardar(memento: InventarioMemento) {
        save(memento)
    }

    fun rehacer(): InventarioMemento? {
        if (currentIndex >= history.size - 1) return null
        currentIndex++
        return history[currentIndex]
    }

}

