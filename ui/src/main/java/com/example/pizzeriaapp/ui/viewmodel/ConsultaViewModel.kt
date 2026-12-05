package com.example.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.pizzeriaapp.data.ProductoDisponible
import com.example.pizzeriaapp.repository.ProductosRepository

class ConsultaViewModel(
    private val repository: ProductosRepository
) : ViewModel() {

    // =====================================
    // ESTADO DEL CATÁLOGO
    // =====================================

    private val _productos = MutableLiveData(
        repository.obtenerProductos()
    )

    val productos: LiveData<List<ProductoDisponible>> = _productos

    // =====================================
    // ACTUALIZACIÓN DE DATOS
    // =====================================

    fun actualizarDatos() {

        _productos.value = repository.obtenerProductos()
    }
}