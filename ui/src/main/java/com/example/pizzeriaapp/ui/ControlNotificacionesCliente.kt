package com.example.pizzeriaapp.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.pizzeriaapp.model.EstadoPedido
import com.example.pizzeriaapp.ui.viewmodel.EstadoPortalCliente
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

// =====================================
// CONFIGURACIÓN DE RECORDATORIOS
// =====================================

private val INTERVALO_RECORDATORIO = 60.seconds

// =====================================
// CONTROL DE NOTIFICACIONES
// =====================================

@Composable
fun ControlNotificacionesCliente(

    uid: String,

    clienteId: String,

    estado: EstadoPortalCliente

) {

    val context = LocalContext.current

    val estadoActual = rememberUpdatedState(estado)

    val notificaciones = remember(uid, clienteId) {

        NotificacionesCliente(

            context = context.applicationContext,

            uid = uid
        )
    }

    var permisoConcedido by remember(notificaciones) {

        mutableStateOf(notificaciones.tienePermiso())
    }

    val recordatoriosEmitidos = remember(uid, clienteId) {

        mutableSetOf<String>()
    }

    // =====================================
    // SOLICITUD DE PERMISO
    // =====================================

    val solicitarPermiso = rememberLauncherForActivityResult(

        contract = ActivityResultContracts.RequestPermission()

    ) {

        permisoConcedido = notificaciones.tienePermiso()
    }

    // =====================================
    // OBSERVACIÓN DE PEDIDOS CONFIRMADOS
    // =====================================

    LaunchedEffect(

        notificaciones,

        estado.datosListos,

        estado.pedidos

    ) {

        if (estado.datosListos) {

            notificaciones.procesarPedidos(estado.pedidos)
        }
    }

    // =====================================
    // RECORDATORIOS AUTOMÁTICOS
    // =====================================

    LaunchedEffect(notificaciones, permisoConcedido) {

        // Ámbito explícito para las corrutinas de recordatorios.

        val scopeRecordatorios = this

        val temporizadores = mutableMapOf<String, Job>()

        snapshotFlow {

            estadoActual.value

        }.collect { estadoConfirmado ->

            // No se generan recordatorios con datos
            // que no estén confirmados por el servidor.

            if (!estadoConfirmado.datosListos) {

                temporizadores.values.forEach {

                    it.cancel()
                }

                temporizadores.clear()

                return@collect
            }

            // Identificar los pedidos que siguen en camino.

            val pedidosEnCamino = estadoConfirmado.pedidos

                .filter {

                    it.estado == EstadoPedido.EN_CAMINO
                }

                .map {

                    it.id
                }

                .toSet()

            // Cancelar temporizadores de pedidos que
            // ya no se encuentran en camino.

            val temporizadoresObsoletos =

                temporizadores.keys.filter {

                    it !in pedidosEnCamino
                }

            temporizadoresObsoletos.forEach { pedidoId ->

                temporizadores.remove(pedidoId)?.cancel()
            }

            // Conservar únicamente los recordatorios
            // correspondientes a pedidos en camino.

            recordatoriosEmitidos.retainAll(pedidosEnCamino)

            if (!permisoConcedido) {

                return@collect
            }

            // Crear un temporizador independiente
            // para cada pedido pendiente de recordatorio.

            pedidosEnCamino.forEach { pedidoId ->

                if (

                    pedidoId !in temporizadores &&

                    pedidoId !in recordatoriosEmitidos

                ) {

                    temporizadores[pedidoId] =
                        scopeRecordatorios.launch {

                            delay(INTERVALO_RECORDATORIO)

                            // Verificar nuevamente el estado antes
                            // de publicar la notificación.

                            val datosRecientes = estadoActual.value

                            val sigueEnCamino =

                                datosRecientes.datosListos &&

                                        datosRecientes.pedidos.any {

                                            it.id == pedidoId &&

                                                    it.estado == EstadoPedido.EN_CAMINO
                                        }

                            if (

                                sigueEnCamino &&

                                pedidoId !in recordatoriosEmitidos &&

                                notificaciones.tienePermiso()

                            ) {

                                val publicado =

                                    notificaciones.notificarRecordatorio(
                                        pedidoId
                                    )

                                if (publicado) {

                                    recordatoriosEmitidos.add(pedidoId)
                                }
                            }

                            // Liberar la referencia del
                            // temporizador finalizado.

                            temporizadores.remove(pedidoId)
                        }
                }
            }
        }
    }

    // =====================================
    // INTERFAZ DE NOTIFICACIONES
    // =====================================

    Column(

        modifier = Modifier.fillMaxWidth()

    ) {

        if (permisoConcedido) {

            Text(

                text = "Notificaciones y recordatorios activados",

                style = MaterialTheme.typography.bodySmall,

                color = MaterialTheme.colorScheme.secondary
            )

        } else {

            Text(

                text = "Activa las notificaciones para recibir " +
                        "avisos sobre tus pedidos y promociones.",

                style = MaterialTheme.typography.bodySmall
            )

            OutlinedButton(

                onClick = {

                    if (

                        Build.VERSION.SDK_INT >=
                        Build.VERSION_CODES.TIRAMISU &&

                        !notificaciones.tienePermiso()

                    ) {

                        solicitarPermiso.launch(
                            Manifest.permission.POST_NOTIFICATIONS
                        )
                    }

                    permisoConcedido = notificaciones.tienePermiso()
                },

                modifier = Modifier.fillMaxWidth()

            ) {

                Text("Activar notificaciones")
            }

            Text(

                text = "Si el permiso está bloqueado, puedes " +
                        "habilitarlo desde los ajustes de Android.",

                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}