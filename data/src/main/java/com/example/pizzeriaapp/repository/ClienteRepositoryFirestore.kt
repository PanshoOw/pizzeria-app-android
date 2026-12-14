package com.example.pizzeriaapp.repository

import com.example.pizzeriaapp.model.ClienteRegistrado
import com.example.pizzeriaapp.utils.validarContacto
import com.example.pizzeriaapp.utils.validarCorreo
import com.example.pizzeriaapp.utils.validarNombreCliente
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import kotlinx.coroutines.tasks.await
import java.util.Locale

class ClienteRepositoryFirestore : ClienteRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val clientes = firestore.collection("clientes")
    private val correosClientes = firestore.collection("correosClientes")
    private val actividades = firestore.collection("actividades")

    // =====================================
    // CREATE - REGISTRAR CLIENTE
    // =====================================

    override suspend fun registrarCliente(
        cliente: ClienteRegistrado
    ): String {

        val clienteValidado = validarCliente(cliente)
        val responsableUid = obtenerResponsable()

        val documentoCliente = clientes.document()
        val documentoActividad = actividades.document()

        val documentoCorreo = correosClientes.document(
            clienteValidado.correo
        )

        firestore.runTransaction { transaccion ->

            val correoExistente = transaccion.get(documentoCorreo)

            if (correoExistente.exists()) {

                throw FirebaseFirestoreException(
                    "El correo electrónico ya está registrado.",
                    FirebaseFirestoreException.Code.ALREADY_EXISTS
                )
            }

            transaccion.set(
                documentoCliente,
                convertirAMapa(clienteValidado) + mapOf(
                    "cantidadPedidos" to 0L,
                    "creadoEn" to FieldValue.serverTimestamp()
                )
            )

            transaccion.set(
                documentoCorreo,
                mapOf(
                    "clienteId" to documentoCliente.id
                )
            )

            transaccion.set(
                documentoActividad,
                crearActividad(
                    accion = "CREAR_CLIENTE",
                    clienteId = documentoCliente.id,
                    descripcion = "Se registró un nuevo cliente.",
                    responsableUid = responsableUid
                )
            )

        }.await()

        return documentoCliente.id
    }

    // =====================================
    // READ - CONSULTAR CLIENTES
    // =====================================

    override suspend fun obtenerClientes():
            List<ClienteRegistrado> {

        return clientes

            .orderBy(
                "creadoEn",
                Query.Direction.DESCENDING
            )

            .get(Source.SERVER)
            .await()
            .documents

            .map { documento ->

                ClienteRegistrado(
                    id = documento.id,
                    nombre = documento.getString("nombre").orEmpty(),
                    contacto = documento.getString("contacto").orEmpty(),
                    direccion = documento.getString("direccion").orEmpty(),
                    correo = documento.getString("correo").orEmpty(),
                    preferencias = documento.getString("preferencias").orEmpty()
                )
            }
    }

    // =====================================
    // UPDATE - ACTUALIZAR CLIENTE
    // =====================================

    override suspend fun actualizarCliente(
        cliente: ClienteRegistrado
    ) {

        require(cliente.id.isNotBlank()) {
            "El identificador del cliente es obligatorio."
        }

        val clienteValidado = validarCliente(cliente)
        val responsableUid = obtenerResponsable()

        val documentoCliente = clientes.document(cliente.id)
        val documentoActividad = actividades.document()

        firestore.runTransaction { transaccion ->

            // Lecturas

            val registroActual = transaccion.get(documentoCliente)

            if (!registroActual.exists()) {

                throw FirebaseFirestoreException(
                    "El cliente no existe.",
                    FirebaseFirestoreException.Code.NOT_FOUND
                )
            }

            val correoAnterior = registroActual.getString("correo")
                ?: throw IllegalStateException(
                    "El cliente no tiene un correo válido."
                )

            val correoNuevo = clienteValidado.correo

            val datosActualizados = convertirAMapa(clienteValidado)

            val camposModificados = datosActualizados
                .filter { (campo, valor) ->
                    registroActual.get(campo) != valor
                }
                .keys
                .toList()

            val documentoCorreoNuevo =
                correosClientes.document(correoNuevo)

            if (correoAnterior != correoNuevo) {

                val registroCorreoNuevo = transaccion.get(
                    documentoCorreoNuevo
                )

                if (registroCorreoNuevo.exists()) {

                    throw FirebaseFirestoreException(
                        "El correo electrónico ya está registrado.",
                        FirebaseFirestoreException.Code.ALREADY_EXISTS
                    )
                }
            }

            // Escrituras

            if (correoAnterior != correoNuevo) {

                transaccion.delete(
                    correosClientes.document(correoAnterior)
                )

                transaccion.set(
                    documentoCorreoNuevo,
                    mapOf(
                        "clienteId" to cliente.id
                    )
                )
            }

            transaccion.update(
                documentoCliente,
                datosActualizados + mapOf(
                    "actualizadoEn" to FieldValue.serverTimestamp()
                )
            )

            transaccion.set(
                documentoActividad,
                crearActividad(
                    accion = "EDITAR_CLIENTE",
                    clienteId = cliente.id,
                    descripcion = if (camposModificados.isEmpty()) {
                        "Se guardó el registro sin modificar sus datos."
                    } else {
                        "Se actualizaron los datos del cliente."
                    },
                    responsableUid = responsableUid,
                    camposModificados = camposModificados
                )
            )

        }.await()
    }

    // =====================================
    // DELETE - ELIMINAR CLIENTE
    // =====================================

    override suspend fun eliminarCliente(id: String) {

        require(id.isNotBlank()) {
            "El identificador del cliente es obligatorio."
        }

        val responsableUid = obtenerResponsable()

        val documentoCliente = clientes.document(id)
        val documentoActividad = actividades.document()

        firestore.runTransaction { transaccion ->

            val registroActual = transaccion.get(documentoCliente)

            if (!registroActual.exists()) {

                throw FirebaseFirestoreException(
                    "El cliente no existe.",
                    FirebaseFirestoreException.Code.NOT_FOUND
                )
            }

            val cantidadPedidos =
                registroActual.getLong("cantidadPedidos") ?: 0L

            require(cantidadPedidos == 0L) {
                "No puedes eliminar un cliente que tiene pedidos asociados."
            }

            val correo = registroActual.getString("correo")
                ?: throw IllegalStateException(
                    "El cliente no tiene un correo válido."
                )

            transaccion.delete(documentoCliente)

            transaccion.delete(
                correosClientes.document(correo)
            )

            transaccion.set(
                documentoActividad,
                crearActividad(
                    accion = "ELIMINAR_CLIENTE",
                    clienteId = id,
                    descripcion = "Se eliminó el registro del cliente.",
                    responsableUid = responsableUid
                )
            )

        }.await()
    }

    // =====================================
    // VALIDACIONES
    // =====================================

    private fun validarCliente(
        cliente: ClienteRegistrado
    ): ClienteRegistrado {

        val clienteLimpio = cliente.copy(
            nombre = cliente.nombre.trim(),
            contacto = cliente.contacto.trim(),
            direccion = cliente.direccion.trim(),
            correo = cliente.correo.trim().lowercase(Locale.ROOT),
            preferencias = cliente.preferencias.trim()
        )

        validarNombreCliente(clienteLimpio.nombre)?.let {
            throw IllegalArgumentException(it)
        }

        validarContacto(clienteLimpio.contacto)?.let {
            throw IllegalArgumentException(it)
        }

        validarCorreo(clienteLimpio.correo)?.let {
            throw IllegalArgumentException(it)
        }

        require(clienteLimpio.direccion.isNotBlank()) {
            "La dirección del cliente es obligatoria."
        }

        return clienteLimpio
    }

    // =====================================
    // IDENTIFICACIÓN DEL RESPONSABLE
    // =====================================

    private fun obtenerResponsable(): String {

        return auth.currentUser?.uid
            ?: throw IllegalStateException(
                "No existe una sesión autenticada."
            )
    }

    // =====================================
    // HISTORIAL DE ACTIVIDADES
    // =====================================

    private fun crearActividad(
        accion: String,
        clienteId: String,
        descripcion: String,
        responsableUid: String,
        camposModificados: List<String> = emptyList()
    ): Map<String, Any> {

        return mapOf(
            "accion" to accion,
            "entidad" to "CLIENTE",
            "entidadId" to clienteId,
            "descripcion" to descripcion,
            "responsableUid" to responsableUid,
            "estadoAnterior" to "",
            "estadoNuevo" to "",
            "camposModificados" to camposModificados,
            "fecha" to FieldValue.serverTimestamp()
        )
    }

    // =====================================
    // CONVERSIÓN DE DATOS
    // =====================================

    private fun convertirAMapa(
        cliente: ClienteRegistrado
    ): Map<String, Any> {

        return mapOf(
            "nombre" to cliente.nombre,
            "contacto" to cliente.contacto,
            "direccion" to cliente.direccion,
            "correo" to cliente.correo,
            "preferencias" to cliente.preferencias
        )
    }
}

