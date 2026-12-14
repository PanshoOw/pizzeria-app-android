package com.example.pizzeriaapp.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeriaapp.model.ConfirmacionRecepcion
import com.example.pizzeriaapp.model.EstadoPedido
import com.example.pizzeriaapp.model.PedidoRegistrado
import com.example.pizzeriaapp.model.Promocion
import com.example.pizzeriaapp.repository.PortalClienteRepositoryFirestore
import com.example.pizzeriaapp.repository.PromocionRepositoryFirestore
import com.example.pizzeriaapp.ui.viewmodel.PortalClienteViewModel
import com.example.pizzeriaapp.ui.viewmodel.PortalClienteViewModelFactory
import com.example.pizzeriaapp.ui.viewmodel.PromocionesClienteViewModel
import com.example.pizzeriaapp.ui.viewmodel.PromocionesClienteViewModelFactory
import java.text.DateFormat
import java.util.Date

// =====================================
// PORTAL DEL CLIENTE
// =====================================

@Composable
fun PantallaPortalCliente(

    uid: String,
    clienteId: String,
    nombre: String,
    onCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier

) {

    val context = LocalContext.current

    // =====================================
    // VIEWMODEL DE PEDIDOS
    // =====================================

    val factoryPedidos = remember(uid, clienteId) {

        PortalClienteViewModelFactory(

            PortalClienteRepositoryFirestore(
                uid = uid,
                clienteId = clienteId
            )
        )
    }

    val portalViewModel: PortalClienteViewModel = viewModel(

        key = "portal_cliente_${uid}_$clienteId",

        factory = factoryPedidos
    )

    val estado = portalViewModel.estado

    // =====================================
    // VIEWMODEL DE PROMOCIONES
    // =====================================

    val factoryPromociones = remember(uid) {

        PromocionesClienteViewModelFactory(

            PromocionRepositoryFirestore(uid)
        )
    }

    val promocionesViewModel: PromocionesClienteViewModel = viewModel(

        key = "promociones_cliente_$uid",

        factory = factoryPromociones
    )

    val estadoPromociones = promocionesViewModel.estado

    var mostrarPromociones by remember(uid, clienteId) {

        mutableStateOf(false)
    }

    // =====================================
    // ESTADO DEL DIÁLOGO DE CONFIRMACIÓN
    // =====================================

    var respuestaPendiente by remember(uid, clienteId) {

        mutableStateOf<Pair<String, String>?>(null)
    }

    // =====================================
    // NOTIFICACIONES DE PROMOCIONES
    // =====================================

    val notificacionesPromociones = remember(uid, clienteId) {

        NotificacionesPromocionesCliente(

            context = context.applicationContext,

            uid = uid
        )
    }

    // =====================================
    // CONTROL DE OBSERVACIONES
    // =====================================

    DisposableEffect(portalViewModel, promocionesViewModel) {

        portalViewModel.iniciar()

        promocionesViewModel.iniciar()

        onDispose {

            portalViewModel.detener()

            promocionesViewModel.detener()
        }
    }

    // =====================================
    // NOTIFICACIONES AUTOMÁTICAS
    // =====================================

    LaunchedEffect(

        notificacionesPromociones,

        estadoPromociones.datosListos,

        estadoPromociones.promociones

    ) {

        if (estadoPromociones.datosListos) {

            notificacionesPromociones.procesarPromociones(

                estadoPromociones.promociones
            )
        }
    }

    // =====================================
    // DIÁLOGO DE CONFIRMACIÓN
    // =====================================

    respuestaPendiente?.let { (pedidoId, respuesta) ->

        val recepcionConfirmada =
            respuesta == ConfirmacionRecepcion.CONFIRMADA

        val pedidoDisponible = estado.datosListos &&
                estado.pedidos.any {

                    it.id == pedidoId &&
                            it.requiereConfirmacionRecepcion

                } &&
                pedidoId !in estado.confirmacionesRegistradas &&
                estado.confirmandoPedidoId == null

        AlertDialog(

            onDismissRequest = {

                respuestaPendiente = null
            },

            title = {

                Text(

                    if (recepcionConfirmada) {

                        "Confirmar recepción"

                    } else {

                        "Informar pedido no recibido"
                    }
                )
            },

            text = {

                Text(

                    if (recepcionConfirmada) {

                        "¿Confirmas que recibiste tu pedido correctamente? " +
                                "Una vez registrada, esta respuesta no podrá modificarse."

                    } else {

                        "¿Confirmas que no recibiste tu pedido? " +
                                "La pizzería tendrá acceso a esta información. " +
                                "Una vez registrada, esta respuesta no podrá modificarse."
                    }
                )
            },

            confirmButton = {

                TextButton(

                    enabled = pedidoDisponible,

                    onClick = {

                        respuestaPendiente = null

                        portalViewModel.confirmarRecepcion(

                            pedidoId = pedidoId,

                            respuesta = respuesta
                        )
                    }

                ) {

                    Text(

                        text = "Confirmar",

                        color = if (recepcionConfirmada) {

                            MaterialTheme.colorScheme.secondary

                        } else {

                            MaterialTheme.colorScheme.error
                        }
                    )
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {

                        respuestaPendiente = null
                    }

                ) {

                    Text("Cancelar")
                }
            }
        )
    }

    // =====================================
    // INTERFAZ PRINCIPAL
    // =====================================

    Column(

        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),

        verticalArrangement = Arrangement.spacedBy(12.dp)

    ) {

        // Las notificaciones permanecen activas
        // independientemente del desplazamiento.

        ControlNotificacionesCliente(

            uid = uid,

            clienteId = clienteId,

            estado = estado
        )

        HorizontalDivider()

        LazyColumn(

            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),

            verticalArrangement = Arrangement.spacedBy(12.dp)

        ) {

            // =====================================
            // ENCABEZADO
            // =====================================

            item {

                Column(

                    modifier = Modifier.fillMaxWidth(),

                    verticalArrangement = Arrangement.spacedBy(8.dp)

                ) {

                    Image(

                        painter = painterResource(
                            R.drawable.logo_pizzeria
                        ),

                        contentDescription = "Logotipo de Pizzería Shiro",

                        modifier = Modifier
                            .size(80.dp)
                            .align(Alignment.CenterHorizontally)
                    )

                    Text(

                        text = "Pizzería Shiro",

                        color = MaterialTheme.colorScheme.secondary,

                        style = MaterialTheme.typography.headlineMedium
                    )

                    Text(

                        text = "Portal del cliente",

                        style = MaterialTheme.typography.titleLarge
                    )

                    Text("Bienvenido, $nombre")

                    Text(

                        "Consulta tus pedidos, historial de compras " +
                                "y promociones especiales."
                    )

                    OutlinedButton(

                        onClick = onCerrarSesion,

                        modifier = Modifier.fillMaxWidth()

                    ) {

                        Text("Cerrar sesión")
                    }

                    HorizontalDivider()
                }
            }

            // =====================================
            // AVISO DE CONFIRMACIONES PENDIENTES
            // =====================================

            if (estado.datosListos &&
                estado.confirmacionesPendientes > 0
            ) {

                item {

                    Card(

                        modifier = Modifier.fillMaxWidth(),

                        colors = CardDefaults.cardColors(

                            containerColor =
                                MaterialTheme.colorScheme.secondaryContainer,

                            contentColor =
                                MaterialTheme.colorScheme.onSecondaryContainer
                        )

                    ) {

                        Column(

                            modifier = Modifier.padding(16.dp),

                            verticalArrangement =
                                Arrangement.spacedBy(8.dp)

                        ) {

                            Text(

                                text = "Confirmaciones pendientes",

                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(

                                if (estado.confirmacionesPendientes == 1) {

                                    "Tienes un pedido pendiente de confirmar."

                                } else {

                                    "Tienes ${estado.confirmacionesPendientes} " +
                                            "pedidos pendientes de confirmar."
                                }
                            )

                            Button(

                                onClick = {

                                    mostrarPromociones = false

                                    portalViewModel.mostrarHistorial()
                                },

                                colors = ButtonDefaults.buttonColors(

                                    containerColor =
                                        MaterialTheme.colorScheme.secondary,

                                    contentColor =
                                        MaterialTheme.colorScheme.onSecondary
                                ),

                                modifier = Modifier.fillMaxWidth()

                            ) {

                                Text("Revisar entregas")
                            }
                        }
                    }
                }
            }

            // =====================================
            // MENSAJES DE CONFIRMACIÓN
            // =====================================

            if (estado.mensajeConfirmacion.isNotBlank()) {

                item {

                    Card(

                        modifier = Modifier.fillMaxWidth(),

                        colors = CardDefaults.cardColors(

                            containerColor =
                                MaterialTheme.colorScheme.secondaryContainer,

                            contentColor =
                                MaterialTheme.colorScheme.onSecondaryContainer
                        )

                    ) {

                        Column(

                            modifier = Modifier.padding(16.dp)

                        ) {

                            Text(estado.mensajeConfirmacion)

                            TextButton(

                                onClick =
                                    portalViewModel::limpiarMensajesConfirmacion

                            ) {

                                Text("Aceptar")
                            }
                        }
                    }
                }
            }

            if (estado.errorConfirmacion.isNotBlank()) {

                item {

                    Card(

                        modifier = Modifier.fillMaxWidth(),

                        colors = CardDefaults.cardColors(

                            containerColor =
                                MaterialTheme.colorScheme.errorContainer,

                            contentColor =
                                MaterialTheme.colorScheme.onErrorContainer
                        )

                    ) {

                        Column(

                            modifier = Modifier.padding(16.dp)

                        ) {

                            Text(estado.errorConfirmacion)

                            TextButton(

                                onClick =
                                    portalViewModel::limpiarMensajesConfirmacion

                            ) {

                                Text("Cerrar")
                            }
                        }
                    }
                }
            }

            // =====================================
            // CATEGORÍAS DEL PORTAL
            // =====================================

            item {

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement = Arrangement.spacedBy(6.dp)

                ) {

                    BotonCategoriaCliente(

                        texto = "En curso",

                        seleccionado = !mostrarPromociones &&
                                !estado.mostrarHistorial,

                        onClick = {

                            mostrarPromociones = false

                            portalViewModel.mostrarActivos()
                        },

                        modifier = Modifier.weight(1f)
                    )

                    BotonCategoriaCliente(

                        texto = "Historial",

                        seleccionado = !mostrarPromociones &&
                                estado.mostrarHistorial,

                        onClick = {

                            mostrarPromociones = false

                            portalViewModel.mostrarHistorial()
                        },

                        modifier = Modifier.weight(1f)
                    )

                    BotonCategoriaCliente(

                        texto = "Promociones",

                        seleccionado = mostrarPromociones,

                        onClick = {

                            mostrarPromociones = true
                        },

                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // =====================================
            // SECCIÓN DE PROMOCIONES
            // =====================================

            if (mostrarPromociones) {

                item {

                    Column(

                        verticalArrangement = Arrangement.spacedBy(8.dp)

                    ) {

                        Text(

                            text = "Promociones especiales",

                            color = MaterialTheme.colorScheme.secondary,

                            style = MaterialTheme.typography.titleLarge
                        )

                        AnimatedVisibility(

                            visible = estadoPromociones.cargando,

                            enter = fadeIn(),

                            exit = fadeOut()

                        ) {

                            LinearProgressIndicator(

                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (estadoPromociones.cargando) {

                            Text("Consultando promociones...")
                        }

                        if (estadoPromociones.esperandoServidor) {

                            Text(

                                text = "Esperando confirmación del servidor.",

                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        if (estadoPromociones.error.isNotBlank()) {

                            Text(

                                text = estadoPromociones.error,

                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        OutlinedButton(

                            onClick = promocionesViewModel::iniciar,

                            modifier = Modifier.fillMaxWidth()

                        ) {

                            Text("Actualizar promociones")
                        }
                    }
                }

                if (estadoPromociones.datosListos) {

                    if (estadoPromociones.promociones.isEmpty()) {

                        item {

                            Text(
                                "Actualmente no hay promociones disponibles."
                            )
                        }
                    }

                    items(

                        items = estadoPromociones.promociones,

                        key = { "promocion_${it.id}" }

                    ) { promocion ->

                        TarjetaPromocionCliente(promocion)
                    }
                }

            } else {

                // =====================================
                // SECCIÓN DE PEDIDOS
                // =====================================

                item {

                    Column(

                        verticalArrangement = Arrangement.spacedBy(8.dp)

                    ) {

                        AnimatedVisibility(

                            visible = estado.cargando,

                            enter = fadeIn(),

                            exit = fadeOut()

                        ) {

                            LinearProgressIndicator(

                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (estado.cargando) {

                            Text("Consultando tus pedidos...")
                        }

                        if (estado.esperandoServidor) {

                            Text(

                                text = "Esperando confirmación del servidor. " +
                                        "Comprueba tu conexión si el mensaje persiste.",

                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        if (estado.error.isNotBlank()) {

                            Text(

                                text = estado.error,

                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        OutlinedButton(

                            onClick = portalViewModel::iniciar,

                            modifier = Modifier.fillMaxWidth()

                        ) {

                            Text("Actualizar pedidos")
                        }
                    }
                }

                if (estado.datosListos) {

                    if (estado.pedidosVisibles.isEmpty()) {

                        item {

                            Text(

                                if (estado.mostrarHistorial) {

                                    "Todavía no tienes pedidos entregados."

                                } else {

                                    "No tienes pedidos en curso."
                                }
                            )
                        }
                    }

                    items(

                        items = estado.pedidosVisibles,

                        key = { "pedido_${it.id}" }

                    ) { pedido ->

                        TarjetaPedidoCliente(

                            pedido = pedido,

                            procesandoConfirmacion =
                                estado.confirmandoPedidoId == pedido.id,

                            confirmacionesBloqueadas =
                                estado.confirmandoPedidoId != null,

                            respuestaRegistrada =
                                pedido.id in estado.confirmacionesRegistradas,

                            onConfirmarRecepcion = { respuesta ->

                                portalViewModel.limpiarMensajesConfirmacion()

                                respuestaPendiente =
                                    pedido.id to respuesta
                            }
                        )
                    }
                }
            }
        }
    }
}

// =====================================
// BOTÓN DE CATEGORÍA
// =====================================

@Composable
private fun BotonCategoriaCliente(

    texto: String,

    seleccionado: Boolean,

    onClick: () -> Unit,

    modifier: Modifier = Modifier

) {

    val padding = PaddingValues(

        horizontal = 8.dp,

        vertical = 8.dp
    )

    if (seleccionado) {

        Button(

            onClick = onClick,

            modifier = modifier,

            contentPadding = padding

        ) {

            Text(

                text = texto,

                style = MaterialTheme.typography.labelMedium
            )
        }

    } else {

        OutlinedButton(

            onClick = onClick,

            modifier = modifier,

            contentPadding = padding

        ) {

            Text(

                text = texto,

                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

// =====================================
// TARJETA DE PROMOCIONES
// =====================================

@Composable
private fun TarjetaPromocionCliente(

    promocion: Promocion

) {

    Card(

        modifier = Modifier.fillMaxWidth(),

        colors = CardDefaults.cardColors(

            containerColor =
                MaterialTheme.colorScheme.secondaryContainer,

            contentColor =
                MaterialTheme.colorScheme.onSecondaryContainer
        )

    ) {

        Column(

            modifier = Modifier.padding(16.dp),

            verticalArrangement = Arrangement.spacedBy(8.dp)

        ) {

            Text(

                text = "Oferta especial",

                style = MaterialTheme.typography.labelLarge
            )

            Text(

                text = promocion.titulo,

                style = MaterialTheme.typography.titleLarge
            )

            HorizontalDivider()

            Text(

                text = promocion.descripcion,

                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

// =====================================
// TARJETA DE INFORMACIÓN DEL PEDIDO
// =====================================

@Composable
private fun TarjetaPedidoCliente(

    pedido: PedidoRegistrado,

    procesandoConfirmacion: Boolean,

    confirmacionesBloqueadas: Boolean,

    respuestaRegistrada: Boolean,

    onConfirmarRecepcion: (String) -> Unit

) {

    Card(

        modifier = Modifier.fillMaxWidth()

    ) {

        Column(

            modifier = Modifier.padding(16.dp),

            verticalArrangement = Arrangement.spacedBy(8.dp)

        ) {

            Text(

                text = "Pedido #${pedido.id.takeLast(8)}",

                style = MaterialTheme.typography.titleLarge
            )

            if (pedido.creadoEnMillis > 0L) {

                Text(

                    "Fecha: ${formatearFechaCliente(pedido.creadoEnMillis)}"
                )
            }

            HorizontalDivider()

            Text("Pizza: ${pedido.tipoPizza}")

            Text(

                "Ingredientes: ${
                    pedido.ingredientes
                        .joinToString(", ")
                        .ifBlank { "Sin información" }
                }"
            )

            Text("Tamaño: ${pedido.tamano}")

            Text("Cantidad: ${pedido.cantidad}")

            Text("Dirección: ${pedido.direccionEntrega}")

            Text(

                "Preferencias: ${
                    pedido.preferenciasEntrega
                        .ifBlank { "Sin preferencias" }
                }"
            )

            HorizontalDivider()

            Text(

                text = "Estado: ${
                    pedido.estado.ifBlank { "Sin información" }
                }",

                style = MaterialTheme.typography.titleMedium,

                color = if (pedido.estado == EstadoPedido.ENTREGADO) {

                    MaterialTheme.colorScheme.secondary

                } else {

                    MaterialTheme.colorScheme.primary
                }
            )

            val descripcion = when (pedido.estado) {

                EstadoPedido.EN_PREPARACION ->

                    "Estamos preparando tu pedido."

                EstadoPedido.EN_CAMINO ->

                    "Tu pedido está en camino a la dirección de entrega."

                EstadoPedido.ENTREGADO ->

                    "La pizzería registró tu pedido como entregado."

                else ->

                    "Consulta nuevamente para conocer las novedades."
            }

            Text(descripcion)

            // =====================================
            // CONFIRMACIÓN DE RECEPCIÓN
            // =====================================

            if (pedido.estado == EstadoPedido.ENTREGADO) {

                HorizontalDivider()

                SeccionConfirmacionRecepcion(

                    pedido = pedido,

                    procesandoConfirmacion = procesandoConfirmacion,

                    confirmacionesBloqueadas = confirmacionesBloqueadas,

                    respuestaRegistrada = respuestaRegistrada,

                    onConfirmarRecepcion = onConfirmarRecepcion
                )
            }
        }
    }
}

// =====================================
// SECCIÓN DE CONFIRMACIÓN DE RECEPCIÓN
// =====================================

@Composable
private fun SeccionConfirmacionRecepcion(

    pedido: PedidoRegistrado,

    procesandoConfirmacion: Boolean,

    confirmacionesBloqueadas: Boolean,

    respuestaRegistrada: Boolean,

    onConfirmarRecepcion: (String) -> Unit

) {

    Text(

        text = "Confirmación de recepción",

        style = MaterialTheme.typography.titleMedium
    )

    when (pedido.confirmacionRecepcion) {

        ConfirmacionRecepcion.CONFIRMADA -> {

            Text(

                text = "Recepción confirmada",

                color = MaterialTheme.colorScheme.secondary,

                style = MaterialTheme.typography.titleSmall
            )

            Text("Gracias por confirmar que recibiste tu pedido.")
        }

        ConfirmacionRecepcion.NO_RECIBIDA -> {

            Text(

                text = "Pedido no recibido",

                color = MaterialTheme.colorScheme.error,

                style = MaterialTheme.typography.titleSmall
            )

            Text(

                "Tu respuesta fue registrada y está disponible " +
                        "para la administración de la pizzería."
            )
        }

        ConfirmacionRecepcion.PENDIENTE -> {

            when {

                respuestaRegistrada -> {

                    Text("Respuesta registrada correctamente.")
                }

                procesandoConfirmacion -> {

                    LinearProgressIndicator(

                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Registrando tu respuesta...")
                }

                else -> {

                    Text("¿Recibiste correctamente tu pedido?")

                    Button(

                        enabled = !confirmacionesBloqueadas,

                        onClick = {

                            onConfirmarRecepcion(
                                ConfirmacionRecepcion.CONFIRMADA
                            )
                        },

                        modifier = Modifier.fillMaxWidth(),

                        colors = ButtonDefaults.buttonColors(

                            containerColor =
                                MaterialTheme.colorScheme.secondary,

                            contentColor =
                                MaterialTheme.colorScheme.onSecondary
                        )

                    ) {

                        Text("Confirmar recepción")
                    }

                    OutlinedButton(

                        enabled = !confirmacionesBloqueadas,

                        onClick = {

                            onConfirmarRecepcion(
                                ConfirmacionRecepcion.NO_RECIBIDA
                            )
                        },

                        modifier = Modifier.fillMaxWidth(),

                        colors = ButtonDefaults.outlinedButtonColors(

                            contentColor =
                                MaterialTheme.colorScheme.error
                        )

                    ) {

                        Text("No he recibido mi pedido")
                    }
                }
            }
        }

        else -> {

            Text(

                text = "Estado de confirmación desconocido.",

                color = MaterialTheme.colorScheme.error
            )
        }
    }

    if (pedido.fechaConfirmacionRecepcionMillis > 0L) {

        Text(

            text = "Respuesta registrada: ${
                formatearFechaCliente(
                    pedido.fechaConfirmacionRecepcionMillis
                )
            }",

            style = MaterialTheme.typography.bodySmall
        )
    }
}

// =====================================
// FORMATO DE FECHAS
// =====================================

private fun formatearFechaCliente(millis: Long): String {

    return DateFormat.getDateTimeInstance(

        DateFormat.SHORT,

        DateFormat.SHORT

    ).format(Date(millis))
}