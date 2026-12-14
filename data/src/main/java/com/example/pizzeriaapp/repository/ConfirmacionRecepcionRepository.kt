package com.example.pizzeriaapp.repository

import com.example.pizzeriaapp.model.ConfirmacionRecepcion
import com.example.pizzeriaapp.model.EstadoPedido
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

// =====================================
// CONTRATO DEL REPOSITORIO
// =====================================

interface ConfirmacionRecepcionRepository {

    suspend fun confirmarRecepcion(

        pedidoId: String,

        respuesta: String
    )
}

// =====================================
// IMPLEMENTACION CON FIRESTORE
// =====================================

class ConfirmacionRecepcionRepositoryFirestore(

    private val uid: String,

    private val clienteId: String

) : ConfirmacionRecepcionRepository {

    private val firestore = FirebaseFirestore.getInstance()

    private val auth = FirebaseAuth.getInstance()

    // =====================================
    // CONFIRMAR RECEPCION DEL PEDIDO
    // =====================================

    override suspend fun confirmarRecepcion(

        pedidoId: String,

        respuesta: String

    ) {

        require(pedidoId.isNotBlank()) {

            "El identificador del pedido es obligatorio."
        }

        require(clienteId.isNotBlank()) {

            "La cuenta no está vinculada a un cliente."
        }

        require(auth.currentUser?.uid == uid) {

            "La sesión ya no es válida."
        }

        require(
            ConfirmacionRecepcion.esRespuestaValida(respuesta)
        ) {

            "La respuesta seleccionada no es válida."
        }

        val documentoPedido = firestore

            .collection("pedidos")

            .document(pedidoId)

        val documentoActividad = firestore

            .collection("actividades")

            .document("recepcion_$pedidoId")

        firestore.runTransaction { transaccion ->

            // =====================================
            // LECTURA Y VALIDACION
            // =====================================

            val pedido = transaccion.get(
                documentoPedido
            )

            require(pedido.exists()) {

                "El pedido solicitado no existe."
            }

            require(
                pedido.getString("clienteId") == clienteId
            ) {

                "El pedido no pertenece al cliente autenticado."
            }

            require(
                pedido.getString("estado") ==
                        EstadoPedido.ENTREGADO
            ) {

                "El pedido todavía no figura como entregado."
            }

            val confirmacionActual =

                pedido.getString("confirmacionRecepcion")
                    ?: ConfirmacionRecepcion.PENDIENTE

            require(
                confirmacionActual ==
                        ConfirmacionRecepcion.PENDIENTE
            ) {

                "Ya has registrado una respuesta para este pedido."
            }

            val descripcion = when (respuesta) {

                ConfirmacionRecepcion.CONFIRMADA ->

                    "El cliente confirmó la recepción del pedido."

                ConfirmacionRecepcion.NO_RECIBIDA ->

                    "El cliente informó que no recibió el pedido."

                else -> throw IllegalArgumentException(

                    "La respuesta seleccionada no es válida."
                )
            }

            // =====================================
            // ACTUALIZACION DEL PEDIDO
            // =====================================

            transaccion.update(

                documentoPedido,

                mapOf(

                    "confirmacionRecepcion" to respuesta,

                    "fechaConfirmacionRecepcion" to
                            FieldValue.serverTimestamp()
                )
            )

            // =====================================
            // REGISTRO DE ACTIVIDAD
            // =====================================

            transaccion.set(

                documentoActividad,

                mapOf(

                    "accion" to "CONFIRMAR_RECEPCION",

                    "entidad" to "PEDIDO",

                    "entidadId" to pedidoId,

                    "descripcion" to descripcion,

                    "responsableUid" to uid,

                    "estadoAnterior" to
                            ConfirmacionRecepcion.PENDIENTE,

                    "estadoNuevo" to respuesta,

                    "fecha" to FieldValue.serverTimestamp()
                )
            )

        }.await()
    }
}