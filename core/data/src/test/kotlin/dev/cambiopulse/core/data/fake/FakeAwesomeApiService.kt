/**
 * Testes `:core:data` — Implementação fake configurável de [AwesomeApiService].
 *
 * Permite simular respostas bem-sucedidas ou falhas de rede em testes unitários.
 *
 * Conteúdo:
 * - [FakeAwesomeApiService]: serviço REST simulado em memória.
 */
package dev.cambiopulse.core.data.fake

import dev.cambiopulse.core.network.AwesomeApiService
import dev.cambiopulse.core.network.dto.HistoryPointDto
import dev.cambiopulse.core.network.dto.RateDto
import java.io.IOException

/**
 * Fake de [AwesomeApiService] com respostas e falhas programáveis para testes.
 */
class FakeAwesomeApiService : AwesomeApiService {

    var ratesResponse: Map<String, RateDto> = emptyMap()
    var historyResponse: List<HistoryPointDto> = emptyList()
    var shouldThrowIoError: Boolean = false

    /**
     * Simula a consulta de cotações atuais ou lança [IOException] quando configurado offline.
     *
     * @param pairs Pares solicitados.
     * @return Mapa configurado em [ratesResponse].
     */
    override suspend fun getLastRates(pairs: String): Map<String, RateDto> {
        if (shouldThrowIoError) {
            throw IOException("Simulated offline network error")
        }
        return ratesResponse
    }

    /**
     * Simula a consulta de histórico diário ou lança [IOException] quando configurado offline.
     *
     * @param pair Par solicitado.
     * @param days Quantidade de dias solicitada.
     * @return Lista configurada em [historyResponse].
     */
    override suspend fun getDailyHistory(
        pair: String,
        days: Int,
    ): List<HistoryPointDto> {
        if (shouldThrowIoError) {
            throw IOException("Simulated offline network error")
        }
        return historyResponse
    }
}
