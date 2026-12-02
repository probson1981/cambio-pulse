/**
 * Módulo `:feature:rates` — Diálogo de transparência LGPD, segurança e limpeza de dados.
 *
 * Apresenta ao usuário a política objetiva de privacidade do aplicativo, exibe o estado
 * informativo de integridade do ambiente e oferece o botão de exclusão imediata de
 * todos os dados armazenados localmente.
 *
 * Conteúdo:
 * - [PrivacySecurityDialog]: componente Composable Modal em Material 3.
 */
package dev.cambiopulse.feature.rates.dashboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.cambiopulse.core.model.EnvironmentSecurityReport

private val DIALOG_SECTION_SPACING = 12.dp
private val CARD_PADDING = 12.dp
private val CARD_CORNER_RADIUS = 12.dp

/**
 * Diálogo informativo de Privacidade (LGPD) e Segurança do dispositivo.
 *
 * @param securityReport Relatório não bloqueante com sinais de integridade detectados.
 * @param onClearLocalData Callback acionado quando o usuário solicita apagar cache e favoritos.
 * @param onDismiss Callback acionado para fechar o diálogo.
 * @return Sem retorno (componente visual Composable).
 */
@Composable
fun PrivacySecurityDialog(
    securityReport: EnvironmentSecurityReport,
    onClearLocalData: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Privacidade & Segurança",
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(DIALOG_SECTION_SPACING),
            ) {
                Text(
                    text = "Transparência LGPD: o CâmbioPulse não coleta dados pessoais, " +
                        "não utiliza rastreadores nem realiza backups em nuvem. As consultas " +
                        "usam exclusivamente HTTPS na AwesomeAPI e seus favoritos ficam somente " +
                        "no armazenamento privado deste aparelho.",
                    style = MaterialTheme.typography.bodySmall,
                )

                Surface(
                    shape = RoundedCornerShape(CARD_CORNER_RADIUS),
                    color = if (securityReport.hasWarnings) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(CARD_PADDING),
                        verticalArrangement = Arrangement.spacedBy(DIALOG_SECTION_SPACING / 2),
                    ) {
                        Text(
                            text = if (securityReport.hasWarnings) {
                                "Ambiente com alertas informativos"
                            } else {
                                "Ambiente verificado sem alertas"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = buildSecurityStatusText(securityReport),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }

                OutlinedButton(
                    onClick = onClearLocalData,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                ) {
                    Text("Limpar cache e favoritos")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar")
            }
        },
    )
}

/**
 * Monta o texto descritivo com os sinais observados no [EnvironmentSecurityReport].
 *
 * @param report Relatório coletado pelo provedor de segurança da plataforma.
 * @return Mensagem resumida em Português explicando o status detectado.
 */
private fun buildSecurityStatusText(report: EnvironmentSecurityReport): String {
    if (!report.hasWarnings) {
        return "Conexão restrita a HTTPS com CAs do sistema, proteção anti-tapjacking " +
            "ativa e nenhum sinal de root ou depuração detectado."
    }

    val warnings = buildList {
        if (report.isTestKeysBuild) add("sistema com chaves de teste (test-keys)")
        if (report.hasSuBinaryDetected) add("binário su detectado")
        if (report.isDebuggerAttached) add("depurador conectado")
    }
    return "Sinais detectados: ${warnings.joinToString(", ")}. " +
        "Como este app não guarda segredos críticos, a execução segue liberada."
}
