package com.example.pizzeriaapp

import android.app.Application
import android.content.IntentFilter
import android.net.wifi.WifiManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.example.pizzeriaapp.repository.PizzeriaRepositoryEnMemoria
import com.example.pizzeriaapp.ui.viewmodel.PizzeriaViewModelFactory

class PizzeriaApplication : Application() {

    val repository by lazy {
        PizzeriaRepositoryEnMemoria()
    }

    val viewModelFactory by lazy {
        PizzeriaViewModelFactory(repository)
    }

    var revisionEntregas by mutableIntStateOf(0)
        private set

    // =====================================
    // REGISTRO DEL BROADCAST RECEIVER
    // =====================================

    override fun onCreate() {

        super.onCreate()

        val filtro = IntentFilter(
            WifiManager.NETWORK_STATE_CHANGED_ACTION
        )

        ContextCompat.registerReceiver(
            this,
            ConectividadReceiver(),
            filtro,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    // =====================================
    // ACTUALIZACIÓN DE ENTREGAS
    // =====================================

    fun notificarCambioEntrega() {

        revisionEntregas++
    }
}