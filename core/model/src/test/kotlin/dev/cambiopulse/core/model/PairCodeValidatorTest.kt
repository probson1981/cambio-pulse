/**
 * Testes `:core:model` — Suíte unitária de validação de segurança em [PairCodeValidator].
 *
 * Verifica proteção contra Path Injection em pares de moedas, validação estrita de códigos
 * e sanitização de nomes contra caracteres de controle e textos excessivamente longos.
 *
 * Conteúdo:
 * - [PairCodeValidatorTest]: testes JVM puros de segurança de entradas.
 */
package dev.cambiopulse.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Testes unitários para as rotinas defensivas de [PairCodeValidator].
 */
class PairCodeValidatorTest {

    /**
     * Garante aceitação de pares de moedas válidos no formato padrão maiúsculo.
     *
     * @return Sem retorno (validação por asserções).
     */
    @Test
    fun `isValidPairCode accepts standard uppercase currency pairs`() {
        assertTrue(PairCodeValidator.isValidPairCode("USD-BRL"))
        assertTrue(PairCodeValidator.isValidPairCode("BTC-BRL"))
        assertTrue(PairCodeValidator.isValidPairCode("USDT-BRL"))
    }

    /**
     * Garante rejeição de tentativas de Path Injection, query strings e formatos inválidos.
     *
     * @return Sem retorno (validação por asserções).
     */
    @Test
    fun `isValidPairCode rejects path injection and malformed values`() {
        assertFalse(PairCodeValidator.isValidPairCode("../etc/passwd"))
        assertFalse(PairCodeValidator.isValidPairCode("USD-BRL/extra"))
        assertFalse(PairCodeValidator.isValidPairCode("USD-BRL?token=1"))
        assertFalse(PairCodeValidator.isValidPairCode("usd-brl"))
        assertFalse(PairCodeValidator.isValidPairCode(""))
    }

    /**
     * Garante validação estrita para códigos individuais de moeda.
     *
     * @return Sem retorno (validação por asserções).
     */
    @Test
    fun `isValidCurrencyCode enforces strict uppercase alphabetic bounds`() {
        assertTrue(PairCodeValidator.isValidCurrencyCode("USD"))
        assertTrue(PairCodeValidator.isValidCurrencyCode("ETH"))
        assertFalse(PairCodeValidator.isValidCurrencyCode("usd"))
        assertFalse(PairCodeValidator.isValidCurrencyCode("U1"))
        assertFalse(PairCodeValidator.isValidCurrencyCode("TOOLONGCODE"))
    }

    /**
     * Garante remoção de caracteres de controle, isolamento antes da barra e truncamento seguro.
     *
     * @return Sem retorno (validação por asserções).
     */
    @Test
    fun `sanitizeDisplayName strips control characters and truncates excessive length`() {
        val raw = "Dólar\u0000 Americano\n Teste/Real Brasileiro"
        assertEquals("Dólar Americano Teste", PairCodeValidator.sanitizeDisplayName(raw, "USD"))

        val oversized = "A".repeat(CurrencySecurityConstants.MAX_CURRENCY_NAME_LENGTH + 25)
        val sanitized = PairCodeValidator.sanitizeDisplayName(oversized, "USD")
        assertEquals(CurrencySecurityConstants.MAX_CURRENCY_NAME_LENGTH, sanitized.length)

        assertEquals("USD", PairCodeValidator.sanitizeDisplayName("   \n\t  ", "USD"))
    }
}
