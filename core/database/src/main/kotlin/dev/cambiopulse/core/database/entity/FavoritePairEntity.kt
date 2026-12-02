/**
 * Módulo `:core:database` — Entidade Room dedicada aos pares favoritos do usuário.
 *
 * Mantida em tabela isolada para impedir que sincronizações da API sobrescrevam
 * as preferências locais de favoritos durante operações de upsert em `rates`.
 *
 * Conteúdo:
 * - [FavoritePairEntity]: tabela `favorite_pairs`.
 */
package dev.cambiopulse.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import dev.cambiopulse.core.database.DatabaseConstants

/**
 * Marca a presença de um par de moedas na lista de favoritos do usuário.
 *
 * @property pairCode Código do par marcado como favorito (ex.: `"USD-BRL"`).
 */
@Entity(tableName = DatabaseConstants.TABLE_FAVORITE_PAIRS)
data class FavoritePairEntity(
    @PrimaryKey
    @ColumnInfo(name = DatabaseConstants.COL_PAIR_CODE)
    val pairCode: String,
)
