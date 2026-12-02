/**
 * Módulo `:feature:rates` — ViewModel da tela principal de cotações (Watchlist).
 *
 * Combina o fluxo reativo do Room com busca com debounce, filtro por categoria
 * e sincronização Offline-First, mantendo o estado seguro ao ciclo de vida.
 *
 * Conteúdo:
 * - [RatesDashboardViewModel]: gerenciador UDF do estado do dashboard.
 */
package dev.cambiopulse.feature.rates.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.cambiopulse.core.data.repository.RatesRepository
import dev.cambiopulse.core.model.CurrencyCategory
import dev.cambiopulse.core.model.CurrencyRate
import javax.inject.Inject
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val DEFAULT_SYNC_ERROR_MESSAGE: String =
    "Não foi possível atualizar as cotações. Verifique sua conexão."

/**
 * ViewModel responsável por expor o [RatesDashboardUiState] e processar [RatesDashboardEvent].
 *
 * @property ratesRepository Repositório Offline-First de cotações e favoritos.
 */
@OptIn(FlowPreview::class)
@HiltViewModel
class RatesDashboardViewModel @Inject constructor(
    private val ratesRepository: RatesRepository,
) : ViewModel() {

    private val searchQueryFlow = MutableStateFlow("")
    private val selectedFilterFlow = MutableStateFlow(RateFilter.ALL)
    private val syncStatusFlow = MutableStateFlow(SyncStatusState())

    private val debouncedQueryFlow = searchQueryFlow.debounce(
        RatesDashboardConstants.SEARCH_DEBOUNCE_MILLIS,
    )

    /**
     * Fluxo de estado observado pela UI, encerrado 5s após saída de tela para poupar recursos.
     */
    val uiState: StateFlow<RatesDashboardUiState> = combine(
        ratesRepository.observeRates(),
        searchQueryFlow,
        debouncedQueryFlow,
        selectedFilterFlow,
        syncStatusFlow,
    ) { allRates, rawQuery, debouncedQuery, selectedFilter, syncState ->
        val filteredRates = filterRates(
            rates = allRates,
            query = debouncedQuery,
            filter = selectedFilter,
        )
        val hasCache = allRates.isNotEmpty()
        RatesDashboardUiState(
            rates = filteredRates,
            searchQuery = rawQuery,
            selectedFilter = selectedFilter,
            isInitialLoading = !hasCache && syncState.isSyncing,
            isRefreshing = hasCache && syncState.isSyncing,
            isOfflineMode = hasCache && syncState.lastSyncFailed,
            errorMessage = if (!hasCache && syncState.lastSyncFailed) {
                syncState.errorMessage
            } else {
                null
            },
            lastUpdatedEpochSeconds = allRates.maxOfOrNull { it.updatedAtEpochSeconds },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(RatesDashboardConstants.FLOW_STOP_TIMEOUT_MILLIS),
        initialValue = RatesDashboardUiState(),
    )

    init {
        refreshRates()
    }

    /**
     * Ponto único de entrada para eventos originados da interface do usuário.
     *
     * @param event Evento disparado pela tela do dashboard.
     * @return Sem retorno.
     */
    fun onEvent(event: RatesDashboardEvent) {
        when (event) {
            is RatesDashboardEvent.SearchQueryChanged -> {
                searchQueryFlow.value = event.query
            }
            is RatesDashboardEvent.FilterSelected -> {
                selectedFilterFlow.value = event.filter
            }
            RatesDashboardEvent.RefreshRequested -> {
                refreshRates()
            }
            is RatesDashboardEvent.ToggleFavorite -> {
                viewModelScope.launch {
                    ratesRepository.toggleFavorite(
                        pairCode = event.pairCode,
                        currentlyFavorite = event.currentlyFavorite,
                    )
                }
            }
        }
    }

    /**
     * Dispara a sincronização remota no repositório evitando chamadas sobrepostas.
     *
     * @return Sem retorno.
     */
    private fun refreshRates() {
        if (syncStatusFlow.value.isSyncing) {
            return
        }
        viewModelScope.launch {
            syncStatusFlow.update { it.copy(isSyncing = true, errorMessage = null) }
            val result = ratesRepository.syncRates()
            syncStatusFlow.update {
                if (result.isSuccess) {
                    SyncStatusState(isSyncing = false, lastSyncFailed = false, errorMessage = null)
                } else {
                    SyncStatusState(
                        isSyncing = false,
                        lastSyncFailed = true,
                        errorMessage = DEFAULT_SYNC_ERROR_MESSAGE,
                    )
                }
            }
        }
    }

    /**
     * Filtra a lista de cotações pelo chip selecionado e pelo texto buscado.
     *
     * @param rates Lista completa vinda do cache local.
     * @param query Termo de busca após debounce.
     * @param filter Chip de filtro ativo na interface.
     * @return Sublista filtrada pronta para renderização.
     */
    private fun filterRates(
        rates: List<CurrencyRate>,
        query: String,
        filter: RateFilter,
    ): List<CurrencyRate> {
        val byCategory = when (filter) {
            RateFilter.ALL -> rates
            RateFilter.FAVORITES -> rates.filter { it.isFavorite }
            RateFilter.FIAT -> rates.filter { it.category == CurrencyCategory.FIAT }
            RateFilter.CRYPTO -> rates.filter { it.category == CurrencyCategory.CRYPTO }
        }
        val normalizedQuery = query.trim()
        return if (normalizedQuery.isEmpty()) {
            byCategory
        } else {
            byCategory.filter { rate ->
                rate.code.contains(normalizedQuery, ignoreCase = true) ||
                    rate.name.contains(normalizedQuery, ignoreCase = true) ||
                    rate.pairCode.contains(normalizedQuery, ignoreCase = true)
            }
        }
    }

    /**
     * Estado interno auxiliar que acompanha o ciclo da requisição de sincronização.
     *
     * @property isSyncing Indica requisição em andamento.
     * @property lastSyncFailed Indica que a última tentativa terminou com falha.
     * @property errorMessage Mensagem amigável para exibição caso não exista cache.
     */
    private data class SyncStatusState(
        val isSyncing: Boolean = false,
        val lastSyncFailed: Boolean = false,
        val errorMessage: String? = null,
    )
}
