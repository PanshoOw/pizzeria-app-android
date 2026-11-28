package com.example.pizzeriaapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.data.ResumenPizzeria

@Composable
fun PantallaInicio(
    resumen: ResumenPizzeria?,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // =====================================
        // BIENVENIDA
        // =====================================

        Text(
            text = "Bienvenidos a la mejor pizzería de la ciudad",
            style = MaterialTheme.typography.headlineSmall
        )

        HorizontalDivider()

        // =====================================
        // RESUMEN DINÁMICO
        // =====================================

        Text(
            text = "Resumen de la pizzería",
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            text = "Clientes registrados: ${resumen?.totalClientes ?: 0}"
        )

        Text(
            text = "Pedidos realizados: ${resumen?.totalPedidos ?: 0}"
        )

        Text(
            text = "Último cliente: " +
                    (resumen?.ultimoCliente ?: "Sin clientes registrados")
        )
    }
}