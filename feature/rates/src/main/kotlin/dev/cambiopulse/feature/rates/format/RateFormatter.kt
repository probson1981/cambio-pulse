/**
 * Módulo `:feature:rates` — Formatadores de valores monetários, percentuais e datas.
 *
 * Centraliza a formatação localizada em Português do Brasil (`pt-BR`) para exibição
 * consistente de moedas fiduciárias, criptomoedas, variações e horários na interface.
 *
 * Conteúdo:
 * - [RateFormatter]: utilitário stateless de formatação para UI.
 */
package dev.cambiopulse.feature.rates.format

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val LOCALE_LANGUAGE_PT: String = "pt"
private const val LOCALE_COUNTRY_BR: String = "BR"
private const val CURRENCY_SYMBOL_BRL: String = "R$ "
private const val SMALL_VALUE_THRESHOLD: Double = 1.0
private const val STANDARD_DECIMALS: Int = 2
private const val SMALL_VALUE_DECIMALS: Int = 4
private const val PERCENT_DECIMALS: Int = 2
private const val POSITIVE_PREFIX: String = "+"
private const val PERCENT_SUFFIX: String = "%"
private const val DATE_TIME_PATTERN: String = "dd/MM HH:mm"
private const val SHORT_DATE_PATTERN: String = "dd/MM"

/**
 * Utilitário responsável por formatar valores numéricos e timestamps para o padrão `pt-BR`.
 */
object RateFormatter {

    private val brazilLocale: Locale = Locale(LOCALE_LANGUAGE_PT, LOCALE_COUNTRY_BR)
    private val dateTimeFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern(DATE_TIME_PATTERN, brazilLocale)
    private val shortDateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern(SHORT_DATE_PATTERN, brazilLocale)

    /**
     * Formata um valor monetário em Reais com precisão adaptada para valores menores que 1.
     *
     * @param value Quantia monetária em [BigDecimal].
     * @return Texto formatado no padrão brasileiro (ex.: `"R$ 5,76"`).
     */
    fun formatBrl(value: BigDecimal): String {
        val decimals = if (value.abs() < BigDecimal.valueOf(SMALL_VALUE_THRESHOLD)) {
            SMALL_VALUE_DECIMALS
        } else {
            STANDARD_DECIMALS
        }
        val formatter = NumberFormat.getNumberInstance(brazilLocale).apply {
            minimumFractionDigits = decimals
            maximumFractionDigits = decimals
        }
        return "$CURRENCY_SYMBOL_BRL${formatter.format(value.setScale(decimals, RoundingMode.HALF_UP))}"
    }

    /**
     * Formata uma variação percentual incluindo sinal positivo explícito quando acima de zero.
     *
     * @param pctChange Valor percentual da variação (ex.: `1.25` ou `-0.80`).
     * @return Texto formatado com sufixo `%` (ex.: `"+1,25%"` ou `"-0,80%"`).
     */
    fun formatPercent(pctChange: BigDecimal): String {
        val formatter = NumberFormat.getNumberInstance(brazilLocale).apply {
            minimumFractionDigits = PERCENT_DECIMALS
            maximumFractionDigits = PERCENT_DECIMALS
        }
        val formattedNumber = formatter.format(
            pctChange.setScale(PERCENT_DECIMALS, RoundingMode.HALF_UP),
        )
        val prefix = if (pctChange > BigDecimal.ZERO) POSITIVE_PREFIX else ""
        return "$prefix$formattedNumber$PERCENT_SUFFIX"
    }

    /**
     * Converte um timestamp Unix em segundos para data e hora no fuso horário local do aparelho.
     *
     * @param epochSeconds Segundos desde a época Unix.
     * @return Texto formatado (`dd/MM HH:mm`) ou traço caso o timestamp seja inválido.
     */
    fun formatDateTime(epochSeconds: Long): String {
        if (epochSeconds <= 0L) {
            return "--"
        }
        val zoned = Instant.ofEpochSecond(epochSeconds).atZone(ZoneId.systemDefault())
        return dateTimeFormatter.format(zoned)
    }

    /**
     * Converte um timestamp Unix em segundos para data curta para rótulos do gráfico.
     *
     * @param epochSeconds Segundos desde a época Unix.
     * @return Texto formatado (`dd/MM`) ou traço caso o timestamp seja inválido.
     */
    fun formatShortDate(epochSeconds: Long): String {
        if (epochSeconds <= 0L) {
            return "--"
        }
        val zoned = Instant.ofEpochSecond(epochSeconds).atZone(ZoneId.systemDefault())
        return shortDateFormatter.format(zoned)
    }
}
