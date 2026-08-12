package com.example.onlyfarmers.data

import androidx.compose.runtime.mutableStateListOf

data class CartLine(
    val id: String,
    val name: String,
    val nameKi: String,
    val quantityKg: Int,
    val unitPrice: Int,
    val mallUnitPrice: Int,
    val unit: String,
)

object CartStore {
    val items = mutableStateListOf<CartLine>()

    fun add(line: CartLine) {
        val index = items.indexOfFirst { it.id == line.id }
        if (index >= 0) {
            val existing = items[index]
            items[index] = existing.copy(quantityKg = existing.quantityKg + line.quantityKg)
        } else {
            items.add(line)
        }
    }

    fun updateQuantity(id: String, quantityKg: Int) {
        val index = items.indexOfFirst { it.id == id }
        if (index < 0) return
        if (quantityKg <= 0) items.removeAt(index) else items[index] = items[index].copy(quantityKg = quantityKg)
    }

    fun remove(line: CartLine) {
        items.removeAll { it.id == line.id }
    }

    fun clear() {
        items.clear()
    }
}
