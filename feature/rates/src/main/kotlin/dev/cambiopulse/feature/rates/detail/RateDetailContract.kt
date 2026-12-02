/**
 * Módulo `:feature:rates` — Contrato UDF da tela de detalhe e histórico de cotação.
 *
 * Define o argumento de rota, resumo estatístico do período, estado da tela
 * e eventos disparados pelo usuário ao alternar janelas temporais ou favoritar.
 *
 * Conteúdo:
 * - [RateDetailConstants]: chaves de navegação, escalas e timeouts de fluxo.
 * - [PeriodSummary]: métricas calculadas de máxima, mínima e variação no intervalo.
 * - [RateDetailUiState]: estado imutável consumido pela tela de detalhe.
 * - [RateDetailEvent]: ações do usuário enviadas ao [RateDetailViewModel].
 */
package dev.cambiopulse.feature.rates.detail

import dev.cambiopulse.core.model.CurrencyRate
import dev.cambiopulse.core.model.HistoricalPoint
import dev.cambiopulse.core.model.HistoryPeriod
import java.math.BigDecimal

/**
 * Constantes operacionais e de cálculo do detalhe de cotação.
 */
object RateDetailConstants {
    const val ARG_PAIR_CODE: String = "pairCode"
    const val FLOW_STOP_TIMEOUT_MILLIS: Long = 5_000L
    const val PERCENTAGE_MULTIPLIER: Int = 100
    const val PERCENTAGE_DIVISION_SCALE: Int = 4
    const val PERCENTAGE_DISPLAY_SCALE: Int = 2
}

/**
 * Métricas agregadas calculadas a partir dos pontos históricos do período selecionado.
 *
 * @property high Maior valor observado no intervalo.
 * @property low Menor valor observado no intervalo.
 * @property changePercent Variação percentual entre o primeiro e o último ponto do intervalo.
 */
data class PeriodSummary(
    val high: BigDecimal,
    val low: BigDecimal,
    val changePercent: BigDecimal,
)

/**
 * Estado imutável que governa a renderização da tela de detalhe de cotação.
 *
 * @property rate Cotação atual recuperada do banco local, se disponível.
 * @property selectedPeriod Janela histórica selecionada (`7D`, `15D` ou `30D`).
 * @property historyPoints Série cronológica ordenada de pontos históricos.
 * @property periodSummary Resumo calculado do período ou `null` se não houver pontos.
 * @property isLoadingHistory Verdadeiro enquanto sincroniza os dados históricos com a API.
 * @property historyErrorMessage Mensagem de erro quando a carga falha sem pontos em cache.
 */
data class RateDetailUiState(
    val rate: CurrencyRate? = null,
    val selectedPeriod: HistoryPeriod = HistoryPeriod.WEEK,
    val historyPoints: List<HistoricalPoint> = emptyList(),
    val periodSummary: PeriodSummary? = null,
    val isLoadingHistory: Boolean = true,
    val historyErrorMessage: String? = null,
)

/**
 * Eventos discretos disparados na tela de detalhe da cotação.
 */
sealed interface RateDetailEvent {
    /** Seleciona uma nova janela temporal para o gráfico histórico. */
    data class PeriodSelected(val period: HistoryPeriod) : RateDetailEvent

    /** Alterna o estado de favorito da cotação exibida. */
    data object ToggleFavorite : RateDetailEvent

    /** Solicita nova tentativa de sincronização do histórico. */
    data object RetryHistory : RateDetailEvent
}
