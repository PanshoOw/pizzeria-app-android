package com.example.pizzeriaapp.ui

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.pizzeriaapp.model.EstadoPedido
import com.example.pizzeriaapp.model.PedidoRegistrado

class NotificacionesCliente(
    private val context: Context,
    private val uid: String
) {

    companion object {

        private const val CANAL_PEDIDOS = "pedidos_cliente"

        private const val ID_NOTIFICACION = 2001
    }

    private val notificationManager =
        context.getSystemService(NotificationManager::class.java)

    private var estadosAnteriores: Map<String, String>? = null

    init {

        crearCanal()
    }

    // =====================================
    // CANAL DE NOTIFICACIONES
    // =====================================

    private fun crearCanal() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val canal = NotificationChannel(

                CANAL_PEDIDOS,

                "Mis pedidos",

                NotificationManager.IMPORTANCE_HIGH

            ).apply {

                description =
                    "Notificaciones sobre el estado de tus pedidos."
            }

            notificationManager.createNotificationChannel(canal)
        }
    }

    // =====================================
    // VALIDACIÓN DE PERMISOS
    // =====================================

    fun tienePermiso(): Boolean {

        if (

            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.TIRAMISU &&

            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED

        ) {

            return false
        }

        return notificationManager.areNotificationsEnabled()
    }

    // =====================================
    // DETECCIÓN DE CAMBIOS EN LOS PEDIDOS
    // =====================================

    fun procesarPedidos(
        pedidos: List<PedidoRegistrado>
    ) {

        val estadosActuales = pedidos.associate {

            it.id to it.estado
        }

        val anteriores = estadosAnteriores

        estadosAnteriores = estadosActuales

        // La primera consulta establece el estado inicial.
        // No se notifican pedidos históricos.

        if (anteriores == null) {

            return
        }

        pedidos.forEach { pedido ->

            val estadoAnterior = anteriores[pedido.id]

            when {

                estadoAnterior == null -> {

                    if (pedido.estado != EstadoPedido.ENTREGADO) {

                        notificarNuevoPedido(pedido)
                    }
                }

                estadoAnterior != pedido.estado -> {

                    notificarCambioEstado(pedido)
                }
            }
        }
    }

    // =====================================
    // NOTIFICACIÓN DE NUEVO PEDIDO
    // =====================================

    private fun notificarNuevoPedido(
        pedido: PedidoRegistrado
    ) {

        enviarNotificacion(

            pedidoId = pedido.id,

            titulo = "Pedido recibido",

            mensaje = "Tu pedido ha sido registrado. " +
                    obtenerMensajeEstado(pedido.estado)
        )
    }

    // =====================================
    // NOTIFICACIÓN DE CAMBIO DE ESTADO
    // =====================================

    private fun notificarCambioEstado(
        pedido: PedidoRegistrado
    ) {

        val mensaje = obtenerMensajeEstado(pedido.estado)

        if (mensaje.isBlank()) {

            return
        }

        enviarNotificacion(

            pedidoId = pedido.id,

            titulo = "Pedido: ${pedido.estado}",

            mensaje = mensaje
        )
    }

    // =====================================
    // RECORDATORIO AUTOMÁTICO DE ENTREGA
    // =====================================

    fun notificarRecordatorio(
        pedidoId: String
    ): Boolean {

        return enviarNotificacion(

            pedidoId = pedidoId,

            titulo = "Recordatorio de entrega",

            mensaje = "Tu pedido continúa en camino. " +
                    "Mantente atento para recibirlo."
        )
    }

    // =====================================
    // MENSAJES SEGÚN EL ESTADO
    // =====================================

    private fun obtenerMensajeEstado(
        estado: String
    ): String {

        return when (estado) {

            EstadoPedido.EN_PREPARACION ->

                "Estamos preparando tu pedido."

            EstadoPedido.EN_CAMINO ->

                "Tu pedido va en camino. Prepárate para recibirlo."

            EstadoPedido.ENTREGADO ->

                "Tu pedido ha sido entregado. ¡Gracias por tu compra!"

            else -> ""
        }
    }

    // =====================================
    // NOTIFICACIÓN NATIVA DE ANDROID
    // =====================================

    private fun enviarNotificacion(

        pedidoId: String,

        titulo: String,

        mensaje: String

    ): Boolean {

        if (!tienePermiso()) {

            return false
        }

        val intent = context.packageManager
            .getLaunchIntentForPackage(context.packageName)

        val pendingIntent = intent?.let {

            PendingIntent.getActivity(

                context,

                0,

                it,

                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )
        }

        val constructor = NotificationCompat.Builder(

            context,

            CANAL_PEDIDOS

        )

            .setSmallIcon(android.R.drawable.ic_dialog_info)

            .setContentTitle(titulo)

            .setContentText(mensaje)

            .setStyle(

                NotificationCompat.BigTextStyle()
                    .bigText(mensaje)
            )

            .setPriority(NotificationCompat.PRIORITY_HIGH)

            .setCategory(NotificationCompat.CATEGORY_STATUS)

            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)

            .setAutoCancel(true)

        if (pendingIntent != null) {

            constructor.setContentIntent(pendingIntent)
        }

        return try {

            notificationManager.notify(

                "cliente_${uid}_$pedidoId",

                ID_NOTIFICACION,

                constructor.build()
            )

            true

        } catch (_: SecurityException) {

            // El permiso pudo ser revocado durante la operación.

            false
        }
    }
}