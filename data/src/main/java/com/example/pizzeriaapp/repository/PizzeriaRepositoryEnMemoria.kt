package com.example.pizzeriaapp.repository

import com.example.pizzeriaapp.data.ProductoDisponible
import com.example.pizzeriaapp.data.RegistroPizzeria
import com.example.pizzeriaapp.data.ResumenPizzeria
import com.example.pizzeriaapp.model.Cliente
import com.example.pizzeriaapp.model.Pedido

class PizzeriaRepositoryEnMemoria(
    private val registroPizzeria: RegistroPizzeria = RegistroPizzeria()
) : ResumenRepository, RegistroRepository, ProductosRepository {

    // =====================================
    // RESUMEN DE LA PIZZERÍA
    // =====================================

    override fun obtenerResumen(): ResumenPizzeria {

        return registroPizzeria.obtenerResumen()
    }

    // =====================================
    // REGISTRO DE CLIENTES
    // =====================================

    override fun registrarCliente(cliente: Cliente): String? {

        return registroPizzeria.registrarCliente(cliente)
    }

    // =====================================
    // REGISTRO DE PEDIDOS
    // =====================================

    override fun registrarPedido(
        correoCliente: String,
        cantidad: Int
    ): String? {

        return registroPizzeria.registrarPedido(
            correoCliente,
            cantidad
        )
    }

    // =====================================
    // CONSULTA DE CLIENTES
    // =====================================

    override fun obtenerClientes(): List<Cliente> {

        return registroPizzeria.obtenerClientes()
    }

    // =====================================
    // CONSULTA DE PEDIDOS
    // =====================================

    override fun obtenerPedidos(): List<Pedido> {

        return registroPizzeria.obtenerPedidos()
    }

    // =====================================
    // ACTUALIZAR ESTADO DE PEDIDOS
    // =====================================

    fun actualizarEstadoPedido(
        id: Int,
        nuevoEstado: String
    ): Boolean {

        return registroPizzeria.actualizarEstadoPedido(
            id,
            nuevoEstado
        )
    }

    // =====================================
    // CONSULTA DE PRODUCTOS
    // =====================================

    override fun obtenerProductos(): List<ProductoDisponible> {

        return registroPizzeria.obtenerProductos()
    }
}