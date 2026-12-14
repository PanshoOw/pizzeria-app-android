package com.example.pizzeriaapp.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pizzeriaapp.model.PerfilUsuario
import com.example.pizzeriaapp.repository.AutenticacionException
import com.example.pizzeriaapp.repository.AutenticacionRepository
import com.example.pizzeriaapp.utils.validarCorreo
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// =====================================
// ESTADO DE AUTENTICACIÓN
// =====================================

data class EstadoAutenticacion(
    val perfil: PerfilUsuario? = null,
    val cargando: Boolean = false,
    val mensaje: String = "",
    val esError: Boolean = false
)

// =====================================
// VIEWMODEL DE AUTENTICACIÓN
// =====================================

class AutenticacionViewModel(
    private val repository: AutenticacionRepository
) : ViewModel() {

    var estado by mutableStateOf(EstadoAutenticacion())
        private set

    init {
        restaurarSesion()
    }

    // =====================================
    // RESTAURAR SESIÓN
    // =====================================

    private fun restaurarSesion() {

        ejecutar {

            val perfil = repository.restaurarSesion()

            estado = estado.copy(
                perfil = perfil
            )
        }
    }

    // =====================================
    // INICIAR SESIÓN
    // =====================================

    fun iniciarSesion(
        correo: String,
        contrasena: String
    ) {

        if (estado.cargando) return

        val errorCorreo = validarCorreo(correo)

        if (errorCorreo != null) {

            mostrarError(errorCorreo)
            return
        }

        if (contrasena.isBlank()) {

            mostrarError(
                "Debes ingresar tu contraseña."
            )

            return
        }

        ejecutar {

            val perfil = repository.iniciarSesion(
                correo.trim(),
                contrasena
            )

            estado = estado.copy(
                perfil = perfil,
                mensaje = "",
                esError = false
            )
        }
    }

    // =====================================
    // RECUPERAR CONTRASEÑA
    // =====================================

    fun recuperarContrasena(correo: String) {

        if (estado.cargando) return

        val errorCorreo = validarCorreo(correo)

        if (errorCorreo != null) {

            mostrarError(errorCorreo)
            return
        }

        ejecutar {

            repository.recuperarContrasena(
                correo.trim()
            )

            estado = estado.copy(
                mensaje = "Si el correo está registrado, recibirás " +
                        "un enlace para restablecer tu contraseña.",
                esError = false
            )
        }
    }

    // =====================================
    // CERRAR SESIÓN
    // =====================================

    fun cerrarSesion() {

        if (estado.cargando) return

        repository.cerrarSesion()

        estado = EstadoAutenticacion()
    }

    // =====================================
    // MANEJO DE ESTADOS Y EXCEPCIONES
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

            } catch (e: AutenticacionException) {

                mostrarError(
                    e.message ?: "Error de autenticación."
                )

            } catch (_: Exception) {

                mostrarError(
                    "No fue posible completar la operación."
                )

            } finally {

                estado = estado.copy(
                    cargando = false
                )
            }
        }
    }

    private fun mostrarError(mensaje: String) {

        estado = estado.copy(
            mensaje = mensaje,
            esError = true
        )
    }
}