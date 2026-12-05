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
import com.example.pizzeriaapp.model.Cliente
import com.example.pizzeriaapp.ui.viewmodel.FormularioCliente

@Composable
fun PantallaClientes(
    clientes: List<Cliente>,
    formulario: FormularioCliente,
    onNombreChange: (String) -> Unit,
    onContactoChange: (String) -> Unit,
    onDireccionChange: (String) -> Unit,
    onCorreoChange: (String) -> Unit,
    onRegistrarCliente: () -> Unit,
    modifier: Modifier = Modifier
) {

    // =====================================
    // INTERFAZ DE REGISTRO DE CLIENTES
    // =====================================

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "Registrar cliente",
            style = MaterialTheme.typography.titleLarge
        )

        // Nombre completo.
        OutlinedTextField(
            value = formulario.nombre,
            onValueChange = onNombreChange,
            label = { Text("Nombre") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Teléfono de contacto.
        OutlinedTextField(
            value = formulario.contacto,
            onValueChange = onContactoChange,
            label = { Text("Contacto") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone
            ),
            modifier = Modifier.fillMaxWidth()
        )

        // Dirección del cliente.
        OutlinedTextField(
            value = formulario.direccion,
            onValueChange = onDireccionChange,
            label = { Text("Dirección") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Correo electrónico.
        OutlinedTextField(
            value = formulario.correo,
            onValueChange = onCorreoChange,
            label = { Text("Correo electrónico") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            modifier = Modifier.fillMaxWidth()
        )

        // =====================================
        // BOTÓN DE REGISTRO
        // =====================================

        Button(
            onClick = onRegistrarCliente,
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Registrar cliente")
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
    }

    // =====================================
    // LISTADO DE CLIENTES
    // =====================================

    HorizontalDivider()

    Text(
        text = "Clientes registrados",
        style = MaterialTheme.typography.titleLarge
    )

    Text(
        text = "Total de clientes: ${clientes.size}",
        style = MaterialTheme.typography.bodyMedium
    )

    if (clientes.isEmpty()) {

        Text(
            text = "Todavía no hay clientes registrados.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

    } else {

        clientes.forEach { cliente ->

            TarjetaCliente(
                cliente = cliente
            )
        }
    }
}

// =====================================
// TARJETA INDIVIDUAL DE CLIENTE
// =====================================

@Composable
private fun TarjetaCliente(
    cliente: Cliente,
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
                text = cliente.nombre,
                style = MaterialTheme.typography.titleMedium
            )

            HorizontalDivider()

            Text(
                text = "Contacto: ${cliente.contacto}"
            )

            Text(
                text = "Dirección: ${cliente.direccion}"
            )

            Text(
                text = "Correo: ${cliente.correo}"
            )
        }
    }
}