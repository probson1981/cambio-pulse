/**
 * Testes `:feature:converter` — Repositório fake mínimo para testes do [ConverterViewModel].
 *
 * Emite cotações em memória simulando leitura offline diretamente do cache local.
 *
 * Conteúdo:
 * - [FakeConverterRatesRepository]: implementação simulada de [RatesRepository].
 */
package dev.cambiopulse.feature.converter.fake

import dev.cambiopulse.core.data.repository.RatesRepository
import dev.cambiopulse.core.model.CurrencyRate
import dev.cambiopulse.core.model.HistoricalPoint
import dev.cambiopulse.core.model.HistoryPeriod
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * Repositório fake focado no fluxo de cotações consumido pelo [ConverterViewModel].
 */
class FakeConverterRatesRepository : RatesRepository {

    val ratesFlow = MutableStateFlow<List<CurrencyRate>>(emptyList())

    /**
     * Observa as cotações em cache em memória.
     *
     * @return [Flow] emitindo a lista configurada de [CurrencyRate].
     */
    override fun observeRates(): Flow<List<CurrencyRate>> = ratesFlow

    /**
     * Observa uma cotação específica por par em memória.
     *
     * @param pairCode Código do par de moedas.
     * @return [Flow] emitindo o item encontrado ou `null`.
     */
    override fun observeRate(pairCode: String): Flow<CurrencyRate?> =
        ratesFlow.map { rates -> rates.firstOrNull { it.pairCode == pairCode } }

    /**
     * Retorna sucesso imediato por não haver rede envolvida no conversor offline.
     *
     * @return [Result.success].
     */
    override suspend fun syncRates(): Result<Unit> = Result.success(Unit)

    /**
     * Retorna fluxo vazio de histórico por não ser usado no conversor.
     *
     * @param pairCode Código do par de moedas.
     * @param period Janela histórica.
     * @return [Flow] com lista vazia.
     */
    override fun observeHistory(
        pairCode: String,
        period: HistoryPeriod,
    ): Flow<List<HistoricalPoint>> = MutableStateFlow(emptyList())

    /**
     * Retorna sucesso imediato por não ser usado no conversor.
     *
     * @param pairCode Código do par de moedas.
     * @param period Janela histórica.
     * @return [Result.success].
     */
    override suspend fun syncHistory(
        pairCode: String,
        period: HistoryPeriod,
    ): Result<Unit> = Result.success(Unit)

    /**
     * Operação sem efeito neste fake específico do conversor.
     *
     * @param pairCode Código do par de moedas.
     * @param currentlyFavorite Estado atual de favorito.
     * @return Sem retorno.
     */
    override suspend fun toggleFavorite(
        pairCode: String,
        currentlyFavorite: Boolean,
    ) = Unit

    /**
     * Limpa todas as cotações em memória no fake do conversor.
     *
     * @return Sem retorno.
     */
    override suspend fun clearAllLocalData() {
        ratesFlow.value = emptyList()
    }
}
