package com.example.pizzeriaapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.model.Pedido

@Composable
fun PantallaRepartidores(
    pedidos: List<Pedido>,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "Seguimiento de entregas",
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = "Consulta el estado de los pedidos registrados."
        )

        HorizontalDivider()

        if (pedidos.isEmpty()) {

            Text(
                text = "No existen pedidos para realizar seguimiento.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

        } else {

            pedidos.asReversed().forEach { pedido ->

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        Text(
                            text = "Pedido #${pedido.id}",
                            style = MaterialTheme.typography.titleMedium
                        )

                        HorizontalDivider()

                        Text("Cliente: ${pedido.cliente.nombre}")

                        Text("Dirección: ${pedido.cliente.direccion}")

                        Text(
                            text = "Cantidad de pizzas: ${pedido.cantidadPizzas}"
                        )

                        Text(
                            text = "Estado: ${pedido.estado}",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}