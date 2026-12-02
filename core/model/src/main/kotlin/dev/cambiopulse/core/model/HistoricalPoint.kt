/**
 * Módulo `:core:model` — Ponto diário da série histórica de uma cotação.
 *
 * Utilizado para alimentar o gráfico em Canvas e o resumo de máxima/mínima do período.
 *
 * Conteúdo:
 * - [HistoricalPoint]: registro imutável de fechamento e extremos diários.
 */
package dev.cambiopulse.core.model

import java.math.BigDecimal

/**
 * Representa um ponto diário no histórico de variação de um par de moedas.
 *
 * @property timestampEpochSeconds Momento de referência do registro em segundos Unix.
 * @property bid Valor de fechamento/compra na data correspondente.
 * @property high Valor máximo atingido na data correspondente.
 * @property low Valor mínimo atingido na data correspondente.
 * @property pctChange Variação percentual registrada no dia.
 */
data class HistoricalPoint(
    val timestampEpochSeconds: Long,
    val bid: BigDecimal,
    val high: BigDecimal,
    val low: BigDecimal,
    val pctChange: BigDecimal,
)
