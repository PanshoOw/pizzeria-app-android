package com.example.pizzeriaapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.model.EstadoPedido
import com.example.pizzeriaapp.model.PedidoRegistrado
import com.example.pizzeriaapp.ui.viewmodel.GestionEntregasViewModel

@Composable
fun PantallaGestionEntregas(

    viewModel: GestionEntregasViewModel,

    modifier: Modifier = Modifier

) {

    val estado = viewModel.estado

    var pedidoSeleccionado by remember {

        mutableStateOf<String?>(null)
    }

    val pedidoActual = estado.pedidos.firstOrNull {

        it.id == pedidoSeleccionado
    }

    val sinAsignar = estado.pedidos.count {

        it.repartidorUid.isBlank() &&

                it.estado == EstadoPedido.EN_PREPARACION
    }

    val enPreparacion = estado.pedidos.count {

        it.estado == EstadoPedido.EN_PREPARACION
    }

    val enCamino = estado.pedidos.count {

        it.estado == EstadoPedido.EN_CAMINO
    }

    val entregados = estado.pedidos.count {

        it.estado == EstadoPedido.ENTREGADO
    }

    LazyColumn(

        modifier = modifier.fillMaxSize(),

        verticalArrangement = Arrangement.spacedBy(12.dp)

    ) {

        // =====================================
        // RESUMEN DE ENTREGAS
        // =====================================

        item {

            Column(

                verticalArrangement =
                    Arrangement.spacedBy(8.dp)

            ) {

                Text(

                    text = "Coordinación de repartidores",

                    style = MaterialTheme.typography.headlineSmall
                )

                Text(

                    text = "Asigna repartidores y supervisa las entregas."
                )

                Card(

                    modifier = Modifier.fillMaxWidth()

                ) {

                    Column(

                        modifier = Modifier.padding(16.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)

                    ) {

                        if (estado.repartidoresListos) {

                            Text(

                                "Repartidores activos: " +
                                        estado.repartidores.size
                            )

                        } else {

                            Text("Repartidores: No disponible")
                        }

                        if (estado.pedidosListos) {

                            Text("Pedidos sin asignar: $sinAsignar")

                            Text("En preparación: $enPreparacion")

                            Text("En camino: $enCamino")

                            Text("Entregados: $entregados")

                        } else {

                            Text("Esperando información de pedidos...")
                        }
                    }
                }

                if (

                    estado.cargando ||

                    (
                            !estado.pedidosListos &&
                                    estado.errorPedidos.isBlank()
                            ) ||

                    (
                            !estado.repartidoresListos &&
                                    estado.errorRepartidores.isBlank()
                            )

                ) {

                    LinearProgressIndicator(

                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (estado.errorPedidos.isNotBlank()) {

                    Text(

                        text = estado.errorPedidos,

                        color = MaterialTheme.colorScheme.error
                    )
                }

                if (estado.errorRepartidores.isNotBlank()) {

                    Text(

                        text = estado.errorRepartidores,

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

                    onClick = viewModel::iniciar,

                    enabled = !estado.cargando,

                    modifier = Modifier.fillMaxWidth()

                ) {

                    Text("Actualizar información")
                }

                HorizontalDivider()
            }
        }

        // =====================================
        // REPARTIDORES ACTIVOS
        // =====================================

        if (estado.repartidoresListos) {

            item {

                Text(

                    text = "Repartidores activos",

                    style = MaterialTheme.typography.titleLarge
                )
            }

            if (estado.repartidores.isEmpty()) {

                item {

                    Text("No existen repartidores activos.")
                }
            }

            items(

                items = estado.repartidores,

                key = { "repartidor_${it.uid}" }

            ) { repartidor ->

                val pedidosAsignados = estado.pedidos.count {

                    it.repartidorUid == repartidor.uid &&

                            it.estado != EstadoPedido.ENTREGADO
                }

                Card(

                    modifier = Modifier.fillMaxWidth()

                ) {

                    Column(

                        modifier = Modifier.padding(16.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(6.dp)

                    ) {

                        Text(

                            text = repartidor.nombre,

                            style =
                                MaterialTheme.typography.titleMedium
                        )

                        Text(

                            text = "Estado: Activo",

                            color = MaterialTheme.colorScheme.primary
                        )

                        Text(

                            if (estado.pedidosListos) {

                                "Pedidos pendientes: $pedidosAsignados"

                            } else {

                                "Pedidos pendientes: No disponible"
                            }
                        )
                    }
                }
            }
        }

        // =====================================
        // LISTADO DE PEDIDOS
        // =====================================

        item {

            HorizontalDivider()

            Text(

                text = "Seguimiento de pedidos",

                style = MaterialTheme.typography.titleLarge
            )
        }

        if (estado.pedidosListos) {

            if (estado.pedidos.isEmpty()) {

                item {

                    Text("No existen pedidos registrados.")
                }
            }

            items(

                items = estado.pedidos,

                key = { "pedido_${it.id}" }

            ) { pedido ->

                TarjetaEntregaAdministrativa(

                    pedido = pedido,

                    habilitado = !estado.cargando &&
                            estado.repartidoresListos &&
                            estado.repartidores.isNotEmpty(),

                    onAsignar = {

                        pedidoSeleccionado = pedido.id
                    }
                )
            }
        }
    }

    // =====================================
    // DIÁLOGO DE ASIGNACIÓN
    // =====================================

    if (

        pedidoSeleccionado != null &&

        pedidoActual != null &&

        pedidoActual.estado == EstadoPedido.EN_PREPARACION

    ) {

        val opciones = estado.repartidores.filter {

            it.uid != pedidoActual.repartidorUid
        }

        AlertDialog(

            onDismissRequest = {

                pedidoSeleccionado = null
            },

            title = {

                Text("Seleccionar repartidor")
            },

            text = {

                Column(

                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)

                ) {

                    Text(

                        "Pedido de ${pedidoActual.clienteNombre}"
                    )

                    Text(

                        "Repartidor actual: " +

                                pedidoActual.repartidorNombre.ifBlank {

                                    "Sin asignar"
                                }
                    )

                    HorizontalDivider()

                    if (opciones.isEmpty()) {

                        Text(

                            "No hay otros repartidores disponibles."
                        )

                    } else {

                        opciones.forEach { repartidor ->

                            OutlinedButton(

                                onClick = {

                                    pedidoSeleccionado = null

                                    viewModel.asignarRepartidor(

                                        pedidoActual.id,

                                        repartidor.uid
                                    )
                                },

                                enabled = !estado.cargando,

                                modifier = Modifier.fillMaxWidth()

                            ) {

                                Text(repartidor.nombre)
                            }
                        }
                    }
                }
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        pedidoSeleccionado = null
                    }

                ) {

                    Text("Cancelar")
                }
            }
        )
    }
}

// =====================================
// TARJETA ADMINISTRATIVA DE ENTREGA
// =====================================

@Composable
private fun TarjetaEntregaAdministrativa(

    pedido: PedidoRegistrado,

    habilitado: Boolean,

    onAsignar: () -> Unit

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

                style = MaterialTheme.typography.titleMedium
            )

            HorizontalDivider()

            Text("Cliente: ${pedido.clienteNombre}")

            Text("Dirección: ${pedido.direccionEntrega}")

            Text("Pizza: ${pedido.tipoPizza}")

            Text("Tamaño: ${pedido.tamano}")

            Text("Cantidad: ${pedido.cantidad}")

            Text(

                "Preferencias: " +

                        pedido.preferenciasEntrega.ifBlank {

                            "Sin preferencias"
                        }
            )

            Text(

                text = "Estado: ${pedido.estado}",

                color = MaterialTheme.colorScheme.primary,

                style = MaterialTheme.typography.titleMedium
            )

            IndicadorConfirmacionRecepcion(pedido)

            Text(

                text = "Repartidor: " +

                        pedido.repartidorNombre.ifBlank {

                            "Sin asignar"
                        },

                style = MaterialTheme.typography.titleMedium
            )

            if (

                pedido.estado == EstadoPedido.EN_PREPARACION

            ) {

                Button(

                    onClick = onAsignar,

                    enabled = habilitado,

                    modifier = Modifier.fillMaxWidth()

                ) {

                    Text(

                        if (pedido.repartidorUid.isBlank()) {

                            "Asignar repartidor"

                        } else {

                            "Cambiar repartidor"
                        }
                    )
                }
            }
        }
    }
}