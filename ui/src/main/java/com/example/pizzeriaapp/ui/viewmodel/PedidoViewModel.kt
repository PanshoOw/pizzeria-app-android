package com.example.pizzeriaapp.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pizzeriaapp.model.ClienteRegistrado
import com.example.pizzeriaapp.model.EstadoPedido
import com.example.pizzeriaapp.model.OpcionesPizza
import com.example.pizzeriaapp.model.PedidoRegistrado
import com.example.pizzeriaapp.repository.ClienteRepository
import com.example.pizzeriaapp.repository.PedidoRepository
import com.example.pizzeriaapp.repository.mensajeErrorPedido
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

// =====================================
// FORMULARIO INICIAL
// =====================================

private fun nuevoPedido(): PedidoRegistrado {

    val tipo = OpcionesPizza.tipos.first()

    return PedidoRegistrado(

        tipoPizza = tipo,

        ingredientes =
            OpcionesPizza.ingredientesPredeterminados(tipo)
    )
}

// =====================================
// ESTADO OBSERVABLE
// =====================================

data class EstadoPedidos(

    val pedidos: List<PedidoRegistrado> = emptyList(),

    val clientes: List<ClienteRegistrado> = emptyList(),

    val formulario: PedidoRegistrado = nuevoPedido(),

    val cantidadTexto: String = "1",

    val busqueda: String = "",

    val filtroEstado: String = "Todos",

    val recientesPrimero: Boolean = true,

    val cargando: Boolean = false,

    val pedidosListos: Boolean = false,

    val clientesListos: Boolean = false,

    val errorObservacion: String = "",

    val errorClientes: String = "",

    val mensaje: String = "",

    val esError: Boolean = false

) {

    val pedidosVisibles: List<PedidoRegistrado>
        get() {

            val texto = busqueda.trim()

            val resultado = pedidos.filter { pedido ->

                val coincideBusqueda = listOf(

                    pedido.id,

                    pedido.clienteNombre,

                    pedido.clienteCorreo,

                    pedido.tipoPizza,

                    pedido.repartidorNombre

                ).any {

                    it.contains(
                        texto,
                        ignoreCase = true
                    )
                }

                val coincideEstado =
                    filtroEstado == "Todos" ||
                            pedido.estado == filtroEstado

                coincideBusqueda && coincideEstado
            }

            return if (recientesPrimero) {

                resultado.sortedByDescending {
                    it.creadoEnMillis
                }

            } else {

                resultado.sortedBy {
                    it.creadoEnMillis
                }
            }
        }
}

// =====================================
// VIEWMODEL DE PEDIDOS
// =====================================

