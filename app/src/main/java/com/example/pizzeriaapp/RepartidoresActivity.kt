package com.example.pizzeriaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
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
import com.example.pizzeriaapp.repository.PedidoRepositoryFirestore
import com.example.pizzeriaapp.repository.RepartidorRepositoryFirestore
import com.example.pizzeriaapp.ui.BarraNavegacion
import com.example.pizzeriaapp.ui.Pantalla
import com.example.pizzeriaapp.ui.PantallaGestionEntregas
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.example.pizzeriaapp.ui.viewmodel.GestionEntregasViewModel
import com.example.pizzeriaapp.ui.viewmodel.GestionEntregasViewModelFactory

class RepartidoresActivity : ComponentActivity() {

    private val pizzeriaApplication: PizzeriaApplication
        get() = application as PizzeriaApplication

    private lateinit var gestionViewModel:
            GestionEntregasViewModel

    // =====================================
    // CREACIÓN DE LA ACTIVITY
    // =====================================

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        if (!pizzeriaApplication.esAdministrador()) {

            finish()

            return
        }

        val factory = GestionEntregasViewModelFactory(

            pedidoRepository =
                PedidoRepositoryFirestore(),

            repartidorRepository =
                RepartidorRepositoryFirestore()
        )

        gestionViewModel = ViewModelProvider(

            this,

            factory

        )[GestionEntregasViewModel::class.java]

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

                            pantallaActual = Pantalla.REPARTIDORES,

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

                            PantallaGestionEntregas(

                                viewModel = gestionViewModel,

                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // =====================================
    // CICLO DE VIDA
    // =====================================

    override fun onStart() {

        super.onStart()

        if (!pizzeriaApplication.esAdministrador()) {

            finish()

            return
        }

        if (::gestionViewModel.isInitialized) {

            gestionViewModel.iniciar()
        }
    }

    override fun onResume() {

        super.onResume()

        if (!pizzeriaApplication.esAdministrador()) {

            finish()
        }
    }

    override fun onStop() {

        if (::gestionViewModel.isInitialized) {

            gestionViewModel.detener()
        }

        super.onStop()
    }
}