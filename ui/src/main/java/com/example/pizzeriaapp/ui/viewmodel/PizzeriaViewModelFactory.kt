package com.example.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.pizzeriaapp.repository.AutenticacionRepository
import com.example.pizzeriaapp.repository.ClienteRepository
import com.example.pizzeriaapp.repository.InventarioRepository
import com.example.pizzeriaapp.repository.InventarioRepositoryFirestore
import com.example.pizzeriaapp.repository.PedidoRepository
import com.example.pizzeriaapp.repository.PedidoRepositoryFirestore
import com.example.pizzeriaapp.repository.PizzeriaRepositoryEnMemoria

class PizzeriaViewModelFactory(

    private val repository: PizzeriaRepositoryEnMemoria,

    private val autenticacionRepository: AutenticacionRepository,

    private val clienteRepository: ClienteRepository,

    private val pedidoRepository: PedidoRepository =
        PedidoRepositoryFirestore(),

    private val inventarioRepository: InventarioRepository =
        InventarioRepositoryFirestore()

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

            AutenticacionViewModel::class.java -> {

                AutenticacionViewModel(
                    autenticacionRepository
                ) as T
            }

            ClienteViewModel::class.java -> {

                ClienteViewModel(
                    clienteRepository
                ) as T
            }

            PedidoViewModel::class.java -> {

                PedidoViewModel(

                    pedidoRepository,

                    clienteRepository

                ) as T
            }

            PanelViewModel::class.java -> {

                PanelViewModel(

                    pedidoRepository,

                    inventarioRepository

                ) as T
            }

            else -> {

                throw IllegalArgumentException(
                    "ViewModel desconocido: ${modelClass.name}"
                )
            }
        }
    }
}