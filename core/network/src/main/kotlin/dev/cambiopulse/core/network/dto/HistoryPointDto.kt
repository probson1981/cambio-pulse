/**
 * Módulo `:core:network` — DTO de ponto diário da série histórica da AwesomeAPI.
 *
 * Mapeia os itens do endpoint `/json/daily/{pair}/{days}`, utilizando valores
 * padrão seguros porque a API omite metadados a partir do segundo item da lista.
 *
 * Conteúdo:
 * - [HistoryPointDto]: objeto serializável de ponto histórico diário.
 */
package dev.cambiopulse.core.network.dto

import kotlinx.serialization.Serializable

/**
 * Modelo de resposta JSON para um registro diário de histórico na AwesomeAPI.
 *
 * @property bid Valor de fechamento/compra no dia em formato textual.
 * @property high Valor máximo no dia em formato textual.
 * @property low Valor mínimo no dia em formato textual.
 * @property pctChange Variação percentual no dia em formato textual.
 * @property timestamp Timestamp Unix em segundos referente à data do ponto.
 */
@Serializable
data class HistoryPointDto(
    val bid: String = "0",
    val high: String = "0",
    val low: String = "0",
    val pctChange: String = "0",
    val timestamp: String = "0",
)
