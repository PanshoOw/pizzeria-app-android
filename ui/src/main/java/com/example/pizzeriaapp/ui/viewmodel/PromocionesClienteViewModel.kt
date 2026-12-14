package com.example.pizzeriaapp.ui.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pizzeriaapp.model.Promocion
import com.example.pizzeriaapp.repository.PromocionRepository
import com.example.pizzeriaapp.repository.ResultadoPromociones
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

// =====================================
// ESTADO DE LAS PROMOCIONES
// =====================================

data class EstadoPromocionesCliente(

    val promociones: List<Promocion> = emptyList(),

    val datosListos: Boolean = false,

    val cargando: Boolean = true,

    val esperandoServidor: Boolean = false,

    val error: String = ""
)

// =====================================
// VIEWMODEL DE PROMOCIONES
// =====================================

class PromocionesClienteViewModel(

    private val repository: PromocionRepository

) : ViewModel() {

    var estado by mutableStateOf(EstadoPromocionesCliente())

        private set

    private var observacion: Job? = null

    // =====================================
    // INICIAR OBSERVACIÓN
    // =====================================

    fun iniciar() {

        observacion?.cancel()

        estado = EstadoPromocionesCliente()

        observacion = viewModelScope.launch {

            try {

                repository.observarPromociones().collect { resultado ->

                    estado = when (resultado) {

                        ResultadoPromociones.EsperandoServidor -> {

                            estado.copy(

                                promociones = emptyList(),

                                datosListos = false,

                                cargando = false,

                                esperandoServidor = true,

                                error = ""
                            )
                        }

                        is ResultadoPromociones.Confirmado -> {

                            estado.copy(

                                promociones = resultado.promociones,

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

                Log.e(
                    "PromocionesCliente",
                    "Error: ${e.javaClass.simpleName}"
                )

                estado = EstadoPromocionesCliente(

                    cargando = false,

                    error = "No fue posible consultar las promociones. " +
                            "Inténtalo nuevamente."
                )
            }
        }
    }

    // =====================================
    // DETENER OBSERVACIÓN
    // =====================================

    fun detener() {

        observacion?.cancel()

        observacion = null

        estado = EstadoPromocionesCliente()
    }

    // =====================================
    // LIBERACIÓN DE RECURSOS
    // =====================================

    override fun onCleared() {

        observacion?.cancel()

        super.onCleared()
    }
}

// =====================================
// FACTORY DEL VIEWMODEL
// =====================================

class PromocionesClienteViewModelFactory(

    private val repository: PromocionRepository

) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")

    override fun <T : ViewModel> create(

        modelClass: Class<T>

    ): T {

        if (modelClass == PromocionesClienteViewModel::class.java) {

            return PromocionesClienteViewModel(repository) as T
        }

        throw IllegalArgumentException(

            "ViewModel desconocido: ${modelClass.name}"
        )
    }
}