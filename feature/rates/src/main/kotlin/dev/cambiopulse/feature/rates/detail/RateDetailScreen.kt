/**
 * Módulo `:feature:rates` — Tela de detalhe de cotação e análise histórica.
 *
 * Exibe cotação atual, variação diária, seletor de período (`7D`, `15D`, `30D`),
 * gráfico interativo em Canvas e cards de resumo estatístico do período.
 *
 * Conteúdo:
 * - [RateDetailScreen]: ponto de entrada conectado ao [RateDetailViewModel].
 * - [RateDetailContent]: layout stateless reutilizável da tela de detalhe.
 */
package dev.cambiopulse.feature.rates.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.cambiopulse.core.model.HistoryPeriod
import dev.cambiopulse.feature.rates.detail.components.RateLineChart
import dev.cambiopulse.feature.rates.format.RateFormatter
import java.math.BigDecimal

private val SCREEN_PADDING = 16.dp
private val SECTION_SPACING = 16.dp
private val SMALL_SPACING = 6.dp
private val CARD_CORNER_RADIUS = 14.dp
private val CHART_PLACEHOLDER_HEIGHT = 220.dp
private const val POSITIVE_GREEN_HEX: Long = 0xFF15803D

/**
 * Tela stateful de detalhe conectada ao [RateDetailViewModel] via Hilt.
 *
 * @param onBackClick Callback acionado ao tocar no botão de voltar na barra superior.
 * @param modifier Modificador Compose opcional.
 * @param viewModel Instância de [RateDetailViewModel] gerenciada pelo Hilt.
 * @return Sem retorno (componente visual Composable).
 */
@Composable
fun RateDetailScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RateDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    RateDetailContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        onBackClick = onBackClick,
        modifier = modifier,
    )
}

/**
 * Conteúdo stateless da tela de detalhe de cotação e histórico.
 *
 * @param uiState Estado atual consolidado do detalhe.
 * @param onEvent Despachante de eventos para o ViewModel.
 * @param onBackClick Callback de retorno à tela anterior.
 * @param modifier Modificador Compose opcional.
 * @return Sem retorno (componente visual Composable).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RateDetailContent(
    uiState: RateDetailUiState,
    onEvent: (RateDetailEvent) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rate = uiState.rate

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Text(
                    text = rate?.pairCode ?: "Detalhes",
                    fontWeight = FontWeight.Bold,
                )
            },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Voltar",
                    )
                }
            },
            actions = {
                if (rate != null) {
                    IconButton(onClick = { onEvent(RateDetailEvent.ToggleFavorite) }) {
                        Icon(
                            imageVector = if (rate.isFavorite) {
                                Icons.Rounded.Star
                            } else {
                                Icons.Rounded.StarOutline
                            },
                            contentDescription = "Alternar favorito",
                            tint = if (rate.isFavorite) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
            },
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(SCREEN_PADDING),
            verticalArrangement = Arrangement.spacedBy(SECTION_SPACING),
        ) {
            if (rate != null) {
                Column(verticalArrangement = Arrangement.spacedBy(SMALL_SPACING)) {
                    Text(
                        text = rate.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = RateFormatter.formatBrl(rate.bid),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Variação 24h: ${RateFormatter.formatPercent(rate.pctChange)} · " +
                            "Atualizado ${RateFormatter.formatDateTime(rate.updatedAtEpochSeconds)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                HistoryPeriod.entries.forEachIndexed { index, period ->
                    SegmentedButton(
                        selected = uiState.selectedPeriod == period,
                        onClick = { onEvent(RateDetailEvent.PeriodSelected(period)) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = HistoryPeriod.entries.size,
                        ),
                    ) {
                        Text(period.label)
                    }
                }
            }

            HistorySection(
                uiState = uiState,
                onRetry = { onEvent(RateDetailEvent.RetryHistory) },
            )

            uiState.periodSummary?.let { summary ->
                PeriodSummaryCards(summary = summary)
            }
        }
    }
}

/**
 * Renderiza o gráfico histórico ou os estados de carregamento/erro correspondentes.
 *
 * @param uiState Estado atual do detalhe contendo pontos ou erro.
 * @param onRetry Callback disparado ao solicitar nova tentativa de sincronização.
 * @return Sem retorno (componente visual Composable).
 */
@Composable
private fun HistorySection(
    uiState: RateDetailUiState,
    onRetry: () -> Unit,
) {
    when {
        uiState.isLoadingHistory -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(CHART_PLACEHOLDER_HEIGHT),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        }

        uiState.historyErrorMessage != null -> {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(CARD_CORNER_RADIUS),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(SCREEN_PADDING),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(SMALL_SPACING),
                ) {
                    Text(
                        text = uiState.historyErrorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                    )
                    Button(onClick = onRetry) {
                        Text("Tentar novamente")
                    }
                }
            }
        }

        uiState.historyPoints.isNotEmpty() -> {
            RateLineChart(points = uiState.historyPoints)
        }
    }
}

/**
 * Exibe os cards resumidos de máxima, mínima e variação percentual do período selecionado.
 *
 * @param summary Resumo estatístico calculado pelo [RateDetailViewModel].
 * @return Sem retorno (componente visual Composable).
 */
@Composable
private fun PeriodSummaryCards(summary: PeriodSummary) {
    val changeColor = if (summary.changePercent >= BigDecimal.ZERO) {
        Color(POSITIVE_GREEN_HEX)
    } else {
        MaterialTheme.colorScheme.error
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(SMALL_SPACING),
    ) {
        SummaryMetricCard(
            title = "Máxima",
            value = RateFormatter.formatBrl(summary.high),
            valueColor = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        SummaryMetricCard(
            title = "Mínima",
            value = RateFormatter.formatBrl(summary.low),
            valueColor = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        SummaryMetricCard(
            title = "Período",
            value = RateFormatter.formatPercent(summary.changePercent),
            valueColor = changeColor,
            modifier = Modifier.weight(1f),
        )
    }
}

/**
 * Card individual utilizado para apresentar uma métrica estatística do período.
 *
 * @param title Rótulo descritivo da métrica.
 * @param value Valor formatado exibido em destaque.
 * @param valueColor Cor aplicada ao texto do valor.
 * @param modifier Modificador Compose opcional.
 * @return Sem retorno (componente visual Composable).
 */
@Composable
private fun SummaryMetricCard(
    title: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(CARD_CORNER_RADIUS),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(
            modifier = Modifier.padding(SCREEN_PADDING),
            verticalArrangement = Arrangement.spacedBy(SMALL_SPACING),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = valueColor,
            )
        }
    }
}
