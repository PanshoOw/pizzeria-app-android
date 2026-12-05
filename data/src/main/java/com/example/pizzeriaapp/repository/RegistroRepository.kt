package com.example.pizzeriaapp.repository

import com.example.pizzeriaapp.model.Cliente
import com.example.pizzeriaapp.model.Pedido

interface RegistroRepository {

    fun registrarCliente(cliente: Cliente): String?

    fun registrarPedido(
        correoCliente: String,
        cantidad: Int
    ): String?

    fun obtenerClientes(): List<Cliente>

    fun obtenerPedidos(): List<Pedido>
}