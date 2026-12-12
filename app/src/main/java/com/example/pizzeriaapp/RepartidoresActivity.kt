package com.example.pizzeriaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.pizzeriaapp.ui.Pantalla
import com.example.pizzeriaapp.ui.PantallaPrincipal
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme

class RepartidoresActivity : ComponentActivity() {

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
                        pantallaFija = Pantalla.REPARTIDORES,
                        revisionDatos = pizzeriaApplication.revisionEntregas,
                        onVolver = { finish() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}