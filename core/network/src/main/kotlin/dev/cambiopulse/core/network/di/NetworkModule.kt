/**
 * Módulo `:core:network` — Módulo Hilt para injeção da pilha HTTP.
 *
 * Configura serialização JSON tolerante a chaves extras, cliente OkHttp com
 * timeouts explícitos, cabeçalho User-Agent e log restrito a builds de debug.
 *
 * Conteúdo:
 * - [NetworkModule.provideJson]: provê instância configurada de [Json].
 * - [NetworkModule.provideOkHttpClient]: provê [OkHttpClient] com timeouts e interceptors.
 * - [NetworkModule.provideRetrofit]: provê instância [Retrofit] apontando para a AwesomeAPI.
 * - [NetworkModule.provideAwesomeApiService]: provê implementação de [AwesomeApiService].
 */
package dev.cambiopulse.core.network.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.cambiopulse.core.network.AwesomeApiService
import dev.cambiopulse.core.network.BuildConfig
import dev.cambiopulse.core.network.MaxResponseSizeInterceptor
import dev.cambiopulse.core.network.NetworkConstants
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * Módulo Dagger Hilt responsável por fornecer as dependências de rede em escopo singleton.
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    /**
     * Fornece o parser [Json] configurado para ignorar campos desconhecidos da API.
     *
     * @return Instância singleton de [Json].
     */
    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    /**
     * Fornece o cliente [OkHttpClient] com timeouts explícitos, cabeçalho User-Agent
     * e logging HTTP habilitado somente quando `BuildConfig.DEBUG` é verdadeiro.
     *
     * @return Instância configurada de [OkHttpClient].
     */
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .connectTimeout(NetworkConstants.CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(NetworkConstants.READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(NetworkConstants.WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .callTimeout(NetworkConstants.CALL_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .addInterceptor(MaxResponseSizeInterceptor())
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header(NetworkConstants.USER_AGENT_HEADER, NetworkConstants.USER_AGENT_VALUE)
                    .build()
                chain.proceed(request)
            }

        if (BuildConfig.DEBUG) {
            val loggingInterceptor = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
            builder.addInterceptor(loggingInterceptor)
        }

        return builder.build()
    }

    /**
     * Fornece a instância [Retrofit] integrada ao conversor oficial `kotlinx.serialization`.
     *
     * @param okHttpClient Cliente HTTP configurado pelo Hilt.
     * @param json Parser JSON configurado para desserialização segura.
     * @return Instância [Retrofit] pronta para gerar serviços REST.
     */
    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        json: Json,
    ): Retrofit {
        val contentType = NetworkConstants.JSON_MEDIA_TYPE.toMediaType()
        return Retrofit.Builder()
            .baseUrl(NetworkConstants.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    /**
     * Cria a implementação concreta do serviço [AwesomeApiService] via Retrofit.
     *
     * @param retrofit Instância Retrofit previamente configurada.
     * @return Contrato [AwesomeApiService] pronto para consumo nos repositórios.
     */
    @Provides
    @Singleton
    fun provideAwesomeApiService(retrofit: Retrofit): AwesomeApiService =
        retrofit.create(AwesomeApiService::class.java)
}
