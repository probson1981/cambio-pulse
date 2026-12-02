/**
 * Módulo `:core:model` — Validadores de segurança e sanitização de entradas de moedas.
 *
 * Previne ataques de *Path Injection* em rotas REST e *Cache Poisoning* durante a
 * persistência de nomes e códigos recebidos de fontes externas.
 *
 * Conteúdo:
 * - [CurrencySecurityConstants]: padrões regex e limites seguros de texto.
 * - [PairCodeValidator]: rotinas puras de validação de códigos e higienização de nomes.
 */
package dev.cambiopulse.core.model

/**
 * Constantes de validação e limites de sanitização aplicados a códigos e nomes de moedas.
 */
object CurrencySecurityConstants {
    const val MAX_CURRENCY_NAME_LENGTH: Int = 60
    const val PAIR_CODE_PATTERN: String = "^[A-Z]{2,6}-[A-Z]{2,6}$"
    const val CURRENCY_CODE_PATTERN: String = "^[A-Z]{2,6}$"
    const val NAME_DELIMITER: String = "/"
}

/**
 * Validador stateless para códigos de moedas, pares REST e nomes exibidos na interface.
 */
object PairCodeValidator {

    private val pairCodeRegex: Regex = Regex(CurrencySecurityConstants.PAIR_CODE_PATTERN)
    private val currencyCodeRegex: Regex = Regex(CurrencySecurityConstants.CURRENCY_CODE_PATTERN)

    /**
     * Valida se o código do par segue estritamente o formato `AAA-BBB` em letras maiúsculas,
     * bloqueando tentativas de manipulação de caminho de URL (Path Injection / SSRF).
     *
     * @param pairCode Código do par informado (ex.: `"USD-BRL"`).
     * @return `true` se o par for seguro e válido; `false` caso contrário.
     */
    fun isValidPairCode(pairCode: String): Boolean =
        pairCodeRegex.matches(pairCode)

    /**
     * Valida se o código individual da moeda contém apenas letras maiúsculas dentro do tamanho esperado.
     *
     * @param code Sigla da moeda (ex.: `"USD"`, `"BTC"`).
     * @return `true` se a sigla respeitar o padrão seguro; `false` caso contrário.
     */
    fun isValidCurrencyCode(code: String): Boolean =
        currencyCodeRegex.matches(code)

    /**
     * Sanitiza o nome descritivo de uma moeda removendo caracteres de controle ISO,
     * isolando a moeda base antes da barra e truncando para o limite máximo permitido.
     *
     * @param rawName Texto bruto recebido da fonte externa.
     * @param fallbackCode Código seguro utilizado caso o nome após higienização fique vazio.
     * @return Nome limpo e seguro para persistência local e exibição na interface.
     */
    fun sanitizeDisplayName(
        rawName: String,
        fallbackCode: String,
    ): String {
        val cleaned = rawName
            .substringBefore(CurrencySecurityConstants.NAME_DELIMITER)
            .filterNot { character -> character.isISOControl() }
            .trim()
            .take(CurrencySecurityConstants.MAX_CURRENCY_NAME_LENGTH)

        return cleaned.ifEmpty { fallbackCode }
    }
}
