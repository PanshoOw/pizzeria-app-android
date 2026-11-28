package com.example.pizzeriaapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.data.ProductoDisponible
import java.text.NumberFormat
import java.util.Locale

@Composable
fun PantallaProductos(
    productos: List<ProductoDisponible>,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // =====================================
        // ENCABEZADO DEL CATÁLOGO
        // =====================================

        Text(
            text = "Nuestros productos",
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            text = "Consulta los productos y su disponibilidad.",
            style = MaterialTheme.typography.bodyMedium
        )

        // =====================================
        // CATÁLOGO DE PRODUCTOS
        // =====================================

        if (productos.isEmpty()) {

            Text(
                text = "No hay productos registrados."
            )

        } else {

            productos.forEach { producto ->

                TarjetaProducto(
                    producto = producto
                )
            }
        }
    }
}

// =====================================
// TARJETA INDIVIDUAL DE PRODUCTO
// =====================================

@Composable
private fun TarjetaProducto(
    producto: ProductoDisponible,
    modifier: Modifier = Modifier
) {

    // Formatear el precio en pesos chilenos.
    val formatoMoneda = NumberFormat.getCurrencyInstance(
        Locale.forLanguageTag("es-CL")
    )

    val disponible = producto.unidadesDisponibles > 0

    Card(
        modifier = modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            // Nombre del producto.
            Text(
                text = producto.nombre,
                style = MaterialTheme.typography.titleMedium
            )

            HorizontalDivider()

            // Precio unitario.
            Text(
                text = "Precio unitario: " +
                        formatoMoneda.format(producto.precio),
                style = MaterialTheme.typography.bodyLarge
            )

            // Disponibilidad según el inventario.
            Text(
                text = "Unidades disponibles: " +
                        producto.unidadesDisponibles
            )

            // Estado del producto.
            Text(
                text = if (disponible) {
                    "Disponible"
                } else {
                    "Agotado"
                },
                color = if (disponible) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                },
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}