// =====================================
// MANEJO DE ERRORES
// =====================================

fun mensajeErrorCliente(error: Exception): String {

    val causas = generateSequence<Throwable>(error) {
        it.cause
    }.take(10).toList()

    val errorValidacion = causas
        .filterIsInstance<IllegalArgumentException>()
        .firstOrNull()

    if (errorValidacion != null) {

        return errorValidacion.message
            ?: "Los datos ingresados no son válidos."
    }

    val errorFirebase = causas
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()

    return when (errorFirebase?.code) {

        FirebaseFirestoreException.Code.ALREADY_EXISTS ->
            "El correo electrónico ya está registrado."

        FirebaseFirestoreException.Code.NOT_FOUND ->
            "El cliente solicitado no existe."

        FirebaseFirestoreException.Code.PERMISSION_DENIED ->
            "No tienes autorización para realizar esta operación."

        FirebaseFirestoreException.Code.UNAUTHENTICATED ->
            "Debes iniciar sesión nuevamente."

        FirebaseFirestoreException.Code.UNAVAILABLE,
        FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ->
            "Comprueba tu conexión a Internet."

        FirebaseFirestoreException.Code.ABORTED ->
            "Los datos cambiaron durante la operación. Inténtalo nuevamente."

        else ->
            "No fue posible completar la operación."
    }
}