/**
 * Testes unitários do módulo `:core:model` para o motor [CurrencyConverter].
 *
 * Valida conversões diretas, inversas, cruzadas, casos de borda e proteção contra entradas inválidas.
 *
 * Conteúdo:
 * - [CurrencyConverterTest]: suíte JUnit executada na JVM sem dependências Android.
 */
package dev.cambiopulse.core.model

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Suíte de testes unitários para validação matemática do [CurrencyConverter].
 */
class CurrencyConverterTest {

    private val sampleRatesInBrl: Map<String, BigDecimal> = mapOf(
        "USD" to BigDecimal("5.50"),
        "EUR" to BigDecimal("6.00"),
        "BTC" to BigDecimal("550000.00"),
    )

    /**
     * Garante que a conversão direta de Dólar para Real multiplica pela taxa com escala correta.
     *
     * @return Sem retorno (validação por asserções).
     */
    @Test
    fun `convert USD to BRL calculates expected amount`() {
        val result = CurrencyConverter.convert(
            amount = BigDecimal("100"),
            fromCode = "USD",
            toCode = "BRL",
            ratesInBrl = sampleRatesInBrl,
        )

        assertEquals(BigDecimal("550.0000"), result?.convertedAmount)
        assertEquals(BigDecimal("5.50000000"), result?.unitRate)
    }

    /**
     * Garante que a conversão de Real para moeda estrangeira divide corretamente pela cotação.
     *
     * @return Sem retorno (validação por asserções).
     */
    @Test
    fun `convert BRL to USD divides accurately`() {
        val result = CurrencyConverter.convert(
            amount = BigDecimal("11.00"),
            fromCode = "BRL",
            toCode = "USD",
            ratesInBrl = sampleRatesInBrl,
        )

        assertEquals(BigDecimal("2.0000"), result?.convertedAmount)
    }

    /**
     * Garante que a conversão cruzada entre duas moedas estrangeiras usa BRL como ponte.
     *
     * @return Sem retorno (validação por asserções).
     */
    @Test
    fun `convert USD to EUR uses BRL as bridge currency`() {
        val result = CurrencyConverter.convert(
            amount = BigDecimal("60"),
            fromCode = "USD",
            toCode = "EUR",
            ratesInBrl = sampleRatesInBrl,
        )

        // 60 USD * 5.50 = 330 BRL / 6.00 = 55.0000 EUR
        assertEquals(BigDecimal("55.0000"), result?.convertedAmount)
    }

    /**
     * Garante que converter uma moeda para ela mesma mantém o valor e taxa unitária igual a 1.
     *
     * @return Sem retorno (validação por asserções).
     */
    @Test
    fun `convert same currency returns unit rate one`() {
        val result = CurrencyConverter.convert(
            amount = BigDecimal("42.50"),
            fromCode = "usd",
            toCode = "USD",
            ratesInBrl = sampleRatesInBrl,
        )

        assertEquals(BigDecimal("42.5000"), result?.convertedAmount)
        assertEquals(BigDecimal("1.00000000"), result?.unitRate)
    }

    /**
     * Garante suporte a conversão envolvendo criptomoeda de valor elevado.
     *
     * @return Sem retorno (validação por asserções).
     */
    @Test
    fun `convert BTC to BRL preserves precision`() {
        val result = CurrencyConverter.convert(
            amount = BigDecimal("0.01"),
            fromCode = "BTC",
            toCode = "BRL",
            ratesInBrl = sampleRatesInBrl,
        )

        assertEquals(BigDecimal("5500.0000"), result?.convertedAmount)
    }

    /**
     * Garante que quantia zero retorna zero sem falhar.
     *
     * @return Sem retorno (validação por asserções).
     */
    @Test
    fun `convert zero amount returns zero`() {
        val result = CurrencyConverter.convert(
            amount = BigDecimal.ZERO,
            fromCode = "USD",
            toCode = "BRL",
            ratesInBrl = sampleRatesInBrl,
        )

        assertEquals(BigDecimal("0.0000"), result?.convertedAmount)
    }

    /**
     * Garante rejeição de valores negativos retornando nulo.
     *
     * @return Sem retorno (validação por asserções).
     */
    @Test
    fun `convert negative amount returns null`() {
        val result = CurrencyConverter.convert(
            amount = BigDecimal("-10"),
            fromCode = "USD",
            toCode = "BRL",
            ratesInBrl = sampleRatesInBrl,
        )

        assertNull(result)
    }

    /**
     * Garante retorno nulo quando alguma moeda não existe no mapa de cotações.
     *
     * @return Sem retorno (validação por asserções).
     */
    @Test
    fun `convert unknown currency returns null`() {
        val result = CurrencyConverter.convert(
            amount = BigDecimal("10"),
            fromCode = "JPY",
            toCode = "BRL",
            ratesInBrl = sampleRatesInBrl,
        )

        assertNull(result)
    }

    /**
     * Garante retorno nulo quando a cotação armazenada é inválida (zero).
     *
     * @return Sem retorno (validação por asserções).
     */
    @Test
    fun `convert with zero rate in map returns null`() {
        val invalidRates = mapOf("USD" to BigDecimal.ZERO)
        val result = CurrencyConverter.convert(
            amount = BigDecimal("10"),
            fromCode = "USD",
            toCode = "BRL",
            ratesInBrl = invalidRates,
        )

        assertNull(result)
    }
}
