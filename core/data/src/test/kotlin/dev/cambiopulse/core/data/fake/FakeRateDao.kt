/**
 * Testes `:core:data` — Implementação fake em memória de [RateDao].
 *
 * Simula o comportamento reativo e o `LEFT JOIN` com favoritos do Room em memória
 * para execução rápida dos testes unitários sem SQLite/emulador.
 *
 * Conteúdo:
 * - [FakeRateDao]: DAO em memória apoiado em [MutableStateFlow].
 */
package dev.cambiopulse.core.data.fake

import dev.cambiopulse.core.database.dao.RateDao
import dev.cambiopulse.core.database.entity.FavoritePairEntity
import dev.cambiopulse.core.database.entity.HistoryPointEntity
import dev.cambiopulse.core.database.entity.RateEntity
import dev.cambiopulse.core.database.entity.RateWithFavorite
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

/**
 * Implementação em memória de [RateDao] para testes unitários determinísticos.
 */
class FakeRateDao : RateDao {

    private val ratesFlow = MutableStateFlow<Map<String, RateEntity>>(emptyMap())
    private val favoritesFlow = MutableStateFlow<Set<String>>(emptySet())
    private val historyFlow = MutableStateFlow<List<HistoryPointEntity>>(emptyList())

    /**
     * Observa cotações combinadas com favoritos em memória.
     *
     * @return [Flow] com a lista ordenada por favorito e código.
     */
    override fun observeRatesWithFavorites(): Flow<List<RateWithFavorite>> =
        combine(ratesFlow, favoritesFlow) { rates, favorites ->
            rates.values
                .map { entity ->
                    RateWithFavorite(
                        rate = entity,
                        isFavorite = entity.pairCode in favorites,
                    )
                }
                .sortedWith(
                    compareByDescending<RateWithFavorite> { it.isFavorite }
                        .thenBy { it.rate.code },
                )
        }

    /**
     * Observa uma cotação específica pelo par em memória.
     *
     * @param pairCode Código do par pesquisado.
     * @return [Flow] emitindo [RateWithFavorite] ou `null`.
     */
    override fun observeRateByPair(pairCode: String): Flow<RateWithFavorite?> =
        observeRatesWithFavorites().map { list ->
            list.firstOrNull { it.rate.pairCode == pairCode }
        }

    /**
     * Atualiza ou insere cotações em memória preservando os favoritos existentes.
     *
     * @param rates Lista de entidades de cotação.
     * @return Sem retorno.
     */
    override suspend fun upsertRates(rates: List<RateEntity>) {
        val updated = ratesFlow.value.toMutableMap()
        rates.forEach { entity ->
            updated[entity.pairCode] = entity
        }
        ratesFlow.value = updated
    }

    /**
     * Adiciona um par ao conjunto de favoritos em memória.
     *
     * @param favorite Entidade com o código do par.
     * @return Sem retorno.
     */
    override suspend fun addFavorite(favorite: FavoritePairEntity) {
        favoritesFlow.value = favoritesFlow.value + favorite.pairCode
    }

    /**
     * Remove um par do conjunto de favoritos em memória.
     *
     * @param pairCode Código do par a remover.
     * @return Sem retorno.
     */
    override suspend fun removeFavorite(pairCode: String) {
        favoritesFlow.value = favoritesFlow.value - pairCode
    }

    /**
     * Observa pontos históricos em memória ordenados cronologicamente.
     *
     * @param pairCode Código do par consultado.
     * @param periodDays Janela de dias do histórico.
     * @return [Flow] emitindo pontos históricos filtrados e ordenados.
     */
    override fun observeHistory(
        pairCode: String,
        periodDays: Int,
    ): Flow<List<HistoryPointEntity>> =
        historyFlow.map { points ->
            points
                .filter { it.pairCode == pairCode && it.periodDays == periodDays }
                .sortedBy { it.timestampEpochSeconds }
        }

    /**
     * Remove pontos históricos em memória de um par e período.
     *
     * @param pairCode Código do par.
     * @param periodDays Janela de dias.
     * @return Sem retorno.
     */
    override suspend fun deleteHistory(
        pairCode: String,
        periodDays: Int,
    ) {
        historyFlow.value = historyFlow.value.filterNot {
            it.pairCode == pairCode && it.periodDays == periodDays
        }
    }

    /**
     * Insere pontos históricos na lista em memória.
     *
     * @param points Novos pontos históricos.
     * @return Sem retorno.
     */
    override suspend fun insertHistory(points: List<HistoryPointEntity>) {
        historyFlow.value = historyFlow.value + points
    }

    /**
     * Limpa todas as cotações em cache na memória.
     *
     * @return Sem retorno.
     */
    override suspend fun deleteAllRates() {
        ratesFlow.value = emptyMap()
    }

    /**
     * Limpa todos os favoritos armazenados na memória.
     *
     * @return Sem retorno.
     */
    override suspend fun deleteAllFavorites() {
        favoritesFlow.value = emptySet()
    }

    /**
     * Limpa todo o histórico armazenado na memória.
     *
     * @return Sem retorno.
     */
    override suspend fun deleteAllHistory() {
        historyFlow.value = emptyList()
    }
}
