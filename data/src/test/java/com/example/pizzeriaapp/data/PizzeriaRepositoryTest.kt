package com.example.pizzeriaapp.data

import com.example.pizzeriaapp.model.Cliente
import com.example.pizzeriaapp.repository.PizzeriaRepositoryEnMemoria
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class PizzeriaRepositoryTest {

    private lateinit var repository: PizzeriaRepositoryEnMemoria

    // Crear una fuente de datos independiente para cada prueba.
    @Before
    fun configurar() {

        repository = PizzeriaRepositoryEnMemoria()
    }

    private fun crearCliente(): Cliente {

        return Cliente(
            nombre = "Juan Pérez",
            contacto = "912345678",
            direccion = "Dirección de prueba",
            correo = "juan@example.com"
        )
    }

    // =====================================
    // PRUEBAS DE CLIENTES
    // =====================================

    @Test
    fun registrarClienteValido() {

        val resultado = repository.registrarCliente(
            crearCliente()
        )

        assertNull(resultado)
        assertEquals(1, repository.obtenerClientes().size)
        assertEquals(1, repository.obtenerResumen().totalClientes)
    }

    @Test
    fun rechazarCorreoDuplicado() {

        assertNull(repository.registrarCliente(crearCliente()))

        val resultado = repository.registrarCliente(
            crearCliente()
        )

        assertNotNull(resultado)
        assertEquals(1, repository.obtenerClientes().size)
    }

    @Test
    fun rechazarClienteConCorreoInvalido() {

        val cliente = Cliente(
            nombre = "Juan Pérez",
            contacto = "912345678",
            direccion = "Dirección de prueba",
            correo = "correo-invalido"
        )

        val resultado = repository.registrarCliente(cliente)

        assertNotNull(resultado)
        assertEquals(0, repository.obtenerClientes().size)
    }

    // =====================================
    // PRUEBAS DE PEDIDOS
    // =====================================

    @Test
    fun rechazarPedidoDeClienteInexistente() {

        val resultado = repository.registrarPedido(
            correoCliente = "inexistente@example.com",
            cantidad = 2
        )

        assertNotNull(resultado)
        assertEquals(0, repository.obtenerPedidos().size)
        assertEquals(10, obtenerStock())
    }

    @Test
    fun rechazarCantidadInvalida() {

        assertNull(repository.registrarCliente(crearCliente()))

        val resultado = repository.registrarPedido(
            correoCliente = "juan@example.com",
            cantidad = 0
        )

        assertNotNull(resultado)
        assertEquals(0, repository.obtenerPedidos().size)
        assertEquals(10, obtenerStock())
    }

    @Test
    fun registrarPedidoConStockSuficiente() {

        assertNull(repository.registrarCliente(crearCliente()))

        val resultado = repository.registrarPedido(
            correoCliente = "juan@example.com",
            cantidad = 4
        )

        assertNull(resultado)
        assertEquals(1, repository.obtenerPedidos().size)
        assertEquals(6, obtenerStock())
    }

    @Test
    fun rechazarPedidoConStockInsuficiente() {

        assertNull(repository.registrarCliente(crearCliente()))

        assertNull(
            repository.registrarPedido(
                correoCliente = "juan@example.com",
                cantidad = 4
            )
        )

        val resultado = repository.registrarPedido(
            correoCliente = "juan@example.com",
            cantidad = 7
        )

        assertNotNull(resultado)

        // El pedido rechazado no debe modificar los datos.
        assertEquals(1, repository.obtenerPedidos().size)
        assertEquals(6, obtenerStock())
    }

    // =====================================
    // PRUEBAS DE CONSISTENCIA
    // =====================================

    @Test
    fun consultarInventarioInicial() {

        assertEquals(10, obtenerStock())
    }

    @Test
    fun actualizarResumenEInventario() {

        assertNull(repository.registrarCliente(crearCliente()))

        assertNull(
            repository.registrarPedido(
                correoCliente = "juan@example.com",
                cantidad = 4
            )
        )

        assertNull(
            repository.registrarPedido(
                correoCliente = "juan@example.com",
                cantidad = 5
            )
        )

        val resumen = repository.obtenerResumen()

        assertEquals(1, resumen.totalClientes)
        assertEquals(2, resumen.totalPedidos)
        assertEquals("Juan Pérez", resumen.ultimoCliente)
        assertEquals(1, obtenerStock())
    }

    private fun obtenerStock(): Int {

        return repository.obtenerProductos()
            .single()
            .unidadesDisponibles
    }
}