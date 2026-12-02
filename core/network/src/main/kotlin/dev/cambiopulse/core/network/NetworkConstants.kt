/**
 * Módulo `:core:network` — Constantes de configuração HTTP e endpoints.
 *
 * Centraliza URL base, pares de moedas consultados por padrão, timeouts de rede
 * e cabeçalhos utilizados pelo cliente OkHttp/Retrofit.
 *
 * Conteúdo:
 * - [NetworkConstants]: objeto com constantes da camada de rede.
 */
package dev.cambiopulse.core.network

/**
 * Constantes operacionais utilizadas pelo cliente HTTP da AwesomeAPI.
 */
object NetworkConstants {
    const val BASE_URL: String = "https://economia.awesomeapi.com.br/"
    const val DEFAULT_CURRENCY_PAIRS: String =
        "USD-BRL,EUR-BRL,GBP-BRL,CAD-BRL,ARS-BRL,BTC-BRL,ETH-BRL"

    const val CONNECT_TIMEOUT_SECONDS: Long = 15L
    const val READ_TIMEOUT_SECONDS: Long = 15L
    const val WRITE_TIMEOUT_SECONDS: Long = 15L
    const val CALL_TIMEOUT_SECONDS: Long = 30L
    const val MAX_RESPONSE_SIZE_BYTES: Long = 1_048_576L

    const val USER_AGENT_HEADER: String = "User-Agent"
    const val USER_AGENT_VALUE: String = "CambioPulse-Android/1.0"
    const val JSON_MEDIA_TYPE: String = "application/json; charset=UTF-8"
}
