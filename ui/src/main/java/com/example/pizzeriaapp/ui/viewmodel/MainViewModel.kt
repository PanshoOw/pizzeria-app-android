package com.example.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.pizzeriaapp.data.ResumenPizzeria
import com.example.pizzeriaapp.repository.ResumenRepository

class MainViewModel(
    private val repository: ResumenRepository
) : ViewModel() {

    // =====================================
    // ESTADO DEL RESUMEN
    // =====================================

    private val _resumen = MutableLiveData(
        repository.obtenerResumen()
    )

    val resumen: LiveData<ResumenPizzeria> = _resumen

    // =====================================
    // ACTUALIZACIÓN DE DATOS
    // =====================================

    fun actualizarDatos() {

        _resumen.value = repository.obtenerResumen()
    }
}