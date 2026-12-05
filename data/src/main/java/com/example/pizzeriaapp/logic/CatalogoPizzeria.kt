package com.example.pizzeriaapp.logic

import com.example.pizzeriaapp.model.Producto

object CatalogoPizzeria {

    fun crearPizza(): Producto {

        return Producto(
            nombre = "Pepperoni con bordes de queso",
            precio = 10000,
            ingredientes = mapOf(
                "Masa" to 1,
                "Salsa de tomate" to 1,
                "Queso" to 2,
                "Pepperoni" to 1
            )
        )
    }
}