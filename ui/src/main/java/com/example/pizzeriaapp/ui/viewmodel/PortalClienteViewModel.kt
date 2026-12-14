package com.example.pizzeriaapp.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pizzeriaapp.model.ConfirmacionRecepcion
import com.example.pizzeriaapp.model.EstadoPedido
import com.example.pizzeriaapp.model.PedidoRegistrado
import com.example.pizzeriaapp.repository.PortalClienteRepository
import com.example.pizzeriaapp.repository.ResultadoPedidosCliente
import com.example.pizzeriaapp.repository.mensajeErrorPedido
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

// =====================================
// ESTADO DEL PORTAL DEL CLIENTE
// =====================================

data class EstadoPortalCliente(

    val pedidos: List<PedidoRegistrado> = emptyList(),

    val datosListos: Boolean = false,

    val cargando: Boolean = true,

    val esperandoServidor: Boolean = false,

    val mostrarHistorial: Boolean = false,

    val error: String = "",

    val confirmandoPedidoId: String? = null,

    val confirmacionesRegistradas: Set<String> = emptySet(),

    val mensajeConfirmacion: String = "",

    val errorConfirmacion: String = ""

) {

    // =====================================
    // PEDIDOS EN CURSO
    // =====================================

    val pedidosActivos: List<PedidoRegistrado>

        get() = pedidos.filter {

            it.estado != EstadoPedido.ENTREGADO
        }

    // =====================================
    // HISTORIAL DE PEDIDOS
    // =====================================

    val pedidosEntregados: List<PedidoRegistrado>

        get() = pedidos.filter {

            it.estado == EstadoPedido.ENTREGADO
        }

    // =====================================
    // PEDIDOS VISIBLES
    // =====================================

    val pedidosVisibles: List<PedidoRegistrado>

        get() = if (mostrarHistorial) {

            pedidosEntregados

        } else {

            pedidosActivos
        }

    // =====================================
    // CONFIRMACIONES PENDIENTES
    // =====================================

    val confirmacionesPendientes: Int

        get() = pedidos.count {

            it.requiereConfirmacionRecepcion &&
                    it.id !in confirmacionesRegistradas
        }
}

// =====================================
// VIEWMODEL DEL PORTAL DEL CLIENTE
// =====================================

class PortalClienteViewModel(

    private val repository: PortalClienteRepository

) : ViewModel() {

    var estado by mutableStateOf(EstadoPortalCliente())

        private set

    private var observacion: Job? = null

    private var confirmacion: Job? = null

    // =====================================
    // INICIAR OBSERVACIÓN
    // =====================================

    fun iniciar() {

        observacion?.cancel()

        estado = estado.copy(

            pedidos = emptyList(),

            datosListos = false,

            cargando = true,

            esperandoServidor = false,

            error = ""
        )

        observacion = viewModelScope.launch {

            try {

                repository.observarPedidos().collect { resultado ->

                    estado = when (resultado) {

                        ResultadoPedidosCliente.EsperandoServidor -> {

                            estado.copy(

                                pedidos = emptyList(),

                                datosListos = false,

                                cargando = false,

                                esperandoServidor = true,

                                error = ""
                            )
                        }

                        is ResultadoPedidosCliente.Confirmado -> {

                            estado.copy(

                                pedidos = resultado.pedidos,

                                datosListos = true,

                                cargando = false,

                                esperandoServidor = false,

                                error = ""
                            )
                        }
                    }
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                estado = estado.copy(

                    pedidos = emptyList(),

                    datosListos = false,

                    cargando = false,

                    esperandoServidor = false,

                    error = mensajeErrorPedido(e)
                )
            }
        }
    }

    // =====================================
    // MOSTRAR PEDIDOS ACTIVOS
    // =====================================

    fun mostrarActivos() {

        estado = estado.copy(

            mostrarHistorial = false
        )
    }

    // =====================================
    // MOSTRAR HISTORIAL
    // =====================================

    fun mostrarHistorial() {

        estado = estado.copy(

            mostrarHistorial = true
        )
    }

    // =====================================
    // CONFIRMAR RECEPCIÓN DEL PEDIDO
    // =====================================

    fun confirmarRecepcion(

        pedidoId: String,

        respuesta: String

    ) {

        if (confirmacion?.isActive == true) {

            return
        }

        if (!estado.datosListos) {

            estado = estado.copy(

                errorConfirmacion =
                    "Espera la confirmación del servidor.",

                mensajeConfirmacion = ""
            )

            return
        }

        if (!ConfirmacionRecepcion.esRespuestaValida(respuesta)) {

            estado = estado.copy(

                errorConfirmacion =
                    "La respuesta seleccionada no es válida.",

                mensajeConfirmacion = ""
            )

            return
        }

        val pedido = estado.pedidos.firstOrNull {

            it.id == pedidoId
        }

        if (

            pedido == null ||

            !pedido.requiereConfirmacionRecepcion ||

            pedidoId in estado.confirmacionesRegistradas

        ) {

            estado = estado.copy(

                errorConfirmacion =
                    "Este pedido no admite una nueva confirmación.",

                mensajeConfirmacion = ""
            )

            return
        }

        estado = estado.copy(

            confirmandoPedidoId = pedidoId,

            mensajeConfirmacion = "",

            errorConfirmacion = ""
        )

        confirmacion = viewModelScope.launch {

            try {

                repository.confirmarRecepcion(

                    pedidoId = pedidoId,

                    respuesta = respuesta
                )

                val mensaje = when (respuesta) {

                    ConfirmacionRecepcion.CONFIRMADA ->

                        "Recepción confirmada. ¡Gracias por tu compra!"

                    ConfirmacionRecepcion.NO_RECIBIDA ->

                        "Hemos registrado que no recibiste tu pedido."

                    else ->

                        "Respuesta registrada correctamente."
                }

                estado = estado.copy(

                    confirmacionesRegistradas =
                        estado.confirmacionesRegistradas + pedidoId,

                    mensajeConfirmacion = mensaje,

                    errorConfirmacion = ""
                )

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                estado = estado.copy(

                    mensajeConfirmacion = "",

                    errorConfirmacion = mensajeErrorPedido(e)
                )

            } finally {

                if (estado.confirmandoPedidoId == pedidoId) {

                    estado = estado.copy(

                        confirmandoPedidoId = null
                    )
                }
            }
        }
    }

    // =====================================
    // LIMPIAR MENSAJES DE CONFIRMACIÓN
    // =====================================

    fun limpiarMensajesConfirmacion() {

        estado = estado.copy(

            mensajeConfirmacion = "",

            errorConfirmacion = ""
        )
    }

    // =====================================
    // DETENER OBSERVACIONES
    // =====================================

    fun detener() {

        observacion?.cancel()

        confirmacion?.cancel()

        observacion = null

        confirmacion = null

        estado = EstadoPortalCliente()
    }

    // =====================================
    // LIBERACIÓN DE RECURSOS
    // =====================================

    override fun onCleared() {

        observacion?.cancel()

        confirmacion?.cancel()

        super.onCleared()
    }
}

// =====================================
// FACTORY DEL VIEWMODEL
// =====================================

class PortalClienteViewModelFactory(

    private val repository: PortalClienteRepository

) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")

    override fun <T : ViewModel> create(

        modelClass: Class<T>

    ): T {

        if (modelClass == PortalClienteViewModel::class.java) {

            return PortalClienteViewModel(repository) as T
        }

        throw IllegalArgumentException(

            "ViewModel desconocido: ${modelClass.name}"
        )
    }
}