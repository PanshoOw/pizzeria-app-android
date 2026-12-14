package com.example.pizzeriaapp.repository

import com.example.pizzeriaapp.data.ProductoDisponible
import com.example.pizzeriaapp.model.OpcionesPizza
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.tasks.await

// =====================================
// CONTRATO DEL REPOSITORIO
// =====================================

interface InventarioRepository {

    suspend fun obtenerProductos(): List<ProductoDisponible>
}

// =====================================
// IMPLEMENTACIÓN CON FIRESTORE
// =====================================

class InventarioRepositoryFirestore : InventarioRepository {

    private val firestore = FirebaseFirestore.getInstance()

    private val inventario =
        firestore.collection("inventario")

    companion object {

        private const val STOCK_INICIAL = 10

        private val precios = mapOf(

            "Pepperoni con bordes de queso" to 10000,

            "Margarita" to 8500,

            "Hawaiana" to 9500,

            "Vegetariana" to 9000
        )
    }

    // =====================================
    // CONSULTAR INVENTARIO
    // =====================================

    override suspend fun obtenerProductos():
            List<ProductoDisponible> {

        val documentos = inventario

            .get(Source.SERVER)

            .await()

            .documents

            .associateBy { it.id }

        return OpcionesPizza.tipos.map { tipo ->

            val documento = documentos[tipo]

            val stock = if (documento == null) {

                STOCK_INICIAL.toLong()

            } else {

                documento.getLong("unidadesDisponibles")

                    ?: throw IllegalStateException(
                        "El inventario contiene datos inválidos."
                    )
            }

            require(stock in 0L..Int.MAX_VALUE.toLong()) {

                "El inventario presenta una cantidad inválida."
            }

            ProductoDisponible(

                nombre = tipo,

                precio = precios.getValue(tipo),

                unidadesDisponibles = stock.toInt()
            )
        }
    }
}