/**
 * Módulo `:core:network` — DTO de cotação atual retornado pela AwesomeAPI.
 *
 * Representa fielmente o payload JSON do endpoint `/json/last/{pairs}` com valores
 * numéricos em texto para conversão segura posterior para `BigDecimal`.
 *
 * Conteúdo:
 * - [RateDto]: objeto serializável de transferência de dados da cotação atual.
 */
package dev.cambiopulse.core.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Modelo de resposta JSON para uma cotação individual na AwesomeAPI.
 *
 * @property code Código da moeda de origem (ex.: `"USD"`).
 * @property codein Código da moeda de destino (ex.: `"BRL"`).
 * @property name Nome completo do par retornado pela API.
 * @property high Maior cotação registrada no dia em formato textual.
 * @property low Menor cotação registrada no dia em formato textual.
 * @property varBid Variação nominal do valor de compra em formato textual.
 * @property pctChange Variação percentual nas últimas 24 horas em formato textual.
 * @property bid Valor atual de compra em formato textual.
 * @property ask Valor atual de venda em formato textual.
 * @property timestamp Timestamp Unix em segundos enviado pela API.
 * @property createDate Data/hora legível da criação do registro na API.
 */
@Serializable
data class RateDto(
    val code: String = "",
    val codein: String = "",
    val name: String = "",
    val high: String = "0",
    val low: String = "0",
    val varBid: String = "0",
    val pctChange: String = "0",
    val bid: String = "0",
    val ask: String = "0",
    val timestamp: String = "0",
    @SerialName("create_date")
    val createDate: String = "",
)
