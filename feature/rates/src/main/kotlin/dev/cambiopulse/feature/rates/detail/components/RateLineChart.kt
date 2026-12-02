/**
 * Módulo `:feature:rates` — Gráfico de linha interativo desenhado em Compose `Canvas`.
 *
 * Renderiza séries históricas de cotações com linhas de guia horizontais, preenchimento
 * gradiente sob a curva, animação de entrada e inspeção por toque ou arraste horizontal.
 *
 * Conteúdo:
 * - [ChartConstants]: constantes geométricas, de animação e opacidade do gráfico.
 * - [RateLineChart]: componente Composable desenhado nativamente com `Canvas`.
 */
package dev.cambiopulse.feature.rates.detail.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.cambiopulse.core.model.HistoricalPoint
import dev.cambiopulse.feature.rates.format.RateFormatter
import kotlin.math.roundToInt

/**
 * Constantes visuais e geométricas aplicadas na renderização do [RateLineChart].
 */
private object ChartConstants {
    val CHART_HEIGHT = 210.dp
    val CONTAINER_PADDING = 16.dp
    val ELEMENT_SPACING = 8.dp
    val CARD_CORNER_RADIUS = 16.dp
    val LINE_STROKE_WIDTH_DP = 3.dp
    val GUIDE_STROKE_WIDTH_DP = 1.dp
    val POINT_OUTER_RADIUS_DP = 6.dp
    val POINT_INNER_RADIUS_DP = 3.dp
    const val GRID_LINE_STEPS: Int = 3
    const val TOP_GRADIENT_ALPHA: Float = 0.28f
    const val BOTTOM_GRADIENT_ALPHA: Float = 0.02f
    const val GRID_LINE_ALPHA: Float = 0.25f
    const val GUIDE_LINE_ALPHA: Float = 0.55f
    const val DASH_INTERVAL_PX: Float = 10f
    const val DASH_GAP_PX: Float = 8f
    const val VERTICAL_PADDING_RATIO: Float = 0.08f
    const val HALF_DIVISOR: Float = 2f
    const val CENTER_RATIO: Float = 0.5f
    const val MIN_CANVAS_HEIGHT_PX: Float = 1f
    const val ANIMATION_DURATION_MILLIS: Int = 650
    const val FULL_PROGRESS: Float = 1f
    const val ZERO_PROGRESS: Float = 0f
}

/**
 * Renderiza o gráfico de linha histórico com suporte a inspeção tátil dos pontos.
 *
 * @param points Lista ordenada cronologicamente de [HistoricalPoint].
 * @param modifier Modificador Compose opcional para posicionamento externo.
 * @return Sem retorno (componente visual Composable).
 */
