package com.example.pizzeriaapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.model.EstadoPedido
import com.example.pizzeriaapp.model.OpcionesPizza
import com.example.pizzeriaapp.model.PedidoRegistrado
import com.example.pizzeriaapp.ui.viewmodel.PedidoViewModel
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

@Composable
fun PantallaPedidosFirestore(

    viewModel: PedidoViewModel,

    onCompartirPedidos: (List<PedidoRegistrado>) -> Unit,

    modifier: Modifier = Modifier

) {

    val estado = viewModel.estado

    val formulario = estado.formulario

    val editando = formulario.id.isNotBlank()

    val habilitado = !estado.cargando

    val cantidad = estado.cantidadTexto.toIntOrNull()

    val formularioValido =

        formulario.clienteId.isNotBlank() &&

                formulario.ingredientes.isNotEmpty() &&

                cantidad != null &&

                cantidad in 1..10

    val estadoLista = rememberLazyListState()

    val scope = rememberCoroutineScope()

    var pedidoPorEliminar by remember {

        mutableStateOf<PedidoRegistrado?>(null)
    }

    LazyColumn(

        modifier = modifier.fillMaxSize(),

        state = estadoLista,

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

                    text = if (editando) {
                        "Editar pedido"
                    } else {
                        "Registrar pedido"
                    },

                    style = MaterialTheme.typography.titleLarge
                )

                // =====================================
                // SELECCIÓN DEL CLIENTE
                // =====================================

                SelectorPedido(

                    etiqueta = "Cliente",

                    seleccionado = formulario.clienteNombre
                        .ifBlank { "Seleccionar cliente" },

                    opciones = estado.clientes,

                    texto = {
                        "${it.nombre} (${it.correo})"
                    },

                    onSeleccionar =
                        viewModel::seleccionarCliente,

                    habilitado = habilitado &&
                            estado.clientesListos &&
                            !editando
                )

                if (
                    estado.clientesListos &&
                    estado.clientes.isEmpty()
                ) {

                    Text(

                        text = "Primero debes registrar un cliente.",

                        color = MaterialTheme.colorScheme.error
                    )
                }

                if (estado.errorClientes.isNotBlank()) {

                    Text(

                        text = estado.errorClientes,

                        color = MaterialTheme.colorScheme.error
                    )
                }

                // =====================================
                // TIPO Y TAMAÑO DE PIZZA
                // =====================================

                SelectorPedido(

                    etiqueta = "Tipo de pizza",

                    seleccionado = formulario.tipoPizza,

                    opciones = OpcionesPizza.tipos,

                    texto = { it },

                    onSeleccionar =
                        viewModel::seleccionarTipoPizza,

                    habilitado = habilitado
                )

                SelectorPedido(

                    etiqueta = "Tamaño",

                    seleccionado = formulario.tamano,

                    opciones = OpcionesPizza.tamanos,

                    texto = { it },

                    onSeleccionar = {

                        viewModel.actualizarFormulario(

                            formulario.copy(
                                tamano = it
                            )
                        )
                    },

                    habilitado = habilitado
                )

                // =====================================
                // INGREDIENTES PERSONALIZADOS
                // =====================================

                Text(

                    text = "Ingredientes",

                    style = MaterialTheme.typography.titleMedium
                )

                OpcionesPizza.ingredientes
                    .chunked(2)
                    .forEach { grupo ->

                        Row(

                            modifier = Modifier.fillMaxWidth(),

                            horizontalArrangement =
                                Arrangement.spacedBy(4.dp)

                        ) {

                            grupo.forEach { ingrediente ->

                                Row(

                                    modifier = Modifier.weight(1f),

                                    verticalAlignment =
                                        Alignment.CenterVertically

                                ) {

                                    Checkbox(

                                        checked = ingrediente in
                                                formulario.ingredientes,

                                        onCheckedChange = {

                                            viewModel.cambiarIngrediente(
                                                ingrediente
                                            )
                                        },

                                        enabled = habilitado
                                    )

                                    Text(

                                        text = ingrediente,

                                        style =
                                            MaterialTheme.typography.bodySmall
                                    )
                                }
                            }

                            if (grupo.size == 1) {

                                Box(
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                if (formulario.ingredientes.isEmpty()) {

                    Text(

                        text = "Selecciona al menos un ingrediente.",

                        color = MaterialTheme.colorScheme.error
                    )
                }

                // =====================================
                // CANTIDAD
                // =====================================

                OutlinedTextField(

                    value = estado.cantidadTexto,

                    onValueChange =
                        viewModel::actualizarCantidad,

                    label = {
                        Text("Cantidad de pizzas")
                    },

                    keyboardOptions = KeyboardOptions(

                        keyboardType = KeyboardType.Number
                    ),

                    singleLine = true,

                    enabled = habilitado,

                    isError = cantidad == null ||
                            cantidad !in 1..10,

                    supportingText = {
                        Text("Entre 1 y 10 pizzas")
                    },

                    modifier = Modifier.fillMaxWidth()
                )

                // =====================================
                // INFORMACIÓN DE ENTREGA
                // =====================================

                OutlinedTextField(

                    value = formulario.direccionEntrega,

                    onValueChange = {

                        viewModel.actualizarFormulario(

                            formulario.copy(
                                direccionEntrega = it
                            )
                        )
                    },

                    label = {
                        Text("Dirección de entrega")
                    },

                    enabled = habilitado,

                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(

                    value = formulario.preferenciasEntrega,

                    onValueChange = {

                        viewModel.actualizarFormulario(

                            formulario.copy(
                                preferenciasEntrega = it
                            )
                        )
                    },

                    label = {
                        Text("Preferencias de entrega")
                    },

                    enabled = habilitado,

                    minLines = 2,

                    modifier = Modifier.fillMaxWidth()
                )

                // =====================================
                // GUARDAR PEDIDO
                // =====================================

                Button(

                    onClick = viewModel::guardarPedido,

                    enabled = habilitado &&
                            estado.pedidosListos &&
                            formularioValido &&
                            (estado.clientesListos || editando),

                    modifier = Modifier.fillMaxWidth()

                ) {

                    Text(

                        if (editando) {
                            "Guardar cambios"
                        } else {
                            "Registrar pedido"
                        }
                    )
                }

                if (editando) {

                    OutlinedButton(

                        onClick = viewModel::cancelarEdicion,

                        enabled = habilitado,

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
                // HISTORIAL DE PEDIDOS
                // =====================================

                Text(

                    text = "Historial de pedidos",

                    style = MaterialTheme.typography.titleLarge
                )

                if (estado.pedidosListos) {

                    Text(

                        "Total de pedidos: ${estado.pedidos.size}"
                    )

                    Text(

                        "Resultados: ${estado.pedidosVisibles.size}"
                    )

                    Text(

                        text = "Listado sincronizado con Firestore",

                        color = MaterialTheme.colorScheme.primary
                    )

                } else {

                    Text(
                        "Esperando datos confirmados por Firestore..."
                    )
                }

                if (estado.errorObservacion.isNotBlank()) {

                    Text(

                        text = estado.errorObservacion,

                        color = MaterialTheme.colorScheme.error
                    )
                }

                OutlinedButton(

                    onClick = viewModel::iniciarObservacion,

                    enabled = habilitado,

                    modifier = Modifier.fillMaxWidth()

                ) {

                    Text("Actualizar conexión y listado")
                }

                // =====================================
                // BÚSQUEDA Y FILTROS
                // =====================================

                OutlinedTextField(

                    value = estado.busqueda,

                    onValueChange =
                        viewModel::actualizarBusqueda,

                    label = {
                        Text("Buscar pedido")
                    },

                    singleLine = true,

                    modifier = Modifier.fillMaxWidth()
                )

                SelectorPedido(

                    etiqueta = "Filtrar por estado",

                    seleccionado = estado.filtroEstado,

                    opciones =
                        listOf("Todos") + EstadoPedido.estados,

                    texto = { it },

                    onSeleccionar =
                        viewModel::actualizarFiltro
                )

                OutlinedButton(

                    onClick = viewModel::cambiarOrdenamiento,

                    modifier = Modifier.fillMaxWidth()

                ) {

                    Text(

                        if (estado.recientesPrimero) {

                            "Orden: más recientes"

                        } else {

                            "Orden: más antiguos"
                        }
                    )
                }

                Button(

                    onClick = {

                        onCompartirPedidos(
                            estado.pedidosVisibles
                        )
                    },

                    enabled = estado.pedidosListos &&
                            estado.pedidosVisibles.isNotEmpty(),

                    modifier = Modifier.fillMaxWidth()

                ) {

                    Text("Exportar pedidos visibles")
                }
            }
        }

        // =====================================
        // LISTADO DINÁMICO
        // =====================================

        if (estado.pedidosListos) {

            if (estado.pedidosVisibles.isEmpty()) {

                item {

                    Text(

                        text = "No se encontraron pedidos.",

                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

            } else {

                items(

                    items = estado.pedidosVisibles,

                    key = { it.id }

                ) { pedido ->

                    TarjetaPedidoFirestore(

                        pedido = pedido,

                        habilitado = habilitado,

                        onEditar = {

                            viewModel.seleccionarPedido(pedido)

                            scope.launch {

                                estadoLista.animateScrollToItem(0)
                            }
                        },

                        onEliminar = {

                            pedidoPorEliminar = pedido
                        },

                        onAvanzarEstado = {

                            viewModel.avanzarEstado(pedido)
                        },

                        onCompartir = {

                            onCompartirPedidos(
                                listOf(pedido)
                            )
                        }
                    )
                }
            }
        }
    }

    // =====================================
    // CONFIRMACIÓN DE ELIMINACIÓN
    // =====================================

    pedidoPorEliminar?.let { pedido ->

        AlertDialog(

            onDismissRequest = {

                pedidoPorEliminar = null
            },

            title = {

                Text("Eliminar pedido")
            },

            text = {

                Text(

                    "¿Deseas eliminar el pedido de " +
                            "${pedido.clienteNombre}? " +
                            "Las unidades se devolverán al inventario."
                )
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        pedidoPorEliminar = null

                        viewModel.eliminarPedido(pedido.id)
                    },

                    enabled = habilitado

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

                        pedidoPorEliminar = null
                    }

                ) {

                    Text("Cancelar")
                }
            }
        )
    }
}

// =====================================
// SELECTOR GENÉRICO REUTILIZABLE
// =====================================

@Composable
private fun <T> SelectorPedido(

    etiqueta: String,

    seleccionado: String,

    opciones: List<T>,

    texto: (T) -> String,

    onSeleccionar: (T) -> Unit,

    habilitado: Boolean = true

) {

    var expandido by remember {

        mutableStateOf(false)
    }

    Column(

        modifier = Modifier.fillMaxWidth(),

        verticalArrangement = Arrangement.spacedBy(4.dp)

    ) {

        Text(

            text = etiqueta,

            style = MaterialTheme.typography.labelLarge
        )

        Box(

            modifier = Modifier.fillMaxWidth()

        ) {

            OutlinedButton(

                onClick = {
                    expandido = true
                },

                enabled = habilitado && opciones.isNotEmpty(),

                modifier = Modifier.fillMaxWidth()

            ) {

                Text(seleccionado)
            }

            DropdownMenu(

                expanded = expandido,

                onDismissRequest = {

                    expandido = false
                }

            ) {

                opciones.forEach { opcion ->

                    DropdownMenuItem(

                        text = {

                            Text(texto(opcion))
                        },

                        onClick = {

                            expandido = false

                            onSeleccionar(opcion)
                        }
                    )
                }
            }
        }
    }
}

// =====================================
// TARJETA INDIVIDUAL DE PEDIDO
// =====================================

@Composable
private fun TarjetaPedidoFirestore(

    pedido: PedidoRegistrado,

    habilitado: Boolean,

    onEditar: () -> Unit,

    onEliminar: () -> Unit,

    onAvanzarEstado: () -> Unit,

    onCompartir: () -> Unit

) {

    val siguienteEstado =
        EstadoPedido.siguiente(pedido.estado)

    val editable =
        pedido.estado == EstadoPedido.EN_PREPARACION

    val fecha = if (pedido.creadoEnMillis > 0L) {

        DateFormat.getDateTimeInstance().format(

            Date(pedido.creadoEnMillis)
        )

    } else {

        "Fecha no disponible"
    }

    Card(

        modifier = Modifier.fillMaxWidth()

    ) {

        Column(

            modifier = Modifier.padding(16.dp),

            verticalArrangement = Arrangement.spacedBy(8.dp)

        ) {

            Text(

                text = pedido.clienteNombre,

                style = MaterialTheme.typography.titleLarge
            )

            Text(

                text = "Pedido #${pedido.id.takeLast(8)}",

                style = MaterialTheme.typography.labelMedium
            )

            Text(

                text = fecha,

                style = MaterialTheme.typography.bodySmall
            )

            HorizontalDivider()

            Text("Correo: ${pedido.clienteCorreo}")

            Text("Pizza: ${pedido.tipoPizza}")

            Text("Tamaño: ${pedido.tamano}")

            Text("Cantidad: ${pedido.cantidad}")

            Text(

                "Ingredientes: " +
                        pedido.ingredientes.joinToString(", ")
            )

            Text(

                "Dirección: ${pedido.direccionEntrega}"
            )

            Text(

                "Preferencias: " +
                        pedido.preferenciasEntrega.ifBlank {
                            "Sin preferencias"
                        }
            )

            Text(

                "Repartidor: " +
                        pedido.repartidorNombre.ifBlank {
                            "Sin asignar"
                        }
            )

            Text(

                text = "Estado: ${pedido.estado}",

                color = MaterialTheme.colorScheme.primary,

                style = MaterialTheme.typography.titleMedium
            )

            IndicadorConfirmacionRecepcion(pedido)

            if (siguienteEstado != null) {

                Button(

                    onClick = onAvanzarEstado,

                    enabled = habilitado,

                    modifier = Modifier.fillMaxWidth()

                ) {

                    Text("Cambiar a: $siguienteEstado")
                }
            }

            if (editable) {

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)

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

            OutlinedButton(

                onClick = onCompartir,

                modifier = Modifier.fillMaxWidth()

            ) {

                Text("Compartir pedido")
            }
        }
    }
}