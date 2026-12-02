/**
 * Módulo `:core:model` — Contrato e relatório informativo de integridade do ambiente.
 *
 * Permite que a camada de apresentação informe ao usuário eventuais sinais de
 * ambiente potencialmente comprometido (root, test-keys ou debugger) sem acoplar
 * a feature ao Android SDK e sem bloquear testes em emuladores.
 *
 * Conteúdo:
 * - [EnvironmentSecurityReport]: modelo imutável com indicadores de integridade.
 * - [SecurityEnvironmentProvider]: contrato puro para inspeção do ambiente.
 */
package dev.cambiopulse.core.model

/**
 * Relatório informativo sobre a integridade do dispositivo em tempo de execução.
 *
 * @property isTestKeysBuild Indica se o sistema Android foi assinado com chaves de teste (`test-keys`).
 * @property hasSuBinaryDetected Indica presença de binário `su` em caminhos conhecidos de root.
 * @property isDebuggerAttached Indica se há depurador conectado ao processo no momento.
 */
data class EnvironmentSecurityReport(
    val isTestKeysBuild: Boolean = false,
    val hasSuBinaryDetected: Boolean = false,
    val isDebuggerAttached: Boolean = false,
) {
    /**
     * Indica se algum sinal de alerta de integridade foi observado no ambiente atual.
     */
    val hasWarnings: Boolean
        get() = isTestKeysBuild || hasSuBinaryDetected || isDebuggerAttached
}

/**
 * Contrato de plataforma para inspecionar sinais básicos de segurança do dispositivo.
 */
interface SecurityEnvironmentProvider {

    /**
     * Coleta o estado atual de integridade do ambiente sem bloquear a execução do app.
     *
     * @return [EnvironmentSecurityReport] consolidado para exibição transparente na UI.
     */
    fun inspect(): EnvironmentSecurityReport
}
