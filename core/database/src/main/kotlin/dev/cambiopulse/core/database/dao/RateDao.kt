/**
 * Módulo `:core:database` — DAO Room para leitura reativa e escrita transacional de cotações.
 *
 * Expõe fluxos reativos (`Flow`) como fonte única da verdade para cotações, favoritos
 * e séries históricas, além de operações de sincronização atômicas.
 *
 * Conteúdo:
 * - [RateDao]: interface de acesso a dados manipulada pelo repositório offline-first.
 */
package dev.cambiopulse.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import dev.cambiopulse.core.database.DatabaseConstants
import dev.cambiopulse.core.database.entity.FavoritePairEntity
import dev.cambiopulse.core.database.entity.HistoryPointEntity
import dev.cambiopulse.core.database.entity.RateEntity
import dev.cambiopulse.core.database.entity.RateWithFavorite
import kotlinx.coroutines.flow.Flow

/**
 * Contrato de acesso ao banco local para cotações, favoritos e histórico.
 */
@Dao
interface RateDao {

    /**
     * Observa continuamente todas as cotações em cache combinadas com seu estado de favorito.
     *
     * @return [Flow] emitindo a lista ordenada com favoritos primeiro e depois por código do par.
     */
    @Query(
        """
        SELECT r.*, CASE WHEN f.${DatabaseConstants.COL_PAIR_CODE} IS NOT NULL THEN 1 ELSE 0 END
        AS ${DatabaseConstants.COL_IS_FAVORITE}
        FROM ${DatabaseConstants.TABLE_RATES} AS r
        LEFT JOIN ${DatabaseConstants.TABLE_FAVORITE_PAIRS} AS f
            ON r.${DatabaseConstants.COL_PAIR_CODE} = f.${DatabaseConstants.COL_PAIR_CODE}
        ORDER BY ${DatabaseConstants.COL_IS_FAVORITE} DESC, r.${DatabaseConstants.COL_CODE} ASC
        """,
    )
    fun observeRatesWithFavorites(): Flow<List<RateWithFavorite>>

    /**
     * Observa uma cotação específica identificada por [pairCode] com seu estado de favorito.
     *
     * @param pairCode Identificador do par de moedas (ex.: `"USD-BRL"`).
     * @return [Flow] emitindo [RateWithFavorite] atualizado ou `null` se não estiver em cache.
     */
    @Query(
        """
        SELECT r.*, CASE WHEN f.${DatabaseConstants.COL_PAIR_CODE} IS NOT NULL THEN 1 ELSE 0 END
        AS ${DatabaseConstants.COL_IS_FAVORITE}
        FROM ${DatabaseConstants.TABLE_RATES} AS r
        LEFT JOIN ${DatabaseConstants.TABLE_FAVORITE_PAIRS} AS f
            ON r.${DatabaseConstants.COL_PAIR_CODE} = f.${DatabaseConstants.COL_PAIR_CODE}
        WHERE r.${DatabaseConstants.COL_PAIR_CODE} = :pairCode
        LIMIT 1
        """,
    )
    fun observeRateByPair(pairCode: String): Flow<RateWithFavorite?>

    /**
     * Insere ou atualiza a lista de cotações em cache sem afetar a tabela de favoritos.
     *
     * @param rates Lista de entidades [RateEntity] obtidas da sincronização.
     * @return Sem retorno.
     */
    @Upsert
    suspend fun upsertRates(rates: List<RateEntity>)

    /**
     * Marca um par de moedas como favorito persistindo-o na tabela dedicada.
     *
     * @param favorite Entidade contendo o código do par favoritado.
     * @return Sem retorno.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addFavorite(favorite: FavoritePairEntity)

    /**
     * Remove um par de moedas da tabela de favoritos.
     *
     * @param pairCode Código do par que deixará de ser favorito.
     * @return Sem retorno.
     */
    @Query(
        """
        DELETE FROM ${DatabaseConstants.TABLE_FAVORITE_PAIRS}
        WHERE ${DatabaseConstants.COL_PAIR_CODE} = :pairCode
        """,
    )
    suspend fun removeFavorite(pairCode: String)

    /**
     * Observa a série histórica de um par e período em ordem cronológica crescente.
     *
     * @param pairCode Código do par de moedas (ex.: `"USD-BRL"`).
     * @param periodDays Quantidade de dias do período selecionado.
     * @return [Flow] emitindo os pontos históricos ordenados do mais antigo ao mais recente.
     */
    @Query(
        """
        SELECT * FROM ${DatabaseConstants.TABLE_HISTORY_POINTS}
        WHERE ${DatabaseConstants.COL_PAIR_CODE} = :pairCode
            AND ${DatabaseConstants.COL_PERIOD_DAYS} = :periodDays
        ORDER BY ${DatabaseConstants.COL_TIMESTAMP_EPOCH_SECONDS} ASC
        """,
    )
    fun observeHistory(
        pairCode: String,
        periodDays: Int,
    ): Flow<List<HistoryPointEntity>>

    /**
     * Remove os pontos históricos antigos de um par e período específicos.
     *
     * @param pairCode Código do par de moedas.
     * @param periodDays Quantidade de dias da janela histórica.
     * @return Sem retorno.
     */
    @Query(
        """
        DELETE FROM ${DatabaseConstants.TABLE_HISTORY_POINTS}
        WHERE ${DatabaseConstants.COL_PAIR_CODE} = :pairCode
            AND ${DatabaseConstants.COL_PERIOD_DAYS} = :periodDays
        """,
    )
    suspend fun deleteHistory(
        pairCode: String,
        periodDays: Int,
    )

    /**
     * Insere em lote os novos pontos históricos para o gráfico.
     *
     * @param points Lista de entidades [HistoryPointEntity] a gravar.
     * @return Sem retorno.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(points: List<HistoryPointEntity>)

    /**
     * Substitui de forma atômica o histórico em cache de um par e período específicos.
     *
     * @param pairCode Código do par de moedas.
     * @param periodDays Quantidade de dias da janela histórica.
     * @param points Novos pontos históricos a persistir na mesma transação.
     * @return Sem retorno.
     */
    @Transaction
    suspend fun replaceHistory(
        pairCode: String,
        periodDays: Int,
        points: List<HistoryPointEntity>,
    ) {
        deleteHistory(pairCode = pairCode, periodDays = periodDays)
        insertHistory(points = points)
    }

    /**
     * Remove todas as cotações armazenadas no cache local.
     *
     * @return Sem retorno.
     */
    @Query("DELETE FROM ${DatabaseConstants.TABLE_RATES}")
    suspend fun deleteAllRates()

    /**
     * Remove todos os pares marcados como favoritos no banco local.
     *
     * @return Sem retorno.
     */
    @Query("DELETE FROM ${DatabaseConstants.TABLE_FAVORITE_PAIRS}")
    suspend fun deleteAllFavorites()

    /**
     * Remove todos os pontos históricos armazenados offline.
     *
     * @return Sem retorno.
     */
    @Query("DELETE FROM ${DatabaseConstants.TABLE_HISTORY_POINTS}")
    suspend fun deleteAllHistory()

    /**
     * Apaga de forma atômica todos os dados locais do usuário e do cache (conformidade LGPD).
     *
     * @return Sem retorno.
     */
    @Transaction
    suspend fun clearAllLocalData() {
        deleteAllRates()
        deleteAllFavorites()
        deleteAllHistory()
    }
}
