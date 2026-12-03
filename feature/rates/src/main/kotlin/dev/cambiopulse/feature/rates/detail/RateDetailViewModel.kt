/**
 * Módulo `:feature:rates` — ViewModel da tela de detalhe e série histórica.
 *
 * Observa a cotação no cache local e alterna dinamicamente os fluxos de histórico
 * conforme o período selecionado (`7D`, `15D`, `30D`), calculando máxima, mínima
 * e variação percentual do intervalo.
 *
 * Conteúdo:
 * - [RateDetailViewModel]: gerenciador de estado UDF para o detalhe de um par.
 */
package dev.cambiopulse.feature.rates.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.cambiopulse.core.data.repository.RatesRepository
import dev.cambiopulse.core.model.HistoricalPoint
import dev.cambiopulse.core.model.HistoryPeriod
import java.math.BigDecimal
import java.math.RoundingMode
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val HISTORY_SYNC_ERROR_MESSAGE: String =
    "Não foi possível carregar o histórico sem conexão."

/**
 * ViewModel responsável por coordenar os dados detalhados e o histórico de um par de moedas.
 *
 * @property savedStateHandle Manipulador de argumentos de navegação contendo `pairCode`.
 * @property ratesRepository Repositório Offline-First de cotações e histórico.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class RateDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val ratesRepository: RatesRepository,
) : ViewModel() {

    private val pairCode: String =
        savedStateHandle.get<String>(RateDetailConstants.ARG_PAIR_CODE).orEmpty()

    private val selectedPeriodFlow = MutableStateFlow(HistoryPeriod.WEEK)
    private val historySyncFlow = MutableStateFlow(HistorySyncStatus())

    private val periodWithHistoryFlow = selectedPeriodFlow.flatMapLatest { period ->
        ratesRepository.observeHistory(pairCode = pairCode, period = period)
            .map { points -> period to points }
    }

    /**
     * Fluxo de estado observado pela tela de detalhe.
     */
    val uiState: StateFlow<RateDetailUiState> = combine(
        ratesRepository.observeRate(pairCode),
        periodWithHistoryFlow,
        historySyncFlow,
    ) { rate, periodWithPoints, syncStatus ->
        val (period, points) = periodWithPoints
        val hasPoints = points.isNotEmpty()
        RateDetailUiState(
            rate = rate,
            selectedPeriod = period,
            historyPoints = points,
            periodSummary = calculatePeriodSummary(points),
            isLoadingHistory = !hasPoints && syncStatus.isSyncing,
            historyErrorMessage = if (!hasPoints && syncStatus.hasError) {
                HISTORY_SYNC_ERROR_MESSAGE
            } else {
                null
            },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(RateDetailConstants.FLOW_STOP_TIMEOUT_MILLIS),
        initialValue = RateDetailUiState(),
    )

    init {
        if (pairCode.isNotBlank()) {
            loadHistory(selectedPeriodFlow.value)
        }
    }

    /**
     * Processa eventos de interação originados na tela de detalhe.
     *
     * @param event Evento de seleção de período, favorito ou nova tentativa.
     * @return Sem retorno.
     */
    fun onEvent(event: RateDetailEvent) {
        when (event) {
            is RateDetailEvent.PeriodSelected -> {
                if (selectedPeriodFlow.value != event.period) {
                    selectedPeriodFlow.value = event.period
                    loadHistory(event.period)
                }
            }
            RateDetailEvent.ToggleFavorite -> {
                val currentRate = uiState.value.rate ?: return
                viewModelScope.launch {
                    ratesRepository.toggleFavorite(
                        pairCode = currentRate.pairCode,
                        currentlyFavorite = currentRate.isFavorite,
                    )
                }
            }
            RateDetailEvent.RetryHistory -> {
                loadHistory(selectedPeriodFlow.value)
            }
        }
    }

    /**
     * Calcula a máxima, mínima e variação percentual acumulada da série histórica.
     *
     * @param points Lista cronológica de pontos históricos do período.
     * @return [PeriodSummary] consolidado ou `null` quando a lista estiver vazia.
     */
    private fun calculatePeriodSummary(points: List<HistoricalPoint>): PeriodSummary? {
        if (points.isEmpty()) {
            return null
        }

        val maxHigh = points.maxOf { it.high.max(it.bid) }
        val minLow = points.minOf { it.low.min(it.bid) }
        val firstBid = points.first().bid
        val lastBid = points.last().bid

        val changePercent = if (firstBid > BigDecimal.ZERO) {
            lastBid
                .subtract(firstBid)
                .divide(
                    firstBid,
                    RateDetailConstants.PERCENTAGE_DIVISION_SCALE,
                    RoundingMode.HALF_UP,
                )
                .multiply(BigDecimal.valueOf(RateDetailConstants.PERCENTAGE_MULTIPLIER.toLong()))
                .setScale(RateDetailConstants.PERCENTAGE_DISPLAY_SCALE, RoundingMode.HALF_UP)
        } else {
            BigDecimal.ZERO
        }

        return PeriodSummary(
            high = maxHigh,
            low = minLow,
            changePercent = changePercent,
        )
    }

    /**
     * Dispara a sincronização remota do histórico para o período informado.
     *
     * @param period Janela temporal solicitada pelo usuário.
     * @return Sem retorno.
     */
    private fun loadHistory(period: HistoryPeriod) {
        if (pairCode.isBlank()) {
            return
        }
        viewModelScope.launch {
            historySyncFlow.update { it.copy(isSyncing = true, hasError = false) }
            val result = ratesRepository.syncHistory(pairCode = pairCode, period = period)
            historySyncFlow.update {
                HistorySyncStatus(
                    isSyncing = false,
                    hasError = result.isFailure,
                )
            }
        }
    }

    /**
     * Estado interno auxiliar da sincronização da série histórica.
     *
     * @property isSyncing Verdadeiro enquanto a chamada à API está em curso.
     * @property hasError Verdadeiro se a última chamada retornou falha.
     */
    private data class HistorySyncStatus(
        val isSyncing: Boolean = false,
        val hasError: Boolean = false,
    )
}
