/**
 * Módulo `:core:model` — Constantes de domínio do sistema de câmbio.
 *
 * Centraliza códigos de moedas, escalas de precisão decimal e janelas de período
 * histórico para evitar números mágicos e strings soltas na camada de domínio.
 *
 * Conteúdo:
 * - [CurrencyConstants]: objeto com constantes compartilhadas do domínio financeiro.
 */
package dev.cambiopulse.core.model

/**
 * Constantes globais da camada de domínio de cotações e conversão monetária.
 */
object CurrencyConstants {
    const val BASE_CURRENCY_CODE: String = "BRL"
    const val BASE_CURRENCY_NAME: String = "Real Brasileiro"
    const val PAIR_SEPARATOR: String = "-"

    val CRYPTO_CURRENCY_CODES: Set<String> = setOf("BTC", "ETH")

    const val CONVERSION_DIVISION_SCALE: Int = 8
    const val CONVERSION_DISPLAY_SCALE: Int = 4

    const val DAYS_IN_WEEK: Int = 7
    const val DAYS_IN_TWO_WEEKS: Int = 15
    const val DAYS_IN_MONTH: Int = 30
}
