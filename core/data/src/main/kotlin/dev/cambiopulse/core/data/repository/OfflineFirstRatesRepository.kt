/**
 * Módulo `:core:data` — Implementação Offline-First de [RatesRepository].
 *
 * Adota o Room como Single Source of Truth (SSOT), preservando favoritos durante
 * sincronizações, ordenando o histórico cronologicamente e tratando falhas de rede
 * sem propagar exceções não tratadas ou engolir [CancellationException].
 *
 * Conteúdo:
 * - [OfflineFirstRatesRepository]: coordenação entre [AwesomeApiService] e [RateDao].
 */
package dev.cambiopulse.core.data.repository

import dev.cambiopulse.core.data.mapper.isValidForPersistence
import dev.cambiopulse.core.data.mapper.toDomain
import dev.cambiopulse.core.data.mapper.toEntity
import dev.cambiopulse.core.database.dao.RateDao
import dev.cambiopulse.core.database.entity.FavoritePairEntity
import dev.cambiopulse.core.model.CurrencyRate
import dev.cambiopulse.core.model.HistoricalPoint
import dev.cambiopulse.core.model.HistoryPeriod
import dev.cambiopulse.core.model.PairCodeValidator
import dev.cambiopulse.core.network.AwesomeApiService
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

/**
 * Repositório padrão que integra a API remota da AwesomeAPI ao cache local Room.
 *
 * @property apiService Serviço Retrofit para consultas remotas.
 * @property rateDao DAO Room utilizado como fonte única da verdade.
 */
class OfflineFirstRatesRepository @Inject constructor(
    private val apiService: AwesomeApiService,
    private val rateDao: RateDao,
) : RatesRepository {

    /**
     * Observa as cotações em cache no Room convertidas para o domínio.
     *
     * @return [Flow] reativo com a lista atualizada de [CurrencyRate].
     */
    override fun observeRates(): Flow<List<CurrencyRate>> =
        rateDao.observeRatesWithFavorites().map { entities ->
            entities.map { it.toDomain() }
        }

    /**
     * Observa uma cotação específica no Room convertida para o domínio.
     *
     * @param pairCode Código do par de moedas (ex.: `"USD-BRL"`).
     * @return [Flow] emitindo [CurrencyRate] ou `null`.
     */
    override fun observeRate(pairCode: String): Flow<CurrencyRate?> =
        rateDao.observeRateByPair(pairCode).map { entity ->
            entity?.toDomain()
        }

    /**
     * Busca as cotações atualizadas na API e atualiza a tabela `rates` mantendo os favoritos.
     *
     * @return [Result.success] em sucesso ou [Result.failure] em falhas esperadas de rede/HTTP/JSON.
     */
    override suspend fun syncRates(): Result<Unit> = runSyncSafely {
        val response = apiService.getLastRates()
        val syncedAt = System.currentTimeMillis()
        val entities = response.values
            .filter { dto -> dto.isValidForPersistence() }
            .map { dto -> dto.toEntity(syncedAtEpochMillis = syncedAt) }

        if (entities.isNotEmpty()) {
            rateDao.upsertRates(entities)
        }
    }

    /**
     * Observa os pontos históricos em cache no Room para o par e período informados.
     *
     * @param pairCode Código do par de moedas.
     * @param period Janela histórica desejada.
     * @return [Flow] com lista cronológica crescente de [HistoricalPoint].
     */
    override fun observeHistory(
        pairCode: String,
        period: HistoryPeriod,
    ): Flow<List<HistoricalPoint>> =
        rateDao.observeHistory(pairCode = pairCode, periodDays = period.days).map { entities ->
            entities.map { it.toDomain() }
        }

    /**
     * Valida o formato do par contra Path Injection, busca o histórico na API, ordena
     * cronologicamente do mais antigo ao mais recente e atualiza o cache local.
     *
     * @param pairCode Código do par de moedas.
     * @param period Janela histórica desejada.
     * @return [Result.success] em sucesso ou [Result.failure] em código inválido/erro de comunicação.
     */
    override suspend fun syncHistory(
        pairCode: String,
        period: HistoryPeriod,
    ): Result<Unit> {
        if (!PairCodeValidator.isValidPairCode(pairCode)) {
            return Result.failure(IllegalArgumentException("Invalid pair code format"))
        }

        return runSyncSafely {
            val response = apiService.getDailyHistory(pair = pairCode, days = period.days)
            val sortedEntities = response
                .filter { dto -> dto.isValidForPersistence() }
                .map { dto -> dto.toEntity(pairCode = pairCode, periodDays = period.days) }
                .sortedBy { entity -> entity.timestampEpochSeconds }

            if (sortedEntities.isNotEmpty()) {
                rateDao.replaceHistory(
                    pairCode = pairCode,
                    periodDays = period.days,
                    points = sortedEntities,
                )
            }
        }
    }

    /**
     * Adiciona ou remove o par na tabela isolada de favoritos após validar o formato do par.
     *
     * @param pairCode Código do par de moedas.
     * @param currentlyFavorite Indica se o par já estava favoritado antes do clique.
     * @return Sem retorno.
     */
    override suspend fun toggleFavorite(
        pairCode: String,
        currentlyFavorite: Boolean,
    ) {
        if (!PairCodeValidator.isValidPairCode(pairCode)) {
            return
        }
        if (currentlyFavorite) {
            rateDao.removeFavorite(pairCode)
        } else {
            rateDao.addFavorite(FavoritePairEntity(pairCode = pairCode))
        }
    }

    /**
     * Apaga todos os dados locais armazenados no banco Room em conformidade com a LGPD.
     *
     * @return Sem retorno.
     */
    override suspend fun clearAllLocalData() {
        rateDao.clearAllLocalData()
    }

    /**
     * Executa uma rotina suspensa de sincronização tratando erros de rede/HTTP/JSON
     * sem interferir no cancelamento estruturado de corrotinas.
     *
     * @param block Bloco suspenso de sincronização remota e persistência.
     * @return [Result.success] se concluído ou [Result.failure] com a exceção capturada.
     */
    private suspend fun runSyncSafely(
        block: suspend () -> Unit,
    ): Result<Unit> = try {
        block()
        Result.success(Unit)
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (ioException: IOException) {
        Result.failure(ioException)
    } catch (httpException: HttpException) {
        Result.failure(httpException)
    } catch (serializationException: SerializationException) {
        Result.failure(serializationException)
    }
}
