package com.example.pizzeriaapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.model.Pedido
import com.example.pizzeriaapp.ui.viewmodel.FormularioPedido

@Composable
fun PantallaPedidos(
    pedidos: List<Pedido>,
    formulario: FormularioPedido,
    onCorreoChange: (String) -> Unit,
    onCantidadChange: (String) -> Unit,
    onRegistrarPedido: () -> Unit,
    modifier: Modifier = Modifier
) {

    // =====================================
    // INTERFAZ DE REGISTRO DE PEDIDOS
    // =====================================

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "Registrar pedido",
            style = MaterialTheme.typography.titleLarge
        )

        // Correo del cliente registrado.
        OutlinedTextField(
            value = formulario.correo,
            onValueChange = onCorreoChange,
            label = { Text("Correo del cliente") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            modifier = Modifier.fillMaxWidth()
        )

        // Cantidad de pizzas solicitadas.
        OutlinedTextField(
            value = formulario.cantidad,
            onValueChange = onCantidadChange,
            label = { Text("Cantidad de pizzas") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            modifier = Modifier.fillMaxWidth()
        )

        // =====================================
        // BOTÓN DE REGISTRO
        // =====================================

        Button(
            onClick = onRegistrarPedido,
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Registrar pedido")
        }

        // =====================================
        // MENSAJES DE ERROR
        // =====================================

        if (formulario.mensaje.isNotBlank()) {

            Text(
                text = formulario.mensaje,
                color = MaterialTheme.colorScheme.error
            )
        }

        // =====================================
        // HISTORIAL DE PEDIDOS
        // =====================================

        HorizontalDivider()

        Text(
            text = "Historial de pedidos",
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            text = "Total de pedidos: ${pedidos.size}",
            style = MaterialTheme.typography.bodyMedium
        )

        if (pedidos.isEmpty()) {

            Text(
                text = "Todavía no hay pedidos registrados.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

        } else {

            // Mostrar primero los pedidos más recientes.
            pedidos.asReversed().forEach { pedido ->

                TarjetaPedido(
                    pedido = pedido
                )
            }
        }
    }
}

// =====================================
// TARJETA INDIVIDUAL DE PEDIDO
// =====================================

@Composable
private fun TarjetaPedido(
    pedido: Pedido,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier.fillMaxWidth()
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

            Text(
                text = "Cliente: ${pedido.cliente.nombre}"
            )

            Text(
                text = "Correo: ${pedido.cliente.correo}"
            )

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