class PedidoViewModel(

    private val pedidoRepository: PedidoRepository,

    private val clienteRepository: ClienteRepository

) : ViewModel() {

    var estado by mutableStateOf(EstadoPedidos())
        private set

    private var observacionPedidos: Job? = null

    private var cargaClientes: Job? = null

    // =====================================
    // OBSERVACIÓN EN TIEMPO REAL
    // =====================================

    fun iniciarObservacion() {

        observacionPedidos?.cancel()

        estado = estado.copy(

            pedidosListos = false,

            errorObservacion = ""
        )

        observacionPedidos = viewModelScope.launch {

            try {

                pedidoRepository.observarPedidos().collect {

                    estado = estado.copy(

                        pedidos = it,

                        pedidosListos = true,

                        errorObservacion = ""
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                estado = estado.copy(

                    pedidos = emptyList(),

                    pedidosListos = false,

                    errorObservacion = mensajeErrorPedido(e)
                )
            }
        }

        cargarClientes()
    }

    fun detenerObservacion() {

        observacionPedidos?.cancel()

        cargaClientes?.cancel()

        observacionPedidos = null

        cargaClientes = null

        estado = estado.copy(

            pedidos = emptyList(),

            clientes = emptyList(),

            pedidosListos = false,

            clientesListos = false
        )
    }

    // =====================================
    // CLIENTES DISPONIBLES
    // =====================================

    private fun cargarClientes() {

        cargaClientes?.cancel()

        estado = estado.copy(

            clientesListos = false,

            errorClientes = ""
        )

        cargaClientes = viewModelScope.launch {

            try {

                val clientes =
                    clienteRepository.obtenerClientes()
                        .sortedBy { it.nombre.lowercase() }

                estado = estado.copy(

                    clientes = clientes,

                    clientesListos = true
                )

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                estado = estado.copy(

                    clientes = emptyList(),

                    clientesListos = false,

                    errorClientes =
                        "No fue posible consultar los clientes."
                )
            }
        }
    }

    // =====================================
    // ACTUALIZACIÓN DEL FORMULARIO
    // =====================================

    fun actualizarFormulario(
        formulario: PedidoRegistrado
    ) {

        if (estado.cargando) return

        estado = estado.copy(
            formulario = formulario
        )
    }

    fun seleccionarCliente(
        cliente: ClienteRegistrado
    ) {

        if (
            estado.cargando ||
            estado.formulario.id.isNotBlank()
        ) return

        estado = estado.copy(

            formulario = estado.formulario.copy(

                clienteId = cliente.id,

                clienteNombre = cliente.nombre,

                clienteCorreo = cliente.correo,

                direccionEntrega = cliente.direccion
            )
        )
    }

    fun seleccionarTipoPizza(tipo: String) {

        if (estado.cargando) return

        estado = estado.copy(

            formulario = estado.formulario.copy(

                tipoPizza = tipo,

                ingredientes =
                    OpcionesPizza.ingredientesPredeterminados(tipo)
            )
        )
    }

    fun cambiarIngrediente(ingrediente: String) {

        if (estado.cargando) return

        val ingredientes = estado.formulario.ingredientes

        val resultado = if (ingrediente in ingredientes) {

            ingredientes - ingrediente

        } else {

            ingredientes + ingrediente
        }

        estado = estado.copy(

            formulario = estado.formulario.copy(
                ingredientes = resultado
            )
        )
    }

    fun actualizarCantidad(texto: String) {

        if (estado.cargando) return

        if (
            texto.length <= 2 &&
            texto.all { it.isDigit() }
        ) {

            estado = estado.copy(
                cantidadTexto = texto
            )
        }
    }

    // =====================================
    // CREATE Y UPDATE
    // =====================================

    fun guardarPedido() {

        if (
            estado.cargando ||
            !estado.pedidosListos
        ) return

        val cantidad = estado.cantidadTexto.toIntOrNull()

        if (cantidad == null || cantidad !in 1..10) {

            estado = estado.copy(

                mensaje =
                    "Ingresa una cantidad entre 1 y 10.",

                esError = true
            )

            return
        }

        val pedido = estado.formulario.copy(

            cantidad = cantidad
        )

        ejecutar {

            val mensaje = if (pedido.id.isBlank()) {

                pedidoRepository.registrarPedido(pedido)

                "Pedido registrado correctamente."

            } else {

                pedidoRepository.actualizarPedido(pedido)

                "Pedido actualizado correctamente."
            }

            estado = estado.copy(

                formulario = nuevoPedido(),

                cantidadTexto = "1",

                mensaje = mensaje,

                esError = false
            )
        }
    }

    // =====================================
    // EDICIÓN
    // =====================================

    fun seleccionarPedido(pedido: PedidoRegistrado) {

        if (
            estado.cargando ||
            pedido.estado != EstadoPedido.EN_PREPARACION
        ) return

        estado = estado.copy(

            formulario = pedido,

            cantidadTexto = pedido.cantidad.toString(),

            mensaje = "",

            esError = false
        )
    }

    fun cancelarEdicion() {

        if (estado.cargando) return

        estado = estado.copy(

            formulario = nuevoPedido(),

            cantidadTexto = "1",

            mensaje = "",

            esError = false
        )
    }

    // =====================================
    // UPDATE - ESTADO
    // =====================================

    fun avanzarEstado(pedido: PedidoRegistrado) {

        val siguiente = EstadoPedido.siguiente(
            pedido.estado
        ) ?: return

        ejecutar {

            pedidoRepository.actualizarEstado(

                pedido.id,

                siguiente
            )

            if (estado.formulario.id == pedido.id) {

                estado = estado.copy(

                    formulario = nuevoPedido(),

                    cantidadTexto = "1"
                )
            }

            estado = estado.copy(

                mensaje = "Estado actualizado: $siguiente",

                esError = false
            )
        }
    }

    // =====================================
    // DELETE
    // =====================================

    fun eliminarPedido(id: String) {

        ejecutar {

            pedidoRepository.eliminarPedido(id)

            if (estado.formulario.id == id) {

                estado = estado.copy(

                    formulario = nuevoPedido(),

                    cantidadTexto = "1"
                )
            }

            estado = estado.copy(

                mensaje = "Pedido eliminado correctamente.",

                esError = false
            )
        }
    }

    // =====================================
    // BÚSQUEDA, FILTRADO Y ORDENAMIENTO
    // =====================================

    fun actualizarBusqueda(texto: String) {

        estado = estado.copy(
            busqueda = texto
        )
    }

    fun actualizarFiltro(filtro: String) {

        estado = estado.copy(
            filtroEstado = filtro
        )
    }

    fun cambiarOrdenamiento() {

        estado = estado.copy(

            recientesPrimero = !estado.recientesPrimero
        )
    }

    // =====================================
    // CONTROL DE OPERACIONES
    // =====================================

    private fun ejecutar(
        operacion: suspend () -> Unit
    ) {

        if (
            estado.cargando ||
            !estado.pedidosListos
        ) return

        estado = estado.copy(

            cargando = true,

            mensaje = "",

            esError = false
        )

        viewModelScope.launch {

            try {

                operacion()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                estado = estado.copy(

                    mensaje = mensajeErrorPedido(e),

                    esError = true
                )

            } finally {

                estado = estado.copy(
                    cargando = false
                )
            }
        }
    }
}

// =====================================
// FACTORY DE PEDIDOS
// =====================================

class PedidoViewModelFactory(

    private val pedidoRepository: PedidoRepository,

    private val clienteRepository: ClienteRepository

) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass == PedidoViewModel::class.java) {

            return PedidoViewModel(

                pedidoRepository,

                clienteRepository

            ) as T
        }

        throw IllegalArgumentException(

            "ViewModel desconocido: ${modelClass.name}"
        )
    }
}