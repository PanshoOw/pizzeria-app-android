package com.example.pizzeriaapp.repository

import com.example.pizzeriaapp.model.EstadoPedido
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Source
import kotlinx.coroutines.tasks.await

// =====================================
// MODELO DE REPARTIDOR DISPONIBLE
// =====================================

data class RepartidorDisponible(

    val uid: String,

    val nombre: String
)

// =====================================
// CONTRATO DEL REPOSITORIO
// =====================================

interface RepartidorRepository {

    suspend fun obtenerRepartidores():
            List<RepartidorDisponible>

    suspend fun asignarRepartidor(

        pedidoId: String,

        repartidorUid: String
    )
}

// =====================================
// IMPLEMENTACIÓN CON FIRESTORE
// =====================================

class RepartidorRepositoryFirestore : RepartidorRepository {

    private val firestore = FirebaseFirestore.getInstance()

    private val auth = FirebaseAuth.getInstance()

    private val usuarios = firestore.collection("usuarios")

    private val pedidos = firestore.collection("pedidos")

    private val actividades = firestore.collection("actividades")

    // =====================================
    // CONSULTAR REPARTIDORES ACTIVOS
    // =====================================

    override suspend fun obtenerRepartidores():
            List<RepartidorDisponible> {

        return usuarios

            .whereEqualTo("rol", "REPARTIDOR")

            .whereEqualTo("activo", true)

            .get(Source.SERVER)

            .await()

            .documents

            .map { documento ->

                RepartidorDisponible(

                    uid = documento.id,

                    nombre = documento
                        .getString("nombre")
                        ?: "Repartidor sin nombre"
                )
            }

            .sortedBy {

                it.nombre.lowercase()
            }
    }

    // =====================================
    // ASIGNAR O REASIGNAR REPARTIDOR
    // =====================================

    override suspend fun asignarRepartidor(

        pedidoId: String,

        repartidorUid: String

    ) {

        require(pedidoId.isNotBlank()) {

            "El identificador del pedido es obligatorio."
        }

        require(repartidorUid.isNotBlank()) {

            "Debes seleccionar un repartidor."
        }

        val responsableUid = auth.currentUser?.uid

            ?: throw IllegalStateException(

                "No existe una sesión autenticada."
            )

        val documentoPedido = pedidos.document(
            pedidoId
        )

        val documentoRepartidor = usuarios.document(
            repartidorUid
        )

        val documentoActividad = actividades.document()

        firestore.runTransaction { transaccion ->

            // =====================================
            // LECTURAS
            // =====================================

            val registroPedido = transaccion.get(
                documentoPedido
            )

            val registroRepartidor = transaccion.get(
                documentoRepartidor
            )

            if (!registroPedido.exists()) {

                throw FirebaseFirestoreException(

                    "El pedido solicitado no existe.",

                    FirebaseFirestoreException.Code.NOT_FOUND
                )
            }

            require(registroRepartidor.exists()) {

                "El repartidor seleccionado no existe."
            }

            require(

                registroRepartidor.getString("rol") ==
                        "REPARTIDOR" &&

                        registroRepartidor.getBoolean("activo") ==
                        true

            ) {

                "El usuario no es un repartidor activo."
            }

            val estadoPedido = registroPedido
                .getString("estado").orEmpty()

            require(

                estadoPedido == EstadoPedido.EN_PREPARACION

            ) {

                "Solo puedes asignar repartidores a pedidos en preparación."
            }

            val repartidorAnteriorUid = registroPedido
                .getString("repartidorUid").orEmpty()

            val repartidorAnteriorNombre = registroPedido
                .getString("repartidorNombre").orEmpty()

            require(

                repartidorAnteriorUid != repartidorUid

            ) {

                "Este repartidor ya está asignado al pedido."
            }

            val repartidorNombre = registroRepartidor
                .getString("nombre").orEmpty()

            require(repartidorNombre.isNotBlank()) {

                "El repartidor no tiene un nombre válido."
            }

            val accion = if (repartidorAnteriorUid.isBlank()) {

                "ASIGNAR_REPARTIDOR"

            } else {

                "REASIGNAR_REPARTIDOR"
            }

            val descripcion = if (repartidorAnteriorUid.isBlank()) {

                "Se asignó el pedido a $repartidorNombre."

            } else {

                "Se reasignó el pedido de " +
                        "$repartidorAnteriorNombre a " +
                        "$repartidorNombre."
            }

            // =====================================
            // ESCRITURAS
            // =====================================

            transaccion.update(

                documentoPedido,

                mapOf(

                    "repartidorUid" to repartidorUid,

                    "repartidorNombre" to repartidorNombre,

                    "actualizadoEn" to
                            FieldValue.serverTimestamp()
                )
            )

            transaccion.set(

                documentoActividad,

                mapOf(

                    "accion" to accion,

                    "entidad" to "PEDIDO",

                    "entidadId" to pedidoId,

                    "descripcion" to descripcion,

                    "responsableUid" to responsableUid,

                    "estadoAnterior" to estadoPedido,

                    "estadoNuevo" to estadoPedido,

                    "repartidorAnteriorUid" to
                            repartidorAnteriorUid,

                    "repartidorNuevoUid" to
                            repartidorUid,

                    "fecha" to
                            FieldValue.serverTimestamp()
                )
            )

        }.await()
    }
}