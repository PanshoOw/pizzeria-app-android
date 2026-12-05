package com.example.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.pizzeriaapp.model.Cliente
import com.example.pizzeriaapp.model.Pedido
import com.example.pizzeriaapp.repository.RegistroRepository

// =====================================
// ESTADO DEL FORMULARIO DE CLIENTES
// =====================================

data class FormularioCliente(
    val nombre: String = "",
    val contacto: String = "",
    val direccion: String = "",
    val correo: String = "",
    val mensaje: String = ""
)

// =====================================
// ESTADO DEL FORMULARIO DE PEDIDOS
// =====================================

data class FormularioPedido(
    val correo: String = "",
    val cantidad: String = "",
    val mensaje: String = ""
)

// =====================================
// VIEWMODEL DE REGISTROS
// =====================================

class RegistroViewModel(
    private val repository: RegistroRepository
) : ViewModel() {

    // =====================================
    // LISTADO DE CLIENTES
    // =====================================

    private val _clientes = MutableLiveData(
        repository.obtenerClientes()
    )

    val clientes: LiveData<List<Cliente>> = _clientes

    // =====================================
    // HISTORIAL DE PEDIDOS
    // =====================================

    private val _pedidos = MutableLiveData(
        repository.obtenerPedidos()
    )

    val pedidos: LiveData<List<Pedido>> = _pedidos

    // =====================================
    // FORMULARIO DE CLIENTES
    // =====================================

    private val _formularioCliente = MutableLiveData(
        FormularioCliente()
    )

    val formularioCliente: LiveData<FormularioCliente> =
        _formularioCliente

    private val clienteActual: FormularioCliente
        get() = _formularioCliente.value ?: FormularioCliente()

    // =====================================
    // FORMULARIO DE PEDIDOS
    // =====================================

    private val _formularioPedido = MutableLiveData(
        FormularioPedido()
    )

    val formularioPedido: LiveData<FormularioPedido> =
        _formularioPedido

    private val pedidoActual: FormularioPedido
        get() = _formularioPedido.value ?: FormularioPedido()

    // =====================================
    // ACTUALIZACIÓN DE CAMPOS DEL CLIENTE
    // =====================================

    fun actualizarNombre(nombre: String) {

        _formularioCliente.value = clienteActual.copy(
            nombre = nombre
        )
    }

    fun actualizarContacto(contacto: String) {

        _formularioCliente.value = clienteActual.copy(
            contacto = contacto
        )
    }

    fun actualizarDireccion(direccion: String) {

        _formularioCliente.value = clienteActual.copy(
            direccion = direccion
        )
    }

    fun actualizarCorreoCliente(correo: String) {

        _formularioCliente.value = clienteActual.copy(
            correo = correo
        )
    }

    // =====================================
    // ACTUALIZACIÓN DE CAMPOS DEL PEDIDO
    // =====================================

    fun actualizarCorreoPedido(correo: String) {

        _formularioPedido.value = pedidoActual.copy(
            correo = correo
        )
    }

    fun actualizarCantidadPedido(cantidad: String) {

        _formularioPedido.value = pedidoActual.copy(
            cantidad = cantidad
        )
    }

    // =====================================
    // REGISTRO DE CLIENTES
    // =====================================

    fun registrarCliente(): Boolean {

        val formulario = clienteActual

        val cliente = Cliente(
            nombre = formulario.nombre.trim(),
            contacto = formulario.contacto.trim(),
            direccion = formulario.direccion.trim(),
            correo = formulario.correo.trim()
        )

        val resultado = repository.registrarCliente(cliente)

        if (resultado != null) {

            _formularioCliente.value = formulario.copy(
                mensaje = resultado
            )

            return false
        }

        // Limpiar el formulario después de un registro exitoso.
        _formularioCliente.value = FormularioCliente()

        actualizarDatos()

        return true
    }

    // =====================================
    // REGISTRO DE PEDIDOS
    // =====================================

    fun registrarPedido(): Boolean {

        val formulario = pedidoActual

        val correo = formulario.correo.trim()

        val cantidad = formulario.cantidad
            .trim()
            .toIntOrNull()

        if (correo.isBlank()) {

            _formularioPedido.value = formulario.copy(
                mensaje = "Debes ingresar el correo del cliente."
            )

            return false
        }

        if (cantidad == null) {

            _formularioPedido.value = formulario.copy(
                mensaje = "Debes ingresar una cantidad numérica válida."
            )

            return false
        }

        val resultado = repository.registrarPedido(
            correoCliente = correo,
            cantidad = cantidad
        )

        if (resultado != null) {

            _formularioPedido.value = formulario.copy(
                mensaje = resultado
            )

            return false
        }

        // Conservar el correo y limpiar la cantidad.
        _formularioPedido.value = formulario.copy(
            cantidad = "",
            mensaje = ""
        )

        actualizarDatos()

        return true
    }

    // =====================================
    // ACTUALIZACIÓN DE REGISTROS
    // =====================================

    fun actualizarDatos() {

        _clientes.value = repository.obtenerClientes()

        _pedidos.value = repository.obtenerPedidos()
    }
}