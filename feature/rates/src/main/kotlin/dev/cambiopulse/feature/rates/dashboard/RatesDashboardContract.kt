/**
 * Módulo `:feature:rates` — Contrato UDF da tela principal de cotações (Watchlist).
 *
 * Define constantes operacionais, filtros disponíveis, estado imutável da UI
 * e eventos disparados pela interação do usuário.
 *
 * Conteúdo:
 * - [RatesDashboardConstants]: constantes de debounce e timeout de fluxos.
 * - [RateFilter]: opções de filtragem rápida da lista de moedas.
 * - [RatesDashboardUiState]: estado único e imutável consumido pela tela.
 * - [RatesDashboardEvent]: ações enviadas da tela para o [RatesDashboardViewModel].
 */
package dev.cambiopulse.feature.rates.dashboard

import dev.cambiopulse.core.model.CurrencyRate
import dev.cambiopulse.core.model.EnvironmentSecurityReport

/**
 * Constantes de comportamento da camada de apresentação do dashboard de cotações.
 */
object RatesDashboardConstants {
    const val SEARCH_DEBOUNCE_MILLIS: Long = 300L
    const val FLOW_STOP_TIMEOUT_MILLIS: Long = 5_000L
}

/**
 * Opções de filtro rápido aplicadas sobre as cotações em cache.
 *
 * @property label Rótulo exibido no chip de filtro em Português.
 */
enum class RateFilter(val label: String) {
    ALL(label = "Todos"),
    FAVORITES(label = "Favoritos"),
    FIAT(label = "Moedas"),
    CRYPTO(label = "Cripto"),
}

/**
 * Estado imutável que representa todos os elementos visuais do dashboard de cotações.
 *
 * @property rates Lista de cotações já filtrada conforme busca e chip selecionado.
 * @property searchQuery Texto atual digitado no campo de busca.
 * @property selectedFilter Filtro de categoria/favorito ativo.
 * @property isInitialLoading Verdadeiro apenas enquanto carrega sem nenhum cache prévio.
 * @property isRefreshing Verdadeiro durante atualização manual ou em segundo plano.
 * @property isOfflineMode Verdadeiro quando a última sincronização falhou mas há cache local.
 * @property errorMessage Mensagem exibida em tela cheia quando falha sem cache algum.
 * @property lastUpdatedEpochSeconds Timestamp da cotação mais recente salva localmente.
 * @property isPrivacyDialogVisible Indica se o diálogo de Privacidade (LGPD) e Segurança está aberto.
 * @property securityReport Relatório informativo de integridade do dispositivo em execução.
 * @property isLocalDataClearedMessageVisible Exibe confirmação após limpeza local de dados.
 */
data class RatesDashboardUiState(
    val rates: List<CurrencyRate> = emptyList(),
    val searchQuery: String = "",
    val selectedFilter: RateFilter = RateFilter.ALL,
    val isInitialLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isOfflineMode: Boolean = false,
    val errorMessage: String? = null,
    val lastUpdatedEpochSeconds: Long? = null,
    val isPrivacyDialogVisible: Boolean = false,
    val securityReport: EnvironmentSecurityReport = EnvironmentSecurityReport(),
    val isLocalDataClearedMessageVisible: Boolean = false,
)

/**
 * Eventos discretos disparados pela interface do dashboard para o ViewModel.
 */
sealed interface RatesDashboardEvent {
    /** Atualiza o texto de busca digitado pelo usuário. */
    data class SearchQueryChanged(val query: String) : RatesDashboardEvent

    /** Altera o chip de filtro ativo. */
    data class FilterSelected(val filter: RateFilter) : RatesDashboardEvent

    /** Solicita nova sincronização com a API (pull-to-refresh ou botão tentar novamente). */
    data object RefreshRequested : RatesDashboardEvent

    /** Alterna o estado de favorito de um par de moedas. */
    data class ToggleFavorite(
        val pairCode: String,
        val currentlyFavorite: Boolean,
    ) : RatesDashboardEvent

    /** Abre o diálogo de transparência LGPD e integridade de segurança. */
    data object OpenPrivacyDialog : RatesDashboardEvent

    /** Fecha o diálogo de Privacidade e Segurança. */
    data object DismissPrivacyDialog : RatesDashboardEvent

    /** Solicita a exclusão completa do cache e dos favoritos locais (direito LGPD). */
    data object ClearLocalDataRequested : RatesDashboardEvent

    /** Dispensa o aviso de confirmação após a limpeza local de dados. */
    data object DismissDataClearedMessage : RatesDashboardEvent
}
