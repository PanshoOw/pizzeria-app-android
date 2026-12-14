package com.example.pizzeriaapp.repository

import com.example.pizzeriaapp.model.PedidoRegistrado
import kotlinx.coroutines.flow.Flow

interface PedidoRepository {

    // CREATE
    suspend fun registrarPedido(
        pedido: PedidoRegistrado
    ): String

    // READ
    suspend fun obtenerPedidos(): List<PedidoRegistrado>

    // READ EN TIEMPO REAL
    fun observarPedidos(): Flow<List<PedidoRegistrado>>

    // UPDATE
    suspend fun actualizarPedido(
        pedido: PedidoRegistrado
    )

    // UPDATE ESTADO
    suspend fun actualizarEstado(
        id: String,
        nuevoEstado: String
    )

    // DELETE
    suspend fun eliminarPedido(
        id: String
    )
}