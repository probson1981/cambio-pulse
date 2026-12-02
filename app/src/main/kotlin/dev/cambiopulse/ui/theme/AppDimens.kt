/**
 * Módulo `:app` — Constantes de espaçamento do sistema de design do aplicativo.
 *
 * Evita literais numéricas soltas para paddings e raios de borda no módulo `:app`.
 *
 * Conteúdo:
 * - [AppDimens]: dimensões padrão compartilhadas no shell da aplicação.
 */
package dev.cambiopulse.ui.theme

import androidx.compose.ui.unit.dp

/**
 * Métricas padrão de espaçamento e arredondamento utilizadas no módulo `:app`.
 */
object AppDimens {
    val SpacingSmall = 8.dp
    val SpacingMedium = 16.dp
    val SpacingLarge = 24.dp
}
