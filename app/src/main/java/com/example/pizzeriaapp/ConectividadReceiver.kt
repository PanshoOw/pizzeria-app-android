package com.example.pizzeriaapp

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.NetworkInfo
import android.net.wifi.WifiManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat

@Suppress("DEPRECATION")
class ConectividadReceiver : BroadcastReceiver() {

    companion object {

        private const val CANAL_CONECTIVIDAD = "conectividad"

        private const val ID_NOTIFICACION = 2000
    }

    private var wifiConectado: Boolean? = null

    // =====================================
    // RECEPCIÓN DE EVENTOS WI-FI
    // =====================================

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {

        if (intent.action != WifiManager.NETWORK_STATE_CHANGED_ACTION) {
            return
        }

        Log.i(
            "ConectividadReceiver",
            "Evento recibido: ${intent.action}"
        )

        val informacionRed = intent.getParcelableExtra<NetworkInfo>(
            WifiManager.EXTRA_NETWORK_INFO
        )

        if (informacionRed == null) {

            Log.w(
                "ConectividadReceiver",
                "Información de red no disponible."
            )

            return
        }

        val conexionActual = informacionRed.isConnected

        Log.i(
            "ConectividadReceiver",
            "Wi-Fi anterior: $wifiConectado | Wi-Fi actual: $conexionActual"
        )

        if (conexionActual && wifiConectado == false) {

            Log.i(
                "ConectividadReceiver",
                "Conexión Wi-Fi detectada."
            )

            enviarNotificacion(context)
        }

        wifiConectado = conexionActual
    }

    // =====================================
    // NOTIFICACIÓN DE CONECTIVIDAD
    // =====================================

    private fun enviarNotificacion(context: Context) {

        val pizzeriaApplication =
            context.applicationContext as PizzeriaApplication

        if (!pizzeriaApplication.esAdministrador()) {

            return
        }

        if (
            Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            Log.w(
                "ConectividadReceiver",
                "Permiso de notificaciones no concedido."
            )

            return
        }

        val notificationManager = context.getSystemService(
            NotificationManager::class.java
        )

        if (Build.VERSION.SDK_INT >= 26) {

            val canal = NotificationChannel(
                CANAL_CONECTIVIDAD,
                "Conectividad",
                NotificationManager.IMPORTANCE_HIGH
            )

            notificationManager.createNotificationChannel(canal)
        }

        val notificacion = NotificationCompat.Builder(
            context,
            CANAL_CONECTIVIDAD
        )
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Pizzería Shiro — Wi-Fi conectado")
            .setContentText(
                "Conexión detectada. Pedidos disponibles para exportación."
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(
            ID_NOTIFICACION,
            notificacion
        )

        Log.i(
            "ConectividadReceiver",
            "Notificación de conectividad generada."
        )
    }
}