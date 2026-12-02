/**
 * Módulo `:feature:rates` — Componentes visuais reutilizáveis do dashboard de cotações.
 *
 * Contém o banner informativo de modo offline e o cartão individual de cada moeda
 * exibido na lista principal.
 *
 * Conteúdo:
 * - [OfflineBanner]: faixa de aviso quando os dados exibidos vêm exclusivamente do cache local.
 * - [RateListItem]: card interativo com código, nome, cotação, variação e botão de favorito.
 */
package dev.cambiopulse.feature.rates.dashboard.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.cambiopulse.core.model.CurrencyRate
import dev.cambiopulse.feature.rates.format.RateFormatter
import java.math.BigDecimal

private val CARD_CORNER_RADIUS = 16.dp
private val BADGE_CORNER_RADIUS = 8.dp
private val BANNER_CORNER_RADIUS = 12.dp
private val CONTENT_PADDING = 16.dp
private val SMALL_SPACING = 4.dp
private val MEDIUM_SPACING = 8.dp
private val BADGE_HORIZONTAL_PADDING = 8.dp
private val BADGE_VERTICAL_PADDING = 4.dp
private val BANNER_ICON_SIZE = 18.dp
private const val POSITIVE_GREEN_HEX: Long = 0xFF15803D
private const val POSITIVE_BG_ALPHA: Float = 0.14f
private const val NEGATIVE_BG_ALPHA: Float = 0.14f

/**
 * Exibe um banner discreto avisando que o app opera offline com base no cache local.
 *
 * @param lastUpdatedEpochSeconds Timestamp da última cotação sincronizada, se disponível.
 * @param modifier Modificador Compose opcional para ajuste externo de layout.
 * @return Sem retorno (componente visual Composable).
 */
@Composable
fun OfflineBanner(
    lastUpdatedEpochSeconds: Long?,
    modifier: Modifier = Modifier,
) {
    val timeText = lastUpdatedEpochSeconds
        ?.let { RateFormatter.formatDateTime(it) }
        ?.takeIf { it != "--" }
    val message = if (timeText != null) {
        "Modo offline — última cotação de $timeText"
    } else {
        "Modo offline — exibindo cotações em cache"
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(BANNER_CORNER_RADIUS),
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = CONTENT_PADDING, vertical = MEDIUM_SPACING),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MEDIUM_SPACING),
        ) {
            Icon(
                imageVector = Icons.Rounded.CloudOff,
                contentDescription = "Sem conexão com a internet",
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(BANNER_ICON_SIZE),
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

/**
 * Renderiza o cartão individual de uma cotação com acesso aos detalhes e controle de favorito.
 *
 * @param rate Modelo de domínio [CurrencyRate] a ser exibido.
 * @param onItemClick Callback disparado quando o usuário toca no cartão para ver o gráfico.
 * @param onToggleFavorite Callback disparado quando o usuário toca no ícone de estrela.
 * @param modifier Modificador Compose opcional.
 * @return Sem retorno (componente visual Composable).
 */
@Composable
fun RateListItem(
    rate: CurrencyRate,
    onItemClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isPositive = rate.pctChange >= BigDecimal.ZERO
    val trendTextColor = if (isPositive) {
        Color(POSITIVE_GREEN_HEX)
    } else {
        MaterialTheme.colorScheme.error
    }
    val trendBgColor = if (isPositive) {
        Color(POSITIVE_GREEN_HEX).copy(alpha = POSITIVE_BG_ALPHA)
    } else {
        MaterialTheme.colorScheme.error.copy(alpha = NEGATIVE_BG_ALPHA)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onItemClick),
        shape = RoundedCornerShape(CARD_CORNER_RADIUS),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = CONTENT_PADDING, top = CONTENT_PADDING, bottom = CONTENT_PADDING, end = SMALL_SPACING),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(SMALL_SPACING),
            ) {
                Text(
                    text = rate.code,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = rate.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.width(MEDIUM_SPACING))

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(SMALL_SPACING),
            ) {
                Text(
                    text = RateFormatter.formatBrl(rate.bid),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Surface(
                    shape = RoundedCornerShape(BADGE_CORNER_RADIUS),
                    color = trendBgColor,
                ) {
                    Text(
                        text = RateFormatter.formatPercent(rate.pctChange),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = trendTextColor,
                        modifier = Modifier.padding(
                            horizontal = BADGE_HORIZONTAL_PADDING,
                            vertical = BADGE_VERTICAL_PADDING,
                        ),
                    )
                }
            }

            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (rate.isFavorite) {
                        Icons.Rounded.Star
                    } else {
                        Icons.Rounded.StarOutline
                    },
                    contentDescription = if (rate.isFavorite) {
                        "Remover ${rate.code} dos favoritos"
                    } else {
                        "Adicionar ${rate.code} aos favoritos"
                    },
                    tint = if (rate.isFavorite) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}
