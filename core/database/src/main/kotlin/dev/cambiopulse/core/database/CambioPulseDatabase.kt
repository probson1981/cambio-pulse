/**
 * Módulo `:core:database` — Definição principal do banco de dados Room.
 *
 * Registra as entidades persistidas localmente e expõe os DAOs do módulo.
 *
 * Conteúdo:
 * - [CambioPulseDatabase]: classe abstrata `RoomDatabase` do aplicativo.
 */
package dev.cambiopulse.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import dev.cambiopulse.core.database.dao.RateDao
import dev.cambiopulse.core.database.entity.FavoritePairEntity
import dev.cambiopulse.core.database.entity.HistoryPointEntity
import dev.cambiopulse.core.database.entity.RateEntity

/**
 * Banco de dados SQLite gerenciado pelo Room contendo cotações, favoritos e histórico.
 */
@Database(
    entities = [
        RateEntity::class,
        FavoritePairEntity::class,
        HistoryPointEntity::class,
    ],
    version = DatabaseConstants.DATABASE_VERSION,
    exportSchema = false,
)
abstract class CambioPulseDatabase : RoomDatabase() {

    /**
     * Fornece a instância gerada do DAO de cotações e histórico.
     *
     * @return Instância concreta de [RateDao].
     */
    abstract fun rateDao(): RateDao
}
