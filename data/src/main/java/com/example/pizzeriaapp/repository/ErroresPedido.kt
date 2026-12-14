package com.example.pizzeriaapp.repository

import com.google.firebase.firestore.FirebaseFirestoreException

fun mensajeErrorPedido(error: Exception): String {

    val causas = generateSequence<Throwable>(error) {
        it.cause
    }.take(10).toList()

    val errorValidacion = causas
        .filterIsInstance<IllegalArgumentException>()
        .firstOrNull()

    if (errorValidacion != null) {

        return errorValidacion.message
            ?: "Los datos del pedido no son válidos."
    }

    val errorFirebase = causas
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()

    return when (errorFirebase?.code) {

        FirebaseFirestoreException.Code.PERMISSION_DENIED ->
            "No tienes autorización para realizar esta operación."

        FirebaseFirestoreException.Code.UNAUTHENTICATED ->
            "Debes iniciar sesión nuevamente."

        FirebaseFirestoreException.Code.NOT_FOUND ->
            "El pedido o cliente solicitado no existe."

        FirebaseFirestoreException.Code.UNAVAILABLE,
        FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ->
            "Comprueba tu conexión a Internet."

        FirebaseFirestoreException.Code.ABORTED ->
            "Los datos cambiaron durante la operación. Inténtalo nuevamente."

        FirebaseFirestoreException.Code.RESOURCE_EXHAUSTED ->
            "El servicio alcanzó temporalmente su límite de operaciones."

        else ->
            "No fue posible completar la operación del pedido."
    }
}