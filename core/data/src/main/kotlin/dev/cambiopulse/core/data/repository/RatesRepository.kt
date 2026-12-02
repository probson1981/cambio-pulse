/**
 * Módulo `:core:data` — Contrato público do repositório de cotações e histórico.
 *
 * Desacopla as camadas de apresentação (`:feature:*`) das fontes concretas de rede
 * e banco de dados local, permitindo substituição por fakes em testes unitários.
 *
 * Conteúdo:
 * - [RatesRepository]: interface reativa e suspensa para consumo nas features.
 */
package dev.cambiopulse.core.data.repository

import dev.cambiopulse.core.model.CurrencyRate
import dev.cambiopulse.core.model.HistoricalPoint
import dev.cambiopulse.core.model.HistoryPeriod
import kotlinx.coroutines.flow.Flow

/**
 * Contrato de acesso aos dados de cotações, favoritos e séries históricas.
 */
interface RatesRepository {

    /**
     * Observa continuamente todas as cotações armazenadas no banco local (SSOT).
     *
     * @return [Flow] emitindo a lista atualizada de [CurrencyRate].
     */
    fun observeRates(): Flow<List<CurrencyRate>>

    /**
     * Observa continuamente uma cotação específica identificada por [pairCode].
     *
     * @param pairCode Código do par de moedas (ex.: `"USD-BRL"`).
     * @return [Flow] emitindo a cotação encontrada ou `null` se ausente no cache.
     */
    fun observeRate(pairCode: String): Flow<CurrencyRate?>

    /**
     * Sincroniza as cotações mais recentes da API remota e persiste no banco local.
     *
     * @return [Result.success] quando sincronizado ou [Result.failure] em erro de rede/parse.
     */
    suspend fun syncRates(): Result<Unit>

    /**
     * Observa a série histórica armazenada localmente para um par e período selecionados.
     *
     * @param pairCode Código do par de moedas (ex.: `"USD-BRL"`).
     * @param period Janela histórica desejada ([HistoryPeriod]).
     * @return [Flow] emitindo os pontos ordenados cronologicamente do mais antigo ao mais novo.
     */
    fun observeHistory(
        pairCode: String,
        period: HistoryPeriod,
    ): Flow<List<HistoricalPoint>>

    /**
     * Sincroniza o histórico diário de um par e período da API e atualiza o cache local.
     *
     * @param pairCode Código do par de moedas (ex.: `"USD-BRL"`).
     * @param period Janela histórica a consultar.
     * @return [Result.success] quando atualizado ou [Result.failure] em falha de comunicação.
     */
    suspend fun syncHistory(
        pairCode: String,
        period: HistoryPeriod,
    ): Result<Unit>

    /**
     * Alterna o estado de favorito de um par de moedas no banco local.
     *
     * @param pairCode Código do par de moedas.
     * @param currentlyFavorite Estado atual de favorito antes da ação do usuário.
     * @return Sem retorno.
     */
    suspend fun toggleFavorite(
        pairCode: String,
        currentlyFavorite: Boolean,
    )

    /**
     * Remove todos os dados armazenados localmente (cache de cotações, histórico e favoritos).
     *
     * @return Sem retorno.
     */
    suspend fun clearAllLocalData()
}
