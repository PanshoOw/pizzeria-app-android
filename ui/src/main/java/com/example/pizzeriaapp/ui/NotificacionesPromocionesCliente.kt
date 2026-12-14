package com.example.pizzeriaapp.ui

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.pizzeriaapp.model.Promocion

class NotificacionesPromocionesCliente(

    private val context: Context,

    private val uid: String

) {

    companion object {

        private const val CANAL_PROMOCIONES = "promociones_cliente"

        private const val ID_NOTIFICACION = 2002
    }

    private val notificationManager =

        context.getSystemService(
            Context.NOTIFICATION_SERVICE
        ) as NotificationManager

    private var promocionesAnteriores: Set<String>? = null

    init {

        crearCanal()
    }

    // =====================================
    // CANAL DE NOTIFICACIONES
    // =====================================

    private fun crearCanal() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val canal = NotificationChannel(

                CANAL_PROMOCIONES,

                "Promociones de la pizzería",

                NotificationManager.IMPORTANCE_DEFAULT

            ).apply {

                description =
                    "Avisos sobre nuevas promociones y ofertas especiales."
            }

            notificationManager.createNotificationChannel(canal)
        }
    }

    // =====================================
    // VALIDACIÓN DE PERMISOS
    // =====================================

    private fun tienePermiso(): Boolean {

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

        return NotificationManagerCompat
            .from(context)
            .areNotificationsEnabled()
    }

    // =====================================
    // DETECCIÓN DE NUEVAS PROMOCIONES
    // =====================================

    fun procesarPromociones(

        promociones: List<Promocion>

    ) {

        val promocionesActivas = promociones.filter {

            it.activa
        }

        val actuales = promocionesActivas.map {

            it.id

        }.toSet()

        val anteriores = promocionesAnteriores

        promocionesAnteriores = actuales

        // La primera consulta establece el estado inicial.
        // No se notifican promociones que ya estaban activas.

        if (anteriores == null) {

            return
        }

        promocionesActivas.filter {

            it.id !in anteriores

        }.forEach {

            enviarNotificacion(it)
        }
    }

    // =====================================
    // ENVÍO DE NOTIFICACIÓN
    // =====================================

    private fun enviarNotificacion(

        promocion: Promocion

    ) {

        if (!tienePermiso()) {

            return
        }

        val intent = context.packageManager
            .getLaunchIntentForPackage(context.packageName)

        val pendingIntent = intent?.let {

            PendingIntent.getActivity(

                context,

                1,

                it,

                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )
        }

        val constructor = NotificationCompat.Builder(

            context,

            CANAL_PROMOCIONES

        )

            .setSmallIcon(android.R.drawable.ic_dialog_info)

            .setContentTitle(promocion.titulo)

            .setContentText(promocion.descripcion)

            .setStyle(

                NotificationCompat.BigTextStyle()
                    .bigText(promocion.descripcion)
            )

            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

            .setCategory(NotificationCompat.CATEGORY_PROMO)

            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)

            .setAutoCancel(true)

        if (pendingIntent != null) {

            constructor.setContentIntent(pendingIntent)
        }

        try {

            notificationManager.notify(

                "promocion_${uid}_${promocion.id}",

                ID_NOTIFICACION,

                constructor.build()
            )

        } catch (_: SecurityException) {

            // El permiso pudo ser revocado durante la operación.
            // Se mantiene el funcionamiento normal del portal.
        }
    }
}