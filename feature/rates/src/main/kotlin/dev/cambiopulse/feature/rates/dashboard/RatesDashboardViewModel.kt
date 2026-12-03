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
import dev.cambiopulse.core.model.EnvironmentSecurityReport
import dev.cambiopulse.core.model.SecurityEnvironmentProvider
import javax.inject.Inject
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val DEFAULT_SYNC_ERROR_MESSAGE: String =
    "Não foi possível atualizar as cotações. Verifique sua conexão."

/**
 * ViewModel responsável por expor o [RatesDashboardUiState] e processar [RatesDashboardEvent].
 *
 * @property ratesRepository Repositório Offline-First de cotações e favoritos.
 * @property securityEnvironmentProvider Inspetor não bloqueante de integridade do ambiente.
 */
@OptIn(FlowPreview::class)
@HiltViewModel
class RatesDashboardViewModel @Inject constructor(
    private val ratesRepository: RatesRepository,
    private val securityEnvironmentProvider: SecurityEnvironmentProvider,
) : ViewModel() {

    private val searchQueryFlow = MutableStateFlow("")
    private val selectedFilterFlow = MutableStateFlow(RateFilter.ALL)
    private val controlStateFlow = MutableStateFlow(
        DashboardControlState(securityReport = securityEnvironmentProvider.inspect()),
    )

    private val debouncedQueryFlow = searchQueryFlow
        .drop(1)
        .debounce(RatesDashboardConstants.SEARCH_DEBOUNCE_MILLIS)
        .onStart { emit(searchQueryFlow.value) }

    /**
     * Fluxo de estado observado pela UI, encerrado 5s após saída de tela para poupar recursos.
     */
    val uiState: StateFlow<RatesDashboardUiState> = combine(
        ratesRepository.observeRates(),
        searchQueryFlow,
        debouncedQueryFlow,
        selectedFilterFlow,
        controlStateFlow,
    ) { allRates, rawQuery, debouncedQuery, selectedFilter, control ->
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
            isInitialLoading = !hasCache && control.isSyncing,
            isRefreshing = hasCache && control.isSyncing,
            isOfflineMode = hasCache && control.lastSyncFailed,
            errorMessage = if (!hasCache && control.lastSyncFailed) {
                control.errorMessage
            } else {
                null
            },
            lastUpdatedEpochSeconds = allRates.maxOfOrNull { it.updatedAtEpochSeconds },
            isPrivacyDialogVisible = control.isPrivacyDialogVisible,
            securityReport = control.securityReport,
            isLocalDataClearedMessageVisible = control.isLocalDataClearedMessageVisible,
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
            RatesDashboardEvent.OpenPrivacyDialog -> {
                controlStateFlow.update {
                    it.copy(
                        isPrivacyDialogVisible = true,
                        securityReport = securityEnvironmentProvider.inspect(),
                    )
                }
            }
            RatesDashboardEvent.DismissPrivacyDialog -> {
                controlStateFlow.update { it.copy(isPrivacyDialogVisible = false) }
            }
            RatesDashboardEvent.ClearLocalDataRequested -> {
                clearAllLocalData()
            }
            RatesDashboardEvent.DismissDataClearedMessage -> {
                controlStateFlow.update { it.copy(isLocalDataClearedMessageVisible = false) }
            }
        }
    }

    /**
     * Dispara a sincronização remota no repositório evitando chamadas sobrepostas.
     *
     * @return Sem retorno.
     */
    private fun refreshRates() {
        if (controlStateFlow.value.isSyncing) {
            return
        }
        viewModelScope.launch {
            controlStateFlow.update {
                it.copy(
                    isSyncing = true,
                    errorMessage = null,
                    isLocalDataClearedMessageVisible = false,
                )
            }
            val result = ratesRepository.syncRates()
            controlStateFlow.update { current ->
                if (result.isSuccess) {
                    current.copy(isSyncing = false, lastSyncFailed = false, errorMessage = null)
                } else {
                    current.copy(
                        isSyncing = false,
                        lastSyncFailed = true,
                        errorMessage = DEFAULT_SYNC_ERROR_MESSAGE,
                    )
                }
            }
        }
    }

    /**
     * Executa a remoção completa de cache e favoritos locais atendendo ao direito LGPD
     * de eliminação de dados armazenados no dispositivo.
     *
     * @return Sem retorno.
     */
    private fun clearAllLocalData() {
        viewModelScope.launch {
            ratesRepository.clearAllLocalData()
            controlStateFlow.update {
                it.copy(
                    isPrivacyDialogVisible = false,
                    lastSyncFailed = false,
                    errorMessage = null,
                    isLocalDataClearedMessageVisible = true,
                )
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
     * Estado interno auxiliar que acompanha sincronização, diálogo LGPD e relatório de segurança.
     *
     * @property isSyncing Indica requisição em andamento.
     * @property lastSyncFailed Indica que a última tentativa terminou com falha.
     * @property errorMessage Mensagem amigável para exibição caso não exista cache.
     * @property isPrivacyDialogVisible Indica exibição do diálogo de Privacidade e Segurança.
     * @property securityReport Resultado mais recente do inspetor de integridade.
     * @property isLocalDataClearedMessageVisible Sinaliza exibição da confirmação de limpeza.
     */
    private data class DashboardControlState(
        val isSyncing: Boolean = false,
        val lastSyncFailed: Boolean = false,
        val errorMessage: String? = null,
        val isPrivacyDialogVisible: Boolean = false,
        val securityReport: EnvironmentSecurityReport = EnvironmentSecurityReport(),
        val isLocalDataClearedMessageVisible: Boolean = false,
    )
}
