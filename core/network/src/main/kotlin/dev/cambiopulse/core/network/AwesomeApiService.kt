/**
 * Módulo `:core:network` — Contrato Retrofit para consulta à AwesomeAPI Economia.
 *
 * Define os endpoints REST públicos utilizados para sincronização de cotações
 * atuais e séries históricas diárias.
 *
 * Conteúdo:
 * - [AwesomeApiService.getLastRates]: busca as últimas cotações de uma lista de pares.
 * - [AwesomeApiService.getDailyHistory]: busca a série histórica diária de um par.
 */
package dev.cambiopulse.core.network

import dev.cambiopulse.core.network.dto.HistoryPointDto
import dev.cambiopulse.core.network.dto.RateDto
import retrofit2.http.GET
import retrofit2.http.Path

/**
 * Interface Retrofit declarando os endpoints públicos da AwesomeAPI Economia.
 */
interface AwesomeApiService {

    /**
     * Consulta as cotações mais recentes para os pares separados por vírgula.
     *
     * @param pairs Pares no formato `MOEDA-DESTINO` separados por vírgula (ex.: `"USD-BRL,EUR-BRL"`).
     * @return Mapa indexado pela chave do par sem hífen contendo cada [RateDto].
     */
    @GET("json/last/{pairs}")
    suspend fun getLastRates(
        @Path("pairs") pairs: String = NetworkConstants.DEFAULT_CURRENCY_PAIRS,
    ): Map<String, RateDto>

    /**
     * Consulta a série histórica diária de um par de moedas para a quantidade de dias informada.
     *
     * @param pair Código do par no formato `MOEDA-DESTINO` (ex.: `"USD-BRL"`).
     * @param days Quantidade de dias históricos retornados pela API.
     * @return Lista de [HistoryPointDto] ordenada da API (mais recente para mais antiga).
     */
    @GET("json/daily/{pair}/{days}")
    suspend fun getDailyHistory(
        @Path("pair") pair: String,
        @Path("days") days: Int,
    ): List<HistoryPointDto>
}
