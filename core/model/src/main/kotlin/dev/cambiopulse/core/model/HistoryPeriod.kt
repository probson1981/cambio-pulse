/**
 * Módulo `:core:model` — Períodos disponíveis para consulta do histórico de cotações.
 *
 * Encapsula a quantidade de dias e o rótulo curto exibido no seletor da tela de detalhe.
 *
 * Conteúdo:
 * - [HistoryPeriod]: enumeração dos intervalos históricos (7D, 15D e 30D).
 */
package dev.cambiopulse.core.model

/**
 * Janela temporal suportada para carregamento e plotagem do gráfico histórico.
 *
 * @property days Quantidade de dias solicitada à API e armazenada em cache.
 * @property label Rótulo curto apresentado ao usuário nos botões de seleção.
 */
enum class HistoryPeriod(
    val days: Int,
    val label: String,
) {
    WEEK(days = CurrencyConstants.DAYS_IN_WEEK, label = "7D"),
    TWO_WEEKS(days = CurrencyConstants.DAYS_IN_TWO_WEEKS, label = "15D"),
    MONTH(days = CurrencyConstants.DAYS_IN_MONTH, label = "30D"),
}
