package com.example.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.pizzeriaapp.repository.PizzeriaRepositoryEnMemoria

class PizzeriaViewModelFactory(
    private val repository: PizzeriaRepositoryEnMemoria =
        PizzeriaRepositoryEnMemoria()
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        return when (modelClass) {

            MainViewModel::class.java -> {
                MainViewModel(repository) as T
            }

            RegistroViewModel::class.java -> {
                RegistroViewModel(repository) as T
            }

            ConsultaViewModel::class.java -> {
                ConsultaViewModel(repository) as T
            }

            else -> {
                throw IllegalArgumentException(
                    "ViewModel desconocido: ${modelClass.name}"
                )
            }
        }
    }
}