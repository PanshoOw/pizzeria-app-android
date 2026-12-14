package com.example.pizzeriaapp.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pizzeriaapp.model.EstadoPedido
import com.example.pizzeriaapp.repository.EntregaAsignada
import com.example.pizzeriaapp.repository.PortalRepartidorRepository
import com.example.pizzeriaapp.repository.mensajeErrorPedido
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

// =====================================
// ESTADO DEL PORTAL
// =====================================

data class EstadoPortalRepartidor(

    val entregas: List<EntregaAsignada> = emptyList(),

    val datosListos: Boolean = false,

    val cargando: Boolean = false,

    val mostrarHistorial: Boolean = false,

    val mensaje: String = "",

    val esError: Boolean = false,

    val errorConexion: String = ""

) {

    val pendientes: List<EntregaAsignada>
        get() = entregas.filter {

            it.estado != EstadoPedido.ENTREGADO
        }

    val completadas: List<EntregaAsignada>
        get() = entregas.filter {

            it.estado == EstadoPedido.ENTREGADO
        }

    val entregasVisibles: List<EntregaAsignada>
        get() = if (mostrarHistorial) {

            completadas

        } else {

            pendientes
        }
}

// =====================================
// VIEWMODEL
// =====================================

class PortalRepartidorViewModel(

    private val repository: PortalRepartidorRepository

) : ViewModel() {

    var estado by mutableStateOf(EstadoPortalRepartidor())
        private set

    private var observacion: Job? = null

    private var operacion: Job? = null

    // =====================================
    // INICIAR OBSERVACIÓN
    // =====================================

    fun iniciar() {

        observacion?.cancel()

        estado = estado.copy(

            entregas = emptyList(),

            datosListos = false,

            errorConexion = ""
        )

        observacion = viewModelScope.launch {

            try {

                repository.observarEntregas().collect { entregas ->

                    estado = estado.copy(

                        entregas = entregas,

                        datosListos = true,

                        errorConexion = ""
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                estado = estado.copy(

                    entregas = emptyList(),

                    datosListos = false,

                    errorConexion = mensajeErrorPedido(e)
                )
            }
        }
    }

    // =====================================
    // DETENER OBSERVACIÓN
    // =====================================

    fun detener() {

        observacion?.cancel()

        operacion?.cancel()

        observacion = null

        operacion = null

        estado = EstadoPortalRepartidor()
    }

    // =====================================
    // CAMBIAR VISTA
    // =====================================

    fun mostrarPendientes() {

        estado = estado.copy(

            mostrarHistorial = false
        )
    }

    fun mostrarHistorial() {

        estado = estado.copy(

            mostrarHistorial = true
        )
    }

    // =====================================
    // ACTUALIZAR ESTADO
    // =====================================

    fun avanzarEstado(entrega: EntregaAsignada) {

        if (

            estado.cargando ||

            !estado.datosListos

        ) return

        val siguiente = EstadoPedido.siguiente(
            entrega.estado
        ) ?: return

        estado = estado.copy(

            cargando = true,

            mensaje = "",

            esError = false
        )

        operacion = viewModelScope.launch {

            try {

                repository.avanzarEstado(

                    entrega.id,

                    siguiente
                )

                estado = estado.copy(

                    mensaje = "Entrega actualizada: $siguiente",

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

class PortalRepartidorViewModelFactory(

    private val repository: PortalRepartidorRepository

) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(

        modelClass: Class<T>

    ): T {

        if (

            modelClass == PortalRepartidorViewModel::class.java

        ) {

            return PortalRepartidorViewModel(

                repository

            ) as T
        }

        throw IllegalArgumentException(

            "ViewModel desconocido: ${modelClass.name}"
        )
    }
}