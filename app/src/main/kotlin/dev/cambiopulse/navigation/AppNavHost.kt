/**
 * Módulo `:app` — Grafo de navegação e estrutura de barra inferior do aplicativo.
 *
 * Integra as features `:feature:rates` e `:feature:converter` em um `Scaffold`
 * único, exibindo a `NavigationBar` apenas nos destinos de nível superior.
 *
 * Conteúdo:
 * - [AppNavHost]: navegador principal conectando todas as telas do app.
 * - [CambioPulseBottomBar]: barra de navegação inferior entre Cotações e Conversor.
 */
package dev.cambiopulse.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dev.cambiopulse.feature.converter.ConverterScreen
import dev.cambiopulse.feature.rates.dashboard.RatesDashboardScreen
import dev.cambiopulse.feature.rates.detail.RateDetailScreen

/**
 * Componente raiz de navegação que coordena as rotas e a barra inferior do app.
 *
 * @param modifier Modificador Compose opcional.
 * @param navController Controlador de navegação gerenciado pelo Compose.
 * @return Sem retorno (componente visual Composable).
 */
@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isTopLevelRoute = currentDestination?.hasRoute<RatesRoute>() == true ||
        currentDestination?.hasRoute<ConverterRoute>() == true

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (isTopLevelRoute) {
                CambioPulseBottomBar(
                    isRatesSelected = currentDestination?.hasRoute<RatesRoute>() == true,
                    isConverterSelected = currentDestination?.hasRoute<ConverterRoute>() == true,
                    onNavigateToRates = {
                        navigateToTopLevel(navController = navController, route = RatesRoute)
                    },
                    onNavigateToConverter = {
                        navigateToTopLevel(navController = navController, route = ConverterRoute)
                    },
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = RatesRoute,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable<RatesRoute> {
                RatesDashboardScreen(
                    onRateClick = { pairCode ->
                        navController.navigate(RateDetailRoute(pairCode = pairCode))
                    },
                )
            }

            composable<RateDetailRoute> {
                RateDetailScreen(
                    onBackClick = { navController.navigateUp() },
                )
            }

            composable<ConverterRoute> {
                ConverterScreen()
            }
        }
    }
}

/**
 * Renderiza os itens de navegação inferior entre Watchlist de cotações e Conversor.
 *
 * @param isRatesSelected Indica se a aba de cotações está ativa.
 * @param isConverterSelected Indica se a aba do conversor está ativa.
 * @param onNavigateToRates Callback de navegação para a aba de cotações.
 * @param onNavigateToConverter Callback de navegação para a aba do conversor.
 * @return Sem retorno (componente visual Composable).
 */
@Composable
private fun CambioPulseBottomBar(
    isRatesSelected: Boolean,
    isConverterSelected: Boolean,
    onNavigateToRates: () -> Unit,
    onNavigateToConverter: () -> Unit,
) {
    NavigationBar {
        NavigationBarItem(
            selected = isRatesSelected,
            onClick = onNavigateToRates,
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ShowChart,
                    contentDescription = "Cotações",
                )
            },
            label = { Text("Cotações") },
        )
        NavigationBarItem(
            selected = isConverterSelected,
            onClick = onNavigateToConverter,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.CurrencyExchange,
                    contentDescription = "Conversor",
                )
            },
            label = { Text("Conversor") },
        )
    }
}

/**
 * Executa navegação entre abas principais preservando estado e evitando empilhamento duplicado.
 *
 * @param navController Controlador de navegação ativo.
 * @param route Objeto de rota tipado de destino.
 * @return Sem retorno.
 */
private fun <T : Any> navigateToTopLevel(
    navController: NavHostController,
    route: T,
) {
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
