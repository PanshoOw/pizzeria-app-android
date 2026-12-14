package com.example.pizzeriaapp.model

// =====================================
// MODELO DE PEDIDO PERSISTENTE
// =====================================

data class PedidoRegistrado(

    val id: String = "",

    val clienteId: String = "",

    val clienteNombre: String = "",

    val clienteCorreo: String = "",

    val direccionEntrega: String = "",

    val tipoPizza: String = "Pepperoni con bordes de queso",

    val ingredientes: List<String> = emptyList(),

    val tamano: String = "Mediana",

    val cantidad: Int = 1,

    val preferenciasEntrega: String = "",

    val estado: String = EstadoPedido.EN_PREPARACION,

    val repartidorUid: String = "",

    val repartidorNombre: String = "",

    val creadoEnMillis: Long = 0L,

    val confirmacionRecepcion: String =
        ConfirmacionRecepcion.PENDIENTE,

    val fechaConfirmacionRecepcionMillis: Long = 0L

) {

    val requiereConfirmacionRecepcion: Boolean

        get() = estado == EstadoPedido.ENTREGADO &&
                confirmacionRecepcion ==
                ConfirmacionRecepcion.PENDIENTE
}

// =====================================
// ESTADOS DE LOS PEDIDOS
// =====================================

object EstadoPedido {

    const val EN_PREPARACION = "En preparación"

    const val EN_CAMINO = "En camino"

    const val ENTREGADO = "Entregado"

    val estados = listOf(
        EN_PREPARACION,
        EN_CAMINO,
        ENTREGADO
    )

    fun siguiente(estado: String): String? {

        return when (estado) {

            EN_PREPARACION -> EN_CAMINO

            EN_CAMINO -> ENTREGADO

            else -> null
        }
    }
}

// =====================================
// CONFIRMACION DE RECEPCION
// =====================================

object ConfirmacionRecepcion {

    const val PENDIENTE = "Pendiente"

    const val CONFIRMADA = "Confirmada"

    const val NO_RECIBIDA = "No recibida"

    fun esRespuestaValida(respuesta: String): Boolean {

        return respuesta == CONFIRMADA ||
                respuesta == NO_RECIBIDA
    }
}