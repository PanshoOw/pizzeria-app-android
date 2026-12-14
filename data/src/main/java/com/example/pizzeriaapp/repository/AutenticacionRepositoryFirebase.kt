package com.example.pizzeriaapp.repository

import android.util.Log
import com.example.pizzeriaapp.model.PerfilUsuario
import com.example.pizzeriaapp.model.RolUsuario
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Source
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

class AutenticacionRepositoryFirebase : AutenticacionRepository {

    private val auth = FirebaseAuth.getInstance()

    private val firestore = FirebaseFirestore.getInstance()

    override var perfilActual: PerfilUsuario? = null
        private set

    // =====================================
    // INICIO DE SESIÓN
    // =====================================

    override suspend fun iniciarSesion(
        correo: String,
        contrasena: String
    ): PerfilUsuario {

        cerrarSesion()

        try {

            val resultado = auth.signInWithEmailAndPassword(
                correo.trim(),
                contrasena
            ).await()

            val uid = resultado.user?.uid
                ?: throw AutenticacionException(
                    "No fue posible identificar al usuario."
                )

            return consultarPerfil(uid).also {

                perfilActual = it
            }

        } catch (e: CancellationException) {

            cerrarSesion()
            throw e

        } catch (e: Exception) {

            cerrarSesion()
            throw gestionarError(e)
        }
    }

    // =====================================
    // RESTAURACIÓN DE SESIÓN
    // =====================================

    override suspend fun restaurarSesion(): PerfilUsuario? {

        perfilActual = null

        val usuario = auth.currentUser ?: return null

        try {

            usuario.reload().await()

            return consultarPerfil(usuario.uid).also {

                perfilActual = it
            }

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            cerrarSesion()
            throw gestionarError(e)
        }
    }

    // =====================================
    // CONSULTA DEL PERFIL Y ROL
    // =====================================

    private suspend fun consultarPerfil(
        uid: String
    ): PerfilUsuario {

        val documento = firestore
            .collection("usuarios")
            .document(uid)
            .get(Source.SERVER)
            .await()

        if (!documento.exists()) {

            throw AutenticacionException(
                "El usuario no tiene un perfil autorizado."
            )
        }

        val activo = documento.getBoolean("activo") == true

        if (!activo) {

            throw AutenticacionException(
                "La cuenta se encuentra deshabilitada."
            )
        }

        val rol = RolUsuario.entries.firstOrNull {

            it.name == documento.getString("rol")

        } ?: throw AutenticacionException(
            "El usuario no tiene un rol válido."
        )

        // =====================================
        // VINCULACIÓN DEL CLIENTE
        // =====================================

        val clienteId = documento.getString("clienteId").orEmpty()

        if (rol == RolUsuario.CLIENTE && clienteId.isBlank()) {

            throw AutenticacionException(
                "La cuenta no está vinculada a un cliente. " +
                        "Contacta a la pizzería."
            )
        }

        val usuario = auth.currentUser

        if (usuario == null || usuario.uid != uid) {

            throw AutenticacionException(
                "La sesión ya no es válida."
            )
        }

        return PerfilUsuario(

            uid = uid,

            nombre = documento.getString("nombre")
                ?: "Usuario",

            correo = usuario.email.orEmpty(),

            rol = rol,

            activo = activo,

            clienteId = clienteId
        )
    }

    // =====================================
    // RECUPERACIÓN DE CONTRASEÑA
    // =====================================

    override suspend fun recuperarContrasena(
        correo: String
    ) {

        try {

            auth.sendPasswordResetEmail(
                correo.trim()
            ).await()

        } catch (e: CancellationException) {

            throw e

        } catch (_: FirebaseAuthInvalidUserException) {

            // Evitar revelar si una cuenta está registrada.

        } catch (e: Exception) {

            throw gestionarError(e)
        }
    }

    // =====================================
    // CIERRE DE SESIÓN
    // =====================================

    override fun cerrarSesion() {

        perfilActual = null

        auth.signOut()
    }

    // =====================================
    // MANEJO DE EXCEPCIONES
    // =====================================

    private fun gestionarError(
        error: Exception
    ): AutenticacionException {

        val codigo = when (error) {

            is FirebaseAuthException -> error.errorCode

            is FirebaseFirestoreException -> error.code.name

            else -> "SIN_CODIGO"
        }

        Log.e(
            "AutenticacionFirebase",
            "Excepción: ${error.javaClass.simpleName} | Código: $codigo"
        )

        return when (error) {

            is AutenticacionException -> error

            is FirebaseAuthInvalidCredentialsException,
            is FirebaseAuthInvalidUserException ->

                AutenticacionException(
                    "Correo electrónico o contraseña incorrectos."
                )

            is FirebaseNetworkException ->

                AutenticacionException(
                    "Comprueba tu conexión a Internet."
                )

            is FirebaseTooManyRequestsException ->

                AutenticacionException(
                    "Demasiados intentos. Inténtalo más tarde."
                )

            else ->

                AutenticacionException(
                    "No fue posible completar la operación."
                )
        }
    }
}

// Excepción propia del sistema de autenticación.

class AutenticacionException(
    mensaje: String
) : Exception(mensaje)