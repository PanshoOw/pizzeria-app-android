package com.example.pizzeriaapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.model.Cliente
import com.example.pizzeriaapp.model.Pedido
import com.example.pizzeriaapp.ui.viewmodel.FormularioPedido
import com.example.pizzeriaapp.utils.validarCantidad
import com.example.pizzeriaapp.utils.validarCorreo

@Composable
fun PantallaPedidos(
    pedidos: List<Pedido>,
    clientes: List<Cliente>,
    formulario: FormularioPedido,
    onCorreoChange: (String) -> Unit,
    onCantidadChange: (String) -> Unit,
    onRegistrarPedido: () -> Unit,
    onCompartirPedidos: (List<Pedido>) -> Unit,
    onActualizarPedido: (Int, String) -> Unit,
    modifier: Modifier = Modifier
) {

    // =====================================
    // VALIDACIONES EN TIEMPO REAL
    // =====================================

    val cantidad = formulario.cantidad.trim().toIntOrNull()

    val errorCorreo = when {

        formulario.correo.isBlank() -> null

        validarCorreo(formulario.correo) != null ->
            validarCorreo(formulario.correo)

        clientes.none {
            it.correo.equals(
                formulario.correo.trim(),
                ignoreCase = true
            )
        } -> "No existe un cliente registrado con ese correo."

        else -> null
    }

    val errorCantidad = when {

        formulario.cantidad.isBlank() -> null

        cantidad == null ->
            "Ingresa una cantidad numérica válida."

        validarCantidad(cantidad) != null ->
            validarCantidad(cantidad)

        cantidad > 10 ->
            "Se permiten como máximo 10 pizzas por pedido."

        else -> null
    }

    val formularioValido =
        formulario.correo.isNotBlank() &&
                formulario.cantidad.isNotBlank() &&
                errorCorreo == null &&
                errorCantidad == null

    // =====================================
    // CONTENEDOR DESPLAZABLE
    // =====================================

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // =====================================
        // FORMULARIO DE PEDIDOS
        // =====================================

        item {

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = "Registrar pedido",
                    style = MaterialTheme.typography.titleLarge
                )

                OutlinedTextField(
                    value = formulario.correo,
                    onValueChange = onCorreoChange,
                    label = { Text("Correo del cliente") },
                    singleLine = true,
                    isError = errorCorreo != null,
                    supportingText = {

                        errorCorreo?.let {
                            Text(it)
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = formulario.cantidad,
                    onValueChange = onCantidadChange,
                    label = { Text("Cantidad de pizzas") },
                    singleLine = true,
                    isError = errorCantidad != null,
                    supportingText = {

                        errorCantidad?.let {
                            Text(it)
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = onRegistrarPedido,
                    enabled = formularioValido,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Registrar pedido")
                }

                if (formulario.mensaje.isNotBlank()) {

                    Text(
                        text = formulario.mensaje,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                HorizontalDivider()

                Text(
                    text = "Historial de pedidos",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = "Total de pedidos: ${pedidos.size}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Button(
                    onClick = {
                        onCompartirPedidos(pedidos)
                    },
                    enabled = pedidos.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Exportar pedidos")
                }
            }
        }

        // =====================================
        // HISTORIAL DINÁMICO DE PEDIDOS
        // =====================================

        if (pedidos.isEmpty()) {

            item {

                Text(
                    text = "Todavía no hay pedidos registrados.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

        } else {

            items(
                items = pedidos.asReversed(),
                key = { pedido -> pedido.id }
            ) { pedido ->

                TarjetaPedido(
                    pedido = pedido,
                    onCompartir = {
                        onCompartirPedidos(listOf(pedido))
                    },
                    onActualizar = { nuevoEstado ->

                        onActualizarPedido(
                            pedido.id,
                            nuevoEstado
                        )
                    }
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
    onCompartir: () -> Unit,
    onActualizar: (String) -> Unit,
    modifier: Modifier = Modifier
) {

    val siguienteEstado = when (pedido.estado) {

        "En preparación" -> "En camino"

        "En camino" -> "Entregado"

        else -> null
    }

    Card(
        modifier = modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Text(
                text = pedido.cliente.nombre,
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = "Pedido #${pedido.id}",
                style = MaterialTheme.typography.labelMedium
            )

            HorizontalDivider()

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

            Button(
                onClick = {

                    siguienteEstado?.let {
                        onActualizar(it)
                    }
                },
                enabled = siguienteEstado != null,
                modifier = Modifier.fillMaxWidth()
            ) {

                Text(
                    text = when (siguienteEstado) {

                        "En camino" -> "Marcar en camino"

                        "Entregado" -> "Marcar como entregado"

                        else -> "Pedido finalizado"
                    }
                )
            }

            OutlinedButton(
                onClick = onCompartir,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Compartir pedido")
            }
        }
    }
}