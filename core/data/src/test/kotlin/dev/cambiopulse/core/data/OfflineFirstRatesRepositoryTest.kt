/**
 * Testes `:core:data` — Suíte unitária de [OfflineFirstRatesRepository].
 *
 * Valida o comportamento Offline-First: emissão imediata de cache, preservação
 * de favoritos após sync, ordenação cronológica do histórico e resiliência offline.
 *
 * Conteúdo:
 * - [OfflineFirstRatesRepositoryTest]: testes com [FakeRateDao] e [FakeAwesomeApiService].
 */
package dev.cambiopulse.core.data

import dev.cambiopulse.core.data.fake.FakeAwesomeApiService
import dev.cambiopulse.core.data.fake.FakeRateDao
import dev.cambiopulse.core.data.repository.OfflineFirstRatesRepository
import dev.cambiopulse.core.database.entity.RateEntity
import dev.cambiopulse.core.model.CurrencyCategory
import dev.cambiopulse.core.model.HistoryPeriod
import dev.cambiopulse.core.network.dto.HistoryPointDto
import dev.cambiopulse.core.network.dto.RateDto
import java.math.BigDecimal
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Testes unitários garantindo o contrato Offline-First do [OfflineFirstRatesRepository].
 */
class OfflineFirstRatesRepositoryTest {

    private lateinit var fakeDao: FakeRateDao
    private lateinit var fakeApi: FakeAwesomeApiService
    private lateinit var repository: OfflineFirstRatesRepository

    /**
     * Prepara instâncias limpas dos fakes e do repositório antes de cada teste.
     *
     * @return Sem retorno.
     */
    @Before
    fun setUp() {
        fakeDao = FakeRateDao()
        fakeApi = FakeAwesomeApiService()
        repository = OfflineFirstRatesRepository(
            apiService = fakeApi,
            rateDao = fakeDao,
        )
    }

    /**
     * Garante que a sincronização persiste cotações e preserva pares já favoritados.
     *
     * @return Sem retorno (validação por asserções).
     */
    @Test
    fun `syncRates updates cache while preserving existing favorites`() = runTest {
        fakeDao.upsertRates(
            listOf(
                RateEntity(
                    pairCode = "USD-BRL",
                    code = "USD",
                    targetCode = "BRL",
                    name = "Dólar Americano",
                    bid = "5.40",
                    ask = "5.41",
                    high = "5.45",
                    low = "5.35",
                    pctChange = "0.10",
                    updatedAtEpochSeconds = 1000L,
                    syncedAtEpochMillis = 1000L,
                ),
            ),
        )
        repository.toggleFavorite(pairCode = "USD-BRL", currentlyFavorite = false)

        fakeApi.ratesResponse = mapOf(
            "USDBRL" to RateDto(
                code = "USD",
                codein = "BRL",
                name = "Dólar Americano/Real Brasileiro",
                high = "5.80",
                low = "5.65",
                pctChange = "1.25",
                bid = "5.75",
                ask = "5.76",
                timestamp = "2000",
            ),
            "BTCBRL" to RateDto(
                code = "BTC",
                codein = "BRL",
                name = "Bitcoin/Real Brasileiro",
                high = "590000",
                low = "570000",
                pctChange = "2.10",
                bid = "580000",
                ask = "581000",
                timestamp = "2000",
            ),
        )

        val syncResult = repository.syncRates()
        val rates = repository.observeRates().first()

        assertTrue(syncResult.isSuccess)
        assertEquals(2, rates.size)
        val usd = rates.first { it.pairCode == "USD-BRL" }
        val btc = rates.first { it.pairCode == "BTC-BRL" }
        assertTrue(usd.isFavorite)
        assertEquals(BigDecimal("5.75"), usd.bid)
        assertEquals(CurrencyCategory.CRYPTO, btc.category)
    }

    /**
     * Garante que falhas de rede retornam failure e mantêm os dados previamente em cache.
     *
     * @return Sem retorno (validação por asserções).
     */
    @Test
    fun `syncRates keeps cached rates intact when network fails`() = runTest {
        fakeDao.upsertRates(
            listOf(
                RateEntity(
                    pairCode = "EUR-BRL",
                    code = "EUR",
                    targetCode = "BRL",
                    name = "Euro",
                    bid = "6.10",
                    ask = "6.11",
                    high = "6.15",
                    low = "6.05",
                    pctChange = "-0.20",
                    updatedAtEpochSeconds = 1500L,
                    syncedAtEpochMillis = 1500L,
                ),
            ),
        )
        fakeApi.shouldThrowIoError = true

        val syncResult = repository.syncRates()
        val cachedRates = repository.observeRates().first()

        assertTrue(syncResult.isFailure)
        assertEquals(1, cachedRates.size)
        assertEquals("EUR-BRL", cachedRates.first().pairCode)
    }

