/**
 * Módulo `:feature:converter` — Contrato UDF do conversor de moedas 100% offline.
 *
 * Define constantes de inicialização, opções selecionáveis de moedas, estado imutável
 * da interface e eventos de entrada/troca de moedas.
 *
 * Conteúdo:
 * - [ConverterConstants]: padrões iniciais e limites de entrada da tela.
 * - [CurrencyOption]: par código e nome exibido nos seletores de moeda.
 * - [ConverterUiState]: estado único e imutável consumido pela tela.
 * - [ConverterEvent]: eventos disparados pela interface ao [ConverterViewModel].
 */
package dev.cambiopulse.feature.converter

import dev.cambiopulse.core.model.ConversionResult

/**
 * Constantes operacionais e visuais do módulo conversor offline.
 */
object ConverterConstants {
    const val DEFAULT_FROM_CODE: String = "USD"
    const val DEFAULT_TO_CODE: String = "BRL"
    const val DEFAULT_INPUT_AMOUNT: String = "100"
    const val MAX_INPUT_LENGTH: Int = 15
    const val FLOW_STOP_TIMEOUT_MILLIS: Long = 5_000L
    const val SWAP_ROTATION_DEGREES: Float = 180f
    const val INITIAL_ROTATION_DEGREES: Float = 0f
}

/**
 * Opção selecionável nos menus suspensos de moeda origem e destino.
 *
 * @property code Código da moeda (ex.: `"USD"`, `"BRL"`).
 * @property name Nome amigável da moeda em Português.
 */
data class CurrencyOption(
    val code: String,
    val name: String,
)

/**
 * Estado imutável que representa todos os controles e resultados do conversor offline.
 *
 * @property amountInput Texto digitado no campo de quantia.
 * @property fromCode Código da moeda de origem selecionada.
 * @property toCode Código da moeda de destino selecionada.
 * @property availableCurrencies Lista de moedas disponíveis (BRL + cotações cacheadas).
 * @property conversionResult Resultado calculado com [java.math.BigDecimal] ou `null`.
 * @property hasCachedRates Verdadeiro quando há ao menos uma cotação salva no Room.
 */
data class ConverterUiState(
    val amountInput: String = ConverterConstants.DEFAULT_INPUT_AMOUNT,
    val fromCode: String = ConverterConstants.DEFAULT_FROM_CODE,
    val toCode: String = ConverterConstants.DEFAULT_TO_CODE,
    val availableCurrencies: List<CurrencyOption> = emptyList(),
    val conversionResult: ConversionResult? = null,
    val hasCachedRates: Boolean = false,
)

/**
 * Eventos discretos enviados da tela do conversor para o [ConverterViewModel].
 */
sealed interface ConverterEvent {
    /** Atualiza o texto da quantia digitada pelo usuário. */
    data class AmountChanged(val rawInput: String) : ConverterEvent

    /** Altera a moeda de origem selecionada. */
    data class FromCurrencySelected(val code: String) : ConverterEvent

    /** Altera a moeda de destino selecionada. */
    data class ToCurrencySelected(val code: String) : ConverterEvent

    /** Inverte as moedas de origem e destino mantendo o valor digitado. */
    data object SwapCurrencies : ConverterEvent
}
