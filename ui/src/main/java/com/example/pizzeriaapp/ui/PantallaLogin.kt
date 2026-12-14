package com.example.pizzeriaapp.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.ui.viewmodel.EstadoAutenticacion

@Composable
fun PantallaLogin(
    estado: EstadoAutenticacion,
    onIniciarSesion: (String, String) -> Unit,
    onRecuperarContrasena: (String) -> Unit,
    modifier: Modifier = Modifier
) {

    var correo by remember {
        mutableStateOf("")
    }

    var contrasena by remember {
        mutableStateOf("")
    }

    var contrasenaVisible by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // =====================================
        // IDENTIDAD VISUAL
        // =====================================

        Image(
            painter = painterResource(
                id = R.drawable.logo_pizzeria
            ),
            contentDescription = "Logotipo de la pizzería",
            modifier = Modifier.size(150.dp)
        )

        Text(
            text = "Pizzería Shiro",
            color = MaterialTheme.colorScheme.secondary,
            style = MaterialTheme.typography.headlineLarge
        )

        Text(
            text = "Bienvenido",
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = "Ingresa tus credenciales para continuar",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )

        // =====================================
        // CORREO ELECTRÓNICO
        // =====================================

        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it },
            label = {
                Text("Correo electrónico")
            },
            singleLine = true,
            enabled = !estado.cargando,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            modifier = Modifier.fillMaxWidth()
        )

        // =====================================
        // CONTRASEÑA
        // =====================================

        OutlinedTextField(
            value = contrasena,
            onValueChange = { contrasena = it },
            label = {
                Text("Contraseña")
            },
            singleLine = true,
            enabled = !estado.cargando,
            visualTransformation = if (contrasenaVisible) {

                VisualTransformation.None

            } else {

                PasswordVisualTransformation()
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            trailingIcon = {

                TextButton(
                    onClick = {

                        contrasenaVisible = !contrasenaVisible
                    },
                    enabled = !estado.cargando
                ) {

                    Text(
                        if (contrasenaVisible) {
                            "Ocultar"
                        } else {
                            "Mostrar"
                        }
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        // =====================================
        // INICIO DE SESIÓN
        // =====================================

        Button(
            onClick = {

                onIniciarSesion(
                    correo,
                    contrasena
                )
            },
            enabled = !estado.cargando &&
                    correo.isNotBlank() &&
                    contrasena.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Iniciar sesión")
        }

        // =====================================
        // RECUPERACIÓN DE CONTRASEÑA
        // =====================================

        TextButton(
            onClick = {

                onRecuperarContrasena(correo)
            },
            enabled = !estado.cargando &&
                    correo.isNotBlank()
        ) {

            Text("¿Olvidaste tu contraseña?")
        }

        // =====================================
        // INDICADOR DE CARGA
        // =====================================

        if (estado.cargando) {

            CircularProgressIndicator(
                modifier = Modifier.size(36.dp)
            )

            Text("Procesando solicitud...")
        }

        // =====================================
        // MENSAJES DE RESPUESTA
        // =====================================

        if (estado.mensaje.isNotBlank()) {

            Text(
                text = estado.mensaje,
                color = if (estado.esError) {

                    MaterialTheme.colorScheme.error

                } else {

                    MaterialTheme.colorScheme.primary
                },
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Text(
            text = "Acceso seguro al sistema",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}