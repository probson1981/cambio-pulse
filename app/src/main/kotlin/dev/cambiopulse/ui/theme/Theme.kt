/**
 * Módulo `:app` — Tema Material 3 com suporte a Modo Escuro e Dynamic Color.
 *
 * Seleciona dinamicamente o esquema de cores apropriado ao sistema operacional
 * (Android 12+ com Dynamic Color opcional ou paleta financeira CâmbioPulse).
 *
 * Conteúdo:
 * - [CambioPulseTheme]: função Composable raiz que aplica cores e tipografia.
 */
package dev.cambiopulse.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = TealPrimaryLight,
    onPrimary = WhiteOnPrimaryLight,
    primaryContainer = TealContainerLight,
    onPrimaryContainer = DarkTealOnContainerLight,
    secondary = SlateSecondaryLight,
    onSecondary = WhiteOnSecondaryLight,
    secondaryContainer = SlateContainerLight,
    onSecondaryContainer = DarkSlateOnContainerLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = TealPrimaryDark,
    onPrimary = DarkTealOnPrimaryDark,
    primaryContainer = TealContainerDark,
    onPrimaryContainer = LightTealOnContainerDark,
    secondary = SlateSecondaryDark,
    onSecondary = DarkSlateOnSecondaryDark,
    secondaryContainer = SlateContainerDark,
    onSecondaryContainer = LightSlateOnContainerDark,
)

/**
 * Aplica o tema Material 3 da aplicação CâmbioPulse aos componentes filhos.
 *
 * @param darkTheme Indica se o tema escuro está ativo (padrão segue configuração do sistema).
 * @param dynamicColor Habilita Material You (Dynamic Color) em Android 12 ou superior.
 * @param content Árvore Composable encapsulada pelo tema.
 * @return Sem retorno (componente visual Composable).
 */
@Composable
fun CambioPulseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CambioPulseTypography,
        content = content,
    )
}
