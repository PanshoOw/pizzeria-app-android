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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.model.Pedido

@Composable
fun PantallaPedidos(
    pedidos: List<Pedido>,
    onRegistrarPedido: (String, Int) -> String?,
    modifier: Modifier = Modifier
) {

    // =====================================
    // ESTADOS DEL FORMULARIO
    // =====================================

    var correoPedido by rememberSaveable {
        mutableStateOf("")
    }

    var cantidadPedido by rememberSaveable {
        mutableStateOf("")
    }

    var mensajePedido by rememberSaveable {
        mutableStateOf("")
    }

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
            value = correoPedido,
            onValueChange = { correoPedido = it },
            label = { Text("Correo del cliente") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            modifier = Modifier.fillMaxWidth()
        )

        // Cantidad de pizzas solicitadas.
        OutlinedTextField(
            value = cantidadPedido,
            onValueChange = { cantidadPedido = it },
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
            onClick = {

                val correoIngresado = correoPedido.trim()

                val cantidad = cantidadPedido
                    .trim()
                    .toIntOrNull()

                when {

                    correoIngresado.isBlank() -> {

                        mensajePedido =
                            "Debes ingresar el correo del cliente."
                    }

                    cantidad == null -> {

                        mensajePedido =
                            "Debes ingresar una cantidad numérica válida."
                    }

                    else -> {

                        val resultado = onRegistrarPedido(
                            correoIngresado,
                            cantidad
                        )

                        if (resultado == null) {

                            // Eliminar errores anteriores.
                            mensajePedido = ""

                            // Limpiar únicamente la cantidad.
                            cantidadPedido = ""

                        } else {

                            mensajePedido = resultado
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Registrar pedido")
        }

        // =====================================
        // MENSAJES DE ERROR
        // =====================================

        if (mensajePedido.isNotBlank()) {

            Text(
                text = mensajePedido,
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

            // Identificador del pedido.
            Text(
                text = "Pedido #${pedido.id}",
                style = MaterialTheme.typography.titleMedium
            )

            HorizontalDivider()

            // Información del cliente.
            Text(
                text = "Cliente: ${pedido.cliente.nombre}"
            )

            Text(
                text = "Correo: ${pedido.cliente.correo}"
            )

            // Cantidad solicitada.
            Text(
                text = "Cantidad de pizzas: ${pedido.cantidadPizzas}"
            )

            // Estado actual del pedido.
            Text(
                text = "Estado: ${pedido.estado}",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}