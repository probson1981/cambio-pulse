/**
 * Testes `:core:network` — Suíte unitária de [MaxResponseSizeInterceptor].
 *
 * Garante proteção contra respostas HTTP acima do limite máximo permitido,
 * tanto quando o cabeçalho `Content-Length` é informado quanto em payloads chunked.
 *
 * Conteúdo:
 * - [MaxResponseSizeInterceptorTest]: testes com cadeia OkHttp simulada em memória.
 */
package dev.cambiopulse.core.network

import java.io.IOException
import java.util.concurrent.TimeUnit
import okhttp3.Call
import okhttp3.Connection
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import okio.BufferedSource
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Testes unitários validando os limites de tamanho de payload no [MaxResponseSizeInterceptor].
 */
class MaxResponseSizeInterceptorTest {

    private companion object {
        const val TEST_MAX_BYTES: Long = 16L
        const val HTTP_OK: Int = 200
        const val DEFAULT_TIMEOUT_MS: Int = 10_000
    }

    /**
     * Garante que respostas dentro do limite permitido passam intactas pelo interceptor.
     *
     * @return Sem retorno (validação por asserções).
     */
    @Test
    fun `intercept allows response within maximum byte limit`() {
        val interceptor = MaxResponseSizeInterceptor(maxResponseBytes = TEST_MAX_BYTES)
        val request = Request.Builder().url("https://economia.awesomeapi.com.br/json/last/USD-BRL").build()
        val body = "{\"ok\":true}".toResponseBody("application/json".toMediaType())
        val chain = FakeInterceptorChain(request = request, responseBody = body)

        val response = interceptor.intercept(chain)

        assertEquals(HTTP_OK, response.code)
        assertEquals("{\"ok\":true}", response.body?.string())
    }

    /**
     * Garante bloqueio imediato quando o cabeçalho Content-Length excede o limite.
     *
     * @return Sem retorno (validação por exceção esperada [IOException]).
     */
    @Test(expected = IOException::class)
    fun `intercept throws IOException when content length exceeds limit`() {
        val interceptor = MaxResponseSizeInterceptor(maxResponseBytes = TEST_MAX_BYTES)
        val request = Request.Builder().url("https://economia.awesomeapi.com.br/json/last/USD-BRL").build()
        val oversizedBody = "0123456789ABCDEFG".toResponseBody("application/json".toMediaType())
        val chain = FakeInterceptorChain(request = request, responseBody = oversizedBody)

        interceptor.intercept(chain)
    }

    /**
     * Garante bloqueio mesmo quando o servidor omite Content-Length (resposta chunked).
     *
     * @return Sem retorno (validação por exceção esperada [IOException]).
     */
    @Test(expected = IOException::class)
    fun `intercept throws IOException when unknown length stream exceeds limit`() {
        val interceptor = MaxResponseSizeInterceptor(maxResponseBytes = TEST_MAX_BYTES)
        val request = Request.Builder().url("https://economia.awesomeapi.com.br/json/last/USD-BRL").build()
        val unknownLengthBody = object : ResponseBody() {
            private val payload = "0123456789ABCDEFGH".encodeToByteArray()

            override fun contentType() = "application/json".toMediaType()
            override fun contentLength(): Long = -1L
            override fun source(): BufferedSource = Buffer().write(payload)
        }
        val chain = FakeInterceptorChain(request = request, responseBody = unknownLengthBody)

        interceptor.intercept(chain)
    }

    /**
     * Implementação mínima de [Interceptor.Chain] para testar o interceptor sem rede real.
     *
     * @property request Requisição HTTP simulada.
     * @property responseBody Corpo da resposta simulada devolvida em [proceed].
     */
    private class FakeInterceptorChain(
        private val request: Request,
        private val responseBody: ResponseBody,
    ) : Interceptor.Chain {

        private val client = OkHttpClient()

        override fun request(): Request = request

        override fun proceed(request: Request): Response = Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(HTTP_OK)
            .message("OK")
            .body(responseBody)
            .build()

        override fun connection(): Connection? = null
        override fun call(): Call = client.newCall(request)
        override fun connectTimeoutMillis(): Int = DEFAULT_TIMEOUT_MS
        override fun withConnectTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this
        override fun readTimeoutMillis(): Int = DEFAULT_TIMEOUT_MS
        override fun withReadTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this
        override fun writeTimeoutMillis(): Int = DEFAULT_TIMEOUT_MS
        override fun withWriteTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this
    }
}
