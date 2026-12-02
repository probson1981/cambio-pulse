/**
 * Módulo `:core:model` — Classificação de categoria dos ativos monitorados.
 *
 * Diferencia moedas fiduciárias tradicionais de criptoativos para filtros e exibição.
 *
 * Conteúdo:
 * - [CurrencyCategory]: enumeração das categorias suportadas.
 */
package dev.cambiopulse.core.model

/**
 * Categoria econômica do par de moedas exibido no aplicativo.
 */
enum class CurrencyCategory {
    FIAT,
    CRYPTO,
}
