package com.example.pizzeriaapp

import android.Manifest
import android.content.ClipData
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.example.pizzeriaapp.model.Pedido
import com.example.pizzeriaapp.ui.Pantalla
import com.example.pizzeriaapp.ui.PantallaPrincipal
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme

class PedidosActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        val pizzeriaApplication =
            application as PizzeriaApplication

        solicitarPermisoNotificaciones()

        enableEdgeToEdge()

        setContent {

            PizzeriaAppTheme {

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    PantallaPrincipal(

                        factory = pizzeriaApplication.viewModelFactory,

                        pantallaFija = Pantalla.PEDIDOS,

                        revisionDatos = pizzeriaApplication.revisionEntregas,

                        onVolver = { finish() },

                        onPedidoRegistrado = { pedidoId ->
                            iniciarSeguimiento(pedidoId)
                        },

                        onCompartirPedidos = { pedidos ->
                            compartirPedidos(pedidos)
                        },

                        onActualizarPedido = { pedidoId, nuevoEstado ->

                            val actualizado = pizzeriaApplication.repository
                                .actualizarEstadoPedido(
                                    pedidoId,
                                    nuevoEstado
                                )

                            if (actualizado) {

                                pizzeriaApplication.notificarCambioEntrega()
                            }
                        },

                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    // =====================================
    // SERVICIO DE SEGUIMIENTO
    // =====================================

    private fun iniciarSeguimiento(pedidoId: Int) {

        val intent = Intent(
            this,
            PedidoService::class.java
        ).apply {

            putExtra(
                PedidoService.EXTRA_PEDIDO_ID,
                pedidoId
            )
        }

        ContextCompat.startForegroundService(
            this,
            intent
        )
    }

    // =====================================
    // PERMISO DE NOTIFICACIONES
    // =====================================

    private fun solicitarPermisoNotificaciones() {

        if (
            Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            requestPermissions(
                arrayOf(
                    Manifest.permission.POST_NOTIFICATIONS
                ),
                100
            )
        }
    }

    // =====================================
    // CONTENT PROVIDER E INTENT IMPLÍCITO
    // =====================================

    private fun compartirPedidos(pedidos: List<Pedido>) {

        if (pedidos.isEmpty()) {
            return
        }

        val uri = PedidosContentProvider.crearExportacion(
            this,
            pedidos
        )

        val mensaje = pedidos.joinToString("\n\n") { pedido ->

            "Pedido #${pedido.id}\n" +
                    "Cantidad de pizzas: ${pedido.cantidadPizzas}\n" +
                    "Estado: ${pedido.estado}"
        }

        val intent = Intent(Intent.ACTION_SEND).apply {

            type = PedidosContentProvider.TIPO_MIME

            putExtra(
                Intent.EXTRA_SUBJECT,
                "Pedidos de PizzeriaApp"
            )

            putExtra(
                Intent.EXTRA_TEXT,
                mensaje
            )

            putExtra(
                Intent.EXTRA_STREAM,
                uri
            )

            clipData = ClipData.newRawUri(
                "Pedidos",
                uri
            )

            addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }

        startActivity(
            Intent.createChooser(
                intent,
                "Compartir pedidos"
            )
        )
    }
}