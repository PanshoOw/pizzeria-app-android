package com.example.pizzeriaapp.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pizzeriaapp.model.ActividadRegistrada
import com.example.pizzeriaapp.repository.ActividadRepository
import com.example.pizzeriaapp.repository.mensajeErrorPedido
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.Calendar

// =====================================
// ESTADO DEL HISTORIAL
// =====================================

data class EstadoHistorial(

    val actividades: List<ActividadRegistrada> = emptyList(),

    val responsables: Map<String, String> = emptyMap(),

    val busqueda: String = "",

    val filtroAccion: String = "Todas",

    val filtroEntidad: String = "Todas",

    val filtroFecha: String = "Todas",

    val recientesPrimero: Boolean = true,

    val datosListos: Boolean = false,

    val error: String = "",

    val advertenciaResponsables: String = ""

) {

    val accionesDisponibles: List<String>
        get() = listOf("Todas") + actividades

            .map { it.nombreAccion }
            .distinct()
            .sorted()

    val entidadesDisponibles: List<String>
        get() = listOf("Todas") + actividades

            .map { it.nombreEntidad }
            .distinct()
            .sorted()

    fun nombreResponsable(uid: String): String {

        return responsables[uid]
            ?: uid.ifBlank { "No identificado" }
    }

    val actividadesVisibles: List<ActividadRegistrada>
        get() {

            val texto = busqueda.trim()
            val fechaActual = System.currentTimeMillis()

            val inicioHoy = Calendar.getInstance().apply {

                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)

            }.timeInMillis

            val diaMillis = 24L * 60L * 60L * 1000L

            val fechaMinima = when (filtroFecha) {

                "Hoy" -> inicioHoy

                "Últimos 7 días" ->
                    fechaActual - 7L * diaMillis

                "Últimos 30 días" ->
                    fechaActual - 30L * diaMillis

                else -> 0L
            }

            val resultado = actividades.filter { actividad ->

                val coincideBusqueda = listOf(

                    actividad.nombreAccion,

                    actividad.accion,

                    actividad.nombreEntidad,

                    actividad.descripcion,

                    actividad.entidadId,

                    actividad.responsableUid,

                    nombreResponsable(actividad.responsableUid),

                    actividad.estadoAnterior,

                    actividad.estadoNuevo,

                    actividad.camposModificados.joinToString(" ")

                ).any {

                    it.contains(
                        texto,
                        ignoreCase = true
                    )
                }

                val coincideAccion =
                    filtroAccion == "Todas" ||
                            actividad.nombreAccion == filtroAccion

                val coincideEntidad =
                    filtroEntidad == "Todas" ||
                            actividad.nombreEntidad == filtroEntidad

                val coincideFecha =
                    filtroFecha == "Todas" ||
                            actividad.fechaMillis >= fechaMinima

                coincideBusqueda &&
                        coincideAccion &&
                        coincideEntidad &&
                        coincideFecha
            }

            return if (recientesPrimero) {

                resultado.sortedByDescending {
                    it.fechaMillis
                }

            } else {

                resultado.sortedBy {
                    it.fechaMillis
                }
            }
        }

    val filtrosActivos: Boolean
        get() = busqueda.isNotBlank() ||
                filtroAccion != "Todas" ||
                filtroEntidad != "Todas" ||
                filtroFecha != "Todas"
}

// =====================================
// VIEWMODEL DEL HISTORIAL
// =====================================

class HistorialViewModel(

    private val repository: ActividadRepository

) : ViewModel() {

    var estado by mutableStateOf(EstadoHistorial())
        private set

    private var observacion: Job? = null

    private var cargaResponsables: Job? = null

    // =====================================
    // INICIAR OBSERVACIÓN
    // =====================================

    fun iniciar() {

        observacion?.cancel()
        cargaResponsables?.cancel()

        estado = estado.copy(
            actividades = emptyList(),
            responsables = emptyMap(),
            datosListos = false,
            error = "",
            advertenciaResponsables = ""
        )

        observacion = viewModelScope.launch {

            try {

                repository.observarActividades().collect { resultado ->

                    estado = estado.copy(

                        actividades = resultado.actividades,

                        datosListos = resultado.confirmadaPorServidor,

                        error = ""
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                estado = estado.copy(
                    actividades = emptyList(),
                    datosListos = false,
                    error = mensajeErrorPedido(e)
                )
            }
        }

        cargarResponsables()
    }

    // =====================================
    // IDENTIFICACIÓN DE RESPONSABLES
    // =====================================

    private fun cargarResponsables() {

        cargaResponsables = viewModelScope.launch {

            try {

                val responsables =
                    repository.obtenerResponsables()

                estado = estado.copy(
                    responsables = responsables
                )

            } catch (e: CancellationException) {

                throw e

            } catch (_: Exception) {

                estado = estado.copy(

                    advertenciaResponsables =
                        "Algunos responsables se mostrarán mediante su UID."
                )
            }
        }
    }

    // =====================================
    // DETENER OBSERVACIÓN
    // =====================================

    fun detener() {

        observacion?.cancel()
        cargaResponsables?.cancel()

        observacion = null
        cargaResponsables = null

        estado = EstadoHistorial()
    }

    // =====================================
    // BÚSQUEDA Y FILTROS
    // =====================================

    fun actualizarBusqueda(texto: String) {

        estado = estado.copy(busqueda = texto)
    }

    fun filtrarAccion(accion: String) {

        estado = estado.copy(filtroAccion = accion)
    }

    fun filtrarEntidad(entidad: String) {

        estado = estado.copy(filtroEntidad = entidad)
    }

    fun filtrarFecha(fecha: String) {

        estado = estado.copy(filtroFecha = fecha)
    }

    fun cambiarOrdenamiento() {

        estado = estado.copy(
            recientesPrimero = !estado.recientesPrimero
        )
    }

    fun limpiarFiltros() {

        estado = estado.copy(
            busqueda = "",
            filtroAccion = "Todas",
            filtroEntidad = "Todas",
            filtroFecha = "Todas",
            recientesPrimero = true
        )
    }
}

// =====================================
// FACTORY
// =====================================

class HistorialViewModelFactory(

    private val repository: ActividadRepository

) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass == HistorialViewModel::class.java) {

            return HistorialViewModel(repository) as T
        }

        throw IllegalArgumentException(
            "ViewModel desconocido: ${modelClass.name}"
        )
    }
}