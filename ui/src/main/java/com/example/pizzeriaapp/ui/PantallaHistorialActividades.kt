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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeriaapp.model.ActividadRegistrada
import com.example.pizzeriaapp.repository.ActividadRepositoryFirestore
import com.example.pizzeriaapp.ui.viewmodel.HistorialViewModel
import com.example.pizzeriaapp.ui.viewmodel.HistorialViewModelFactory
import java.text.DateFormat
import java.util.Date

// =====================================
// ACCESO AL HISTORIAL
// =====================================

@Composable
fun BotonHistorialActividades() {

    var mostrarHistorial by rememberSaveable {

        mutableStateOf(false)
    }

    Button(

        onClick = {
            mostrarHistorial = true
        },

        modifier = Modifier.fillMaxWidth()

    ) {

        Text("Historial de actividades")
    }

    if (mostrarHistorial) {

        Dialog(

            onDismissRequest = {
                mostrarHistorial = false
            },

            properties = DialogProperties(
                usePlatformDefaultWidth = false
            )

        ) {

            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {

                PantallaHistorialActividades(

                    onVolver = {
                        mostrarHistorial = false
                    }
                )
            }
        }
    }
}

// =====================================
// PANTALLA DEL HISTORIAL
// =====================================

@Composable
private fun PantallaHistorialActividades(

    onVolver: () -> Unit

) {

    val factory = remember {

        HistorialViewModelFactory(
            ActividadRepositoryFirestore()
        )
    }

    val historialViewModel: HistorialViewModel = viewModel(
        factory = factory
    )

    val estado = historialViewModel.estado

    val actividadesVisibles = estado.actividadesVisibles

    DisposableEffect(historialViewModel) {

        historialViewModel.iniciar()

        onDispose {

            historialViewModel.detener()
        }
    }

    Column(

        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),

        verticalArrangement = Arrangement.spacedBy(12.dp)

    ) {

        // =====================================
        // CABECERA
        // =====================================

        Row(

            modifier = Modifier.fillMaxWidth(),

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement = Arrangement.spacedBy(8.dp)

        ) {

            Text(

                text = "Historial de actividades",

                style = MaterialTheme.typography.headlineSmall,

                modifier = Modifier.weight(1f)
            )

            OutlinedButton(
                onClick = onVolver
            ) {

                Text("Volver")
            }
        }

        HorizontalDivider()

        LazyColumn(

            modifier = Modifier.weight(1f),

            verticalArrangement = Arrangement.spacedBy(12.dp)

        ) {

            // =====================================
            // INFORMACIÓN GENERAL
            // =====================================

            item {

                Column(

                    verticalArrangement = Arrangement.spacedBy(8.dp)

                ) {

                    Text(
                        "Consulta las operaciones realizadas en la pizzería."
                    )

                    if (estado.datosListos) {

                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Column(

                                modifier = Modifier.padding(16.dp),

                                verticalArrangement =
                                    Arrangement.spacedBy(6.dp)

                            ) {

                                Text(

                                    text = "Actividades registradas",

                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    "Total: ${estado.actividades.size}"
                                )

                                Text(
                                    "Resultados: ${actividadesVisibles.size}"
                                )

                                Text(

                                    text = "Sincronizado con Firestore",

                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                    } else if (estado.error.isBlank()) {

                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text("Esperando datos confirmados por Firestore...")
                    }

                    if (estado.error.isNotBlank()) {

                        Text(

                            text = estado.error,

                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    if (estado.advertenciaResponsables.isNotBlank()) {

                        Text(

                            text = estado.advertenciaResponsables,

                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    OutlinedButton(

                        onClick = historialViewModel::iniciar,

                        modifier = Modifier.fillMaxWidth()

                    ) {

                        Text("Actualizar historial")
                    }
                }
            }

            // =====================================
            // FILTROS AVANZADOS
            // =====================================

            item {

                Column(

                    verticalArrangement = Arrangement.spacedBy(10.dp)

                ) {

                    HorizontalDivider()

                    Text(

                        text = "Filtros de búsqueda",

                        style = MaterialTheme.typography.titleLarge
                    )

                    OutlinedTextField(

                        value = estado.busqueda,

                        onValueChange =
                            historialViewModel::actualizarBusqueda,

                        label = {
                            Text("Buscar actividad o responsable")
                        },

                        singleLine = true,

                        modifier = Modifier.fillMaxWidth()
                    )

                    SelectorHistorial(

                        etiqueta = "Tipo de actividad",

                        seleccionado = estado.filtroAccion,

                        opciones = estado.accionesDisponibles,

                        onSeleccionar =
                            historialViewModel::filtrarAccion
                    )

                    SelectorHistorial(

                        etiqueta = "Entidad",

                        seleccionado = estado.filtroEntidad,

                        opciones = estado.entidadesDisponibles,

                        onSeleccionar =
                            historialViewModel::filtrarEntidad
                    )

                    SelectorHistorial(

                        etiqueta = "Período",

                        seleccionado = estado.filtroFecha,

                        opciones = listOf(
                            "Todas",
                            "Hoy",
                            "Últimos 7 días",
                            "Últimos 30 días"
                        ),

                        onSeleccionar =
                            historialViewModel::filtrarFecha
                    )

                    OutlinedButton(

                        onClick =
                            historialViewModel::cambiarOrdenamiento,

                        modifier = Modifier.fillMaxWidth()

                    ) {

                        Text(

                            if (estado.recientesPrimero) {

                                "Orden: más recientes"

                            } else {

                                "Orden: más antiguas"
                            }
                        )
                    }

                    OutlinedButton(

                        onClick = historialViewModel::limpiarFiltros,

                        enabled = estado.filtrosActivos ||
                                !estado.recientesPrimero,

                        modifier = Modifier.fillMaxWidth()

                    ) {

                        Text("Restablecer filtros")
                    }

                    HorizontalDivider()

                    Text(

                        text = "Registro de actividades",

                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }

            // =====================================
            // LISTADO DINÁMICO
            // =====================================

            if (estado.datosListos) {

                if (actividadesVisibles.isEmpty()) {

                    item {

                        Text(
                            "No se encontraron actividades que coincidan."
                        )
                    }
                }

                items(

                    items = actividadesVisibles,

                    key = { it.id }

                ) { actividad ->

                    TarjetaActividad(

                        actividad = actividad,

                        responsable = estado.nombreResponsable(
                            actividad.responsableUid
                        )
                    )
                }
            }
        }
    }
}

// =====================================
// SELECTOR DE FILTROS
// =====================================

@Composable
private fun SelectorHistorial(

    etiqueta: String,

    seleccionado: String,

    opciones: List<String>,

    onSeleccionar: (String) -> Unit

) {

    var expandido by remember {

        mutableStateOf(false)
    }

    Column(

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
                            Text(opcion)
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
// TARJETA DEL REGISTRO
// =====================================

@Composable
private fun TarjetaActividad(

    actividad: ActividadRegistrada,

    responsable: String

) {

    var mostrarDetalles by remember(actividad.id) {

        mutableStateOf(false)
    }

    val fecha = if (actividad.fechaMillis > 0L) {

        DateFormat.getDateTimeInstance(
            DateFormat.MEDIUM,
            DateFormat.MEDIUM
        ).format(
            Date(actividad.fechaMillis)
        )

    } else {

        "Fecha no disponible"
    }

    val colorAccion = when {

        actividad.accion.startsWith("ELIMINAR") ->
            MaterialTheme.colorScheme.error

        actividad.accion.startsWith("CREAR") ->
            MaterialTheme.colorScheme.primary

        else ->
            MaterialTheme.colorScheme.tertiary
    }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

        Column(

            modifier = Modifier.padding(16.dp),

            verticalArrangement = Arrangement.spacedBy(8.dp)

        ) {

            Text(

                text = actividad.nombreAccion,

                color = colorAccion,

                style = MaterialTheme.typography.titleLarge
            )

            Text(

                text = fecha,

                style = MaterialTheme.typography.bodySmall
            )

            HorizontalDivider()

            Text(
                "Entidad: ${actividad.nombreEntidad}"
            )

            Text(
                "Responsable: $responsable"
            )

            Text(
                actividad.descripcion
            )

            if (
                actividad.estadoAnterior.isNotBlank() ||
                actividad.estadoNuevo.isNotBlank()
            ) {

                Text(

                    text = (if (actividad.accion == "CONFIRMAR_RECEPCION") {

                        "Recepción: "

                    } else {

                        "Estado: "

                    }) +
                            actividad.estadoAnterior.ifBlank { "Sin estado" } +
                            " → " +
                            actividad.estadoNuevo.ifBlank { "Sin estado" },

                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (actividad.camposModificados.isNotEmpty()) {

                Text(
                    "Campos modificados: " +
                            actividad.camposModificados.joinToString(", ")
                )
            }

            OutlinedButton(

                onClick = {
                    mostrarDetalles = !mostrarDetalles
                },

                modifier = Modifier.fillMaxWidth()

            ) {

                Text(

                    if (mostrarDetalles) {

                        "Ocultar detalles"

                    } else {

                        "Ver detalles"
                    }
                )
            }

            if (mostrarDetalles) {

                HorizontalDivider()

                Text("Actividad: ${actividad.id}")

                Text("Código de acción: ${actividad.accion}")

                Text("Identificador asociado: ${actividad.entidadId}")

                Text("UID responsable: ${actividad.responsableUid}")
            }
        }
    }
}