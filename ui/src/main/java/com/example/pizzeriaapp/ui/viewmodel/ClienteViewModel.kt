package com.example.pizzeriaapp.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pizzeriaapp.model.ClienteRegistrado
import com.example.pizzeriaapp.repository.ClienteRepository
import com.example.pizzeriaapp.repository.mensajeErrorCliente
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// =====================================
// ESTADO DE LA GESTIÓN DE CLIENTES
// =====================================

data class EstadoClientes(

    val clientes: List<ClienteRegistrado> = emptyList(),

    val formulario: ClienteRegistrado = ClienteRegistrado(),

    val busqueda: String = "",

    val ordenarPorNombre: Boolean = false,

    val cargando: Boolean = false,

    val listadoCargado: Boolean = false,

    val mensaje: String = "",

    val esError: Boolean = false
) {

    val clientesVisibles: List<ClienteRegistrado>
        get() {

            val texto = busqueda.trim()

            val resultado = clientes.filter { cliente ->

                listOf(
                    cliente.nombre,
                    cliente.correo,
                    cliente.contacto,
                    cliente.preferencias
                ).any {

                    it.contains(
                        texto,
                        ignoreCase = true
                    )
                }
            }

            return if (ordenarPorNombre) {

                resultado.sortedBy {
                    it.nombre.lowercase()
                }

            } else {

                resultado
            }
        }
}

// =====================================
// VIEWMODEL DE CLIENTES
// =====================================

class ClienteViewModel(
    private val repository: ClienteRepository
) : ViewModel() {

    var estado by mutableStateOf(EstadoClientes())
        private set

    // =====================================
    // READ
    // =====================================

    fun cargarClientes() {

        ejecutar {

            actualizarListado()
        }
    }

    // =====================================
    // FORMULARIO
    // =====================================

    fun actualizarFormulario(cliente: ClienteRegistrado) {

        if (estado.cargando) return

        estado = estado.copy(
            formulario = cliente
        )
    }

    fun seleccionarCliente(cliente: ClienteRegistrado) {

        if (estado.cargando) return

        estado = estado.copy(
            formulario = cliente,
            mensaje = "",
            esError = false
        )
    }

    fun cancelarEdicion() {

        if (estado.cargando) return

        estado = estado.copy(
            formulario = ClienteRegistrado(),
            mensaje = "",
            esError = false
        )
    }

    // =====================================
    // CREATE Y UPDATE
    // =====================================

    fun guardarCliente() {

        if (estado.cargando) return

        val cliente = estado.formulario

        ejecutar {

            val mensaje = if (cliente.id.isBlank()) {

                repository.registrarCliente(cliente)

                "Cliente registrado correctamente."

            } else {

                repository.actualizarCliente(cliente)

                "Cliente actualizado correctamente."
            }

            estado = estado.copy(
                formulario = ClienteRegistrado()
            )

            actualizarDespuesDeGuardar(mensaje)
        }
    }

    // =====================================
    // DELETE
    // =====================================

    fun eliminarCliente(id: String) {

        ejecutar {

            repository.eliminarCliente(id)

            if (estado.formulario.id == id) {

                estado = estado.copy(
                    formulario = ClienteRegistrado()
                )
            }

            actualizarDespuesDeGuardar(
                "Cliente eliminado correctamente."
            )
        }
    }

    // =====================================
    // BÚSQUEDA Y ORDENAMIENTO
    // =====================================

    fun actualizarBusqueda(texto: String) {

        estado = estado.copy(
            busqueda = texto
        )
    }

    fun cambiarOrdenamiento() {

        estado = estado.copy(
            ordenarPorNombre = !estado.ordenarPorNombre
        )
    }

    // =====================================
    // ACTUALIZACIÓN DE DATOS
    // =====================================

    private suspend fun actualizarListado() {

        estado = estado.copy(
            listadoCargado = false
        )

        val clientes = repository.obtenerClientes()

        estado = estado.copy(
            clientes = clientes,
            listadoCargado = true
        )
    }

    private suspend fun actualizarDespuesDeGuardar(
        mensaje: String
    ) {

        try {

            actualizarListado()

            estado = estado.copy(
                mensaje = mensaje,
                esError = false
            )

        } catch (e: CancellationException) {

            throw e

        } catch (_: Exception) {

            estado = estado.copy(
                clientes = emptyList(),
                listadoCargado = false,
                mensaje = "$mensaje No fue posible recargar el listado.",
                esError = true
            )
        }
    }

    // =====================================
    // CONTROL DE ERRORES Y CARGA
    // =====================================

    private fun ejecutar(
        operacion: suspend () -> Unit
    ) {

        if (estado.cargando) return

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
                    mensaje = mensajeErrorCliente(e),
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