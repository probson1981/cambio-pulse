/**
 * Módulo `:feature:converter` — Tela do conversor monetário offline.
 *
 * Permite digitar um valor, escolher moeda de origem e destino a partir do cache
 * do Room, inverter as moedas com animação suave e visualizar o resultado e a taxa unitária.
 *
 * Conteúdo:
 * - [ConverterScreen]: ponto de entrada conectado ao [ConverterViewModel].
 * - [ConverterContent]: layout stateless da tela de conversão.
 * - [CurrencyDropdown]: seletor Material 3 reutilizável para escolha de moeda.
 */
package dev.cambiopulse.feature.converter

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

private val SCREEN_PADDING = 16.dp
private val SECTION_SPACING = 16.dp
private val SMALL_SPACING = 6.dp
private val CARD_CORNER_RADIUS = 16.dp
private val INPUT_CORNER_RADIUS = 14.dp
private const val LOCALE_LANGUAGE_PT: String = "pt"
private const val LOCALE_COUNTRY_BR: String = "BR"
private const val RESULT_MIN_DECIMALS: Int = 2
private const val RESULT_MAX_DECIMALS: Int = 4

/**
 * Tela stateful do conversor offline conectada ao [ConverterViewModel] via Hilt.
 *
 * @param modifier Modificador Compose opcional.
 * @param viewModel Instância de [ConverterViewModel] gerenciada pelo Hilt.
 * @return Sem retorno (componente visual Composable).
 */
@Composable
fun ConverterScreen(
    modifier: Modifier = Modifier,
    viewModel: ConverterViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ConverterContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        modifier = modifier,
    )
}

/**
 * Layout stateless da tela de conversão de moedas offline.
 *
 * @param uiState Estado atual consolidado do conversor.
 * @param onEvent Despachante de eventos para o ViewModel.
 * @param modifier Modificador Compose opcional.
 * @return Sem retorno (componente visual Composable).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConverterContent(
    uiState: ConverterUiState,
    onEvent: (ConverterEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var swapCount by remember { mutableStateOf(0) }
    val swapRotation by animateFloatAsState(
        targetValue = if (swapCount % 2 == 0) {
            ConverterConstants.INITIAL_ROTATION_DEGREES
        } else {
            ConverterConstants.SWAP_ROTATION_DEGREES
        },
        label = "swapIconRotation",
    )

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Text(
                    text = "Conversor Offline",
                    fontWeight = FontWeight.Bold,
                )
            },
        )

        if (!uiState.hasCachedRates) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(SCREEN_PADDING),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Sincronize as cotações na aba Cotações pelo menos uma vez para converter offline.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            return
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(SCREEN_PADDING),
            verticalArrangement = Arrangement.spacedBy(SECTION_SPACING),
        ) {
            OutlinedTextField(
                value = uiState.amountInput,
                onValueChange = { onEvent(ConverterEvent.AmountChanged(it)) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Valor a converter (${uiState.fromCode})") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(INPUT_CORNER_RADIUS),
            )

            CurrencyDropdown(
                label = "De",
                selectedCode = uiState.fromCode,
                options = uiState.availableCurrencies,
                onCurrencySelected = { onEvent(ConverterEvent.FromCurrencySelected(it)) },
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                FilledTonalIconButton(
                    onClick = {
                        swapCount += 1
                        onEvent(ConverterEvent.SwapCurrencies)
                    },
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapVert,
                        contentDescription = "Inverter moedas",
                        modifier = Modifier.rotate(swapRotation),
                    )
                }
            }

            CurrencyDropdown(
                label = "Para",
                selectedCode = uiState.toCode,
                options = uiState.availableCurrencies,
                onCurrencySelected = { onEvent(ConverterEvent.ToCurrencySelected(it)) },
            )

            ConversionResultCard(uiState = uiState)
        }
    }
}

/**
 * Menu suspenso Material 3 para seleção de uma moeda entre as opções em cache.
 *
 * @param label Rótulo superior do campo seletor (`"De"` ou `"Para"`).
 * @param selectedCode Código atualmente selecionado.
 * @param options Lista completa de moedas disponíveis.
 * @param onCurrencySelected Callback acionado ao escolher um item do menu.
 * @return Sem retorno (componente visual Composable).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CurrencyDropdown(
    label: String,
    selectedCode: String,
    options: List<CurrencyOption>,
    onCurrencySelected: (String) -> Unit,
) {
    var isExpanded by remember { mutableStateOf(false) }
    val selectedOption = options.firstOrNull { it.code == selectedCode }
    val displayText = if (selectedOption != null) {
        "${selectedOption.code} — ${selectedOption.name}"
    } else {
        selectedCode
    }

    ExposedDropdownMenuBox(
        expanded = isExpanded,
        onExpandedChange = { isExpanded = it },
    ) {
        OutlinedTextField(
            value = displayText,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isExpanded) },
            shape = RoundedCornerShape(INPUT_CORNER_RADIUS),
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
        )

        ExposedDropdownMenu(
            expanded = isExpanded,
            onDismissRequest = { isExpanded = false },
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text("${option.code} — ${option.name}") },
                    onClick = {
                        onCurrencySelected(option.code)
                        isExpanded = false
                    },
                )
            }
        }
    }
}

/**
 * Cartão que exibe o resultado calculado e a taxa unitária equivalente da conversão.
 *
 * @param uiState Estado atual contendo o resultado da conversão em [BigDecimal].
 * @return Sem retorno (componente visual Composable).
 */
@Composable
private fun ConversionResultCard(uiState: ConverterUiState) {
    val result = uiState.conversionResult
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(CARD_CORNER_RADIUS),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SCREEN_PADDING),
            verticalArrangement = Arrangement.spacedBy(SMALL_SPACING),
        ) {
            Text(
                text = "Resultado estimado",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            if (result != null) {
                Text(
                    text = "${formatDecimal(result.convertedAmount)} ${result.toCode}",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = "1 ${result.fromCode} = ${formatDecimal(result.unitRate)} ${result.toCode}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            } else {
                Text(
                    text = "Informe um valor válido para converter.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}

/**
 * Formata um [BigDecimal] usando separadores brasileiros sem símbolo fixo de moeda.
 *
 * @param value Valor numérico calculado pelo domínio.
 * @return Representação textual localizada (ex.: `"550,00"`).
 */
private fun formatDecimal(value: BigDecimal): String {
    val locale = Locale(LOCALE_LANGUAGE_PT, LOCALE_COUNTRY_BR)
    val formatter = NumberFormat.getNumberInstance(locale).apply {
        minimumFractionDigits = RESULT_MIN_DECIMALS
        maximumFractionDigits = RESULT_MAX_DECIMALS
    }
    return formatter.format(value)
}
