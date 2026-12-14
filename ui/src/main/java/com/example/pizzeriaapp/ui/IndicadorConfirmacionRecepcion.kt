package com.example.pizzeriaapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.model.ConfirmacionRecepcion
import com.example.pizzeriaapp.model.EstadoPedido
import com.example.pizzeriaapp.model.PedidoRegistrado
import java.text.DateFormat
import java.util.Date

// =====================================
// INDICADOR ADMINISTRATIVO DE RECEPCIÓN
// =====================================

@Composable
fun IndicadorConfirmacionRecepcion(
    pedido: PedidoRegistrado
) {

    if (pedido.estado != EstadoPedido.ENTREGADO) {

        return
    }

    val esquema = MaterialTheme.colorScheme

    val titulo = when (pedido.confirmacionRecepcion) {

        ConfirmacionRecepcion.CONFIRMADA ->
            "Recepción confirmada"

        ConfirmacionRecepcion.NO_RECIBIDA ->
            "Pedido no recibido"

        ConfirmacionRecepcion.PENDIENTE ->
            "Confirmación pendiente"

        else ->
            "Confirmación desconocida"
    }

    val descripcion = when (pedido.confirmacionRecepcion) {

        ConfirmacionRecepcion.CONFIRMADA ->
            "El cliente confirmó que recibió su pedido."

        ConfirmacionRecepcion.NO_RECIBIDA ->
            "El cliente informa que no recibió el pedido. " +
                    "Se requiere revisar la entrega."

        ConfirmacionRecepcion.PENDIENTE ->
            "El cliente todavía no ha registrado una respuesta."

        else ->
            "No fue posible identificar la respuesta registrada."
    }

    val colorFondo = when (pedido.confirmacionRecepcion) {

        ConfirmacionRecepcion.CONFIRMADA ->
            esquema.secondaryContainer

        ConfirmacionRecepcion.NO_RECIBIDA ->
            esquema.errorContainer

        else ->
            esquema.surfaceVariant
    }

    val colorContenido = when (pedido.confirmacionRecepcion) {

        ConfirmacionRecepcion.CONFIRMADA ->
            esquema.onSecondaryContainer

        ConfirmacionRecepcion.NO_RECIBIDA ->
            esquema.onErrorContainer

        else ->
            esquema.onSurfaceVariant
    }

    Card(

        modifier = Modifier.fillMaxWidth(),

        colors = CardDefaults.cardColors(

            containerColor = colorFondo,

            contentColor = colorContenido
        )

    ) {

        Column(

            modifier = Modifier.padding(12.dp),

            verticalArrangement = Arrangement.spacedBy(6.dp)

        ) {

            Text(

                text = "Confirmación del cliente",

                style = MaterialTheme.typography.labelMedium
            )

            Text(

                text = titulo,

                style = MaterialTheme.typography.titleMedium
            )

            Text(

                text = descripcion,

                style = MaterialTheme.typography.bodyMedium
            )

            if (pedido.fechaConfirmacionRecepcionMillis > 0L) {

                val fecha = DateFormat.getDateTimeInstance(

                    DateFormat.SHORT,

                    DateFormat.SHORT

                ).format(

                    Date(pedido.fechaConfirmacionRecepcionMillis)
                )

                Text(

                    text = "Respuesta registrada: $fecha",

                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}