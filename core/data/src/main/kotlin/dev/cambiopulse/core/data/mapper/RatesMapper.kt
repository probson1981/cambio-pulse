/**
 * Módulo `:core:data` — Funções de mapeamento entre DTOs de rede, entidades Room e domínio.
 *
 * Isola o restante da aplicação do formato externo da AwesomeAPI e do esquema SQLite,
 * garantindo conversão defensiva de valores textuais para [BigDecimal] e [Long].
 *
 * Conteúdo:
 * - [toEntity]: conversores de [RateDto] e [HistoryPointDto] para entidades Room.
 * - [toDomain]: conversores de [RateWithFavorite] e [HistoryPointEntity] para modelos de domínio.
 * - [isValidForPersistence]: validação anti-Cache Poisoning de DTOs externos.
 * - [parseDecimalSafely]: parser seguro para valores decimais textuais.
 * - [parseTimestampSafely]: parser seguro para timestamps Unix textuais.
 * - [resolveCategory]: classifica o ativo entre fiduciário e criptomoeda.
 * - [extractBaseCurrencyName]: extrai e higieniza o nome principal da moeda.
 */
package dev.cambiopulse.core.data.mapper

import dev.cambiopulse.core.database.entity.HistoryPointEntity
import dev.cambiopulse.core.database.entity.RateEntity
import dev.cambiopulse.core.database.entity.RateWithFavorite
import dev.cambiopulse.core.model.CurrencyCategory
import dev.cambiopulse.core.model.CurrencyConstants
import dev.cambiopulse.core.model.CurrencyRate
import dev.cambiopulse.core.model.HistoricalPoint
import dev.cambiopulse.core.model.PairCodeValidator
import dev.cambiopulse.core.network.dto.HistoryPointDto
import dev.cambiopulse.core.network.dto.RateDto
import java.math.BigDecimal

/**
 * Valida se o [RateDto] recebido da API possui códigos seguros, valor de compra positivo
 * e timestamp válido, prevenindo envenenamento do cache local (Cache Poisoning).
 *
 * @return `true` se o registro for seguro e íntegro para persistência no Room.
 */
fun RateDto.isValidForPersistence(): Boolean {
    val normalizedCode = code.trim().uppercase()
    val normalizedTarget = codein.trim().uppercase()
    val parsedBid = parseDecimalSafely(bid)
    val parsedTimestamp = parseTimestampSafely(timestamp)

    return PairCodeValidator.isValidCurrencyCode(normalizedCode) &&
        PairCodeValidator.isValidCurrencyCode(normalizedTarget) &&
        parsedBid > BigDecimal.ZERO &&
        parsedTimestamp > 0L
}

/**
 * Valida se o [HistoryPointDto] recebido da API contém valor positivo e timestamp válido.
 *
 * @return `true` se o ponto histórico estiver apto para gravação no banco local.
 */
fun HistoryPointDto.isValidForPersistence(): Boolean =
    parseDecimalSafely(bid) > BigDecimal.ZERO && parseTimestampSafely(timestamp) > 0L

/**
 * Converte um [RateDto] recebido da AwesomeAPI em uma entidade [RateEntity] para persistência.
 *
 * @param syncedAtEpochMillis Instante local em milissegundos em que a sincronização ocorreu.
 * @return Entidade [RateEntity] pronta para upsert no banco local Room.
 */
fun RateDto.toEntity(syncedAtEpochMillis: Long): RateEntity {
    val normalizedCode = code.trim().uppercase()
    val normalizedTarget = codein.trim().uppercase()
    val pairCode = "$normalizedCode${CurrencyConstants.PAIR_SEPARATOR}$normalizedTarget"

    return RateEntity(
        pairCode = pairCode,
        code = normalizedCode,
        targetCode = normalizedTarget,
        name = extractBaseCurrencyName(rawName = name, fallbackCode = normalizedCode),
        bid = bid.trim(),
        ask = ask.trim(),
        high = high.trim(),
        low = low.trim(),
        pctChange = pctChange.trim(),
        updatedAtEpochSeconds = parseTimestampSafely(timestamp),
        syncedAtEpochMillis = syncedAtEpochMillis,
    )
}

