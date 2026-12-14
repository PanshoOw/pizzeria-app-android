package com.example.pizzeriaapp

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat

class PedidoService : Service() {

    companion object {

        const val EXTRA_PEDIDO_ID = "pedido_id"

        private const val CANAL_SERVICIO = "servicio_pedidos"
        private const val CANAL_ENTREGAS = "entregas_pedidos"

        private const val ID_SERVICIO = 1
    }

    private val handler = Handler(
        Looper.getMainLooper()
    )

    private val pedidosActivos = mutableSetOf<Int>()

    private val pizzeriaApplication: PizzeriaApplication
        get() = application as PizzeriaApplication

    private val notificationManager: NotificationManager
        get() = getSystemService(
            NotificationManager::class.java
        )

    override fun onCreate() {

        super.onCreate()

        crearCanales()
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        val notificacion = crearNotificacionServicio()

        if (Build.VERSION.SDK_INT >= 34) {

            startForeground(
                ID_SERVICIO,
                notificacion,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SHORT_SERVICE
            )

        } else {

            startForeground(
                ID_SERVICIO,
                notificacion
            )
        }

        val pedidoId = intent?.getIntExtra(
            EXTRA_PEDIDO_ID,
            -1
        ) ?: -1

        val pedido = pizzeriaApplication.repository
            .obtenerPedidos()
            .firstOrNull { it.id == pedidoId }

        if (
            pedido != null &&
            pedido.estado == "En preparación" &&
            pedidosActivos.add(pedidoId)
        ) {

            programarEntrega(pedidoId)
        }

        if (pedidosActivos.isEmpty()) {
            stopSelf()
        }

        return START_NOT_STICKY
    }

    // =====================================
    // SEGUIMIENTO AUTOMÁTICO
    // =====================================

    private fun programarEntrega(pedidoId: Int) {

        handler.postDelayed({

            actualizarPedido(
                pedidoId,
                "En camino"
            )

        }, 8000L)

        handler.postDelayed({

            actualizarPedido(
                pedidoId,
                "Entregado"
            )

            pedidosActivos.remove(pedidoId)

            if (pedidosActivos.isEmpty()) {
                stopSelf()
            }

        }, 20000L)
    }

    private fun actualizarPedido(
        pedidoId: Int,
        estado: String
    ) {

        val actualizado = pizzeriaApplication.repository
            .actualizarEstadoPedido(
                pedidoId,
                estado
            )

        if (actualizado) {

            pizzeriaApplication.notificarCambioEntrega()

            enviarNotificacion(
                pedidoId,
                estado
            )
        }
    }

    // =====================================
    // CANALES DE NOTIFICACIÓN
    // =====================================

    private fun crearCanales() {

        if (Build.VERSION.SDK_INT >= 26) {

            val canalServicio = NotificationChannel(
                CANAL_SERVICIO,
                "Seguimiento de pedidos",
                NotificationManager.IMPORTANCE_LOW
            )

            val canalEntregas = NotificationChannel(
                CANAL_ENTREGAS,
                "Estados de entrega",
                NotificationManager.IMPORTANCE_HIGH
            )

            notificationManager.createNotificationChannel(
                canalServicio
            )

            notificationManager.createNotificationChannel(
                canalEntregas
            )
        }
    }

    private fun crearNotificacionServicio(): Notification {

        return NotificationCompat.Builder(
            this,
            CANAL_SERVICIO
        )
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Pizzería Shiro")
            .setContentText("Seguimiento de pedidos activo")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
    }

    // =====================================
    // NOTIFICACIONES DE ENTREGA
    // =====================================

    private fun enviarNotificacion(
        pedidoId: Int,
        estado: String
    ) {

        if (
            Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val mensaje = when (estado) {

            "En camino" ->
                "Tu pedido #$pedidoId está en camino."

            "Entregado" ->
                "Tu pedido #$pedidoId ha sido entregado."

            else ->
                "Tu pedido #$pedidoId cambió de estado."
        }

        val notificacion = NotificationCompat.Builder(
            this,
            CANAL_ENTREGAS
        )
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Pizzería Shiro — $estado")
            .setContentText(mensaje)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        val notificacionId = 1000 + pedidoId * 2 +
                if (estado == "Entregado") 1 else 0

        notificationManager.notify(
            notificacionId,
            notificacion
        )
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onTimeout(startId: Int) {
        stopSelf()
    }

    override fun onDestroy() {

        handler.removeCallbacksAndMessages(null)

        pedidosActivos.clear()

        super.onDestroy()
    }
}