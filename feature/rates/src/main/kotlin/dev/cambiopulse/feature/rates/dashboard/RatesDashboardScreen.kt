/**
 * Módulo `:feature:rates` — Tela principal de acompanhamento de cotações (Watchlist).
 *
 * Apresenta barra de busca, chips de filtro, banner de modo offline, pull-to-refresh
 * e tratamento completo para estados de carregamento, erro e lista vazia.
 *
 * Conteúdo:
 * - [RatesDashboardScreen]: ponto de entrada conectado ao [RatesDashboardViewModel].
 * - [RatesDashboardContent]: layout stateless reutilizável para previews e testes de UI.
 */
package dev.cambiopulse.feature.rates.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.cambiopulse.feature.rates.dashboard.components.OfflineBanner
import dev.cambiopulse.feature.rates.dashboard.components.PrivacySecurityDialog
import dev.cambiopulse.feature.rates.dashboard.components.RateListItem

private val SCREEN_HORIZONTAL_PADDING = 16.dp
private val VERTICAL_SPACING = 12.dp
private val LIST_ITEM_SPACING = 10.dp
private val SEARCH_CORNER_RADIUS = 14.dp
private val BOTTOM_CONTENT_PADDING = 24.dp

/**
 * Tela stateful da Watchlist conectada ao [RatesDashboardViewModel] via Hilt.
 *
 * @param onRateClick Callback de navegação acionado ao selecionar um par de moedas.
 * @param modifier Modificador Compose opcional.
 * @param viewModel Instância de [RatesDashboardViewModel] gerenciada pelo Hilt.
 * @return Sem retorno (componente visual Composable).
 */
@Composable
fun RatesDashboardScreen(
    onRateClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RatesDashboardViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    RatesDashboardContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        onRateClick = onRateClick,
        modifier = modifier,
    )
}

/**
 * Conteúdo stateless do dashboard de cotações facilitando renderização previsível e previews.
 *
 * @param uiState Estado atual consolidado do dashboard.
 * @param onEvent Despachante de eventos para o ViewModel.
 * @param onRateClick Callback disparado ao abrir detalhes de um par específico.
 * @param modifier Modificador Compose opcional.
 * @return Sem retorno (componente visual Composable).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RatesDashboardContent(
    uiState: RatesDashboardUiState,
    onEvent: (RatesDashboardEvent) -> Unit,
    onRateClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (uiState.isPrivacyDialogVisible) {
        PrivacySecurityDialog(
            securityReport = uiState.securityReport,
            onClearLocalData = { onEvent(RatesDashboardEvent.ClearLocalDataRequested) },
            onDismiss = { onEvent(RatesDashboardEvent.DismissPrivacyDialog) },
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Text(
                    text = "CâmbioPulse",
                    fontWeight = FontWeight.Bold,
                )
            },
            actions = {
                IconButton(onClick = { onEvent(RatesDashboardEvent.OpenPrivacyDialog) }) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = "Privacidade e Segurança",
                    )
                }
                IconButton(onClick = { onEvent(RatesDashboardEvent.RefreshRequested) }) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Atualizar cotações",
                    )
                }
            },
        )

        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = { onEvent(RatesDashboardEvent.SearchQueryChanged(it)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SCREEN_HORIZONTAL_PADDING),
            placeholder = { Text("Buscar moeda (ex.: USD, Euro, Bitcoin)") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                )
            },
            trailingIcon = {
                if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onEvent(RatesDashboardEvent.SearchQueryChanged("")) }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Limpar busca",
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(SEARCH_CORNER_RADIUS),
        )

        LazyRow(
            contentPadding = PaddingValues(
                horizontal = SCREEN_HORIZONTAL_PADDING,
                vertical = VERTICAL_SPACING,
            ),
            horizontalArrangement = Arrangement.spacedBy(LIST_ITEM_SPACING),
        ) {
            items(RateFilter.entries, key = { it.name }) { filter ->
                FilterChip(
                    selected = uiState.selectedFilter == filter,
                    onClick = { onEvent(RatesDashboardEvent.FilterSelected(filter)) },
                    label = { Text(filter.label) },
                )
            }
        }

        if (uiState.isLocalDataClearedMessageVisible) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = SCREEN_HORIZONTAL_PADDING,
                        end = SCREEN_HORIZONTAL_PADDING,
                        bottom = VERTICAL_SPACING,
                    ),
                shape = RoundedCornerShape(SEARCH_CORNER_RADIUS),
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = SCREEN_HORIZONTAL_PADDING, vertical = LIST_ITEM_SPACING),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Cache e favoritos apagados com sucesso.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(
                        onClick = { onEvent(RatesDashboardEvent.DismissDataClearedMessage) },
                    ) {
                        Text("OK")
                    }
                }
            }
        }

        if (uiState.isOfflineMode) {
            OfflineBanner(
                lastUpdatedEpochSeconds = uiState.lastUpdatedEpochSeconds,
                modifier = Modifier.padding(
                    start = SCREEN_HORIZONTAL_PADDING,
                    end = SCREEN_HORIZONTAL_PADDING,
                    bottom = VERTICAL_SPACING,
                ),
            )
        }

        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = { onEvent(RatesDashboardEvent.RefreshRequested) },
            modifier = Modifier.fillMaxSize(),
        ) {
            DashboardBody(
                uiState = uiState,
                onEvent = onEvent,
                onRateClick = onRateClick,
            )
        }
    }
}

/**
 * Renderiza o corpo principal alternando entre carregamento inicial, erro, vazio ou lista.
 *
 * @param uiState Estado atual do dashboard.
 * @param onEvent Despachante de eventos para o ViewModel.
 * @param onRateClick Callback disparado ao tocar em uma cotação.
 * @return Sem retorno (componente visual Composable).
 */
