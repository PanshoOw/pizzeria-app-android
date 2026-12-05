package com.example.pizzeriaapp.repository

import com.example.pizzeriaapp.data.ProductoDisponible

interface ProductosRepository {

    fun obtenerProductos(): List<ProductoDisponible>
}