package com.example.pizzeriaapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.model.ClienteRegistrado
import com.example.pizzeriaapp.ui.viewmodel.EstadoClientes
import kotlinx.coroutines.launch

@Composable
fun PantallaClientes(
    estado: EstadoClientes,
    onFormularioChange: (ClienteRegistrado) -> Unit,
    onGuardar: () -> Unit,
    onSeleccionar: (ClienteRegistrado) -> Unit,
    onCancelar: () -> Unit,
    onEliminar: (String) -> Unit,
    onBusquedaChange: (String) -> Unit,
    onCambiarOrdenamiento: () -> Unit,
    onActualizarListado: () -> Unit,
    modifier: Modifier = Modifier
) {

    val formulario = estado.formulario

    val editando = formulario.id.isNotBlank()

    val estadoLista = rememberLazyListState()

    val scope = rememberCoroutineScope()

    var clientePorEliminar by remember {

        mutableStateOf<ClienteRegistrado?>(null)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = estadoLista,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // =====================================
        // FORMULARIO DE CLIENTES
        // =====================================

        item {

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = if (editando) {
                        "Editar cliente"
                    } else {
                        "Registrar cliente"
                    },
                    style = MaterialTheme.typography.titleLarge
                )

                OutlinedTextField(
                    value = formulario.nombre,
                    onValueChange = {

                        onFormularioChange(
                            formulario.copy(nombre = it)
                        )
                    },
                    label = { Text("Nombre completo") },
                    enabled = !estado.cargando,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = formulario.contacto,
                    onValueChange = {

                        onFormularioChange(
                            formulario.copy(contacto = it)
                        )
                    },
                    label = { Text("Contacto") },
                    enabled = !estado.cargando,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = formulario.direccion,
                    onValueChange = {

                        onFormularioChange(
                            formulario.copy(direccion = it)
                        )
                    },
                    label = { Text("Dirección") },
                    enabled = !estado.cargando,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = formulario.correo,
                    onValueChange = {

                        onFormularioChange(
                            formulario.copy(correo = it)
                        )
                    },
                    label = { Text("Correo electrónico") },
                    enabled = !estado.cargando,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = formulario.preferencias,
                    onValueChange = {

                        onFormularioChange(
                            formulario.copy(preferencias = it)
                        )
                    },
                    label = { Text("Preferencias de compra") },
                    enabled = !estado.cargando,
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = onGuardar,
                    enabled = !estado.cargando,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        if (editando) {
                            "Guardar cambios"
                        } else {
                            "Registrar cliente"
                        }
                    )
                }

                if (editando) {

                    OutlinedButton(
                        onClick = onCancelar,
                        enabled = !estado.cargando,
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Text("Cancelar edición")
                    }
                }

                if (estado.cargando) {

                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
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

                HorizontalDivider()

                // =====================================
                // BÚSQUEDA Y ORDENAMIENTO
                // =====================================

                Text(
                    text = "Clientes registrados",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = if (estado.listadoCargado) {

                        "Total de clientes: ${estado.clientes.size}"

                    } else {

                        "Listado pendiente de actualización"
                    }
                )

                OutlinedTextField(
                    value = estado.busqueda,
                    onValueChange = onBusquedaChange,
                    label = { Text("Buscar cliente") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedButton(
                    onClick = onCambiarOrdenamiento,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        if (estado.ordenarPorNombre) {
                            "Orden: nombre (A-Z)"
                        } else {
                            "Orden: más recientes"
                        }
                    )
                }

                OutlinedButton(
                    onClick = onActualizarListado,
                    enabled = !estado.cargando,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text("Actualizar listado")
                }
            }
        }

        // =====================================
        // LISTADO DINÁMICO
        // =====================================

        if (estado.listadoCargado) {

            if (estado.clientesVisibles.isEmpty()) {

                item {

                    Text(
                        text = "No se encontraron clientes.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

            } else {

                items(
                    items = estado.clientesVisibles,
                    key = { it.id }
                ) { cliente ->

                    TarjetaCliente(

                        cliente = cliente,

                        habilitado = !estado.cargando,

                        onEditar = {

                            onSeleccionar(cliente)

                            scope.launch {

                                estadoLista.animateScrollToItem(0)
                            }
                        },

                        onEliminar = {

                            clientePorEliminar = cliente
                        }
                    )
                }
            }
        }
    }

    // =====================================
    // CONFIRMACIÓN DE ELIMINACIÓN
    // =====================================

    clientePorEliminar?.let { cliente ->

        AlertDialog(

            onDismissRequest = {

                clientePorEliminar = null
            },

            title = {
                Text("Eliminar cliente")
            },

            text = {

                Text(
                    "¿Estás seguro de eliminar a ${cliente.nombre}? " +
                            "Esta acción no se puede deshacer."
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        clientePorEliminar = null

                        onEliminar(cliente.id)
                    },
                    enabled = !estado.cargando
                ) {

                    Text(
                        text = "Eliminar",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {

                        clientePorEliminar = null
                    }
                ) {

                    Text("Cancelar")
                }
            }
        )
    }
}

// =====================================
// TARJETA INDIVIDUAL
// =====================================

@Composable
private fun TarjetaCliente(
    cliente: ClienteRegistrado,
    habilitado: Boolean,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Text(
                text = cliente.nombre,
                style = MaterialTheme.typography.titleLarge
            )

            HorizontalDivider()

            Text("Contacto: ${cliente.contacto}")

            Text("Dirección: ${cliente.direccion}")

            Text("Correo: ${cliente.correo}")

            Text(
                "Preferencias: " +
                        cliente.preferencias.ifBlank {
                            "Sin preferencias registradas"
                        }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                OutlinedButton(
                    onClick = onEditar,
                    enabled = habilitado,
                    modifier = Modifier.weight(1f)
                ) {

                    Text("Editar")
                }

                TextButton(
                    onClick = onEliminar,
                    enabled = habilitado,
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "Eliminar",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}