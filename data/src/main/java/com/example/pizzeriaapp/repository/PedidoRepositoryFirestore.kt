package com.example.pizzeriaapp.repository

import com.example.pizzeriaapp.model.ConfirmacionRecepcion
import com.example.pizzeriaapp.model.EstadoPedido
import com.example.pizzeriaapp.model.OpcionesPizza
import com.example.pizzeriaapp.model.PedidoRegistrado
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.Transaction
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class PedidoRepositoryFirestore : PedidoRepository {

    private val firestore = FirebaseFirestore.getInstance()

    private val auth = FirebaseAuth.getInstance()

    private val pedidos = firestore.collection("pedidos")

    private val clientes = firestore.collection("clientes")

    private val inventario = firestore.collection("inventario")

    private val actividades = firestore.collection("actividades")

    companion object {

        private const val STOCK_INICIAL = 10L

        private const val CANTIDAD_MAXIMA = 10
    }

    // =====================================
    // CREATE - REGISTRAR PEDIDO
    // =====================================

    override suspend fun registrarPedido(
        pedido: PedidoRegistrado
    ): String {

        val pedidoValidado = validarPedido(pedido)

        val responsableUid = obtenerResponsable()

        val documentoPedido = pedidos.document()

        val documentoCliente = clientes.document(
            pedidoValidado.clienteId
        )

        val documentoInventario = inventario.document(
            pedidoValidado.tipoPizza
        )

        val documentoActividad = actividades.document()

        firestore.runTransaction { transaccion ->

            // Lecturas

            val registroCliente = transaccion.get(
                documentoCliente
            )

            val registroInventario = transaccion.get(
                documentoInventario
            )

            if (!registroCliente.exists()) {

                throw FirebaseFirestoreException(
                    "El cliente seleccionado no existe.",
                    FirebaseFirestoreException.Code.NOT_FOUND
                )
            }

            val stockActual = obtenerStock(
                registroInventario
            )

            require(
                stockActual >= pedidoValidado.cantidad
            ) {

                "No hay suficiente stock disponible."
            }

            val cantidadPedidos = registroCliente
                .getLong("cantidadPedidos") ?: 0L

            val pedidoFinal = pedidoValidado.copy(

                id = documentoPedido.id,

                clienteNombre = registroCliente
                    .getString("nombre").orEmpty(),

                clienteCorreo = registroCliente
                    .getString("correo").orEmpty(),

                direccionEntrega =
                    pedidoValidado.direccionEntrega.ifBlank {

                        registroCliente
                            .getString("direccion").orEmpty()
                    },

                estado = EstadoPedido.EN_PREPARACION,

                repartidorUid = "",

                repartidorNombre = ""
            )

            require(
                pedidoFinal.direccionEntrega.isNotBlank()
            ) {

                "La dirección de entrega es obligatoria."
            }

            // Escrituras

            transaccion.set(

                documentoPedido,

                convertirAMapa(pedidoFinal) + mapOf(

                    "creadoEn" to
                            FieldValue.serverTimestamp()
                )
            )

            transaccion.update(

                documentoCliente,

                "cantidadPedidos",

                cantidadPedidos + 1L
            )

            actualizarInventario(

                transaccion = transaccion,

                tipoPizza = pedidoFinal.tipoPizza,

                unidades = stockActual -
                        pedidoFinal.cantidad
            )

            transaccion.set(

                documentoActividad,

                crearActividad(

                    accion = "CREAR_PEDIDO",

                    pedidoId = documentoPedido.id,

                    descripcion =
                        "Se registró un nuevo pedido.",

                    responsableUid = responsableUid,

                    estadoNuevo =
                        EstadoPedido.EN_PREPARACION
                )
            )

        }.await()

        return documentoPedido.id
    }

    // =====================================
    // READ - CONSULTAR PEDIDOS
    // =====================================

    override suspend fun obtenerPedidos():
            List<PedidoRegistrado> {

        return pedidos

            .orderBy(
                "creadoEn",
                Query.Direction.DESCENDING
            )

            .get(Source.SERVER)

            .await()

            .documents

            .map { documento ->

                convertirAPedido(documento)
            }
    }

    // =====================================
    // READ - SEGUIMIENTO EN TIEMPO REAL
    // =====================================

    override fun observarPedidos():
            Flow<List<PedidoRegistrado>> = callbackFlow {

        val consulta = pedidos.orderBy(

            "creadoEn",

            Query.Direction.DESCENDING
        )

        val listener = consulta.addSnapshotListener(

            MetadataChanges.INCLUDE

        ) { resultado, error ->

            if (error != null) {

                close(error)

                return@addSnapshotListener
            }

            if (resultado == null) {

                return@addSnapshotListener
            }

            if (resultado.metadata.isFromCache) {

                return@addSnapshotListener
            }

            if (resultado.metadata.hasPendingWrites()) {

                return@addSnapshotListener
            }

            try {

                val listado = resultado.documents.map {

                    convertirAPedido(it)
                }

                trySend(listado)

            } catch (e: Exception) {

                close(e)
            }
        }

        awaitClose {

            listener.remove()
        }
    }

    // =====================================
    // UPDATE - MODIFICAR PEDIDO
    // =====================================

    override suspend fun actualizarPedido(
        pedido: PedidoRegistrado
    ) {

        require(pedido.id.isNotBlank()) {

            "El identificador del pedido es obligatorio."
        }

        val pedidoValidado = validarPedido(pedido)

        val responsableUid = obtenerResponsable()

        val documentoPedido = pedidos.document(
            pedido.id
        )

        val documentoActividad = actividades.document()

        firestore.runTransaction { transaccion ->

            // Lecturas

            val registroActual = transaccion.get(
                documentoPedido
            )

            verificarExistencia(registroActual)

            val pedidoAnterior = convertirAPedido(
                registroActual
            )

            require(
                pedidoAnterior.estado ==
                        EstadoPedido.EN_PREPARACION
            ) {

                "Solo puedes editar pedidos en preparación."
            }

            require(
                pedidoAnterior.clienteId ==
                        pedidoValidado.clienteId
            ) {

                "No puedes cambiar el cliente asociado."
            }

            val tipoAnterior = pedidoAnterior.tipoPizza

            val tipoNuevo = pedidoValidado.tipoPizza

            val inventarioAnterior = transaccion.get(

                inventario.document(tipoAnterior)
            )

            val inventarioNuevo = if (
                tipoAnterior == tipoNuevo
            ) {

                inventarioAnterior

            } else {

                transaccion.get(
                    inventario.document(tipoNuevo)
                )
            }

            val stockAnterior = obtenerStock(
                inventarioAnterior
            )

            val stockNuevo = obtenerStock(
                inventarioNuevo
            )

            val pedidoFinal = pedidoAnterior.copy(

                tipoPizza = tipoNuevo,

                ingredientes =
                    pedidoValidado.ingredientes,

                tamano = pedidoValidado.tamano,

                cantidad = pedidoValidado.cantidad,

                direccionEntrega =
                    pedidoValidado.direccionEntrega.ifBlank {

                        pedidoAnterior.direccionEntrega
                    },

                preferenciasEntrega =
                    pedidoValidado.preferenciasEntrega
            )

            // Escrituras

            if (tipoAnterior == tipoNuevo) {

                val stockFinal = stockAnterior +
                        pedidoAnterior.cantidad -
                        pedidoFinal.cantidad

                require(stockFinal >= 0L) {

                    "No hay suficiente stock disponible."
                }

                actualizarInventario(

                    transaccion,

                    tipoNuevo,

                    stockFinal
                )

            } else {

                require(
                    stockNuevo >= pedidoFinal.cantidad
                ) {

                    "No hay suficiente stock del nuevo producto."
                }

                actualizarInventario(

                    transaccion,

                    tipoAnterior,

                    stockAnterior +
                            pedidoAnterior.cantidad
                )

                actualizarInventario(

                    transaccion,

                    tipoNuevo,

                    stockNuevo -
                            pedidoFinal.cantidad
                )
            }

            transaccion.update(

                documentoPedido,

                convertirAMapa(pedidoFinal) + mapOf(

                    "actualizadoEn" to
                            FieldValue.serverTimestamp()
                )
            )

            transaccion.set(

                documentoActividad,

                crearActividad(

                    accion = "EDITAR_PEDIDO",

                    pedidoId = pedido.id,

                    descripcion =
                        "Se modificaron los datos del pedido.",

                    responsableUid = responsableUid,

                    estadoAnterior =
                        pedidoAnterior.estado,

                    estadoNuevo =
                        pedidoFinal.estado
                )
            )

        }.await()
    }

    // =====================================
    // UPDATE - CAMBIAR ESTADO DEL PEDIDO
    // =====================================

    override suspend fun actualizarEstado(
        id: String,
        nuevoEstado: String
    ) {

        require(id.isNotBlank()) {

            "El identificador del pedido es obligatorio."
        }

        require(nuevoEstado in EstadoPedido.estados) {

            "El estado seleccionado no es válido."
        }

        val responsableUid = obtenerResponsable()

        val documentoPedido = pedidos.document(id)

        val documentoActividad = actividades.document()

        firestore.runTransaction { transaccion ->

            val registroActual = transaccion.get(
                documentoPedido
            )

            verificarExistencia(registroActual)

            val estadoActual = registroActual
                .getString("estado").orEmpty()

            require(
                EstadoPedido.siguiente(estadoActual) ==
                        nuevoEstado
            ) {

                "No puedes realizar este cambio de estado."
            }

            transaccion.update(

                documentoPedido,

                mapOf(

                    "estado" to nuevoEstado,

                    "actualizadoEn" to
                            FieldValue.serverTimestamp()
                )
            )

            transaccion.set(

                documentoActividad,

                crearActividad(

                    accion = "CAMBIAR_ESTADO",

                    pedidoId = id,

                    descripcion =
                        "El pedido cambió de estado.",

                    responsableUid = responsableUid,

                    estadoAnterior = estadoActual,

                    estadoNuevo = nuevoEstado
                )
            )

        }.await()
    }

    // =====================================
    // DELETE - ELIMINAR PEDIDO
    // =====================================

    override suspend fun eliminarPedido(
        id: String
    ) {

        require(id.isNotBlank()) {

            "El identificador del pedido es obligatorio."
        }

        val responsableUid = obtenerResponsable()

        val documentoPedido = pedidos.document(id)

        val documentoActividad = actividades.document()

        firestore.runTransaction { transaccion ->

            // Lecturas

            val registroActual = transaccion.get(
                documentoPedido
            )

            verificarExistencia(registroActual)

            val pedido = convertirAPedido(
                registroActual
            )

            require(
                pedido.estado ==
                        EstadoPedido.EN_PREPARACION
            ) {

                "Solo puedes eliminar pedidos en preparación."
            }

            val documentoCliente = clientes.document(
                pedido.clienteId
            )

            val registroCliente = transaccion.get(
                documentoCliente
            )

            val registroInventario = transaccion.get(

                inventario.document(pedido.tipoPizza)
            )

            require(registroCliente.exists()) {

                "El cliente asociado no existe."
            }

            val cantidadPedidos = registroCliente
                .getLong("cantidadPedidos") ?: 0L

            require(cantidadPedidos > 0L) {

                "El contador de pedidos es inconsistente."
            }

            val stockActual = obtenerStock(
                registroInventario
            )

            // Escrituras

            transaccion.delete(documentoPedido)

            transaccion.update(

                documentoCliente,

                "cantidadPedidos",

                cantidadPedidos - 1L
            )

            actualizarInventario(

                transaccion,

                pedido.tipoPizza,

                stockActual + pedido.cantidad
            )

            transaccion.set(

                documentoActividad,

                crearActividad(

                    accion = "ELIMINAR_PEDIDO",

                    pedidoId = id,

                    descripcion =
                        "Se eliminó el pedido y se restituyó su stock.",

                    responsableUid = responsableUid,

                    estadoAnterior = pedido.estado,

                    estadoNuevo = "Eliminado"
                )
            )

        }.await()
    }

    // =====================================
    // VALIDACIONES
    // =====================================

    private fun validarPedido(
        pedido: PedidoRegistrado
    ): PedidoRegistrado {

        require(pedido.clienteId.isNotBlank()) {

            "Debes seleccionar un cliente."
        }

        require(pedido.tipoPizza in OpcionesPizza.tipos) {

            "El tipo de pizza seleccionado no es válido."
        }

        require(pedido.tamano in OpcionesPizza.tamanos) {

            "El tamaño seleccionado no es válido."
        }

        require(
            pedido.cantidad in 1..CANTIDAD_MAXIMA
        ) {

            "La cantidad debe estar entre 1 y $CANTIDAD_MAXIMA."
        }

        require(pedido.ingredientes.isNotEmpty()) {

            "Debes seleccionar al menos un ingrediente."
        }

        require(

            pedido.ingredientes.all {

                it in OpcionesPizza.ingredientes
            }
        ) {

            "Existen ingredientes no válidos."
        }

        return pedido.copy(

            ingredientes =
                pedido.ingredientes.distinct(),

            direccionEntrega =
                pedido.direccionEntrega.trim(),

            preferenciasEntrega =
                pedido.preferenciasEntrega.trim()
        )
    }

    private fun verificarExistencia(
        documento: DocumentSnapshot
    ) {

        if (!documento.exists()) {

            throw FirebaseFirestoreException(

                "El pedido solicitado no existe.",

                FirebaseFirestoreException.Code.NOT_FOUND
            )
        }
    }

    private fun obtenerResponsable(): String {

        return auth.currentUser?.uid

            ?: throw IllegalStateException(

                "No existe una sesión autenticada."
            )
    }

    // =====================================
    // CONTROL DE INVENTARIO
    // =====================================

    private fun obtenerStock(
        documento: DocumentSnapshot
    ): Long {

        if (!documento.exists()) {

            return STOCK_INICIAL
        }

        val stock = documento
            .getLong("unidadesDisponibles")
            ?: throw IllegalStateException(

                "El inventario contiene datos inválidos."
            )

        require(stock >= 0L) {

            "El inventario presenta un stock negativo."
        }

        return stock
    }

    private fun actualizarInventario(

        transaccion: Transaction,

        tipoPizza: String,

        unidades: Long
    ) {

        require(unidades >= 0L) {

            "El stock no puede ser negativo."
        }

        transaccion.set(

            inventario.document(tipoPizza),

            mapOf(

                "nombre" to tipoPizza,

                "unidadesDisponibles" to unidades,

                "actualizadoEn" to
                        FieldValue.serverTimestamp()
            )
        )
    }

    // =====================================
    // HISTORIAL DE ACTIVIDADES
    // =====================================

    private fun crearActividad(

        accion: String,

        pedidoId: String,

        descripcion: String,

        responsableUid: String,

        estadoAnterior: String = "",

        estadoNuevo: String = ""

    ): Map<String, Any> {

        return mapOf(

            "accion" to accion,

            "entidad" to "PEDIDO",

            "entidadId" to pedidoId,

            "descripcion" to descripcion,

            "responsableUid" to responsableUid,

            "estadoAnterior" to estadoAnterior,

            "estadoNuevo" to estadoNuevo,

            "fecha" to FieldValue.serverTimestamp()
        )
    }

    // =====================================
    // CONVERSIÓN DE PEDIDO A MAPA
    // =====================================

    private fun convertirAMapa(
        pedido: PedidoRegistrado
    ): Map<String, Any> {

        return mapOf(

            "clienteId" to pedido.clienteId,

            "clienteNombre" to pedido.clienteNombre,

            "clienteCorreo" to pedido.clienteCorreo,

            "direccionEntrega" to pedido.direccionEntrega,

            "tipoPizza" to pedido.tipoPizza,

            "ingredientes" to pedido.ingredientes,

            "tamano" to pedido.tamano,

            "cantidad" to pedido.cantidad,

            "preferenciasEntrega" to
                    pedido.preferenciasEntrega,

            "estado" to pedido.estado,

            "repartidorUid" to pedido.repartidorUid,

            "repartidorNombre" to pedido.repartidorNombre
        )
    }

    // =====================================
    // CONVERSIÓN DE DOCUMENTO A PEDIDO
    // =====================================

    private fun convertirAPedido(
        documento: DocumentSnapshot
    ): PedidoRegistrado {

        val ingredientes = (
                documento.get("ingredientes") as? List<*>
                )?.filterIsInstance<String>().orEmpty()

        return PedidoRegistrado(

            id = documento.id,

            clienteId = documento
                .getString("clienteId").orEmpty(),

            clienteNombre = documento
                .getString("clienteNombre").orEmpty(),

            clienteCorreo = documento
                .getString("clienteCorreo").orEmpty(),

            direccionEntrega = documento
                .getString("direccionEntrega").orEmpty(),

            tipoPizza = documento
                .getString("tipoPizza").orEmpty(),

            ingredientes = ingredientes,

            tamano = documento
                .getString("tamano").orEmpty(),

            cantidad = documento
                .getLong("cantidad")?.toInt() ?: 0,

            preferenciasEntrega = documento
                .getString("preferenciasEntrega").orEmpty(),

            estado = documento
                .getString("estado").orEmpty(),

            repartidorUid = documento
                .getString("repartidorUid").orEmpty(),

            repartidorNombre = documento
                .getString("repartidorNombre").orEmpty(),

            creadoEnMillis = documento
                .getTimestamp("creadoEn")
                ?.toDate()
                ?.time ?: 0L,

            confirmacionRecepcion = documento
                .getString("confirmacionRecepcion")
                ?: ConfirmacionRecepcion.PENDIENTE,

            fechaConfirmacionRecepcionMillis = documento
                .getTimestamp("fechaConfirmacionRecepcion")
                ?.toDate()
                ?.time ?: 0L
        )
    }
}