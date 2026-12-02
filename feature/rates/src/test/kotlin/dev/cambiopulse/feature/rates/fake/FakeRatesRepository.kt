/**
 * Testes `:feature:rates` — Repositório fake em memória para testes dos ViewModels.
 *
 * Simula o comportamento reativo de cache, falhas de sincronização e histórico
 * sem depender de Retrofit ou Room.
 *
 * Conteúdo:
 * - [FakeRatesRepository]: implementação simulada de [RatesRepository].
 */
package dev.cambiopulse.feature.rates.fake

import dev.cambiopulse.core.data.repository.RatesRepository
import dev.cambiopulse.core.model.CurrencyRate
import dev.cambiopulse.core.model.HistoricalPoint
import dev.cambiopulse.core.model.HistoryPeriod
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * Repositório simulado em memória para testes unitários das telas de cotações.
 */
class FakeRatesRepository : RatesRepository {

    val ratesFlow = MutableStateFlow<List<CurrencyRate>>(emptyList())
    val historyByPeriod = MutableStateFlow<Map<Pair<String, HistoryPeriod>, List<HistoricalPoint>>>(
        emptyMap(),
    )

    var shouldFailSyncRates: Boolean = false
    var shouldFailSyncHistory: Boolean = false
    var syncedRatesPayload: List<CurrencyRate> = emptyList()
    var syncedHistoryProvider: (String, HistoryPeriod) -> List<HistoricalPoint> = { _, _ -> emptyList() }

    /**
     * Observa a lista de cotações em memória.
     *
     * @return [Flow] emitindo as cotações configuradas para o teste.
     */
    override fun observeRates(): Flow<List<CurrencyRate>> = ratesFlow

    /**
     * Observa uma cotação específica pelo par em memória.
     *
     * @param pairCode Código do par de moedas.
     * @return [Flow] emitindo a cotação correspondente ou `null`.
     */
    override fun observeRate(pairCode: String): Flow<CurrencyRate?> =
        ratesFlow.map { rates -> rates.firstOrNull { it.pairCode == pairCode } }

    /**
     * Simula a sincronização de cotações atualizando [ratesFlow] ou falhando com [IOException].
     *
     * @return [Result.success] ou [Result.failure] conforme [shouldFailSyncRates].
     */
    override suspend fun syncRates(): Result<Unit> =
        if (shouldFailSyncRates) {
            Result.failure(IOException("Offline"))
        } else {
            if (syncedRatesPayload.isNotEmpty()) {
                ratesFlow.value = syncedRatesPayload
            }
            Result.success(Unit)
        }

    /**
     * Observa a série histórica em memória para um par e período.
     *
     * @param pairCode Código do par de moedas.
     * @param period Janela histórica desejada.
     * @return [Flow] emitindo os pontos armazenados para a chave informada.
     */
    override fun observeHistory(
        pairCode: String,
        period: HistoryPeriod,
    ): Flow<List<HistoricalPoint>> =
        historyByPeriod.map { map -> map[pairCode to period].orEmpty() }

    /**
     * Simula a sincronização de histórico atualizando [historyByPeriod] ou retornando falha.
     *
     * @param pairCode Código do par de moedas.
     * @param period Janela histórica desejada.
     * @return [Result.success] ou [Result.failure] conforme [shouldFailSyncHistory].
     */
    override suspend fun syncHistory(
        pairCode: String,
        period: HistoryPeriod,
    ): Result<Unit> =
        if (shouldFailSyncHistory) {
            Result.failure(IOException("Offline"))
        } else {
            val updated = historyByPeriod.value.toMutableMap()
            updated[pairCode to period] = syncedHistoryProvider(pairCode, period)
            historyByPeriod.value = updated
            Result.success(Unit)
        }

    /**
     * Alterna o estado de favorito do par na lista em memória.
     *
     * @param pairCode Código do par de moedas.
     * @param currentlyFavorite Estado atual antes do clique.
     * @return Sem retorno.
     */
    override suspend fun toggleFavorite(
        pairCode: String,
        currentlyFavorite: Boolean,
    ) {
        ratesFlow.value = ratesFlow.value.map { rate ->
            if (rate.pairCode == pairCode) {
                rate.copy(isFavorite = !currentlyFavorite)
            } else {
                rate
            }
        }
    }

    /**
     * Remove todas as cotações e históricos armazenados em memória.
     *
     * @return Sem retorno.
     */
    override suspend fun clearAllLocalData() {
        ratesFlow.value = emptyList()
        historyByPeriod.value = emptyMap()
    }
}
