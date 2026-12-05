package com.example.pizzeriaapp.logic

import com.example.pizzeriaapp.model.Pedido
import com.example.pizzeriaapp.model.Producto

class InventarioPizzeria {

    private val existencias = mutableMapOf(
        "Masa" to 10,
        "Salsa de tomate" to 10,
        "Queso" to 20,
        "Pepperoni" to 10
    )

    fun procesarPedido(pedido: Pedido): String {

        return verificarYActualizarInventario(
            pedido,
            existencias
        )
    }

    fun unidadesDisponibles(producto: Producto): Int {

        return producto.ingredientes.minOfOrNull {
                (ingrediente, cantidad) ->

            (existencias[ingrediente] ?: 0) / cantidad

        } ?: 0
    }
}