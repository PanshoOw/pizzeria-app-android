package com.example.pizzeriaapp.repository

import com.example.pizzeriaapp.model.PedidoRegistrado
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

// =====================================
// RESULTADOS DE LA CONSULTA
// =====================================

sealed interface ResultadoPedidosCliente {

    object EsperandoServidor : ResultadoPedidosCliente

    data class Confirmado(

        val pedidos: List<PedidoRegistrado>

    ) : ResultadoPedidosCliente
}

// =====================================
// CONTRATO DEL REPOSITORIO
// =====================================

interface PortalClienteRepository {

    fun observarPedidos(): Flow<ResultadoPedidosCliente>
}

// =====================================
// IMPLEMENTACIÓN CON FIRESTORE
// =====================================

class PortalClienteRepositoryFirestore(

    private val uid: String,

    private val clienteId: String

) : PortalClienteRepository {

    private val firestore = FirebaseFirestore.getInstance()

    private val auth = FirebaseAuth.getInstance()

    // =====================================
    // OBSERVACIÓN DE PEDIDOS PROPIOS
    // =====================================

    override fun observarPedidos():
            Flow<ResultadoPedidosCliente> = callbackFlow {

        require(clienteId.isNotBlank()) {

            "La cuenta no está vinculada a un cliente."
        }

        require(auth.currentUser?.uid == uid) {

            "La sesión ya no es válida."
        }

        val listener = firestore

            .collection("pedidos")

            .whereEqualTo("clienteId", clienteId)

            .addSnapshotListener(

                MetadataChanges.INCLUDE

            ) { resultado, error ->

                if (error != null) {

                    close(error)

                    return@addSnapshotListener
                }

                if (auth.currentUser?.uid != uid) {

                    close(
                        IllegalArgumentException(
                            "La sesión ya no es válida."
                        )
                    )

                    return@addSnapshotListener
                }

                if (

                    resultado == null ||

                    resultado.metadata.isFromCache ||

                    resultado.metadata.hasPendingWrites()

                ) {

                    trySend(
                        ResultadoPedidosCliente.EsperandoServidor
                    )

                    return@addSnapshotListener
                }

                try {

                    val pedidos = resultado.documents.map { documento ->

                        // Validación adicional de pertenencia.

                        require(
                            documento.getString("clienteId") == clienteId
                        ) {

                            "El pedido no pertenece al cliente autenticado."
                        }

                        PedidoRegistrado(

                            id = documento.id,

                            clienteId = clienteId,

                            clienteNombre = documento
                                .getString("clienteNombre").orEmpty(),

                            clienteCorreo = documento
                                .getString("clienteCorreo").orEmpty(),

                            direccionEntrega = documento
                                .getString("direccionEntrega").orEmpty(),

                            tipoPizza = documento
                                .getString("tipoPizza").orEmpty(),

                            ingredientes = (
                                    documento.get("ingredientes") as? List<*>
                                    )?.filterIsInstance<String>().orEmpty(),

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

                    }.sortedByDescending {

                        it.creadoEnMillis
                    }

                    trySend(
                        ResultadoPedidosCliente.Confirmado(pedidos)
                    )

                } catch (e: Exception) {

                    close(e)
                }
            }

        // Liberar el listener al finalizar la observación.

        awaitClose {

            listener.remove()
        }
    }
}