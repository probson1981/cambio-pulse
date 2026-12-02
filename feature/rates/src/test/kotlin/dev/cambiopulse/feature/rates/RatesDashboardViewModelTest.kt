/**
 * Testes `:feature:rates` — Suíte unitária com Turbine para [RatesDashboardViewModel].
 *
 * Valida sincronização inicial, filtro por busca com debounce, filtro de favoritos/cripto,
 * ativação de banner offline quando há cache e tela de erro quando não há cache.
 *
 * Conteúdo:
 * - [RatesDashboardViewModelTest]: testes reativos de [RatesDashboardViewModel.uiState].
 */
package dev.cambiopulse.feature.rates

import app.cash.turbine.test
import dev.cambiopulse.core.model.CurrencyCategory
import dev.cambiopulse.core.model.CurrencyRate
import dev.cambiopulse.core.model.EnvironmentSecurityReport
import dev.cambiopulse.core.model.SecurityEnvironmentProvider
import dev.cambiopulse.feature.rates.dashboard.RateFilter
import dev.cambiopulse.feature.rates.dashboard.RatesDashboardConstants
import dev.cambiopulse.feature.rates.dashboard.RatesDashboardEvent
import dev.cambiopulse.feature.rates.dashboard.RatesDashboardViewModel
import dev.cambiopulse.feature.rates.fake.FakeRatesRepository
import java.math.BigDecimal
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Testes reativos garantindo os estados do [RatesDashboardViewModel] com Turbine.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RatesDashboardViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val defaultSecurityProvider = object : SecurityEnvironmentProvider {
        override fun inspect(): EnvironmentSecurityReport = EnvironmentSecurityReport()
    }

    private val usdRate = CurrencyRate(
        pairCode = "USD-BRL",
        code = "USD",
        targetCode = "BRL",
        name = "Dólar Americano",
        bid = BigDecimal("5.75"),
        ask = BigDecimal("5.76"),
        high = BigDecimal("5.80"),
        low = BigDecimal("5.65"),
        pctChange = BigDecimal("0.90"),
        category = CurrencyCategory.FIAT,
        updatedAtEpochSeconds = 1700000000L,
        isFavorite = true,
    )

    private val btcRate = CurrencyRate(
        pairCode = "BTC-BRL",
        code = "BTC",
        targetCode = "BRL",
        name = "Bitcoin",
        bid = BigDecimal("580000"),
        ask = BigDecimal("581000"),
        high = BigDecimal("590000"),
        low = BigDecimal("570000"),
        pctChange = BigDecimal("-1.20"),
        category = CurrencyCategory.CRYPTO,
        updatedAtEpochSeconds = 1700000000L,
        isFavorite = false,
    )

    /**
     * Garante que o filtro por busca respeita o debounce e filtra corretamente os resultados.
     *
     * @return Sem retorno (validação por asserções).
     */
    @Test
    fun `search query filters rates after debounce delay`() = runTest {
        val repository = FakeRatesRepository().apply {
            syncedRatesPayload = listOf(usdRate, btcRate)
        }
        val viewModel = RatesDashboardViewModel(
            ratesRepository = repository,
            securityEnvironmentProvider = defaultSecurityProvider,
        )

        viewModel.uiState.test {
            val loadedState = awaitItem()
            assertEquals(2, loadedState.rates.size)
            assertFalse(loadedState.isOfflineMode)

            viewModel.onEvent(RatesDashboardEvent.SearchQueryChanged("btc"))
            val immediateState = awaitItem()
            assertEquals("btc", immediateState.searchQuery)

            advanceTimeBy(RatesDashboardConstants.SEARCH_DEBOUNCE_MILLIS + 50L)
            val filteredState = awaitItem()
            assertEquals(1, filteredState.rates.size)
            assertEquals("BTC-BRL", filteredState.rates.first().pairCode)

            cancelAndIgnoreRemainingEvents()
        }
    }

    /**
     * Garante que o filtro de favoritos e cripto exibem apenas os itens correspondentes.
     *
     * @return Sem retorno (validação por asserções).
     */
    @Test
    fun `filter chips filter favorites and crypto categories`() = runTest {
        val repository = FakeRatesRepository().apply {
            syncedRatesPayload = listOf(usdRate, btcRate)
        }
        val viewModel = RatesDashboardViewModel(
            ratesRepository = repository,
            securityEnvironmentProvider = defaultSecurityProvider,
        )

        viewModel.uiState.test {
            awaitItem()

            viewModel.onEvent(RatesDashboardEvent.FilterSelected(RateFilter.FAVORITES))
            val favoritesState = awaitItem()
            assertEquals(listOf("USD-BRL"), favoritesState.rates.map { it.pairCode })

            viewModel.onEvent(RatesDashboardEvent.FilterSelected(RateFilter.CRYPTO))
            val cryptoState = awaitItem()
            assertEquals(listOf("BTC-BRL"), cryptoState.rates.map { it.pairCode })

            cancelAndIgnoreRemainingEvents()
        }
    }

    /**
     * Garante exibição do banner offline quando a sincronização falha mas existe cache local.
     *
     * @return Sem retorno (validação por asserções).
     */
    @Test
    fun `offline sync failure with cache enables offline banner without full error`() = runTest {
        val repository = FakeRatesRepository().apply {
            ratesFlow.value = listOf(usdRate)
            shouldFailSyncRates = true
        }
        val viewModel = RatesDashboardViewModel(
            ratesRepository = repository,
            securityEnvironmentProvider = defaultSecurityProvider,
        )

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.isOfflineMode)
            assertNull(state.errorMessage)
            assertEquals(1, state.rates.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    /**
     * Garante exibição de mensagem de erro quando falha a sincronização sem nenhum cache.
     *
     * @return Sem retorno (validação por asserções).
     */
    @Test
    fun `offline sync failure without cache exposes error message`() = runTest {
        val repository = FakeRatesRepository().apply {
            shouldFailSyncRates = true
        }
        val viewModel = RatesDashboardViewModel(
            ratesRepository = repository,
            securityEnvironmentProvider = defaultSecurityProvider,
        )

        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.isOfflineMode)
            assertNotNull(state.errorMessage)
            assertTrue(state.rates.isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    /**
     * Garante abertura do diálogo de Privacidade com relatório de segurança e limpeza total LGPD.
     *
     * @return Sem retorno (validação por asserções).
     */
    @Test
    fun `privacy dialog exposes security report and clears local data on request`() = runTest {
        val repository = FakeRatesRepository().apply {
            syncedRatesPayload = listOf(usdRate, btcRate)
        }
        val flaggedProvider = object : SecurityEnvironmentProvider {
            override fun inspect(): EnvironmentSecurityReport =
                EnvironmentSecurityReport(isTestKeysBuild = true)
        }
        val viewModel = RatesDashboardViewModel(
            ratesRepository = repository,
            securityEnvironmentProvider = flaggedProvider,
        )

        viewModel.uiState.test {
            val loaded = awaitItem()
            assertEquals(2, loaded.rates.size)
            assertTrue(loaded.securityReport.hasWarnings)

            viewModel.onEvent(RatesDashboardEvent.OpenPrivacyDialog)
            val dialogOpen = awaitItem()
            assertTrue(dialogOpen.isPrivacyDialogVisible)

            viewModel.onEvent(RatesDashboardEvent.ClearLocalDataRequested)
            val cleared = awaitItem()
            assertFalse(cleared.isPrivacyDialogVisible)
            assertTrue(cleared.rates.isEmpty())
            assertTrue(cleared.isLocalDataClearedMessageVisible)

            cancelAndIgnoreRemainingEvents()
        }
    }
}
