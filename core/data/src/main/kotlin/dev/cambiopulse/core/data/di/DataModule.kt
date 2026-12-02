/**
 * Módulo `:core:data` — Módulo Hilt para vinculação das abstrações de dados.
 *
 * Liga a interface [RatesRepository] à sua implementação concreta [OfflineFirstRatesRepository].
 *
 * Conteúdo:
 * - [DataModule.bindRatesRepository]: binding singleton para injeção nas features.
 */
package dev.cambiopulse.core.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.cambiopulse.core.data.repository.OfflineFirstRatesRepository
import dev.cambiopulse.core.data.repository.RatesRepository
import javax.inject.Singleton

/**
 * Módulo Dagger Hilt que registra os repositórios da camada de dados.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    /**
     * Vincula a implementação [OfflineFirstRatesRepository] ao contrato [RatesRepository].
     *
     * @param implementation Instância concreta gerenciada pelo Hilt.
     * @return Contrato [RatesRepository] injetável em ViewModels e casos de uso.
     */
    @Binds
    @Singleton
    abstract fun bindRatesRepository(
        implementation: OfflineFirstRatesRepository,
    ): RatesRepository
}
