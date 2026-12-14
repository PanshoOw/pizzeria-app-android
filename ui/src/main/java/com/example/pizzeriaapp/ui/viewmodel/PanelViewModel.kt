package com.example.pizzeriaapp.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.pizzeriaapp.data.ProductoDisponible
import com.example.pizzeriaapp.model.PedidoRegistrado
import com.example.pizzeriaapp.repository.InventarioRepository
import com.example.pizzeriaapp.repository.PedidoRepository
import com.example.pizzeriaapp.repository.mensajeErrorPedido
import kotlinx.coroutines.CancellationException

// =====================================
// ESTADO DEL PANEL ADMINISTRATIVO
// =====================================

data class EstadoPanel(

    val pedidos: List<PedidoRegistrado> = emptyList(),

    val productos: List<ProductoDisponible> = emptyList(),

    val pedidosListos: Boolean = false,

    val productosListos: Boolean = false,

    val errorPedidos: String = "",

    val errorProductos: String = ""
)

// =====================================
// VIEWMODEL DEL PANEL
// =====================================

class PanelViewModel(

    private val pedidoRepository: PedidoRepository,

    private val inventarioRepository: InventarioRepository

) : ViewModel() {

    var estado by mutableStateOf(EstadoPanel())
        private set

    // =====================================
    // CONSULTA DE PEDIDOS
    // =====================================

    suspend fun cargarPedidos() {

        estado = estado.copy(

            pedidos = emptyList(),

            pedidosListos = false,

            errorPedidos = ""
        )

        try {

            val pedidos =
                pedidoRepository.obtenerPedidos()

            estado = estado.copy(

                pedidos = pedidos,

                pedidosListos = true
            )

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            estado = estado.copy(

                pedidos = emptyList(),

                pedidosListos = false,

                errorPedidos = mensajeErrorPedido(e)
            )
        }
    }

    // =====================================
    // CONSULTA DE INVENTARIO
    // =====================================

    suspend fun cargarProductos() {

        estado = estado.copy(

            productos = emptyList(),

            productosListos = false,

            errorProductos = ""
        )

        try {

            val productos =
                inventarioRepository.obtenerProductos()

            estado = estado.copy(

                productos = productos,

                productosListos = true
            )

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            estado = estado.copy(

                productos = emptyList(),

                productosListos = false,

                errorProductos =
                    "No fue posible consultar el inventario."
            )
        }
    }

    // =====================================
    // SEGUIMIENTO EN TIEMPO REAL
    // =====================================

    suspend fun observarEntregas() {

        estado = estado.copy(

            pedidos = emptyList(),

            pedidosListos = false,

            errorPedidos = ""
        )

        try {

            pedidoRepository.observarPedidos().collect {

                estado = estado.copy(

                    pedidos = it,

                    pedidosListos = true,

                    errorPedidos = ""
                )
            }

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            estado = estado.copy(

                pedidos = emptyList(),

                pedidosListos = false,

                errorPedidos = mensajeErrorPedido(e)
            )
        }
    }
}