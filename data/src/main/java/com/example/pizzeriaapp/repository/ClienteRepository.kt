package com.example.pizzeriaapp.repository

import com.example.pizzeriaapp.model.ClienteRegistrado

interface ClienteRepository {

    // CREATE
    suspend fun registrarCliente(
        cliente: ClienteRegistrado
    ): String

    // READ
    suspend fun obtenerClientes(): List<ClienteRegistrado>

    // UPDATE
    suspend fun actualizarCliente(
        cliente: ClienteRegistrado
    )

    // DELETE
    suspend fun eliminarCliente(
        id: String
    )
}