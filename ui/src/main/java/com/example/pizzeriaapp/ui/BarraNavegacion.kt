package com.example.pizzeriaapp.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraNavegacion(
    pantallaActual: Pantalla,
    onNavegar: (Pantalla) -> Unit,
    modifier: Modifier = Modifier,
    mostrarMenu: Boolean = true,
    onCerrarSesion: (() -> Unit)? = null
) {

    var menuExpandido by remember {
        mutableStateOf(false)
    }

    TopAppBar(

        modifier = modifier,

        title = {
            Text(
                text = if (pantallaActual == Pantalla.INICIO) {
                    "Pizzería Shiro"
                } else {
                    pantallaActual.titulo
                }
            )
        },

        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.secondary,
            titleContentColor = MaterialTheme.colorScheme.onSecondary,
            actionIconContentColor = MaterialTheme.colorScheme.onSecondary,
            navigationIconContentColor = MaterialTheme.colorScheme.onSecondary
        ),

        windowInsets = WindowInsets(0, 0, 0, 0),

        navigationIcon = {

            if (pantallaActual != Pantalla.INICIO) {

                IconButton(
                    onClick = {
                        onNavegar(Pantalla.INICIO)
                    }
                ) {

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver"
                    )
                }
            }
        },

        actions = {

            if (mostrarMenu) {

                Box {

                    IconButton(
                        onClick = {
                            menuExpandido = true
                        }
                    ) {

                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Abrir menú de navegación"
                        )
                    }

                    DropdownMenu(
                        expanded = menuExpandido,
                        onDismissRequest = {
                            menuExpandido = false
                        }
                    ) {

                        Pantalla.entries.forEach { pantalla ->

                            DropdownMenuItem(

                                text = {
                                    Text(
                                        text = pantalla.titulo,
                                        color = if (pantalla == pantallaActual) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                },

                                leadingIcon = {

                                    Icon(
                                        imageVector = when (pantalla) {

                                            Pantalla.INICIO ->
                                                Icons.Default.Home

                                            Pantalla.CLIENTES ->
                                                Icons.Default.Person

                                            Pantalla.PRODUCTOS ->
                                                Icons.AutoMirrored.Filled.List

                                            Pantalla.PEDIDOS ->
                                                Icons.Default.ShoppingCart

                                            Pantalla.REPARTIDORES ->
                                                Icons.Default.Person
                                        },

                                        contentDescription = null
                                    )
                                },

                                onClick = {

                                    menuExpandido = false

                                    onNavegar(pantalla)
                                }
                            )
                        }

                        if (onCerrarSesion != null) {

                            DropdownMenuItem(

                                text = {
                                    Text("Cerrar sesión")
                                },

                                onClick = {

                                    menuExpandido = false

                                    onCerrarSesion()
                                }
                            )
                        }
                    }
                }
            }
        }
    )
}