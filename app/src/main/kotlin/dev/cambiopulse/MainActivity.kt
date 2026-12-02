/**
 * Módulo `:app` — Activity principal que hospeda a árvore Jetpack Compose.
 *
 * Configura renderização edge-to-edge e aplica o tema Material 3 do projeto ao
 * redor do navegador principal [AppNavHost].
 *
 * Conteúdo:
 * - [MainActivity]: ponto de entrada visual da aplicação.
 */
package dev.cambiopulse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import dev.cambiopulse.navigation.AppNavHost
import dev.cambiopulse.ui.theme.CambioPulseTheme

/**
 * Activity única (Single-Activity Architecture) da aplicação CâmbioPulse.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    /**
     * Inicializa a interface Compose com suporte a borda a borda (edge-to-edge).
     *
     * @param savedInstanceState Estado restaurado pelo sistema após recriação de processo.
     * @return Sem retorno.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CambioPulseTheme {
                AppNavHost()
            }
        }
    }
}
