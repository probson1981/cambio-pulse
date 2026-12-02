/**
 * Módulo `:core:model` — Motor puro de conversão monetária entre moedas.
 *
 * Realiza conversões diretas e cruzadas utilizando o Real Brasileiro (BRL) como
 * moeda-ponte e operando exclusivamente com [BigDecimal] para precisão financeira.
 *
 * Conteúdo:
 * - [CurrencyConverter.convert]: calcula o valor convertido e a taxa unitária.
 * - [CurrencyConverter.resolveRateInBrl]: resolve a cotação em BRL para um código.
 */
package dev.cambiopulse.core.model

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Motor stateless responsável pelas regras matemáticas de conversão entre moedas.
 */
object CurrencyConverter {

    /**
     * Converte uma quantia da moeda de origem para a moeda de destino usando BRL como base.
     *
     * @param amount Quantia monetária de entrada; valores negativos são rejeitados.
     * @param fromCode Código da moeda de origem (ex.: `"USD"`, `"BRL"`, `"BTC"`).
     * @param toCode Código da moeda de destino (ex.: `"EUR"`, `"BRL"`).
     * @param ratesInBrl Mapa contendo a cotação em BRL de cada moeda suportada (chave em código).
     * @return [ConversionResult] com o valor convertido e taxa unitária, ou `null` quando a entrada
     * for negativa ou alguma das moedas não possuir cotação válida positiva.
     */
    fun convert(
        amount: BigDecimal,
        fromCode: String,
        toCode: String,
        ratesInBrl: Map<String, BigDecimal>,
    ): ConversionResult? {
        if (amount < BigDecimal.ZERO) {
            return null
        }

        val normalizedFrom = fromCode.trim().uppercase()
        val normalizedTo = toCode.trim().uppercase()

        val fromRateInBrl = resolveRateInBrl(normalizedFrom, ratesInBrl) ?: return null
        val toRateInBrl = resolveRateInBrl(normalizedTo, ratesInBrl) ?: return null

        val unitRate = if (normalizedFrom == normalizedTo) {
            BigDecimal.ONE.setScale(CurrencyConstants.CONVERSION_DIVISION_SCALE, RoundingMode.HALF_UP)
        } else {
            fromRateInBrl.divide(
                toRateInBrl,
                CurrencyConstants.CONVERSION_DIVISION_SCALE,
                RoundingMode.HALF_UP,
            )
        }

        val convertedAmount = amount
            .multiply(unitRate)
            .setScale(CurrencyConstants.CONVERSION_DISPLAY_SCALE, RoundingMode.HALF_UP)

        return ConversionResult(
            fromCode = normalizedFrom,
            toCode = normalizedTo,
            inputAmount = amount,
            convertedAmount = convertedAmount,
            unitRate = unitRate,
        )
    }

    /**
     * Obtém o valor unitário de uma moeda expresso em Real Brasileiro (BRL).
     *
     * @param currencyCode Código normalizado em maiúsculas da moeda consultada.
     * @param ratesInBrl Mapa de cotações conhecidas em BRL.
     * @return [BigDecimal.ONE] quando a moeda já for BRL, a cotação positiva correspondente ou `null`.
     */
    private fun resolveRateInBrl(
        currencyCode: String,
        ratesInBrl: Map<String, BigDecimal>,
    ): BigDecimal? {
        if (currencyCode == CurrencyConstants.BASE_CURRENCY_CODE) {
            return BigDecimal.ONE
        }
        val rate = ratesInBrl[currencyCode] ?: return null
        return rate.takeIf { it > BigDecimal.ZERO }
    }
}
