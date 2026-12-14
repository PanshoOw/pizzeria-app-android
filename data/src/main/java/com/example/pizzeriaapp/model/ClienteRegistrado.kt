package com.example.pizzeriaapp.model

// =====================================
// MODELO DE CLIENTE PERSISTENTE
// =====================================

data class ClienteRegistrado(

    val id: String = "",

    val nombre: String = "",

    val contacto: String = "",

    val direccion: String = "",

    val correo: String = "",

    val preferencias: String = ""
)