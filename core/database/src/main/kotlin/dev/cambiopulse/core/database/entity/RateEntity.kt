/**
 * Módulo `:core:database` — Entidade Room para armazenamento em cache das cotações.
 *
 * Persiste os valores textuais originais de cada cotação para reconstrução segura
 * em `BigDecimal` na camada de dados.
 *
 * Conteúdo:
 * - [RateEntity]: tabela `rates` no banco local.
 */
package dev.cambiopulse.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import dev.cambiopulse.core.database.DatabaseConstants

/**
 * Registro persistido de uma cotação de moeda no banco local (Single Source of Truth).
 *
 * @property pairCode Chave primária do par de moedas (ex.: `"USD-BRL"`).
 * @property code Código da moeda base (ex.: `"USD"`).
 * @property targetCode Código da moeda de destino (ex.: `"BRL"`).
 * @property name Nome descritivo da cotação.
 * @property bid Valor de compra armazenado em texto exato.
 * @property ask Valor de venda armazenado em texto exato.
 * @property high Máxima do dia armazenada em texto exato.
 * @property low Mínima do dia armazenada em texto exato.
 * @property pctChange Variação percentual do dia em texto exato.
 * @property updatedAtEpochSeconds Timestamp Unix de atualização da cotação na origem.
 * @property syncedAtEpochMillis Instante local em milissegundos da última sincronização.
 */
@Entity(tableName = DatabaseConstants.TABLE_RATES)
data class RateEntity(
    @PrimaryKey
    @ColumnInfo(name = DatabaseConstants.COL_PAIR_CODE)
    val pairCode: String,
    @ColumnInfo(name = DatabaseConstants.COL_CODE)
    val code: String,
    @ColumnInfo(name = DatabaseConstants.COL_TARGET_CODE)
    val targetCode: String,
    @ColumnInfo(name = DatabaseConstants.COL_NAME)
    val name: String,
    @ColumnInfo(name = DatabaseConstants.COL_BID)
    val bid: String,
    @ColumnInfo(name = DatabaseConstants.COL_ASK)
    val ask: String,
    @ColumnInfo(name = DatabaseConstants.COL_HIGH)
    val high: String,
    @ColumnInfo(name = DatabaseConstants.COL_LOW)
    val low: String,
    @ColumnInfo(name = DatabaseConstants.COL_PCT_CHANGE)
    val pctChange: String,
    @ColumnInfo(name = DatabaseConstants.COL_UPDATED_AT_EPOCH_SECONDS)
    val updatedAtEpochSeconds: Long,
    @ColumnInfo(name = DatabaseConstants.COL_SYNCED_AT_EPOCH_MILLIS)
    val syncedAtEpochMillis: Long,
)
