/**
 * Módulo `:core:database` — Módulo Hilt para provimento do Room e seus DAOs.
 *
 * Centraliza a criação singleton do banco local dentro do sandbox privado do app.
 *
 * Conteúdo:
 * - [DatabaseModule.provideDatabase]: constrói [CambioPulseDatabase].
 * - [DatabaseModule.provideRateDao]: expõe [RateDao].
 */
package dev.cambiopulse.core.database.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.cambiopulse.core.database.CambioPulseDatabase
import dev.cambiopulse.core.database.DatabaseConstants
import dev.cambiopulse.core.database.dao.RateDao
import javax.inject.Singleton

/**
 * Módulo Dagger Hilt responsável por injetar o banco Room e o DAO em escopo singleton.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    /**
     * Cria a instância singleton do banco local Room dentro do armazenamento privado do aplicativo.
     *
     * @param context Contexto da aplicação injetado pelo Hilt.
     * @return Instância inicializada de [CambioPulseDatabase].
     */
    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): CambioPulseDatabase = Room.databaseBuilder(
        context,
        CambioPulseDatabase::class.java,
        DatabaseConstants.DATABASE_NAME,
    ).build()

    /**
     * Fornece o DAO [RateDao] a partir do banco [CambioPulseDatabase].
     *
     * @param database Instância singleton do banco de dados local.
     * @return Implementação concreta de [RateDao].
     */
    @Provides
    @Singleton
    fun provideRateDao(database: CambioPulseDatabase): RateDao = database.rateDao()
}
