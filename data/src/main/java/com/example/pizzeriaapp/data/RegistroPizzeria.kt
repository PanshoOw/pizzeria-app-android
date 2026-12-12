package com.example.pizzeriaapp.data

import com.example.pizzeriaapp.logic.CatalogoPizzeria
import com.example.pizzeriaapp.logic.InventarioPizzeria
import com.example.pizzeriaapp.model.Cliente
import com.example.pizzeriaapp.model.Pedido
import com.example.pizzeriaapp.utils.validarCantidad
import com.example.pizzeriaapp.utils.validarContacto
import com.example.pizzeriaapp.utils.validarCorreo
import com.example.pizzeriaapp.utils.validarNombreCliente

// =====================================
// RESUMEN DE LA PIZZERÍA
// =====================================

data class ResumenPizzeria(
    val totalClientes: Int,
    val totalPedidos: Int,
    val ultimoCliente: String
)

// =====================================
// INFORMACIÓN DE PRODUCTOS DISPONIBLES
// =====================================

data class ProductoDisponible(
    val nombre: String,
    val precio: Int,
    val unidadesDisponibles: Int
)

// =====================================
// REGISTRO DE CLIENTES Y PEDIDOS
// =====================================

class RegistroPizzeria {

    private val clientes = mutableListOf<Cliente>()
    private val pedidos = mutableListOf<Pedido>()

    private val inventario = InventarioPizzeria()

    // =====================================
    // REGISTRO DE CLIENTES
    // =====================================

    fun registrarCliente(cliente: Cliente): String? {

        validarNombreCliente(cliente.nombre)?.let {
            return it
        }

        validarContacto(cliente.contacto)?.let {
            return it
        }

        validarCorreo(cliente.correo)?.let {
            return it
        }

        if (cliente.direccion.isBlank()) {
            return "La dirección del cliente es obligatoria."
        }

        val correoDuplicado = clientes.any {
            it.correo.trim().equals(
                cliente.correo.trim(),
                ignoreCase = true
            )
        }

        if (correoDuplicado) {
            return "El correo electrónico ya se encuentra registrado."
        }

        if (clientes.any { it == cliente }) {
            return "El cliente ya se encuentra registrado."
        }

        clientes.add(cliente)

        return null
    }

    // =====================================
    // CREACIÓN DE PEDIDOS
    // =====================================

    fun registrarPedido(
        correoCliente: String,
        cantidad: Int
    ): String? {

        validarCantidad(cantidad)?.let {
            return it
        }

        if (cantidad > 10) {
            return "Se permiten como máximo 10 pizzas por pedido."
        }

        val cliente = clientes.firstOrNull {
            it.correo.equals(
                correoCliente.trim(),
                ignoreCase = true
            )
        } ?: return "No existe un cliente registrado con ese correo."

        // Obtener el producto desde el catálogo.
        val pizza = CatalogoPizzeria.crearPizza()

        val siguienteId = (pedidos.maxOfOrNull { it.id } ?: 0) + 1

        val pedido = Pedido(
            id = siguienteId,
            cliente = cliente,
            productos = List(cantidad) { pizza }
        )

        return registrarPedido(pedido)
    }

    // =====================================
    // REGISTRO DE PEDIDOS
    // =====================================

    fun registrarPedido(pedido: Pedido): String? {

        validarCantidad(pedido.cantidadPizzas)?.let {
            return it
        }

        if (clientes.none { it == pedido.cliente }) {
            return "El cliente del pedido no está registrado."
        }

        if (pedidos.any { it.id == pedido.id }) {
            return "Ya existe un pedido con ese identificador."
        }

        // Delegar el procesamiento al inventario.
        val resultadoInventario = inventario.procesarPedido(pedido)

        if (pedido.estado != "En preparación") {
            return resultadoInventario
        }

        pedidos.add(pedido)

        return null
    }

    // =====================================
    // CONSULTA DEL RESUMEN
    // =====================================

    fun obtenerResumen(): ResumenPizzeria {

        return ResumenPizzeria(
            totalClientes = clientes.size,
            totalPedidos = pedidos.size,
            ultimoCliente = clientes.lastOrNull()?.nombre
                ?: "Sin clientes registrados"
        )
    }

    // =====================================
    // CONSULTA DE REGISTROS
    // =====================================

    fun obtenerClientes(): List<Cliente> {
        return clientes.toList()
    }

    fun obtenerPedidos(): List<Pedido> {
        return pedidos.toList()
    }

    // =====================================
    // CONSULTA DE PRODUCTOS DISPONIBLES
    // =====================================

    fun obtenerProductos(): List<ProductoDisponible> {

        val pizza = CatalogoPizzeria.crearPizza()

        return listOf(
            ProductoDisponible(
                nombre = pizza.nombre,
                precio = pizza.precio,
                unidadesDisponibles = inventario.unidadesDisponibles(pizza)
            )
        )
    }

    // =====================================
    // ACTUALIZACIÓN DEL ESTADO DE PEDIDOS
    // =====================================

    fun actualizarEstadoPedido(
        id: Int,
        nuevoEstado: String
    ): Boolean {

        val indice = pedidos.indexOfFirst {
            it.id == id
        }

        if (indice == -1) {
            return false
        }

        val pedido = pedidos[indice]

        val transicionValida = when (pedido.estado) {

            "En preparación" ->
                nuevoEstado == "En camino"

            "En camino" ->
                nuevoEstado == "Entregado"

            else -> false
        }

        if (!transicionValida) {
            return false
        }

        val pedidoActualizado = Pedido(
            id = pedido.id,
            cliente = pedido.cliente,
            productos = pedido.productos,
            notas = pedido.notas,
            fecha = pedido.fecha
        )

        pedidoActualizado.cambiarEstado(nuevoEstado)

        pedidos[indice] = pedidoActualizado

        return true
    }
}