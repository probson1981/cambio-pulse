/**
 * Módulo `:core:model` — Entidade de domínio que representa uma cotação de moeda.
 *
 * Utiliza [BigDecimal] em todos os campos monetários para preservar exatidão
 * financeira sem erros de arredondamento de ponto flutuante.
 *
 * Conteúdo:
 * - [CurrencyRate]: modelo imutável de cotação com estado de favorito.
 */
package dev.cambiopulse.core.model

import java.math.BigDecimal

/**
 * Representa a cotação consolidada de um par de moedas no domínio do aplicativo.
 *
 * @property pairCode Identificador único do par (ex.: `"USD-BRL"`).
 * @property code Código ISO ou sigla da moeda de origem (ex.: `"USD"`, `"BTC"`).
 * @property targetCode Código da moeda de referência (ex.: `"BRL"`).
 * @property name Nome descritivo amigável do ativo.
 * @property bid Valor atual de compra na moeda de referência.
 * @property ask Valor atual de venda na moeda de referência.
 * @property high Cotação máxima registrada no dia.
 * @property low Cotação mínima registrada no dia.
 * @property pctChange Variação percentual nas últimas 24 horas.
 * @property category Categoria do ativo ([CurrencyCategory.FIAT] ou [CurrencyCategory.CRYPTO]).
 * @property updatedAtEpochSeconds Timestamp Unix em segundos da última atualização na origem.
 * @property isFavorite Indica se o usuário marcou este par como favorito.
 */
data class CurrencyRate(
    val pairCode: String,
    val code: String,
    val targetCode: String,
    val name: String,
    val bid: BigDecimal,
    val ask: BigDecimal,
    val high: BigDecimal,
    val low: BigDecimal,
    val pctChange: BigDecimal,
    val category: CurrencyCategory,
    val updatedAtEpochSeconds: Long,
    val isFavorite: Boolean,
)
