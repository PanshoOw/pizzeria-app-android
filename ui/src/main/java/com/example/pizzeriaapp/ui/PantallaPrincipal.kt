package com.example.pizzeriaapp.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeriaapp.data.ResumenPizzeria
import com.example.pizzeriaapp.ui.viewmodel.ClienteViewModel
import com.example.pizzeriaapp.ui.viewmodel.PanelViewModel
import com.example.pizzeriaapp.ui.viewmodel.PizzeriaViewModelFactory

@Composable
fun PantallaPrincipal(

    factory: PizzeriaViewModelFactory,

    modifier: Modifier = Modifier,

    pantallaFija: Pantalla? = null,

    revisionDatos: Int = 0,

    onAbrirActividad: (Pantalla) -> Unit = {},

    onVolver: () -> Unit = {},

    onCerrarSesion: (() -> Unit)? = null

) {

    // =====================================
    // VIEWMODELS
    // =====================================

    val clienteViewModel: ClienteViewModel = viewModel(

        factory = factory
    )

    val panelViewModel: PanelViewModel = viewModel(

        factory = factory
    )

    val estadoClientes = clienteViewModel.estado

    val estadoPanel = panelViewModel.estado

    // =====================================
    // ESTADO DE NAVEGACIÓN
    // =====================================

    var pantallaActual by rememberSaveable {

        mutableStateOf(pantallaFija ?: Pantalla.INICIO)
    }

    var revisionManual by remember {

        mutableIntStateOf(0)
    }

    val gestorFoco = LocalFocusManager.current

    // =====================================
    // NAVEGACIÓN
    // =====================================

    fun navegar(destino: Pantalla) {

        gestorFoco.clearFocus()

        when {

            pantallaFija != null -> {

                if (destino == Pantalla.INICIO) {

                    onVolver()
                }
            }

            destino == Pantalla.PEDIDOS ||
                    destino == Pantalla.REPARTIDORES -> {

                onAbrirActividad(destino)
            }

            else -> {

                pantallaActual = destino
            }
        }
    }

    // =====================================
    // RETROCESO NATIVO DE ANDROID
    // =====================================

    BackHandler(

        enabled = pantallaFija != null ||
                pantallaActual != Pantalla.INICIO

    ) {

        navegar(Pantalla.INICIO)
    }

    // =====================================
    // CARGA DE DATOS REALES
    // =====================================

    LaunchedEffect(

        pantallaActual,

        revisionDatos,

        revisionManual

    ) {

        when (pantallaActual) {

            Pantalla.INICIO -> {

                clienteViewModel.cargarClientes()

                panelViewModel.cargarPedidos()
            }

            Pantalla.CLIENTES -> {

                clienteViewModel.cargarClientes()
            }

            Pantalla.PRODUCTOS -> {

                panelViewModel.cargarProductos()
            }

            Pantalla.REPARTIDORES -> {

                panelViewModel.observarEntregas()
            }

            Pantalla.PEDIDOS -> Unit
        }
    }

    // =====================================
    // RESUMEN PERSISTENTE
    // =====================================

    val resumen = ResumenPizzeria(

        totalClientes = estadoClientes.clientes.size,

        totalPedidos = estadoPanel.pedidos.size,

        ultimoCliente = estadoClientes.clientes
            .firstOrNull()?.nombre
            ?: "Sin clientes registrados"
    )

    // =====================================
    // CONTENEDOR PRINCIPAL
    // =====================================

    Column(

        modifier = modifier.fillMaxSize()

    ) {

        BarraNavegacion(

            pantallaActual = pantallaActual,

            onNavegar = { destino ->

                navegar(destino)
            },

            mostrarMenu = pantallaFija == null,

            onCerrarSesion = if (pantallaFija == null) {

                onCerrarSesion

            } else {

                null
            }
        )

        // =====================================
        // TRANSICIÓN VISUAL
        // =====================================

        Crossfade(

            targetState = pantallaActual,

            animationSpec = tween(
                durationMillis = 250
            ),

            modifier = Modifier.weight(1f),

            label = "TransicionPantallas"

        ) { pantalla ->

            Column(

                modifier = Modifier

                    .fillMaxSize()

                    .then(

                        if (

                            pantalla == Pantalla.CLIENTES ||

                            pantalla == Pantalla.REPARTIDORES ||

                            pantalla == Pantalla.PEDIDOS

                        ) {

                            Modifier

                        } else {

                            Modifier.verticalScroll(
                                rememberScrollState()
                            )
                        }
                    )

                    .padding(16.dp)

                    .imePadding(),

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)

            ) {

                when (pantalla) {

                    // =====================================
                    // INICIO
                    // =====================================

                    Pantalla.INICIO -> {

                        if (

                            estadoClientes.cargando ||

                            (!estadoPanel.pedidosListos &&
                                    estadoPanel.errorPedidos.isBlank())

                        ) {

                            LinearProgressIndicator(

                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        PantallaInicio(

                            resumen = resumen,

                            clientesDisponibles =
                                estadoClientes.listadoCargado,

                            pedidosDisponibles =
                                estadoPanel.pedidosListos,

                            onNavegar = { destino ->

                                navegar(destino)
                            }
                        )

                        if (

                            estadoClientes.esError ||

                            estadoPanel.errorPedidos.isNotBlank()

                        ) {

                            Text(

                                text =
                                    "No fue posible actualizar todos los datos.",

                                color =
                                    MaterialTheme.colorScheme.error
                            )
                        }

                        OutlinedButton(

                            onClick = {

                                revisionManual++
                            },

                            modifier = Modifier.fillMaxWidth()

                        ) {

                            Text("Actualizar resumen")
                        }
                    }

                    // =====================================
                    // CLIENTES
                    // =====================================

                    Pantalla.CLIENTES -> {

                        PantallaClientes(

                            estado = estadoClientes,

                            onFormularioChange =
                                clienteViewModel::actualizarFormulario,

                            onGuardar =
                                clienteViewModel::guardarCliente,

                            onSeleccionar =
                                clienteViewModel::seleccionarCliente,

                            onCancelar =
                                clienteViewModel::cancelarEdicion,

                            onEliminar =
                                clienteViewModel::eliminarCliente,

                            onBusquedaChange =
                                clienteViewModel::actualizarBusqueda,

                            onCambiarOrdenamiento =
                                clienteViewModel::cambiarOrdenamiento,

                            onActualizarListado =
                                clienteViewModel::cargarClientes
                        )
                    }

                    // =====================================
                    // PRODUCTOS
                    // =====================================

                    Pantalla.PRODUCTOS -> {

                        when {

                            estadoPanel.productosListos -> {

                                PantallaProductos(

                                    productos = estadoPanel.productos
                                )
                            }

                            estadoPanel.errorProductos.isNotBlank() -> {

                                Text(

                                    text = estadoPanel.errorProductos,

                                    color =
                                        MaterialTheme.colorScheme.error
                                )
                            }

                            else -> {

                                LinearProgressIndicator(

                                    modifier = Modifier.fillMaxWidth()
                                )

                                Text("Consultando inventario...")
                            }
                        }

                        OutlinedButton(

                            onClick = {

                                revisionManual++
                            },

                            modifier = Modifier.fillMaxWidth()

                        ) {

                            Text("Actualizar inventario")
                        }
                    }

                    // =====================================
                    // PEDIDOS
                    // =====================================

                    Pantalla.PEDIDOS -> {

                        Button(

                            onClick = {

                                onAbrirActividad(Pantalla.PEDIDOS)
                            },

                            modifier = Modifier.fillMaxWidth()

                        ) {

                            Text("Abrir gestión de pedidos")
                        }
                    }

                    // =====================================
                    // SEGUIMIENTO DE ENTREGAS
                    // =====================================

                    Pantalla.REPARTIDORES -> {

                        when {

                            estadoPanel.pedidosListos -> {

                                PantallaRepartidores(

                                    pedidos = estadoPanel.pedidos,

                                    modifier = Modifier.weight(1f)
                                )
                            }

                            estadoPanel.errorPedidos.isNotBlank() -> {

                                Text(

                                    text = estadoPanel.errorPedidos,

                                    color =
                                        MaterialTheme.colorScheme.error
                                )

                                OutlinedButton(

                                    onClick = {

                                        revisionManual++
                                    },

                                    modifier = Modifier.fillMaxWidth()

                                ) {

                                    Text("Reintentar conexión")
                                }
                            }

                            else -> {

                                LinearProgressIndicator(

                                    modifier = Modifier.fillMaxWidth()
                                )

                                Text(
                                    "Esperando información de las entregas..."
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}