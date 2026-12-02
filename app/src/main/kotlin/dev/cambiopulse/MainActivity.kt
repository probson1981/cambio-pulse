/**
 * Módulo `:app` — Activity principal que hospeda a árvore Jetpack Compose.
 *
 * Configura renderização edge-to-edge, ativa proteção contra Tapjacking
 * (`filterTouchesWhenObscured`) e aplica o tema Material 3 ao redor do [AppNavHost].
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
     * Inicializa a interface Compose com suporte edge-to-edge e proteção anti-Tapjacking.
     *
     * @param savedInstanceState Estado restaurado pelo sistema após recriação de processo.
     * @return Sem retorno.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Protecao anti-Tapjacking: descarta toques quando outro app sobrepoe a tela
        window.decorView.filterTouchesWhenObscured = true
        enableEdgeToEdge()
        setContent {
            CambioPulseTheme {
                AppNavHost()
            }
        }
    }
}