@Composable
fun RateLineChart(
    points: List<HistoricalPoint>,
    modifier: Modifier = Modifier,
) {
    var selectedIndex by remember(points) { mutableStateOf<Int?>(null) }
    var targetProgress by remember(points) { mutableStateOf(ChartConstants.ZERO_PROGRESS) }

    LaunchedEffect(points) {
        targetProgress = ChartConstants.FULL_PROGRESS
    }

    val drawProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = ChartConstants.ANIMATION_DURATION_MILLIS),
        label = "chartRevealAnimation",
    )

    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = ChartConstants.GRID_LINE_ALPHA)
    val guideColor = MaterialTheme.colorScheme.primary.copy(alpha = ChartConstants.GUIDE_LINE_ALPHA)
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainerLow

    val inspectedPoint = selectedIndex?.let { points.getOrNull(it) } ?: points.lastOrNull()
    val minValue = points.minOfOrNull { it.bid.toFloat() } ?: ChartConstants.ZERO_PROGRESS
    val maxValue = points.maxOfOrNull { it.bid.toFloat() } ?: ChartConstants.ZERO_PROGRESS

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(ChartConstants.CARD_CORNER_RADIUS),
        color = surfaceColor,
    ) {
        Column(
            modifier = Modifier.padding(ChartConstants.CONTAINER_PADDING),
            verticalArrangement = Arrangement.spacedBy(ChartConstants.ELEMENT_SPACING),
        ) {
            if (inspectedPoint != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = RateFormatter.formatShortDate(inspectedPoint.timestampEpochSeconds),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = RateFormatter.formatBrl(inspectedPoint.bid),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = lineColor,
                    )
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(ChartConstants.CHART_HEIGHT)
                    .pointerInput(points) {
                        detectTapGestures { offset ->
                            selectedIndex = resolvePointIndex(
                                touchX = offset.x,
                                canvasWidth = size.width.toFloat(),
                                pointCount = points.size,
                            )
                        }
                    }
                    .pointerInput(points) {
                        detectHorizontalDragGestures(
                            onDragEnd = { selectedIndex = null },
                            onDragCancel = { selectedIndex = null },
                        ) { change, _ ->
                            change.consume()
                            selectedIndex = resolvePointIndex(
                                touchX = change.position.x,
                                canvasWidth = size.width.toFloat(),
                                pointCount = points.size,
                            )
                        }
                    },
            ) {
                if (points.isEmpty()) {
                    return@Canvas
                }

                val verticalPadding = size.height * ChartConstants.VERTICAL_PADDING_RATIO
                val usableHeight = (size.height - (verticalPadding * ChartConstants.HALF_DIVISOR))
                    .coerceAtLeast(ChartConstants.MIN_CANVAS_HEIGHT_PX)
                val valueRange = maxValue - minValue

                // Desenha linhas horizontais de referência visual
                val dashEffect = PathEffect.dashPathEffect(
                    floatArrayOf(ChartConstants.DASH_INTERVAL_PX, ChartConstants.DASH_GAP_PX),
                )
                for (step in 0..ChartConstants.GRID_LINE_STEPS) {
                    val fraction = step.toFloat() / ChartConstants.GRID_LINE_STEPS.toFloat()
                    val y = verticalPadding + (usableHeight * fraction)
                    drawLine(
                        color = gridColor,
                        start = Offset(ChartConstants.ZERO_PROGRESS, y),
                        end = Offset(size.width, y),
                        strokeWidth = ChartConstants.GUIDE_STROKE_WIDTH_DP.toPx(),
                        pathEffect = dashEffect,
                    )
                }

                val coordinates = points.mapIndexed { index, point ->
                    val x = if (points.size == 1) {
                        size.width / ChartConstants.HALF_DIVISOR
                    } else {
                        (index.toFloat() / (points.size - 1).toFloat()) * size.width
                    }
                    val normalizedY = if (valueRange == ChartConstants.ZERO_PROGRESS) {
                        ChartConstants.CENTER_RATIO
                    } else {
                        (point.bid.toFloat() - minValue) / valueRange
                    }
                    val y = verticalPadding + usableHeight * (ChartConstants.FULL_PROGRESS - normalizedY)
                    Offset(x = x, y = y)
                }

                val linePath = Path().apply {
                    coordinates.forEachIndexed { index, offset ->
                        if (index == 0) moveTo(offset.x, offset.y) else lineTo(offset.x, offset.y)
                    }
                }

                val fillPath = Path().apply {
                    addPath(linePath)
                    lineTo(coordinates.last().x, size.height)
                    lineTo(coordinates.first().x, size.height)
                    close()
                }

                clipRect(right = size.width * drawProgress) {
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                lineColor.copy(alpha = ChartConstants.TOP_GRADIENT_ALPHA),
                                Color.Transparent.copy(alpha = ChartConstants.BOTTOM_GRADIENT_ALPHA),
                            ),
                        ),
                    )
                    drawPath(
                        path = linePath,
                        color = lineColor,
                        style = Stroke(
                            width = ChartConstants.LINE_STROKE_WIDTH_DP.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                    )
                }

                val activeIndex = selectedIndex ?: (coordinates.size - 1)
                val activeCoordinate = coordinates.getOrNull(activeIndex)
                if (activeCoordinate != null) {
                    drawLine(
                        color = guideColor,
                        start = Offset(activeCoordinate.x, 0f),
                        end = Offset(activeCoordinate.x, size.height),
                        strokeWidth = ChartConstants.GUIDE_STROKE_WIDTH_DP.toPx(),
                    )
                    drawCircle(
                        color = lineColor,
                        radius = ChartConstants.POINT_OUTER_RADIUS_DP.toPx(),
                        center = activeCoordinate,
                    )
                    drawCircle(
                        color = surfaceColor,
                        radius = ChartConstants.POINT_INNER_RADIUS_DP.toPx(),
                        center = activeCoordinate,
                    )
                }
            }

            if (points.size > 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = RateFormatter.formatShortDate(points.first().timestampEpochSeconds),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = RateFormatter.formatShortDate(points.last().timestampEpochSeconds),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/**
 * Converte a coordenada horizontal tocada no gráfico no índice do ponto mais próximo.
 *
 * @param touchX Posição horizontal do toque em pixels.
 * @param canvasWidth Largura total da área desenhada em pixels.
 * @param pointCount Quantidade total de pontos disponíveis na série.
 * @return Índice válido dentro da lista de pontos ou `null` quando a lista estiver vazia.
 */
private fun resolvePointIndex(
    touchX: Float,
    canvasWidth: Float,
    pointCount: Int,
): Int? {
    if (pointCount <= 0 || canvasWidth <= 0f) {
        return null
    }
    if (pointCount == 1) {
        return 0
    }
    val clampedX = touchX.coerceIn(0f, canvasWidth)
    val ratio = clampedX / canvasWidth
    return (ratio * (pointCount - 1)).roundToInt().coerceIn(0, pointCount - 1)
}
