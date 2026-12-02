/**
 * Módulo `:core:model` — Resultado calculado de uma conversão monetária.
 *
 * Transporta o valor convertido e a taxa unitária aplicada para exibição na UI.
 *
 * Conteúdo:
 * - [ConversionResult]: estrutura imutável retornada por [CurrencyConverter.convert].
 */
package dev.cambiopulse.core.model

import java.math.BigDecimal

/**
 * Resultado exato de uma conversão entre duas moedas usando cotações em BRL.
 *
 * @property fromCode Código da moeda de origem informada pelo usuário.
 * @property toCode Código da moeda de destino desejada.
 * @property inputAmount Quantia original submetida à conversão.
 * @property convertedAmount Quantia final convertida com escala de exibição.
 * @property unitRate Taxa unitária equivalente (`1 fromCode = unitRate toCode`).
 */
data class ConversionResult(
    val fromCode: String,
    val toCode: String,
    val inputAmount: BigDecimal,
    val convertedAmount: BigDecimal,
    val unitRate: BigDecimal,
)
