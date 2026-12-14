package com.example.pizzeriaapp.repository

import android.util.Log
import com.example.pizzeriaapp.model.ActividadRegistrada
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlin.time.Duration.Companion.seconds

// =====================================
// RESULTADO DE SINCRONIZACIÓN
// =====================================

data class InstantaneaActividades(

    val actividades: List<ActividadRegistrada>,

    val confirmadaPorServidor: Boolean
)

// =====================================
// CONTRATO DEL REPOSITORIO
// =====================================

interface ActividadRepository {

    fun observarActividades(): Flow<InstantaneaActividades>

    suspend fun obtenerResponsables(): Map<String, String>
}

// =====================================
// IMPLEMENTACIÓN CON FIRESTORE
// =====================================

class ActividadRepositoryFirestore : ActividadRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val actividades = firestore.collection("actividades")
    private val usuarios = firestore.collection("usuarios")

    companion object {

        private const val TAG = "HistorialFirestore"

        private val TIEMPO_MAXIMO_ESPERA = 15.seconds
    }

    // =====================================
    // HISTORIAL EN TIEMPO REAL
    // =====================================

    override fun observarActividades():
            Flow<InstantaneaActividades> = callbackFlow {

        Log.d(TAG, "Iniciando observación del historial.")

        var esperaServidor: Job? = null

        // =====================================
        // CONTROL DEL TIEMPO DE ESPERA
        // =====================================

        fun iniciarTiempoEspera() {

            if (esperaServidor?.isActive == true) return

            esperaServidor = launch {

                delay(TIEMPO_MAXIMO_ESPERA)

                Log.e(
                    TAG,
                    "Tiempo de espera del servidor agotado."
                )

                close(
                    FirebaseFirestoreException(
                        "No se recibió confirmación del servidor.",
                        FirebaseFirestoreException.Code.DEADLINE_EXCEEDED
                    )
                )
            }
        }

        iniciarTiempoEspera()

        // =====================================
        // CONSULTA EN TIEMPO REAL
        // =====================================

        val listener = actividades

            .orderBy(
                "fecha",
                Query.Direction.DESCENDING
            )

            .addSnapshotListener(
                MetadataChanges.INCLUDE
            ) { resultado, error ->

                if (error != null) {

                    Log.e(
                        TAG,
                        "Error de Firestore: ${error.code.name}"
                    )

                    esperaServidor?.cancel()

                    close(error)

                    return@addSnapshotListener
                }

                if (resultado == null) {

                    Log.w(
                        TAG,
                        "Firestore devolvió un resultado nulo."
                    )

                    return@addSnapshotListener
                }

                Log.d(
                    TAG,
                    "Documentos: ${resultado.size()} | " +
                            "Cache: ${resultado.metadata.isFromCache} | " +
                            "Escrituras pendientes: " +
                            "${resultado.metadata.hasPendingWrites()}"
                )

                // =====================================
                // ESPERAR CONFIRMACIÓN DEL SERVIDOR
                // =====================================

                if (
                    resultado.metadata.isFromCache ||
                    resultado.metadata.hasPendingWrites()
                ) {

                    iniciarTiempoEspera()

                    trySend(
                        InstantaneaActividades(
                            actividades = emptyList(),
                            confirmadaPorServidor = false
                        )
                    )

                    return@addSnapshotListener
                }

                esperaServidor?.cancel()
                esperaServidor = null

                // =====================================
                // PROCESAR ACTIVIDADES
                // =====================================

                try {

                    val listado = resultado.documents.map { documento ->

                        val campos = (
                                documento.get("camposModificados") as? List<*>
                                )?.filterIsInstance<String>().orEmpty()

                        ActividadRegistrada(

                            id = documento.id,

                            accion =
                                documento.getString("accion").orEmpty(),

                            entidad =
                                documento.getString("entidad").orEmpty(),

                            entidadId =
                                documento.getString("entidadId").orEmpty(),

                            descripcion =
                                documento.getString("descripcion").orEmpty(),

                            responsableUid =
                                documento.getString("responsableUid").orEmpty(),

                            estadoAnterior =
                                documento.getString("estadoAnterior").orEmpty(),

                            estadoNuevo =
                                documento.getString("estadoNuevo").orEmpty(),

                            camposModificados = campos,

                            fechaMillis = documento
                                .getTimestamp("fecha")
                                ?.toDate()
                                ?.time ?: 0L
                        )
                    }

                    Log.d(
                        TAG,
                        "Actividades confirmadas: ${listado.size}"
                    )

                    trySend(
                        InstantaneaActividades(
                            actividades = listado,
                            confirmadaPorServidor = true
                        )
                    )

                } catch (e: Exception) {

                    Log.e(
                        TAG,
                        "Error procesando actividades: " +
                                e.javaClass.simpleName
                    )

                    close(e)
                }
            }

        // =====================================
        // LIBERACIÓN DE RECURSOS
        // =====================================

        awaitClose {

            esperaServidor?.cancel()

            listener.remove()

            Log.d(TAG, "Observación del historial finalizada.")
        }
    }

    // =====================================
    // IDENTIFICACIÓN DE RESPONSABLES
    // =====================================

    override suspend fun obtenerResponsables():
            Map<String, String> {

        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException(
                "No existe una sesión autenticada."
            )

        val responsables = mutableMapOf<String, String>()

        val perfilActual = usuarios.document(uid)
            .get(Source.SERVER)
            .await()

        perfilActual.getString("nombre")?.let { nombre ->

            responsables[uid] = nombre
        }

        val repartidores = RepartidorRepositoryFirestore()
            .obtenerRepartidores()

        repartidores.forEach { repartidor ->

            responsables[repartidor.uid] = repartidor.nombre
        }

        return responsables
    }
}