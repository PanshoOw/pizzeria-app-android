package com.example.pizzeriaapp.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun PantallaPrincipal(
    modifier: Modifier = Modifier,
    viewModel: PizzeriaViewModel = viewModel()
) {

    // =====================================
    // OBSERVACIÓN DE DATOS
    // =====================================

    val resumen by viewModel.resumen.observeAsState()

    val productos by viewModel.productos.observeAsState(
        emptyList()
    )

    val clientes by viewModel.clientes.observeAsState(
        emptyList()
    )

    val pedidos by viewModel.pedidos.observeAsState(
        emptyList()
    )

    // =====================================
    // ESTADOS DE NAVEGACIÓN
    // =====================================

    var pantallaActual by rememberSaveable {
        mutableStateOf(Pantalla.INICIO)
    }

    var pantallaDestino by remember {
        mutableStateOf(pantallaActual)
    }

    val estadoPantallas = rememberSaveableStateHolder()

    val gestorFoco = LocalFocusManager.current

    // =====================================
    // ESTADOS DE CARGA Y ANIMACIÓN
    // =====================================

    var cargando by remember {
        mutableStateOf(true)
    }

    val visibilidad = remember {
        MutableTransitionState(false)
    }

    // =====================================
    // GESTIÓN DEL BOTÓN DE RETROCESO
    // =====================================

    BackHandler(
        enabled = pantallaActual != Pantalla.INICIO ||
                pantallaDestino != Pantalla.INICIO
    ) {

        gestorFoco.clearFocus()

        pantallaDestino = Pantalla.INICIO
    }

    // =====================================
    // COORDINACIÓN DE NAVEGACIÓN,
    // ANIMACIONES Y CARGA DE DATOS
    // =====================================

    LaunchedEffect(pantallaDestino) {

        val destino = pantallaDestino

        // Ocultar el contenido de la pantalla anterior.
        visibilidad.targetState = false

        // Esperar hasta que finalice el Fade Out.
        snapshotFlow {
            visibilidad.isIdle &&
                    !visibilidad.currentState
        }.first { it }

        // Actualizar la pantalla seleccionada.
        pantallaActual = destino

        // Mostrar exclusivamente el indicador de carga.
        cargando = true

        // Recuperar los datos desde el ViewModel.
        viewModel.cargarDatos()

        // Ocultar el indicador al finalizar la carga.
        cargando = false

        // Mostrar el contenido mediante Fade In.
        visibilidad.targetState = true
    }

    // =====================================
    // NOTIFICACIONES DE CONFIRMACIÓN
    // =====================================

    var confirmacionVisible by remember {
        mutableStateOf<String?>(null)
    }

    var numeroConfirmacion by remember {
        mutableIntStateOf(0)
    }

    LaunchedEffect(numeroConfirmacion) {

        if (numeroConfirmacion > 0) {

            delay(3500.milliseconds)

            confirmacionVisible = null
        }
    }

    // =====================================
    // CONTENEDOR PRINCIPAL
    // =====================================

    Box(
        modifier = modifier.fillMaxSize()
    ) {

        Column(
            modifier = Modifier.fillMaxSize()
        ) {

            // =====================================
            // BARRA SUPERIOR DE NAVEGACIÓN
            // =====================================

            BarraNavegacion(
                pantallaActual = pantallaActual,
                onNavegar = { destino ->

                    if (destino != pantallaDestino) {

                        gestorFoco.clearFocus()

                        pantallaDestino = destino
                    }
                }
            )

            // =====================================
            // CONTENEDOR DE CARGA Y CONTENIDO
            // =====================================

            Box(
                modifier = Modifier.weight(1f)
            ) {

                // =====================================
                // INDICADOR DE CARGA CENTRADO
                // =====================================

                if (cargando) {

                    IndicadorCarga(
                        mensaje = when (pantallaActual) {

                            Pantalla.INICIO ->
                                "Generando resumen..."

                            Pantalla.CLIENTES ->
                                "Cargando clientes..."

                            Pantalla.PRODUCTOS ->
                                "Cargando productos..."

                            Pantalla.PEDIDOS ->
                                "Cargando pedidos..."
                        },
                        modifier = Modifier.align(
                            Alignment.Center
                        )
                    )
                }

                // =====================================
                // CONTENIDO ANIMADO
                // =====================================

                androidx.compose.animation.AnimatedVisibility(

                    visibleState = visibilidad,

                    enter = fadeIn(
                        animationSpec = tween(
                            durationMillis = 300
                        )
                    ),

                    exit = fadeOut(
                        animationSpec = tween(
                            durationMillis = 250
                        )
                    ),

                    modifier = Modifier.fillMaxSize()

                ) {

                    // Conservar los estados de cada pantalla.
                    estadoPantallas.SaveableStateProvider(
                        key = pantallaActual.name
                    ) {

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(
                                    rememberScrollState()
                                )
                                .padding(16.dp),

                            verticalArrangement =
                                Arrangement.spacedBy(12.dp)
                        ) {

                            when (pantallaActual) {

                                // =====================
                                // PANTALLA DE INICIO
                                // =====================

                                Pantalla.INICIO -> {

                                    PantallaInicio(
                                        resumen = resumen
                                    )
                                }

                                // =====================
                                // PANTALLA DE CLIENTES
                                // =====================

                                Pantalla.CLIENTES -> {

                                    PantallaClientes(

                                        clientes = clientes,

                                        onRegistrarCliente = {
                                                nombre,
                                                contacto,
                                                direccion,
                                                correo ->

                                            val resultado =
                                                viewModel.registrarCliente(
                                                    nombre = nombre,
                                                    contacto = contacto,
                                                    direccion = direccion,
                                                    correo = correo
                                                )

                                            if (resultado == null) {

                                                confirmacionVisible =
                                                    "Cliente registrado correctamente."

                                                numeroConfirmacion++

                                            } else {

                                                confirmacionVisible = null
                                            }

                                            resultado
                                        }
                                    )
                                }

                                // =====================
                                // PANTALLA DE PRODUCTOS
                                // =====================

                                Pantalla.PRODUCTOS -> {

                                    PantallaProductos(
                                        productos = productos
                                    )
                                }

                                // =====================
                                // PANTALLA DE PEDIDOS
                                // =====================

                                Pantalla.PEDIDOS -> {

                                    PantallaPedidos(

                                        pedidos = pedidos,

                                        onRegistrarPedido = {
                                                correo,
                                                cantidad ->

                                            val resultado =
                                                viewModel.registrarPedido(
                                                    correoCliente = correo,
                                                    cantidad = cantidad
                                                )

                                            if (resultado == null) {

                                                confirmacionVisible =
                                                    "Pedido registrado correctamente."

                                                numeroConfirmacion++

                                            } else {

                                                confirmacionVisible = null
                                            }

                                            resultado
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // =====================================
        // SNACKBAR DE CONFIRMACIÓN
        // =====================================

        confirmacionVisible?.let { confirmacion ->

            Snackbar(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .imePadding()
                    .padding(16.dp)
            ) {

                Text(
                    text = confirmacion
                )
            }
        }
    }
}