package com.example.pizzeriaapp.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeriaapp.model.EstadoPedido
import com.example.pizzeriaapp.repository.EntregaAsignada
import com.example.pizzeriaapp.repository.PortalRepartidorRepositoryFirestore
import com.example.pizzeriaapp.ui.viewmodel.PortalRepartidorViewModel
import com.example.pizzeriaapp.ui.viewmodel.PortalRepartidorViewModelFactory

@Composable
fun PantallaPortalRepartidor(

    uid: String,

    nombre: String,

    onCerrarSesion: () -> Unit,

    modifier: Modifier = Modifier

) {

    val factory = remember(uid) {

        PortalRepartidorViewModelFactory(

            PortalRepartidorRepositoryFirestore()
        )
    }

    val portalViewModel: PortalRepartidorViewModel = viewModel(

        key = "portal_repartidor_$uid",

        factory = factory
    )

    val estado = portalViewModel.estado

    var entregaSeleccionada by remember(uid) {

        mutableStateOf<EntregaAsignada?>(null)
    }

    // =====================================
    // CONTROL DE OBSERVACIÓN
    // =====================================

    DisposableEffect(portalViewModel) {

        portalViewModel.iniciar()

        onDispose {

            portalViewModel.detener()
        }
    }

    LazyColumn(

        modifier = modifier

            .fillMaxSize()

            .padding(16.dp),

        verticalArrangement = Arrangement.spacedBy(12.dp)

    ) {

        // =====================================
        // IDENTIFICACIÓN DEL REPARTIDOR
        // =====================================

        item {

            Column(

                modifier = Modifier.fillMaxWidth(),

                verticalArrangement =
                    Arrangement.spacedBy(8.dp)

            ) {

                Image(

                    painter = painterResource(
                        R.drawable.logo_pizzeria
                    ),

                    contentDescription = "Logo de Pizzería Shiro",

                    modifier = Modifier

                        .size(90.dp)

                        .align(Alignment.CenterHorizontally)
                )

                Text(

                    text = "Pizzería Shiro\nPortal del repartidor",
                    color = MaterialTheme.colorScheme.secondary,

                    style = MaterialTheme.typography.headlineSmall
                )

                Text(

                    text = "Bienvenido, $nombre",

                    style = MaterialTheme.typography.titleMedium
                )

                Text(

                    text = "Consulta y actualiza tus entregas asignadas."
                )

                OutlinedButton(

                    onClick = onCerrarSesion,

                    enabled = !estado.cargando,

                    modifier = Modifier.fillMaxWidth()

                ) {

                    Text("Cerrar sesión")
                }

                HorizontalDivider()
            }
        }

        // =====================================
        // INDICADORES
        // =====================================

        item {

            Card(

                modifier = Modifier.fillMaxWidth()

            ) {

                Column(

                    modifier = Modifier.padding(16.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)

                ) {

                    Text(

                        text = "Resumen de entregas",

                        style = MaterialTheme.typography.titleLarge
                    )

                    if (estado.datosListos) {

                        Text(

                            "Entregas pendientes: " +
                                    estado.pendientes.size
                        )

                        Text(

                            "Entregas completadas: " +
                                    estado.completadas.size
                        )

                    } else {

                        Text("Información no disponible")
                    }
                }
            }
        }

        // =====================================
        // ESTADOS DE CARGA Y ERRORES
        // =====================================

        item {

            Column(

                verticalArrangement =
                    Arrangement.spacedBy(8.dp)

            ) {

                if (

                    estado.cargando ||

                    (
                            !estado.datosListos &&
                                    estado.errorConexion.isBlank()
                            )

                ) {

                    LinearProgressIndicator(

                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (estado.errorConexion.isNotBlank()) {

                    Text(

                        text = estado.errorConexion,

                        color = MaterialTheme.colorScheme.error
                    )
                }

                if (estado.mensaje.isNotBlank()) {

                    Text(

                        text = estado.mensaje,

                        color = if (estado.esError) {

                            MaterialTheme.colorScheme.error

                        } else {

                            MaterialTheme.colorScheme.primary
                        }
                    )
                }

                OutlinedButton(

                    onClick = portalViewModel::iniciar,

                    enabled = !estado.cargando,

                    modifier = Modifier.fillMaxWidth()

                ) {

                    Text("Actualizar entregas")
                }
            }
        }

        // =====================================
        // NAVEGACIÓN ENTRE ENTREGAS
        // =====================================

        item {

            Row(

                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement = Arrangement.spacedBy(8.dp)

            ) {

                if (estado.mostrarHistorial) {

                    OutlinedButton(

                        onClick = portalViewModel::mostrarPendientes,

                        modifier = Modifier.weight(1f)

                    ) {

                        Text("Pendientes")
                    }

                    Button(

                        onClick = portalViewModel::mostrarHistorial,

                        modifier = Modifier.weight(1f)

                    ) {

                        Text("Historial")
                    }

                } else {

                    Button(

                        onClick = portalViewModel::mostrarPendientes,

                        modifier = Modifier.weight(1f)

                    ) {

                        Text("Pendientes")
                    }

                    OutlinedButton(

                        onClick = portalViewModel::mostrarHistorial,

                        modifier = Modifier.weight(1f)

                    ) {

                        Text("Historial")
                    }
                }
            }
        }

        // =====================================
        // LISTADO DE ENTREGAS
        // =====================================

        if (estado.datosListos) {

            if (estado.entregasVisibles.isEmpty()) {

                item {

                    Text(

                        if (estado.mostrarHistorial) {

                            "Todavía no tienes entregas completadas."

                        } else {

                            "No tienes entregas pendientes."
                        }
                    )
                }
            }

            items(

                items = estado.entregasVisibles,

                key = { it.id }

            ) { entrega ->

                TarjetaEntregaRepartidor(

                    entrega = entrega,

                    habilitado = !estado.cargando,

                    onAvanzarEstado = {

                        entregaSeleccionada = entrega
                    }
                )
            }
        }
    }

    // =====================================
    // CONFIRMACIÓN DE CAMBIO DE ESTADO
    // =====================================

    entregaSeleccionada?.let { seleccion ->

        val entregaActual = estado.entregas.firstOrNull {

            it.id == seleccion.id
        }

        if (

            entregaActual != null &&

            entregaActual.estado == seleccion.estado

        ) {

            val siguiente = EstadoPedido.siguiente(
                entregaActual.estado
            )

            if (siguiente != null) {

                AlertDialog(

                    onDismissRequest = {

                        entregaSeleccionada = null
                    },

                    title = {

                        Text("Confirmar actualización")
                    },

                    text = {

                        Text(

                            "¿Deseas cambiar el estado del pedido " +

                                    "a «$siguiente»?"
                        )
                    },

                    confirmButton = {

                        TextButton(

                            onClick = {

                                entregaSeleccionada = null

                                portalViewModel.avanzarEstado(
                                    entregaActual
                                )
                            },

                            enabled = !estado.cargando

                        ) {

                            Text("Confirmar")
                        }
                    },

                    dismissButton = {

                        TextButton(

                            onClick = {

                                entregaSeleccionada = null
                            }

                        ) {

                            Text("Cancelar")
                        }
                    }
                )
            }
        }
    }
}

// =====================================
// TARJETA DE ENTREGA
// =====================================

@Composable
private fun TarjetaEntregaRepartidor(

    entrega: EntregaAsignada,

    habilitado: Boolean,

    onAvanzarEstado: () -> Unit

) {

    val siguiente = EstadoPedido.siguiente(
        entrega.estado
    )

    Card(

        modifier = Modifier.fillMaxWidth()

    ) {

        Column(

            modifier = Modifier.padding(16.dp),

            verticalArrangement = Arrangement.spacedBy(8.dp)

        ) {

            Text(

                text = "Pedido #${entrega.id.takeLast(8)}",

                style = MaterialTheme.typography.titleLarge
            )

            HorizontalDivider()

            Text("Cliente: ${entrega.clienteNombre}")

            Text("Dirección: ${entrega.direccionEntrega}")

            Text("Pizza: ${entrega.tipoPizza}")

            Text("Tamaño: ${entrega.tamano}")

            Text("Cantidad: ${entrega.cantidad}")

            Text(

                "Preferencias de entrega: " +

                        entrega.preferenciasEntrega.ifBlank {

                            "Sin preferencias"
                        }
            )

            Text(

                text = "Estado: ${entrega.estado}",

                color = MaterialTheme.colorScheme.primary,

                style = MaterialTheme.typography.titleMedium
            )

            if (siguiente != null) {

                Button(

                    onClick = onAvanzarEstado,

                    enabled = habilitado,

                    modifier = Modifier.fillMaxWidth()

                ) {

                    Text(

                        when (siguiente) {

                            EstadoPedido.EN_CAMINO ->
                                "Iniciar entrega"

                            EstadoPedido.ENTREGADO ->
                                "Confirmar entrega"

                            else ->
                                "Actualizar estado"
                        }
                    )
                }
            }
        }
    }
}