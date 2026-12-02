/**
 * Módulo `:core:database` — Constantes de esquema do banco de dados local Room.
 *
 * Centraliza nome do arquivo SQLite, versão do esquema, nomes das tabelas
 * e identificadores das colunas para evitar duplicação entre entidades e queries.
 *
 * Conteúdo:
 * - [DatabaseConstants]: constantes estruturais do Room.
 */
package dev.cambiopulse.core.database

/**
 * Constantes de definição de tabelas, colunas e versão do banco `CambioPulseDatabase`.
 */
object DatabaseConstants {
    const val DATABASE_NAME: String = "cambio_pulse.db"
    const val DATABASE_VERSION: Int = 1

    const val TABLE_RATES: String = "rates"
    const val TABLE_FAVORITE_PAIRS: String = "favorite_pairs"
    const val TABLE_HISTORY_POINTS: String = "history_points"

    const val COL_PAIR_CODE: String = "pair_code"
    const val COL_CODE: String = "code"
    const val COL_TARGET_CODE: String = "target_code"
    const val COL_NAME: String = "name"
    const val COL_BID: String = "bid"
    const val COL_ASK: String = "ask"
    const val COL_HIGH: String = "high"
    const val COL_LOW: String = "low"
    const val COL_PCT_CHANGE: String = "pct_change"
    const val COL_UPDATED_AT_EPOCH_SECONDS: String = "updated_at_epoch_seconds"
    const val COL_SYNCED_AT_EPOCH_MILLIS: String = "synced_at_epoch_millis"
    const val COL_PERIOD_DAYS: String = "period_days"
    const val COL_TIMESTAMP_EPOCH_SECONDS: String = "timestamp_epoch_seconds"
    const val COL_IS_FAVORITE: String = "is_favorite"
}
