package com.example.pizzeriaapp.repository

import com.example.pizzeriaapp.model.EstadoPedido
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

// =====================================
// MODELO DE ENTREGA ASIGNADA
// =====================================

data class EntregaAsignada(

    val id: String,

    val clienteNombre: String,

    val direccionEntrega: String,

    val tipoPizza: String,

    val tamano: String,

    val cantidad: Int,

    val preferenciasEntrega: String,

    val estado: String,

    val creadoEnMillis: Long
)

// =====================================
// CONTRATO DEL REPOSITORIO
// =====================================

interface PortalRepartidorRepository {

    fun observarEntregas(): Flow<List<EntregaAsignada>>

    suspend fun avanzarEstado(

        pedidoId: String,

        nuevoEstado: String
    )
}

// =====================================
// IMPLEMENTACIÓN CON FIRESTORE
// =====================================

class PortalRepartidorRepositoryFirestore :
    PortalRepartidorRepository {

    private val firestore = FirebaseFirestore.getInstance()

    private val auth = FirebaseAuth.getInstance()

    private val pedidos = firestore.collection("pedidos")

    private val actividades = firestore.collection("actividades")

    // =====================================
    // CONSULTAR ENTREGAS PROPIAS
    // =====================================

    override fun observarEntregas():
            Flow<List<EntregaAsignada>> = callbackFlow {

        val uid = obtenerUid()

        val listener = pedidos

            .whereEqualTo("repartidorUid", uid)

            .addSnapshotListener(

                MetadataChanges.INCLUDE

            ) { resultado, error ->

                if (error != null) {

                    close(error)

                    return@addSnapshotListener
                }

                if (resultado == null) {

                    return@addSnapshotListener
                }

                if (

                    resultado.metadata.isFromCache ||

                    resultado.metadata.hasPendingWrites()

                ) {

                    return@addSnapshotListener
                }

                try {

                    val entregas = resultado.documents.map { documento ->

                        EntregaAsignada(

                            id = documento.id,

                            clienteNombre = documento
                                .getString("clienteNombre").orEmpty(),

                            direccionEntrega = documento
                                .getString("direccionEntrega").orEmpty(),

                            tipoPizza = documento
                                .getString("tipoPizza").orEmpty(),

                            tamano = documento
                                .getString("tamano").orEmpty(),

                            cantidad = documento
                                .getLong("cantidad")?.toInt() ?: 0,

                            preferenciasEntrega = documento
                                .getString("preferenciasEntrega").orEmpty(),

                            estado = documento
                                .getString("estado").orEmpty(),

                            creadoEnMillis = documento
                                .getTimestamp("creadoEn")
                                ?.toDate()
                                ?.time ?: 0L
                        )
                    }

                    trySend(

                        entregas.sortedByDescending {

                            it.creadoEnMillis
                        }
                    )

                } catch (e: Exception) {

                    close(e)
                }
            }

        awaitClose {

            listener.remove()
        }
    }

    // =====================================
    // ACTUALIZAR ESTADO DE ENTREGA
    // =====================================

    override suspend fun avanzarEstado(

        pedidoId: String,

        nuevoEstado: String

    ) {

        require(pedidoId.isNotBlank()) {

            "El identificador del pedido es obligatorio."
        }

        val uid = obtenerUid()

        val documentoPedido = pedidos.document(pedidoId)

        val documentoActividad = actividades.document()

        firestore.runTransaction { transaccion ->

            val registroPedido = transaccion.get(
                documentoPedido
            )

            require(registroPedido.exists()) {

                "El pedido solicitado no existe."
            }

            require(

                registroPedido.getString("repartidorUid") == uid

            ) {

                "Este pedido no está asignado a tu cuenta."
            }

            val estadoAnterior = registroPedido
                .getString("estado").orEmpty()

            require(

                EstadoPedido.siguiente(estadoAnterior) ==
                        nuevoEstado

            ) {

                "El cambio de estado solicitado no está permitido."
            }

            transaccion.update(

                documentoPedido,

                mapOf(

                    "estado" to nuevoEstado,

                    "actualizadoEn" to
                            FieldValue.serverTimestamp(),

                    "ultimaActividadId" to
                            documentoActividad.id
                )
            )

            transaccion.set(

                documentoActividad,

                mapOf(

                    "accion" to "CAMBIAR_ESTADO",

                    "entidad" to "PEDIDO",

                    "entidadId" to pedidoId,

                    "descripcion" to
                            "Estado actualizado por el repartidor.",

                    "responsableUid" to uid,

                    "estadoAnterior" to estadoAnterior,

                    "estadoNuevo" to nuevoEstado,

                    "fecha" to FieldValue.serverTimestamp()
                )
            )

        }.await()
    }

    // =====================================
    // IDENTIFICACIÓN DEL USUARIO
    // =====================================

    private fun obtenerUid(): String {

        return auth.currentUser?.uid

            ?: throw IllegalStateException(

                "No existe una sesión autenticada."
            )
    }
}