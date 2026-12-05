package com.example.pizzeriaapp.repository

import com.example.pizzeriaapp.data.ResumenPizzeria

interface ResumenRepository {

    fun obtenerResumen(): ResumenPizzeria
}