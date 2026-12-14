package com.example.pizzeriaapp.model

// =====================================
// ROLES DEL SISTEMA
// =====================================

enum class RolUsuario {

    ADMINISTRADOR,
    REPARTIDOR,
    CLIENTE
}

// =====================================
// PERFIL DEL USUARIO AUTENTICADO
// =====================================

data class PerfilUsuario(

    val uid: String,

    val nombre: String,

    val correo: String,

    val rol: RolUsuario,

    val activo: Boolean,

    val clienteId: String = ""
)