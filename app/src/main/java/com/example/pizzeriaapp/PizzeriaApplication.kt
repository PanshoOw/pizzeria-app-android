package com.example.pizzeriaapp

import android.app.Application
import android.content.IntentFilter
import android.net.wifi.WifiManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.example.pizzeriaapp.model.RolUsuario
import com.example.pizzeriaapp.repository.AutenticacionRepositoryFirebase
import com.example.pizzeriaapp.repository.ClienteRepositoryFirestore
import com.example.pizzeriaapp.repository.PizzeriaRepositoryEnMemoria
import com.example.pizzeriaapp.ui.viewmodel.PizzeriaViewModelFactory

class PizzeriaApplication : Application() {

    val repository by lazy {
        PizzeriaRepositoryEnMemoria()
    }

    val autenticacionRepository by lazy {
        AutenticacionRepositoryFirebase()
    }

    val clienteRepository by lazy {

        ClienteRepositoryFirestore()
    }

    val viewModelFactory by lazy {

        PizzeriaViewModelFactory(
            repository,
            autenticacionRepository,
            clienteRepository
        )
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
    // CONTROL DE ACCESO ADMINISTRATIVO
    // =====================================

    fun esAdministrador(): Boolean {

        val perfil = autenticacionRepository.perfilActual

        return perfil != null &&
                perfil.activo &&
                perfil.rol == RolUsuario.ADMINISTRADOR
    }

    // =====================================
    // ACTUALIZACIÓN DE ENTREGAS
    // =====================================

    fun notificarCambioEntrega() {

        revisionEntregas++
    }
}