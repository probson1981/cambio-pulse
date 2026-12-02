/**
 * Módulo `:app` — Definição das rotas type-safe do Navigation Compose.
 *
 * Utiliza objetos e classes anotadas com `@Serializable` para evitar strings de rota
 * hardcoded e garantir segurança de tipos na passagem de argumentos.
 *
 * Conteúdo:
 * - [RatesRoute]: rota da tela principal de cotações.
 * - [RateDetailRoute]: rota da tela de detalhe recebendo `pairCode`.
 * - [ConverterRoute]: rota da tela do conversor offline.
 */
package dev.cambiopulse.navigation

import kotlinx.serialization.Serializable

/**
 * Destino da lista principal de cotações (Watchlist).
 */
@Serializable
data object RatesRoute

/**
 * Destino da tela de detalhe e gráfico histórico de um par de moedas.
 *
 * @property pairCode Código do par selecionado (ex.: `"USD-BRL"`).
 */
@Serializable
data class RateDetailRoute(val pairCode: String)

/**
 * Destino da tela de conversão monetária offline.
 */
@Serializable
data object ConverterRoute
