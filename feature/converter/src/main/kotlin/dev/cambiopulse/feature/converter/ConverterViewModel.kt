/**
 * Módulo `:feature:converter` — ViewModel do conversor monetário offline.
 *
 * Observa exclusivamente o cache local Room via [RatesRepository] para converter
 * valores em tempo real usando [CurrencyConverter] mesmo sem acesso à internet.
 *
 * Conteúdo:
 * - [ConverterViewModel]: gerenciador UDF das seleções de moedas e cálculo em [BigDecimal].
 */
package dev.cambiopulse.feature.converter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.cambiopulse.core.data.repository.RatesRepository
import dev.cambiopulse.core.model.CurrencyConstants
import dev.cambiopulse.core.model.CurrencyConverter
import dev.cambiopulse.core.model.CurrencyRate
import java.math.BigDecimal
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

private const val DECIMAL_SEPARATOR_COMMA: Char = ','
private const val DECIMAL_SEPARATOR_DOT: Char = '.'

/**
 * ViewModel responsável pelo estado e cálculo reativo do conversor offline.
 *
 * @property ratesRepository Repositório Offline-First de onde vêm as cotações salvas.
 */
@HiltViewModel
class ConverterViewModel @Inject constructor(
    ratesRepository: RatesRepository,
) : ViewModel() {

    private val amountInputFlow = MutableStateFlow(ConverterConstants.DEFAULT_INPUT_AMOUNT)
    private val selectedPairFlow = MutableStateFlow(
        ConverterConstants.DEFAULT_FROM_CODE to ConverterConstants.DEFAULT_TO_CODE,
    )

    /**
     * Fluxo de estado observado pela interface do conversor.
     */
    val uiState: StateFlow<ConverterUiState> = combine(
        ratesRepository.observeRates(),
        amountInputFlow,
        selectedPairFlow,
    ) { rates, amountInput, (fromCode, toCode) ->
        val options = buildCurrencyOptions(rates)
        val ratesInBrl = rates.associate { it.code to it.bid }
        val parsedAmount = parseInputAmount(amountInput)
        val result = if (parsedAmount != null && ratesInBrl.isNotEmpty()) {
            CurrencyConverter.convert(
                amount = parsedAmount,
                fromCode = fromCode,
                toCode = toCode,
                ratesInBrl = ratesInBrl,
            )
        } else {
            null
        }

        ConverterUiState(
            amountInput = amountInput,
            fromCode = fromCode,
            toCode = toCode,
            availableCurrencies = options,
            conversionResult = result,
            hasCachedRates = rates.isNotEmpty(),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(ConverterConstants.FLOW_STOP_TIMEOUT_MILLIS),
        initialValue = ConverterUiState(),
    )

    /**
     * Processa as interações do usuário na tela do conversor.
     *
     * @param event Evento disparado pelo formulário ou botão de inversão.
     * @return Sem retorno.
     */
    fun onEvent(event: ConverterEvent) {
        when (event) {
            is ConverterEvent.AmountChanged -> {
                amountInputFlow.value = sanitizeNumericInput(event.rawInput)
            }
            is ConverterEvent.FromCurrencySelected -> {
                selectedPairFlow.update { (_, currentTo) -> event.code to currentTo }
            }
            is ConverterEvent.ToCurrencySelected -> {
                selectedPairFlow.update { (currentFrom, _) -> currentFrom to event.code }
            }
            ConverterEvent.SwapCurrencies -> {
                selectedPairFlow.update { (currentFrom, currentTo) -> currentTo to currentFrom }
            }
        }
    }

    /**
     * Monta a lista de opções iniciando pelo Real Brasileiro seguida das moedas em cache.
     *
     * @param rates Lista de cotações carregadas do Room.
     * @return Lista ordenada de [CurrencyOption] sem códigos duplicados.
     */
    private fun buildCurrencyOptions(rates: List<CurrencyRate>): List<CurrencyOption> {
        val brlOption = CurrencyOption(
            code = CurrencyConstants.BASE_CURRENCY_CODE,
            name = CurrencyConstants.BASE_CURRENCY_NAME,
        )
        val cachedOptions = rates
            .distinctBy { it.code }
            .map { CurrencyOption(code = it.code, name = it.name) }
            .sortedBy { it.code }
        return listOf(brlOption) + cachedOptions
    }

    /**
     * Higieniza a entrada de texto permitindo apenas dígitos e no máximo um separador decimal.
     *
     * @param rawInput Texto bruto digitado no campo numérico.
     * @return Texto sanitizado e limitado a [ConverterConstants.MAX_INPUT_LENGTH] caracteres.
     */
    private fun sanitizeNumericInput(rawInput: String): String {
        val builder = StringBuilder()
        var hasDecimalSeparator = false

        for (character in rawInput) {
            when {
                character.isDigit() -> builder.append(character)
                (character == DECIMAL_SEPARATOR_COMMA || character == DECIMAL_SEPARATOR_DOT) &&
                    !hasDecimalSeparator -> {
                    hasDecimalSeparator = true
                    builder.append(character)
                }
            }
        }
        return builder.toString().take(ConverterConstants.MAX_INPUT_LENGTH)
    }

    /**
     * Converte o texto sanitizado para [BigDecimal], normalizando vírgula para ponto decimal.
     *
     * @param input Texto atual do campo de quantia.
     * @return Instância válida de [BigDecimal] ou `null` se vazio ou inválido.
     */
    private fun parseInputAmount(input: String): BigDecimal? {
        val normalized = input
            .trim()
            .replace(DECIMAL_SEPARATOR_COMMA, DECIMAL_SEPARATOR_DOT)
        return normalized.toBigDecimalOrNull()
    }
}