@Composable
private fun DashboardBody(
    uiState: RatesDashboardUiState,
    onEvent: (RatesDashboardEvent) -> Unit,
    onRateClick: (String) -> Unit,
) {
    when {
        uiState.isInitialLoading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        }

        uiState.errorMessage != null -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(SCREEN_HORIZONTAL_PADDING),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(VERTICAL_SPACING),
                ) {
                    Text(
                        text = uiState.errorMessage,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                    )
                    Button(onClick = { onEvent(RatesDashboardEvent.RefreshRequested) }) {
                        Text("Tentar novamente")
                    }
                }
            }
        }

        uiState.rates.isEmpty() -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(SCREEN_HORIZONTAL_PADDING),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = resolveEmptyMessage(uiState.selectedFilter),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }

        else -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = SCREEN_HORIZONTAL_PADDING,
                    end = SCREEN_HORIZONTAL_PADDING,
                    bottom = BOTTOM_CONTENT_PADDING,
                ),
                verticalArrangement = Arrangement.spacedBy(LIST_ITEM_SPACING),
            ) {
                items(
                    items = uiState.rates,
                    key = { it.pairCode },
                ) { rate ->
                    RateListItem(
                        rate = rate,
                        onItemClick = { onRateClick(rate.pairCode) },
                        onToggleFavorite = {
                            onEvent(
                                RatesDashboardEvent.ToggleFavorite(
                                    pairCode = rate.pairCode,
                                    currentlyFavorite = rate.isFavorite,
                                ),
                            )
                        },
                    )
                }
            }
        }
    }
}

/**
 * Seleciona a mensagem educativa apropriada quando nenhum item corresponde aos filtros ativos.
 *
 * @param filter Filtro atualmente selecionado pelo usuário.
 * @return Mensagem explicativa exibida no estado vazio.
 */
private fun resolveEmptyMessage(filter: RateFilter): String =
    if (filter == RateFilter.FAVORITES) {
        "Nenhuma moeda favorita ainda. Toque na estrela para fixar suas favoritas."
    } else {
        "Nenhuma cotação encontrada para o filtro atual."
    }
