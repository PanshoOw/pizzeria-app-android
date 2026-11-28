package com.example.pizzeriaapp.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

import com.example.pizzeriaapp.data.RegistroPizzeria
import com.example.pizzeriaapp.data.ResumenPizzeria
import com.example.pizzeriaapp.data.ProductoDisponible
import com.example.pizzeriaapp.model.Cliente
import com.example.pizzeriaapp.model.Pedido

// =====================================
// VIEWMODEL PRINCIPAL DE LA PIZZERÍA
// =====================================

class PizzeriaViewModel : ViewModel() {

    // Registro de clientes y pedidos
    private val registroPizzeria = RegistroPizzeria()

    // Estado interno del resumen
    private val _resumen = MutableLiveData(
        registroPizzeria.obtenerResumen()
    )

    // Estado observable desde la interfaz
    val resumen: LiveData<ResumenPizzeria> = _resumen

    // =====================================
    // REGISTRAR CLIENTES
    // =====================================

    fun registrarCliente(
        nombre: String,
        contacto: String,
        direccion: String,
        correo: String
    ): String? {

        val cliente = Cliente(
            nombre = nombre.trim(),
            contacto = contacto.trim(),
            direccion = direccion.trim(),
            correo = correo.trim()
        )

        val resultado = registroPizzeria.registrarCliente(cliente)

        if (resultado == null) {
            actualizarResumen()
        }

        return resultado
    }

    // =====================================
    // REGISTRAR PEDIDO DESDE LA INTERFAZ
    // =====================================

    fun registrarPedido(
        correoCliente: String,
        cantidad: Int
    ): String? {

        val resultado = registroPizzeria.registrarPedido(
            correoCliente = correoCliente,
            cantidad = cantidad
        )

        if (resultado == null) {
            actualizarResumen()
        }

        return resultado
    }

    // =====================================
    // CARGA ASÍNCRONA DE DATOS
    // =====================================

    suspend fun cargarDatos() {

        // Simular la latencia de una fuente de datos.
        delay(1000.milliseconds)

        // Recuperar la información actualizada.
        actualizarResumen()
    }

    // =====================================
    // ACTUALIZAR RESUMEN
    // =====================================

    private fun actualizarResumen() {

        _resumen.value = registroPizzeria.obtenerResumen()

        _productos.value = registroPizzeria.obtenerProductos()

        _clientes.value = registroPizzeria.obtenerClientes()

        _pedidos.value = registroPizzeria.obtenerPedidos()
    }

    // =====================================
    // ESTADO DEL CATÁLOGO DE PRODUCTOS
    // =====================================

    private val _productos = MutableLiveData(
        registroPizzeria.obtenerProductos()
    )

    val productos: LiveData<List<ProductoDisponible>> = _productos

    // =====================================
    // ESTADO DEL LISTADO DE CLIENTES
    // =====================================

    private val _clientes = MutableLiveData(
        registroPizzeria.obtenerClientes()
    )

    val clientes: LiveData<List<Cliente>> = _clientes

    // =====================================
    // ESTADO DEL HISTORIAL DE PEDIDOS
    // =====================================

    private val _pedidos = MutableLiveData(
        registroPizzeria.obtenerPedidos()
    )

    val pedidos: LiveData<List<Pedido>> = _pedidos
}