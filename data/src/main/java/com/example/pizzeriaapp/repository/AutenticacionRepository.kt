package com.example.pizzeriaapp.repository

import com.example.pizzeriaapp.model.PerfilUsuario

interface AutenticacionRepository {

    val perfilActual: PerfilUsuario?

    suspend fun iniciarSesion(
        correo: String,
        contrasena: String
    ): PerfilUsuario

    suspend fun restaurarSesion(): PerfilUsuario?

    suspend fun recuperarContrasena(
        correo: String
    )

    fun cerrarSesion()
}