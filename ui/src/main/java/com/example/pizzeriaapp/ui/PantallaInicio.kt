package com.example.pizzeriaapp.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.data.ResumenPizzeria

@Composable
fun PantallaInicio(

    resumen: ResumenPizzeria?,

    onNavegar: (Pantalla) -> Unit,

    modifier: Modifier = Modifier,

    clientesDisponibles: Boolean = true,

    pedidosDisponibles: Boolean = true

) {

    Column(

        modifier = modifier.fillMaxWidth(),

        verticalArrangement = Arrangement.spacedBy(12.dp)

    ) {

        // =====================================
        // IDENTIDAD DE LA PIZZERÍA
        // =====================================

        Image(

            painter = painterResource(
                id = R.drawable.logo_pizzeria
            ),

            contentDescription = "Logotipo de Pizzería Shiro",

            modifier = Modifier
                .size(110.dp)
                .align(Alignment.CenterHorizontally)
        )

        Text(

            text = "Pizzería Shiro",
            color = MaterialTheme.colorScheme.secondary,

            style = MaterialTheme.typography.headlineLarge,

            textAlign = TextAlign.Center,

            modifier = Modifier.fillMaxWidth()
        )

        Text(

            text = "Bienvenidos a la mejor pizzería de la ciudad",

            style = MaterialTheme.typography.bodyLarge,

            textAlign = TextAlign.Center,

            modifier = Modifier.fillMaxWidth()
        )

        HorizontalDivider()

        // =====================================
        // RESUMEN DE LA PIZZERÍA
        // =====================================

        Text(

            text = "Resumen de la pizzería",

            style = MaterialTheme.typography.titleLarge
        )

        Text(

            text = if (clientesDisponibles) {

                "Clientes registrados: ${resumen?.totalClientes ?: 0}"

            } else {

                "Clientes registrados: No disponible"
            }
        )

        Text(

            text = if (pedidosDisponibles) {

                "Pedidos realizados: ${resumen?.totalPedidos ?: 0}"

            } else {

                "Pedidos realizados: No disponible"
            }
        )

        Text(

            text = if (clientesDisponibles) {

                "Último cliente: " +
                        (resumen?.ultimoCliente
                            ?: "Sin clientes registrados")

            } else {

                "Último cliente: No disponible"
            }
        )

        HorizontalDivider()

        // =====================================
        // NAVEGACIÓN
        // =====================================

        Text(

            text = "Gestión de la pizzería",

            style = MaterialTheme.typography.titleLarge
        )

        Button(

            onClick = {
                onNavegar(Pantalla.CLIENTES)
            },

            modifier = Modifier.fillMaxWidth()

        ) {

            Text("Gestionar clientes")
        }

        Button(

            onClick = {
                onNavegar(Pantalla.PRODUCTOS)
            },

            modifier = Modifier.fillMaxWidth()

        ) {

            Text("Consultar productos")
        }

        Button(

            onClick = {
                onNavegar(Pantalla.PEDIDOS)
            },

            modifier = Modifier.fillMaxWidth()

        ) {

            Text("Gestionar pedidos")
        }

        Button(

            onClick = {
                onNavegar(Pantalla.REPARTIDORES)
            },

            modifier = Modifier.fillMaxWidth()

        ) {

            Text("Seguimiento de entregas")
        }

        // =====================================
        // HISTORIAL DE ACTIVIDADES
        // =====================================

        BotonHistorialActividades()
    }
}