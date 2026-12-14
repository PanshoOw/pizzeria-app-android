package com.example.pizzeriaapp.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pizzeriaapp.model.PedidoRegistrado
import com.example.pizzeriaapp.repository.PedidoRepository
import com.example.pizzeriaapp.repository.RepartidorDisponible
import com.example.pizzeriaapp.repository.RepartidorRepository
import com.example.pizzeriaapp.repository.mensajeErrorPedido
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

// =====================================
// ESTADO DE GESTIÓN DE ENTREGAS
// =====================================

data class EstadoGestionEntregas(

    val pedidos: List<PedidoRegistrado> = emptyList(),

    val repartidores: List<RepartidorDisponible> = emptyList(),

    val pedidosListos: Boolean = false,

    val repartidoresListos: Boolean = false,

    val cargando: Boolean = false,

    val mensaje: String = "",

    val esError: Boolean = false,

    val errorPedidos: String = "",

    val errorRepartidores: String = ""
)

// =====================================
// VIEWMODEL
// =====================================

class GestionEntregasViewModel(

    private val pedidoRepository: PedidoRepository,

    private val repartidorRepository: RepartidorRepository

) : ViewModel() {

    var estado by mutableStateOf(EstadoGestionEntregas())
        private set

    private var observacionPedidos: Job? = null

    private var cargaRepartidores: Job? = null

    // =====================================
    // INICIAR OBSERVACIÓN
    // =====================================

    fun iniciar() {

        observacionPedidos?.cancel()

        estado = estado.copy(

            pedidos = emptyList(),

            pedidosListos = false,

            errorPedidos = ""
        )

        observacionPedidos = viewModelScope.launch {

            try {

                pedidoRepository.observarPedidos().collect {

                    estado = estado.copy(

                        pedidos = it,

                        pedidosListos = true,

                        errorPedidos = ""
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                estado = estado.copy(

                    pedidos = emptyList(),

                    pedidosListos = false,

                    errorPedidos = mensajeErrorPedido(e)
                )
            }
        }

        cargarRepartidores()
    }

    // =====================================
    // DETENER OBSERVACIÓN
    // =====================================

    fun detener() {

        observacionPedidos?.cancel()

        cargaRepartidores?.cancel()

        observacionPedidos = null

        cargaRepartidores = null

        estado = estado.copy(

            pedidos = emptyList(),

            repartidores = emptyList(),

            pedidosListos = false,

            repartidoresListos = false
        )
    }

    // =====================================
    // CONSULTAR REPARTIDORES
    // =====================================

    fun cargarRepartidores() {

        cargaRepartidores?.cancel()

        estado = estado.copy(

            repartidores = emptyList(),

            repartidoresListos = false,

            errorRepartidores = ""
        )

        cargaRepartidores = viewModelScope.launch {

            try {

                val repartidores =
                    repartidorRepository.obtenerRepartidores()

                estado = estado.copy(

                    repartidores = repartidores,

                    repartidoresListos = true
                )

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                estado = estado.copy(

                    repartidores = emptyList(),

                    repartidoresListos = false,

                    errorRepartidores = mensajeErrorPedido(e)
                )
            }
        }
    }

    // =====================================
    // ASIGNAR REPARTIDOR
    // =====================================

    fun asignarRepartidor(

        pedidoId: String,

        repartidorUid: String

    ) {

        if (

            estado.cargando ||

            !estado.pedidosListos ||

            !estado.repartidoresListos

        ) return

        estado = estado.copy(

            cargando = true,

            mensaje = "",

            esError = false
        )

        viewModelScope.launch {

            try {

                repartidorRepository.asignarRepartidor(

                    pedidoId,

                    repartidorUid
                )

                estado = estado.copy(

                    mensaje =
                        "Repartidor asignado correctamente.",

                    esError = false
                )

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
// FACTORY
// =====================================

class GestionEntregasViewModelFactory(

    private val pedidoRepository: PedidoRepository,

    private val repartidorRepository: RepartidorRepository

) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(

        modelClass: Class<T>

    ): T {

        if (

            modelClass == GestionEntregasViewModel::class.java

        ) {

            return GestionEntregasViewModel(

                pedidoRepository,

                repartidorRepository

            ) as T
        }

        throw IllegalArgumentException(

            "ViewModel desconocido: ${modelClass.name}"
        )
    }
}