package com.example.pizzeriaapp

import android.app.NotificationManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import com.example.pizzeriaapp.model.RolUsuario
import com.example.pizzeriaapp.ui.Pantalla
import com.example.pizzeriaapp.ui.PantallaLogin
import com.example.pizzeriaapp.ui.PantallaPortalCliente
import com.example.pizzeriaapp.ui.PantallaPortalRepartidor
import com.example.pizzeriaapp.ui.PantallaPrincipal
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.example.pizzeriaapp.ui.viewmodel.AutenticacionViewModel

class MainActivity : ComponentActivity() {

    private val revisionDatos = mutableIntStateOf(0)

    private var enlacePendiente by mutableStateOf(false)

    private val pizzeriaApplication: PizzeriaApplication
        get() = application as PizzeriaApplication

    private val autenticacionViewModel by lazy {

        ViewModelProvider(

            this,

            pizzeriaApplication.viewModelFactory

        )[AutenticacionViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        if (savedInstanceState == null) {

            procesarIntent(intent)
        }

        setContent {

            PizzeriaAppTheme {

                val estado = autenticacionViewModel.estado

                val perfil = estado.perfil

                // Procesar enlaces externos únicamente
                // después de validar la autenticación.

                LaunchedEffect(

                    perfil,

                    estado.cargando,

                    enlacePendiente

                ) {

                    if (

                        enlacePendiente &&

                        !estado.cargando &&

                        perfil != null

                    ) {

                        enlacePendiente = false

                        if (pizzeriaApplication.esAdministrador()) {

                            abrirActividad(Pantalla.PEDIDOS)
                        }
                    }
                }

                Scaffold(

                    modifier = Modifier.fillMaxSize()

                ) { innerPadding ->

                    val modificador = Modifier
                        .padding(innerPadding)

                    when {

                        // =====================================
                        // VALIDACIÓN DE SESIÓN
                        // =====================================

                        estado.cargando && perfil == null -> {

                            Column(

                                modifier = modificador.fillMaxSize(),

                                horizontalAlignment =
                                    Alignment.CenterHorizontally,

                                verticalArrangement =
                                    Arrangement.spacedBy(

                                        16.dp,

                                        Alignment.CenterVertically
                                    )

                            ) {

                                CircularProgressIndicator()

                                Text("Validando sesión...")
                            }
                        }

                        // =====================================
                        // USUARIO NO AUTENTICADO
                        // =====================================

                        perfil == null -> {

                            PantallaLogin(

                                estado = estado,

                                onIniciarSesion =
                                    autenticacionViewModel::iniciarSesion,

                                onRecuperarContrasena =
                                    autenticacionViewModel::recuperarContrasena,

                                modifier = modificador
                            )
                        }

                        // =====================================
                        // PERFIL ADMINISTRATIVO
                        // =====================================

                        perfil.rol == RolUsuario.ADMINISTRADOR &&
                                perfil.activo -> {

                            PantallaPrincipal(

                                factory =
                                    pizzeriaApplication.viewModelFactory,

                                revisionDatos =
                                    revisionDatos.intValue +
                                            pizzeriaApplication.revisionEntregas,

                                onAbrirActividad =
                                    ::abrirActividad,

                                onCerrarSesion =
                                    ::cerrarSesion,

                                modifier = modificador
                            )
                        }

                        // =====================================
                        // PERFIL DEL REPARTIDOR
                        // =====================================

                        perfil.rol == RolUsuario.REPARTIDOR &&
                                perfil.activo -> {

                            PantallaPortalRepartidor(

                                uid = perfil.uid,

                                nombre = perfil.nombre,

                                onCerrarSesion =
                                    ::cerrarSesion,

                                modifier = modificador
                            )
                        }

                        // =====================================
                        // PERFIL DEL CLIENTE
                        // =====================================

                        perfil.rol == RolUsuario.CLIENTE &&
                                perfil.activo -> {

                            PantallaPortalCliente(

                                uid = perfil.uid,

                                clienteId = perfil.clienteId,

                                nombre = perfil.nombre,

                                onCerrarSesion =
                                    ::cerrarSesion,

                                modifier = modificador
                            )
                        }

                        // =====================================
                        // OTROS ROLES
                        // =====================================

                        else -> {

                            Column(

                                modifier = modificador
                                    .fillMaxSize()
                                    .padding(24.dp),

                                horizontalAlignment =
                                    Alignment.CenterHorizontally,

                                verticalArrangement =
                                    Arrangement.spacedBy(

                                        16.dp,

                                        Alignment.CenterVertically
                                    )

                            ) {

                                Text("Bienvenido, ${perfil.nombre}")

                                Text("Rol: ${perfil.rol.name}")

                                Text(
                                    "Las funcionalidades de este perfil " +
                                            "todavía están en desarrollo."
                                )

                                Button(

                                    onClick = ::cerrarSesion

                                ) {

                                    Text("Cerrar sesión")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // =====================================
    // NAVEGACIÓN PROTEGIDA
    // =====================================

    private fun abrirActividad(pantalla: Pantalla) {

        if (!pizzeriaApplication.esAdministrador()) {

            return
        }

        when (pantalla) {

            Pantalla.PEDIDOS -> {

                startActivity(

                    Intent(

                        this,

                        PedidosActivity::class.java
                    )
                )
            }

            Pantalla.REPARTIDORES -> {

                startActivity(

                    Intent(

                        this,

                        RepartidoresActivity::class.java
                    )
                )
            }

            else -> Unit
        }
    }

    // =====================================
    // CIERRE DE SESIÓN
    // =====================================

    private fun cerrarSesion() {

        enlacePendiente = false

        autenticacionViewModel.cerrarSesion()

        stopService(

            Intent(

                this,

                PedidoService::class.java
            )
        )

        getSystemService(

            NotificationManager::class.java

        ).cancelAll()

        val intent = Intent(

            this,

            MainActivity::class.java

        ).apply {

            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        startActivity(intent)

        finish()
    }

    // =====================================
    // ACTUALIZACIÓN DE DATOS
    // =====================================

    override fun onResume() {

        super.onResume()

        revisionDatos.intValue++
    }

    // =====================================
    // RECEPCIÓN DE INTENTS EXTERNOS
    // =====================================

    override fun onNewIntent(intent: Intent) {

        super.onNewIntent(intent)

        setIntent(intent)

        procesarIntent(intent)
    }

    // =====================================
    // VALIDACIÓN DEL DEEP LINK
    // =====================================

    private fun procesarIntent(intent: Intent) {

        if (intent.action != Intent.ACTION_VIEW) {

            return
        }

        val uri = intent.data ?: return

        if (

            uri.scheme == "pizzeriaapp" &&

            uri.host == "pedido" &&

            uri.path == "/confirmacion"

        ) {

            enlacePendiente = true
        }
    }
}