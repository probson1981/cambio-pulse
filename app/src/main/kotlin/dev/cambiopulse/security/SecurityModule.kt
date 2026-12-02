/**
 * Módulo `:app` — Módulo Hilt para vinculação do inspetor de segurança de plataforma.
 *
 * Conecta o contrato puro [SecurityEnvironmentProvider] à implementação Android
 * [AndroidSecurityEnvironmentProvider].
 *
 * Conteúdo:
 * - [SecurityModule.bindSecurityEnvironmentProvider]: binding singleton para as features.
 */
package dev.cambiopulse.security

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.cambiopulse.core.model.SecurityEnvironmentProvider
import javax.inject.Singleton

/**
 * Módulo Dagger Hilt que registra os provedores de segurança específicos do Android.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class SecurityModule {

    /**
     * Vincula [AndroidSecurityEnvironmentProvider] ao contrato [SecurityEnvironmentProvider].
     *
     * @param implementation Implementação Android injetada pelo Hilt.
     * @return Contrato [SecurityEnvironmentProvider] consumido pela camada de apresentação.
     */
    @Binds
    @Singleton
    abstract fun bindSecurityEnvironmentProvider(
        implementation: AndroidSecurityEnvironmentProvider,
    ): SecurityEnvironmentProvider
}
