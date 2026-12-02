/**
 * Testes `:feature:converter` — Suíte unitária com Turbine para [ConverterViewModel].
 *
 * Valida cálculo inicial com cache, sanitização de vírgula/ponto decimal,
 * inversão de moedas (swap) e estado vazio quando não há cotações cacheadas.
 *
 * Conteúdo:
 * - [ConverterViewModelTest]: testes reativos de [ConverterViewModel.uiState].
 */
package dev.cambiopulse.feature.converter

import app.cash.turbine.test
import dev.cambiopulse.core.model.CurrencyCategory
import dev.cambiopulse.core.model.CurrencyRate
import dev.cambiopulse.feature.converter.fake.FakeConverterRatesRepository
import java.math.BigDecimal
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Testes reativos garantindo os cálculos offline e interações no [ConverterViewModel].
 */
class ConverterViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val cachedRates = listOf(
        CurrencyRate(
            pairCode = "USD-BRL",
            code = "USD",
            targetCode = "BRL",
            name = "Dólar Americano",
            bid = BigDecimal("5.50"),
            ask = BigDecimal("5.51"),
            high = BigDecimal("5.60"),
            low = BigDecimal("5.40"),
            pctChange = BigDecimal("0.50"),
            category = CurrencyCategory.FIAT,
            updatedAtEpochSeconds = 1700000000L,
            isFavorite = false,
        ),
        CurrencyRate(
            pairCode = "EUR-BRL",
            code = "EUR",
            targetCode = "BRL",
            name = "Euro",
            bid = BigDecimal("6.00"),
            ask = BigDecimal("6.01"),
            high = BigDecimal("6.10"),
            low = BigDecimal("5.90"),
            pctChange = BigDecimal("0.20"),
            category = CurrencyCategory.FIAT,
            updatedAtEpochSeconds = 1700000000L,
            isFavorite = false,
        ),
    )

    /**
     * Garante cálculo automático inicial, suporte a vírgula e troca de moedas com swap.
     *
     * @return Sem retorno (validação por asserções).
     */
    @Test
    fun `converter calculates with comma decimal and swaps currencies`() = runTest {
        val repository = FakeConverterRatesRepository().apply {
            ratesFlow.value = cachedRates
        }
        val viewModel = ConverterViewModel(repository)

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertTrue(initialState.hasCachedRates)
            assertEquals(BigDecimal("550.0000"), initialState.conversionResult?.convertedAmount)

            viewModel.onEvent(ConverterEvent.AmountChanged("10,00"))
            val commaUpdated = awaitItem()
            assertEquals("10,00", commaUpdated.amountInput)
            assertEquals(BigDecimal("55.0000"), commaUpdated.conversionResult?.convertedAmount)

            viewModel.onEvent(ConverterEvent.SwapCurrencies)
            val swapped = awaitItem()
            assertEquals("BRL", swapped.fromCode)
            assertEquals("USD", swapped.toCode)

            cancelAndIgnoreRemainingEvents()
        }
    }

    /**
     * Garante que sem cotações em cache o conversor sinaliza ausência de dados sem erro.
     *
     * @return Sem retorno (validação por asserções).
     */
    @Test
    fun `empty cache disables conversion result cleanly`() = runTest {
        val repository = FakeConverterRatesRepository()
        val viewModel = ConverterViewModel(repository)

        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.hasCachedRates)
            assertNull(state.conversionResult)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