/**
 * Converte a projeção relacional [RateWithFavorite] do Room no modelo de domínio [CurrencyRate].
 *
 * @return Instância imutável de [CurrencyRate] com valores monetários em [BigDecimal].
 */
fun RateWithFavorite.toDomain(): CurrencyRate = CurrencyRate(
    pairCode = rate.pairCode,
    code = rate.code,
    targetCode = rate.targetCode,
    name = rate.name,
    bid = parseDecimalSafely(rate.bid),
    ask = parseDecimalSafely(rate.ask),
    high = parseDecimalSafely(rate.high),
    low = parseDecimalSafely(rate.low),
    pctChange = parseDecimalSafely(rate.pctChange),
    category = resolveCategory(rate.code),
    updatedAtEpochSeconds = rate.updatedAtEpochSeconds,
    isFavorite = isFavorite,
)

/**
 * Converte um [HistoryPointDto] da API em entidade [HistoryPointEntity] vinculada ao par e período.
 *
 * @param pairCode Código do par de moedas (ex.: `"USD-BRL"`).
 * @param periodDays Quantidade de dias da janela consultada.
 * @return Entidade [HistoryPointEntity] pronta para armazenamento local.
 */
fun HistoryPointDto.toEntity(
    pairCode: String,
    periodDays: Int,
): HistoryPointEntity = HistoryPointEntity(
    pairCode = pairCode,
    periodDays = periodDays,
    timestampEpochSeconds = parseTimestampSafely(timestamp),
    bid = bid.trim(),
    high = high.trim(),
    low = low.trim(),
    pctChange = pctChange.trim(),
)

/**
 * Converte uma entidade [HistoryPointEntity] do Room no modelo de domínio [HistoricalPoint].
 *
 * @return Ponto histórico [HistoricalPoint] com valores decimais seguros.
 */
fun HistoryPointEntity.toDomain(): HistoricalPoint = HistoricalPoint(
    timestampEpochSeconds = timestampEpochSeconds,
    bid = parseDecimalSafely(bid),
    high = parseDecimalSafely(high),
    low = parseDecimalSafely(low),
    pctChange = parseDecimalSafely(pctChange),
)

/**
 * Converte uma string numérica em [BigDecimal], retornando [BigDecimal.ZERO] em caso de texto inválido.
 *
 * @param rawValue Texto numérico recebido da API ou banco local.
 * @return Valor convertido em [BigDecimal] ou [BigDecimal.ZERO] se malformado.
 */
fun parseDecimalSafely(rawValue: String): BigDecimal =
    rawValue.trim().toBigDecimalOrNull() ?: BigDecimal.ZERO

/**
 * Converte uma string de timestamp Unix em [Long], retornando `0L` quando inválida.
 *
 * @param rawValue Texto representando segundos Unix.
 * @return Valor convertido em segundos Unix ou `0L`.
 */
fun parseTimestampSafely(rawValue: String): Long =
    rawValue.trim().toLongOrNull() ?: 0L

/**
 * Classifica uma moeda entre fiduciária ou criptoativo com base no conjunto de domínio.
 *
 * @param currencyCode Código da moeda em maiúsculas (ex.: `"BTC"`, `"USD"`).
 * @return Categoria correspondente em [CurrencyCategory].
 */
fun resolveCategory(currencyCode: String): CurrencyCategory =
    if (currencyCode in CurrencyConstants.CRYPTO_CURRENCY_CODES) {
        CurrencyCategory.CRYPTO
    } else {
        CurrencyCategory.FIAT
    }

/**
 * Extrai e higieniza o nome amigável da moeda base a partir do formato bruto da API.
 *
 * @param rawName Nome bruto retornado pela API.
 * @param fallbackCode Código da moeda utilizado caso o nome após sanitização fique vazio.
 * @return Nome limpo e limitado da moeda base para exibição segura na interface.
 */
fun extractBaseCurrencyName(
    rawName: String,
    fallbackCode: String,
): String = PairCodeValidator.sanitizeDisplayName(
    rawName = rawName,
    fallbackCode = fallbackCode,
)
