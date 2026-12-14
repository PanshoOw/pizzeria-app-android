package com.example.pizzeriaapp.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// =====================================
// TEMA CLARO
// =====================================

private val LightColorScheme = lightColorScheme(

    // Identidad principal.

    primary = RojoItaliano,
    onPrimary = Blanco,

    primaryContainer = RojoSuave,
    onPrimaryContainer = RojoOscuro,

    // Identidad secundaria.

    secondary = VerdeAlbahaca,
    onSecondary = Blanco,

    secondaryContainer = VerdeSuave,
    onSecondaryContainer = VerdeOscuro,

    // Acentos complementarios.

    tertiary = VerdeOliva,
    onTertiary = Blanco,

    tertiaryContainer = Color(0xFFDCE9C5),
    onTertiaryContainer = Color(0xFF253512),

    // Fondos y superficies.

    background = BlancoCalido,
    onBackground = GrisCarbon,

    surface = Blanco,
    onSurface = GrisCarbon,

    surfaceVariant = Crema,
    onSurfaceVariant = GrisTexto,

    surfaceContainerLowest = Blanco,
    surfaceContainerLow = BlancoCalido,
    surfaceContainer = Crema,
    surfaceContainerHigh = CremaOscuro,
    surfaceContainerHighest = CremaOscuro,

    surfaceTint = RojoItaliano,

    // Bordes y separadores.

    outline = GrisBorde,
    outlineVariant = GrisSeparador,

    // Errores.

    error = RojoError,
    onError = Blanco,

    errorContainer = FondoError,
    onErrorContainer = Color(0xFF410002),

    // Superficies inversas.

    inverseSurface = GrisCarbon,
    inverseOnSurface = BlancoCalido,
    inversePrimary = RojoClaro
)

// =====================================
// TEMA OSCURO
// =====================================

private val DarkColorScheme = darkColorScheme(

    // Identidad principal.

    primary = RojoClaro,
    onPrimary = Color(0xFF650D18),

    primaryContainer = RojoContenedorOscuro,
    onPrimaryContainer = RojoSuave,

    // Identidad secundaria.

    secondary = VerdeClaro,
    onSecondary = VerdeOscuro,

    secondaryContainer = VerdeContenedorOscuro,
    onSecondaryContainer = VerdeSuave,

    // Acentos complementarios.

    tertiary = OlivaClaro,
    onTertiary = Color(0xFF293619),

    tertiaryContainer = Color(0xFF3B4C27),
    onTertiaryContainer = Color(0xFFDCE9C5),

    // Fondos y superficies.

    background = FondoOscuro,
    onBackground = TextoClaro,

    surface = SuperficieOscura,
    onSurface = TextoClaro,

    surfaceVariant = TarjetaOscura,
    onSurfaceVariant = TextoSecundarioClaro,

    surfaceContainerLowest = Color(0xFF121512),
    surfaceContainerLow = FondoOscuro,
    surfaceContainer = SuperficieOscura,
    surfaceContainerHigh = TarjetaOscura,
    surfaceContainerHighest = Color(0xFF363C36),

    surfaceTint = RojoClaro,

    // Bordes y separadores.

    outline = BordeOscuro,
    outlineVariant = Color(0xFF444C44),

    // Errores.

    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),

    errorContainer = Color(0xFF93000A),
    onErrorContainer = FondoError,

    // Superficies inversas.

    inverseSurface = TextoClaro,
    inverseOnSurface = FondoOscuro,
    inversePrimary = RojoItaliano
)

// =====================================
// TEMA PRINCIPAL DE LA APLICACIÓN
// =====================================

@Composable
fun PizzeriaAppTheme(

    darkTheme: Boolean = isSystemInDarkTheme(),

    // Desactivado por defecto para conservar
    // la identidad corporativa de PizzeriaApp.

    dynamicColor: Boolean = false,

    content: @Composable () -> Unit

) {

    val colorScheme = when {

        dynamicColor &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {

            val context = LocalContext.current

            if (darkTheme) {

                dynamicDarkColorScheme(context)

            } else {

                dynamicLightColorScheme(context)
            }
        }

        darkTheme -> DarkColorScheme

        else -> LightColorScheme
    }

    MaterialTheme(

        colorScheme = colorScheme,

        typography = Typography,

        content = content
    )
}