package com.example.pizzeriaapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.model.EstadoPedido
import com.example.pizzeriaapp.model.PedidoRegistrado

@Composable
fun PantallaRepartidores(

    pedidos: List<PedidoRegistrado>,

    modifier: Modifier = Modifier

) {

    val enPreparacion = pedidos.count {

        it.estado == EstadoPedido.EN_PREPARACION
    }

    val enCamino = pedidos.count {

        it.estado == EstadoPedido.EN_CAMINO
    }

    val entregados = pedidos.count {

        it.estado == EstadoPedido.ENTREGADO
    }

    LazyColumn(

        modifier = modifier.fillMaxSize(),

        verticalArrangement = Arrangement.spacedBy(12.dp)

    ) {

        item {

            Column(

                verticalArrangement =
                    Arrangement.spacedBy(8.dp)

            ) {

                Text(

                    text = "Seguimiento de entregas",

                    style = MaterialTheme.typography.headlineSmall
                )

                Text(

                    text = "Consulta los estados de los pedidos en tiempo real."
                )

                Card(

                    modifier = Modifier.fillMaxWidth()

                ) {

                    Column(

                        modifier = Modifier.padding(16.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)

                    ) {

                        Text("Total de pedidos: ${pedidos.size}")

                        Text("En preparación: $enPreparacion")

                        Text("En camino: $enCamino")

                        Text("Entregados: $entregados")
                    }
                }

                HorizontalDivider()
            }
        }

        if (pedidos.isEmpty()) {

            item {

                Text(

                    text = "No existen pedidos para realizar seguimiento.",

                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

        } else {

            items(

                items = pedidos,

                key = { it.id }

            ) { pedido ->

                Card(

                    modifier = Modifier.fillMaxWidth()

                ) {

                    Column(

                        modifier = Modifier.padding(16.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)

                    ) {

                        Text(

                            text = "Pedido #${pedido.id.takeLast(8)}",

                            style =
                                MaterialTheme.typography.titleMedium
                        )

                        HorizontalDivider()

                        Text("Cliente: ${pedido.clienteNombre}")

                        Text("Dirección: ${pedido.direccionEntrega}")

                        Text("Pizza: ${pedido.tipoPizza}")

                        Text("Tamaño: ${pedido.tamano}")

                        Text("Cantidad de pizzas: ${pedido.cantidad}")

                        Text(

                            text = "Repartidor: " +
                                    pedido.repartidorNombre.ifBlank {
                                        "Sin asignar"
                                    }
                        )

                        Text(

                            text = "Estado: ${pedido.estado}",

                            color = MaterialTheme.colorScheme.primary,

                            style =
                                MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    }
}