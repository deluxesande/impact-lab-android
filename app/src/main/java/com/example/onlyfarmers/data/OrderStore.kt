package com.example.onlyfarmers.data

import androidx.compose.runtime.mutableStateListOf
import kotlin.math.roundToInt

data class PlacedOrder(
    val id: String,
    val listingId: String,
    val produceType: String,
    val quantityKg: Int,
    val totalPrice: Int,
    val currency: String,
    val status: String,
    val createdAt: String,
)

object OrderStore {
    val orders = mutableStateListOf<PlacedOrder>()

    fun add(order: PlacedOrder) {
        orders.removeAll { it.id == order.id }
        orders.add(0, order)
    }

    fun add(order: ApiOrder, line: CartLine) {
        add(
            PlacedOrder(
                id = order.id,
                listingId = order.listingId,
                produceType = line.name,
                quantityKg = order.quantityKg.roundToInt().coerceAtLeast(1),
                totalPrice = order.totalPrice.roundToInt().coerceAtLeast(0),
                currency = order.currency,
                status = order.status,
                createdAt = order.createdAt,
            ),
        )
    }

    fun add(order: ApiOrder, produceType: String) {
        add(
            PlacedOrder(
                id = order.id,
                listingId = order.listingId,
                produceType = produceType.ifBlank { "Produce" },
                quantityKg = order.quantityKg.roundToInt().coerceAtLeast(1),
                totalPrice = order.totalPrice.roundToInt().coerceAtLeast(0),
                currency = order.currency,
                status = order.status,
                createdAt = order.createdAt,
            ),
        )
    }

    fun updateStatus(id: String, status: String) {
        val index = orders.indexOfFirst { it.id == id }
        if (index >= 0) orders[index] = orders[index].copy(status = status)
    }
}
