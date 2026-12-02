/**
 * Módulo `:core:network` — Interceptor OkHttp para limitação de tamanho de resposta HTTP.
 *
 * Previne esgotamento de memória (Memory DoS) caso o servidor remoto ou um intermediário
 * devolva payloads excessivamente grandes ou streams infinitos.
 *
 * Conteúdo:
 * - [MaxResponseSizeInterceptor]: valida `Content-Length` e o corpo antes da desserialização.
 */
package dev.cambiopulse.core.network

import java.io.IOException
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Interceptor que bloqueia respostas HTTP cujo corpo exceda [maxResponseBytes].
 *
 * @property maxResponseBytes Limite máximo permitido em bytes por resposta HTTP.
 */
class MaxResponseSizeInterceptor(
    private val maxResponseBytes: Long = NetworkConstants.MAX_RESPONSE_SIZE_BYTES,
) : Interceptor {

    /**
     * Intercepta a resposta HTTP e verifica tanto o cabeçalho `Content-Length` quanto
     * os bytes efetivamente recebidos sem consumir o fluxo destinado ao conversor JSON.
     *
     * @param chain Cadeia de interceptores do OkHttp contendo a requisição atual.
     * @return [Response] validada quando o corpo respeita o limite configurado.
     * @throws IOException Quando o tamanho declarado ou lido ultrapassa [maxResponseBytes].
     */
    override fun intercept(chain: Interceptor.Chain): Response {
        val response = chain.proceed(chain.request())
        val body = response.body ?: return response

        val declaredLength = body.contentLength()
        if (declaredLength > maxResponseBytes) {
            response.close()
            throw IOException("Response content length exceeds security limit of $maxResponseBytes bytes")
        }

        val peekedBytes = response.peekBody(maxResponseBytes + 1L).bytes()
        if (peekedBytes.size.toLong() > maxResponseBytes) {
            response.close()
            throw IOException("Response body exceeds security limit of $maxResponseBytes bytes")
        }

        return response
    }
}
