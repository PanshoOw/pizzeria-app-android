package com.example.pizzeriaapp.repository

import com.example.pizzeriaapp.model.Promocion
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

// =====================================
// RESULTADOS DE LA CONSULTA
// =====================================

sealed interface ResultadoPromociones {

    object EsperandoServidor : ResultadoPromociones

    data class Confirmado(

        val promociones: List<Promocion>

    ) : ResultadoPromociones
}

// =====================================
// CONTRATO DEL REPOSITORIO
// =====================================

interface PromocionRepository {

    fun observarPromociones(): Flow<ResultadoPromociones>
}

// =====================================
// IMPLEMENTACIÓN CON FIRESTORE
// =====================================

class PromocionRepositoryFirestore(

    private val uid: String

) : PromocionRepository {

    private val firestore = FirebaseFirestore.getInstance()

    private val auth = FirebaseAuth.getInstance()

    // =====================================
    // OBSERVACIÓN DE PROMOCIONES ACTIVAS
    // =====================================

    override fun observarPromociones():
            Flow<ResultadoPromociones> = callbackFlow {

        require(auth.currentUser?.uid == uid) {

            "La sesión ya no es válida."
        }

        val listener = firestore

            .collection("promociones")

            .whereEqualTo("activa", true)

            .addSnapshotListener(

                MetadataChanges.INCLUDE

            ) { resultado, error ->

                if (error != null) {

                    close(error)

                    return@addSnapshotListener
                }

                if (auth.currentUser?.uid != uid) {

                    close(

                        IllegalStateException(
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

                        ResultadoPromociones.EsperandoServidor
                    )

                    return@addSnapshotListener
                }

                try {

                    val promociones = resultado.documents.map { documento ->

                        val titulo = documento
                            .getString("titulo")
                            .orEmpty()
                            .trim()

                        val descripcion = documento
                            .getString("descripcion")
                            .orEmpty()
                            .trim()

                        val activa =
                            documento.getBoolean("activa") == true

                        require(titulo.isNotBlank()) {

                            "La promoción no tiene un título válido."
                        }

                        require(descripcion.isNotBlank()) {

                            "La promoción no tiene una descripción válida."
                        }

                        require(activa) {

                            "La promoción no se encuentra activa."
                        }

                        Promocion(

                            id = documento.id,

                            titulo = titulo,

                            descripcion = descripcion,

                            activa = activa
                        )

                    }.sortedBy {

                        it.titulo.lowercase()
                    }

                    trySend(

                        ResultadoPromociones.Confirmado(
                            promociones
                        )
                    )

                } catch (e: Exception) {

                    close(e)
                }
            }

        // =====================================
        // LIBERACIÓN DE RECURSOS
        // =====================================

        awaitClose {

            listener.remove()
        }
    }
}