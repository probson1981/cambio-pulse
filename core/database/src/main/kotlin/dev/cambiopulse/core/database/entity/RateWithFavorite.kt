/**
 * Módulo `:core:database` — Projeção relacional combinando cotação e estado de favorito.
 *
 * Retornada pelas consultas `LEFT JOIN` do [dev.cambiopulse.core.database.dao.RateDao].
 *
 * Conteúdo:
 * - [RateWithFavorite]: classe de projeção combinando [RateEntity] e `isFavorite`.
 */
package dev.cambiopulse.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded
import dev.cambiopulse.core.database.DatabaseConstants

/**
 * Resultado combinado entre uma cotação armazenada e sua sinalização de favorito.
 *
 * @property rate Dados da cotação em cache.
 * @property isFavorite Verdadeiro quando o par existe na tabela `favorite_pairs`.
 */
data class RateWithFavorite(
    @Embedded
    val rate: RateEntity,
    @ColumnInfo(name = DatabaseConstants.COL_IS_FAVORITE)
    val isFavorite: Boolean,
)
