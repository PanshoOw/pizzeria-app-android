package com.example.pizzeriaapp

import android.os.Bundle
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.runtime.mutableIntStateOf
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.example.pizzeriaapp.ui.Pantalla

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp

import com.example.pizzeriaapp.logic.procesarPedidoEjemplo

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.pizzeriaapp.ui.PantallaPrincipal

class MainActivity : ComponentActivity() {

    private val revisionDatos = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        val pizzeriaApplication =
            application as PizzeriaApplication

        enableEdgeToEdge()

        setContent {

            PizzeriaAppTheme {

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    PantallaPrincipal(

                        factory = pizzeriaApplication.viewModelFactory,

                        revisionDatos = revisionDatos.intValue +
                                pizzeriaApplication.revisionEntregas,

                        onAbrirActividad = { pantalla ->

                            when (pantalla) {

                                Pantalla.PEDIDOS -> {

                                    startActivity(
                                        Intent(
                                            this@MainActivity,
                                            PedidosActivity::class.java
                                        )
                                    )
                                }

                                Pantalla.REPARTIDORES -> {

                                    startActivity(
                                        Intent(
                                            this@MainActivity,
                                            RepartidoresActivity::class.java
                                        )
                                    )
                                }

                                else -> Unit
                            }
                        },

                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }

        if (savedInstanceState == null) {

            procesarIntent(intent)
        }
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
    // PROCESAMIENTO DEL DEEP LINK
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

            startActivity(
                Intent(
                    this,
                    PedidosActivity::class.java
                )
            )
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {

    // Estado que almacena el resultado del pedido
    val resultado = remember {
        mutableStateOf("Presiona el botón para procesar un pedido.")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        // Mensaje de bienvenida
        Text(
            text = name
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Botón para procesar el pedido
        Button(
            onClick = {
                resultado.value = procesarPedidoEjemplo()
            }
        ) {
            Text("Procesar pedido")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Mostrar resultado del procesamiento
        Text(
            text = resultado.value
        )
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    PizzeriaAppTheme {
        Greeting("Bienvenidos a la mejor pizzería de la ciudad")
    }
}