    /**
     * Garante que o histórico sincronizado da API é salvo em ordem cronológica crescente.
     *
     * @return Sem retorno (validação por asserções).
     */
    @Test
    fun `syncHistory sorts API response chronologically ascending`() = runTest {
        // AwesomeAPI retorna do mais recente para o mais antigo
        fakeApi.historyResponse = listOf(
            HistoryPointDto(bid = "5.80", high = "5.82", low = "5.78", pctChange = "0.5", timestamp = "300"),
            HistoryPointDto(bid = "5.70", high = "5.72", low = "5.68", pctChange = "0.2", timestamp = "100"),
            HistoryPointDto(bid = "5.75", high = "5.77", low = "5.73", pctChange = "0.3", timestamp = "200"),
        )

        val syncResult = repository.syncHistory(pairCode = "USD-BRL", period = HistoryPeriod.WEEK)
        val history = repository.observeHistory(pairCode = "USD-BRL", period = HistoryPeriod.WEEK).first()

        assertTrue(syncResult.isSuccess)
        assertEquals(listOf(100L, 200L, 300L), history.map { it.timestampEpochSeconds })
        assertEquals(BigDecimal("5.70"), history.first().bid)
        assertEquals(BigDecimal("5.80"), history.last().bid)
    }

    /**
     * Garante que registros malformados ou com cotação não positiva sejam descartados (anti-poisoning).
     *
     * @return Sem retorno (validação por asserções).
     */
    @Test
    fun `syncRates discards invalid or negative payloads against cache poisoning`() = runTest {
        fakeApi.ratesResponse = mapOf(
            "BAD1" to RateDto(
                code = "USD",
                codein = "BRL",
                name = "Inválido",
                bid = "-5.00",
                timestamp = "1000",
            ),
            "BAD2" to RateDto(
                code = "../HACK",
                codein = "BRL",
                name = "Path Injection",
                bid = "5.00",
                timestamp = "1000",
            ),
            "GOOD" to RateDto(
                code = "EUR",
                codein = "BRL",
                name = "Euro\u0000/Real",
                bid = "6.10",
                timestamp = "1000",
            ),
        )

        repository.syncRates()
        val rates = repository.observeRates().first()

        assertEquals(1, rates.size)
        assertEquals("EUR-BRL", rates.first().pairCode)
        assertEquals("Euro", rates.first().name)
    }

    /**
     * Garante que syncHistory rejeita pares inválidos antes mesmo de acionar a API remota.
     *
     * @return Sem retorno (validação por asserções).
     */
    @Test
    fun `syncHistory rejects invalid pairCode before invoking API`() = runTest {
        val result = repository.syncHistory(pairCode = "../etc/passwd", period = HistoryPeriod.WEEK)

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
    }

    /**
     * Garante remoção completa de cotações, favoritos e histórico via clearAllLocalData.
     *
     * @return Sem retorno (validação por asserções).
     */
    @Test
    fun `clearAllLocalData wipes cached rates favorites and history`() = runTest {
        fakeApi.ratesResponse = mapOf(
            "USDBRL" to RateDto(
                code = "USD",
                codein = "BRL",
                name = "Dólar/Real",
                bid = "5.50",
                timestamp = "1000",
            ),
        )
        fakeApi.historyResponse = listOf(
            HistoryPointDto(bid = "5.50", high = "5.60", low = "5.40", pctChange = "0.2", timestamp = "100"),
        )
        repository.syncRates()
        repository.toggleFavorite(pairCode = "USD-BRL", currentlyFavorite = false)
        repository.syncHistory(pairCode = "USD-BRL", period = HistoryPeriod.WEEK)

        repository.clearAllLocalData()

        assertTrue(repository.observeRates().first().isEmpty())
        assertTrue(repository.observeHistory(pairCode = "USD-BRL", period = HistoryPeriod.WEEK).first().isEmpty())
    }
}
