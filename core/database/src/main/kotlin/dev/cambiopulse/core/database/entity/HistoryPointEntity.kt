/**
 * Módulo `:core:database` — Entidade Room para pontos da série histórica diária.
 *
 * Indexada por chave composta (`pair_code`, `period_days`, `timestamp_epoch_seconds`)
 * para armazenar separadamente cada janela de dias consultada offline.
 *
 * Conteúdo:
 * - [HistoryPointEntity]: tabela `history_points`.
 */
package dev.cambiopulse.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import dev.cambiopulse.core.database.DatabaseConstants

/**
 * Registro de um ponto histórico em cache local para exibição offline de gráficos.
 *
 * @property pairCode Par de moedas associado ao histórico (ex.: `"USD-BRL"`).
 * @property periodDays Janela de dias da consulta (7, 15 ou 30).
 * @property timestampEpochSeconds Momento em segundos Unix do ponto diário.
 * @property bid Valor de fechamento/compra em formato textual exato.
 * @property high Valor máximo no dia em formato textual exato.
 * @property low Valor mínimo no dia em formato textual exato.
 * @property pctChange Variação percentual no dia em formato textual exato.
 */
@Entity(
    tableName = DatabaseConstants.TABLE_HISTORY_POINTS,
    primaryKeys = [
        DatabaseConstants.COL_PAIR_CODE,
        DatabaseConstants.COL_PERIOD_DAYS,
        DatabaseConstants.COL_TIMESTAMP_EPOCH_SECONDS,
    ],
)
data class HistoryPointEntity(
    @ColumnInfo(name = DatabaseConstants.COL_PAIR_CODE)
    val pairCode: String,
    @ColumnInfo(name = DatabaseConstants.COL_PERIOD_DAYS)
    val periodDays: Int,
    @ColumnInfo(name = DatabaseConstants.COL_TIMESTAMP_EPOCH_SECONDS)
    val timestampEpochSeconds: Long,
    @ColumnInfo(name = DatabaseConstants.COL_BID)
    val bid: String,
    @ColumnInfo(name = DatabaseConstants.COL_HIGH)
    val high: String,
    @ColumnInfo(name = DatabaseConstants.COL_LOW)
    val low: String,
    @ColumnInfo(name = DatabaseConstants.COL_PCT_CHANGE)
    val pctChange: String,
)
