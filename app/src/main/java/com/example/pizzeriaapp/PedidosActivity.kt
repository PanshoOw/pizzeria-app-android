package com.example.pizzeriaapp

import android.content.ClipData
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import com.example.pizzeriaapp.model.PedidoRegistrado
import com.example.pizzeriaapp.repository.PedidoRepositoryFirestore
import com.example.pizzeriaapp.ui.BarraNavegacion
import com.example.pizzeriaapp.ui.Pantalla
import com.example.pizzeriaapp.ui.PantallaPedidosFirestore
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.example.pizzeriaapp.ui.viewmodel.PedidoViewModel
import com.example.pizzeriaapp.ui.viewmodel.PedidoViewModelFactory

class PedidosActivity : ComponentActivity() {

    private val pizzeriaApplication: PizzeriaApplication
        get() = application as PizzeriaApplication

    private lateinit var pedidoViewModel: PedidoViewModel

    // =====================================
    // CREACIÓN DE LA ACTIVITY
    // =====================================

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        if (!pizzeriaApplication.esAdministrador()) {

            finish()

            return
        }

        val factory = PedidoViewModelFactory(

            pedidoRepository =
                PedidoRepositoryFirestore(),

            clienteRepository =
                pizzeriaApplication.clienteRepository
        )

        pedidoViewModel = ViewModelProvider(

            this,

            factory

        )[PedidoViewModel::class.java]

        enableEdgeToEdge()

        setContent {

            PizzeriaAppTheme {

                Scaffold(

                    modifier = Modifier.fillMaxSize()

                ) { innerPadding ->

                    Column(

                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)

                    ) {

                        BarraNavegacion(

                            pantallaActual = Pantalla.PEDIDOS,

                            onNavegar = {

                                finish()
                            },

                            mostrarMenu = false
                        )

                        var visible by remember {

                            mutableStateOf(false)
                        }

                        LaunchedEffect(Unit) {

                            visible = true
                        }

                        AnimatedVisibility(

                            visible = visible,

                            enter = fadeIn(),

                            exit = fadeOut(),

                            modifier = Modifier.weight(1f)

                        ) {

                            PantallaPedidosFirestore(

                                viewModel = pedidoViewModel,

                                onCompartirPedidos = {

                                    compartirPedidos(it)
                                },

                                modifier = Modifier

                                    .padding(16.dp)

                                    .imePadding()
                            )
                        }
                    }
                }
            }
        }
    }

    // =====================================
    // CONTROL DEL CICLO DE VIDA
    // =====================================

    override fun onStart() {

        super.onStart()

        if (!pizzeriaApplication.esAdministrador()) {

            finish()

            return
        }

        if (::pedidoViewModel.isInitialized) {

            pedidoViewModel.iniciarObservacion()
        }
    }

    override fun onResume() {

        super.onResume()

        if (!pizzeriaApplication.esAdministrador()) {

            finish()
        }
    }

    override fun onStop() {

        if (::pedidoViewModel.isInitialized) {

            pedidoViewModel.detenerObservacion()
        }

        super.onStop()
    }

    // =====================================
    // CONTENT PROVIDER E INTENT IMPLÍCITO
    // =====================================

    private fun compartirPedidos(

        pedidos: List<PedidoRegistrado>

    ) {

        if (

            pedidos.isEmpty() ||

            !pizzeriaApplication.esAdministrador()

        ) return

        try {

            val uri =
                PedidosContentProvider.crearExportacionPersistente(

                    this,

                    pedidos
                )

            val mensaje = pedidos.joinToString("\n\n") { pedido ->

                "Pedido #${pedido.id}\n" +

                        "Pizza: ${pedido.tipoPizza}\n" +

                        "Tamaño: ${pedido.tamano}\n" +

                        "Cantidad: ${pedido.cantidad}\n" +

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

        } catch (_: Exception) {

            Toast.makeText(

                this,

                "No fue posible exportar los pedidos.",

                Toast.LENGTH_LONG

            ).show()
        }
    }
}