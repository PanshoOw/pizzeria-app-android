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
import com.example.pizzeriaapp.ui.viewmodel.ConsultaViewModel
import com.example.pizzeriaapp.ui.viewmodel.FormularioCliente
import com.example.pizzeriaapp.ui.viewmodel.FormularioPedido
import com.example.pizzeriaapp.ui.viewmodel.MainViewModel
import com.example.pizzeriaapp.ui.viewmodel.PizzeriaViewModelFactory
import com.example.pizzeriaapp.ui.viewmodel.RegistroViewModel
import com.example.pizzeriaapp.model.Pedido
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun PantallaPrincipal(
    factory: PizzeriaViewModelFactory,
    modifier: Modifier = Modifier,
    pantallaFija: Pantalla? = null,
    revisionDatos: Int = 0,
    onAbrirActividad: (Pantalla) -> Unit = {},
    onVolver: () -> Unit = {},
    onPedidoRegistrado: (Int) -> Unit = {},
    onCompartirPedidos: (List<Pedido>) -> Unit = {},
    onActualizarPedido: (Int, String) -> Unit = { _, _ -> }
) {

    // =====================================
    // VIEWMODELS
    // =====================================

    val mainViewModel: MainViewModel = viewModel(
        factory = factory
    )

    val registroViewModel: RegistroViewModel = viewModel(
        factory = factory
    )

    val consultaViewModel: ConsultaViewModel = viewModel(
        factory = factory
    )

    // =====================================
    // ESTADOS OBSERVABLES
    // =====================================

    val resumen by mainViewModel.resumen.observeAsState()

    val productos by consultaViewModel.productos.observeAsState(
        emptyList()
    )

    val clientes by registroViewModel.clientes.observeAsState(
        emptyList()
    )

    val pedidos by registroViewModel.pedidos.observeAsState(
        emptyList()
    )

    // =====================================
    // ESTADOS DE LOS FORMULARIOS
    // =====================================

    val formularioCliente by
    registroViewModel.formularioCliente.observeAsState(
        FormularioCliente()
    )

    val formularioPedido by
    registroViewModel.formularioPedido.observeAsState(
        FormularioPedido()
    )

    // =====================================
    // ACTUALIZACIÓN ENTRE ACTIVIDADES
    // =====================================

    LaunchedEffect(revisionDatos) {

        mainViewModel.actualizarDatos()

        registroViewModel.actualizarDatos()

        consultaViewModel.actualizarDatos()
    }

    // =====================================
    // ESTADOS DE NAVEGACIÓN
    // =====================================

    var pantallaActual by rememberSaveable {
        mutableStateOf(pantallaFija ?: Pantalla.INICIO)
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
    // NAVEGACIÓN INTERNA Y ENTRE ACTIVIDADES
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

            destino != pantallaDestino -> {

                pantallaDestino = destino
            }
        }
    }

    // =====================================
    // RETROCESO NATIVO DE ANDROID
    // =====================================

    BackHandler(
        enabled = pantallaFija != null ||
                pantallaActual != Pantalla.INICIO ||
                pantallaDestino != Pantalla.INICIO
    ) {

        navegar(Pantalla.INICIO)
    }

    // =====================================
    // ANIMACIONES Y CARGA DE DATOS
    // =====================================

    LaunchedEffect(pantallaDestino) {

        val destino = pantallaDestino

        // Ocultar el contenido anterior.
        visibilidad.targetState = false

        // Esperar hasta que termine el Fade Out.
        snapshotFlow {

            visibilidad.isIdle &&
                    !visibilidad.currentState

        }.first { it }

        // Actualizar la pantalla seleccionada.
        pantallaActual = destino

        // Mostrar el indicador de progreso.
        cargando = true

        // Simular la latencia de carga.
        delay(1000.milliseconds)

        // Actualizar el ViewModel correspondiente.
        when (destino) {

            Pantalla.INICIO ->
                mainViewModel.actualizarDatos()

            Pantalla.CLIENTES,
            Pantalla.PEDIDOS,
            Pantalla.REPARTIDORES ->
                registroViewModel.actualizarDatos()

            Pantalla.PRODUCTOS ->
                consultaViewModel.actualizarDatos()
        }

        // Ocultar el indicador de progreso.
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
                onNavegar = { destino: Pantalla ->
                    navegar(destino)
                },
                mostrarMenu = pantallaFija == null
            )

            // =====================================
            // CONTENEDOR DE CARGA Y CONTENIDO
            // =====================================

            Box(
                modifier = Modifier.weight(1f)
            ) {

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

                            Pantalla.REPARTIDORES ->
                                "Cargando entregas..."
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

                    estadoPantallas.SaveableStateProvider(
                        key = pantallaActual.name
                    ) {

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .then(
                                    if (pantallaActual == Pantalla.PEDIDOS) {
                                        Modifier
                                    } else {
                                        Modifier.verticalScroll(rememberScrollState())
                                    }
                                )
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {

                            when (pantallaActual) {

                                // =====================
                                // INICIO
                                // =====================

                                Pantalla.INICIO -> {

                                    PantallaInicio(
                                        resumen = resumen,
                                        onNavegar = { destino: Pantalla ->
                                            navegar(destino)
                                        }
                                    )
                                }

                                // =====================
                                // CLIENTES
                                // =====================

                                Pantalla.CLIENTES -> {

                                    PantallaClientes(

                                        clientes = clientes,

                                        formulario = formularioCliente,

                                        onNombreChange =
                                            registroViewModel::actualizarNombre,

                                        onContactoChange =
                                            registroViewModel::actualizarContacto,

                                        onDireccionChange =
                                            registroViewModel::actualizarDireccion,

                                        onCorreoChange =
                                            registroViewModel::actualizarCorreoCliente,

                                        onRegistrarCliente = {

                                            if (registroViewModel.registrarCliente()) {

                                                mainViewModel.actualizarDatos()

                                                confirmacionVisible =
                                                    "Cliente registrado correctamente."

                                                numeroConfirmacion++

                                            } else {

                                                confirmacionVisible = null
                                            }
                                        }
                                    )
                                }

                                // =====================
                                // PRODUCTOS
                                // =====================

                                Pantalla.PRODUCTOS -> {

                                    PantallaProductos(
                                        productos = productos
                                    )
                                }

                                // =====================
                                // PEDIDOS
                                // =====================

                                Pantalla.PEDIDOS -> {

                                    PantallaPedidos(
                                        pedidos = pedidos,

                                        clientes = clientes,

                                        formulario = formularioPedido,

                                        onActualizarPedido = onActualizarPedido,

                                        onCompartirPedidos = onCompartirPedidos,

                                        onCorreoChange =
                                            registroViewModel::actualizarCorreoPedido,

                                        onCantidadChange =
                                            registroViewModel::actualizarCantidadPedido,

                                        onRegistrarPedido = {

                                            if (registroViewModel.registrarPedido()) {

                                                mainViewModel.actualizarDatos()

                                                consultaViewModel.actualizarDatos()

                                                registroViewModel.pedidos.value
                                                    ?.lastOrNull()
                                                    ?.let { pedido ->

                                                        onPedidoRegistrado(pedido.id)
                                                    }

                                                confirmacionVisible =
                                                    "Pedido registrado correctamente."

                                                numeroConfirmacion++

                                            } else {

                                                confirmacionVisible = null
                                            }
                                        }
                                    )
                                }

                                // =====================
                                // REPARTIDORES
                                // =====================

                                Pantalla.REPARTIDORES -> {

                                    PantallaRepartidores(
                                        pedidos = pedidos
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