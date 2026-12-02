/**
 * Testes `:feature:rates` — Suíte unitária com Turbine para [RateDetailViewModel].
 *
 * Valida carregamento inicial de histórico, alternância de períodos (`7D` -> `30D`)
 * e cálculo de máxima, mínima e variação percentual no [PeriodSummary].
 *
 * Conteúdo:
 * - [RateDetailViewModelTest]: testes reativos do detalhe de cotação.
 */
package dev.cambiopulse.feature.rates

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import dev.cambiopulse.core.model.CurrencyCategory
import dev.cambiopulse.core.model.CurrencyRate
import dev.cambiopulse.core.model.HistoricalPoint
import dev.cambiopulse.core.model.HistoryPeriod
import dev.cambiopulse.feature.rates.detail.RateDetailConstants
import dev.cambiopulse.feature.rates.detail.RateDetailEvent
import dev.cambiopulse.feature.rates.detail.RateDetailViewModel
import dev.cambiopulse.feature.rates.fake.FakeRatesRepository
import java.math.BigDecimal
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test

/**
 * Testes unitários verificando carregamento de histórico e resumo de período no [RateDetailViewModel].
 */
class RateDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val sampleRate = CurrencyRate(
        pairCode = "USD-BRL",
        code = "USD",
        targetCode = "BRL",
        name = "Dólar Americano",
        bid = BigDecimal("5.50"),
        ask = BigDecimal("5.51"),
        high = BigDecimal("5.55"),
        low = BigDecimal("5.45"),
        pctChange = BigDecimal("1.00"),
        category = CurrencyCategory.FIAT,
        updatedAtEpochSeconds = 1700000000L,
        isFavorite = false,
    )

    /**
     * Garante que a troca de período atualiza a série histórica e recalcula máxima/mínima/variação.
     *
     * @return Sem retorno (validação por asserções).
     */
    @Test
    fun `switching period reloads history and updates period summary`() = runTest {
        val repository = FakeRatesRepository().apply {
            ratesFlow.value = listOf(sampleRate)
            syncedHistoryProvider = { _, period ->
                when (period) {
                    HistoryPeriod.WEEK -> listOf(
                        HistoricalPoint(
                            timestampEpochSeconds = 100L,
                            bid = BigDecimal("5.00"),
                            high = BigDecimal("5.10"),
                            low = BigDecimal("4.95"),
                            pctChange = BigDecimal("0"),
                        ),
                        HistoricalPoint(
                            timestampEpochSeconds = 200L,
                            bid = BigDecimal("5.50"),
                            high = BigDecimal("5.60"),
                            low = BigDecimal("5.40"),
                            pctChange = BigDecimal("1"),
                        ),
                    )
                    HistoryPeriod.TWO_WEEKS -> emptyList()
                    HistoryPeriod.MONTH -> listOf(
                        HistoricalPoint(
                            timestampEpochSeconds = 10L,
                            bid = BigDecimal("4.00"),
                            high = BigDecimal("4.10"),
                            low = BigDecimal("3.90"),
                            pctChange = BigDecimal("0"),
                        ),
                        HistoricalPoint(
                            timestampEpochSeconds = 200L,
                            bid = BigDecimal("5.00"),
                            high = BigDecimal("5.20"),
                            low = BigDecimal("4.80"),
                            pctChange = BigDecimal("2"),
                        ),
                    )
                }
            }
        }

        val viewModel = RateDetailViewModel(
            savedStateHandle = SavedStateHandle(mapOf(RateDetailConstants.ARG_PAIR_CODE to "USD-BRL")),
            ratesRepository = repository,
        )

        viewModel.uiState.test {
            val weekState = awaitItem()
            assertEquals(HistoryPeriod.WEEK, weekState.selectedPeriod)
            assertEquals(2, weekState.historyPoints.size)
            assertNotNull(weekState.periodSummary)
            assertEquals(BigDecimal("5.60"), weekState.periodSummary?.high)
            assertEquals(BigDecimal("4.95"), weekState.periodSummary?.low)
            assertEquals(BigDecimal("10.00"), weekState.periodSummary?.changePercent)

            viewModel.onEvent(RateDetailEvent.PeriodSelected(HistoryPeriod.MONTH))
            val monthState = awaitItem()
            assertEquals(HistoryPeriod.MONTH, monthState.selectedPeriod)
            assertEquals(BigDecimal("5.20"), monthState.periodSummary?.high)
            assertEquals(BigDecimal("3.90"), monthState.periodSummary?.low)
            assertEquals(BigDecimal("25.00"), monthState.periodSummary?.changePercent)

            cancelAndIgnoreRemainingEvents()
        }
    }
}
