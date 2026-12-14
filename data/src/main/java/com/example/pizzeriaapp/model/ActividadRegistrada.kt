package com.example.pizzeriaapp.model

data class ActividadRegistrada(

    val id: String = "",

    val accion: String = "",

    val entidad: String = "",

    val entidadId: String = "",

    val descripcion: String = "",

    val responsableUid: String = "",

    val estadoAnterior: String = "",

    val estadoNuevo: String = "",

    val camposModificados: List<String> = emptyList(),

    val fechaMillis: Long = 0L

) {

    val nombreAccion: String
        get() = when (accion) {

            "CREAR_CLIENTE" -> "Registro de cliente"

            "EDITAR_CLIENTE" -> "Edición de cliente"

            "ELIMINAR_CLIENTE" -> "Eliminación de cliente"

            "CREAR_PEDIDO" -> "Registro de pedido"

            "EDITAR_PEDIDO" -> "Edición de pedido"

            "ELIMINAR_PEDIDO" -> "Eliminación de pedido"

            "CAMBIAR_ESTADO" -> "Cambio de estado"

            "CONFIRMAR_RECEPCION" -> "Confirmación de recepción"

            "ASIGNAR_REPARTIDOR" -> "Asignación de repartidor"

            "REASIGNAR_REPARTIDOR" -> "Reasignación de repartidor"

            else -> accion
        }

    val nombreEntidad: String
        get() = when (entidad) {

            "CLIENTE" -> "Cliente"

            "PEDIDO" -> "Pedido"

            else -> entidad
        }
}