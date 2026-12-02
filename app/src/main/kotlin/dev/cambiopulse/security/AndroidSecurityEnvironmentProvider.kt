/**
 * Módulo `:app` — Implementação Android do inspetor não bloqueante de integridade do ambiente.
 *
 * Verifica sinais comuns de ambiente potencialmente alterado (build `test-keys`, presença
 * de binário `su` e depurador acoplado) somente para exibição informativa ao usuário.
 *
 * Conteúdo:
 * - [AndroidSecurityEnvironmentProvider]: implementação concreta de [SecurityEnvironmentProvider].
 */
package dev.cambiopulse.security

import android.os.Build
import android.os.Debug
import dev.cambiopulse.core.model.EnvironmentSecurityReport
import dev.cambiopulse.core.model.SecurityEnvironmentProvider
import java.io.File
import javax.inject.Inject

private const val TEST_KEYS_TAG: String = "test-keys"

private val KNOWN_SU_PATHS: List<String> = listOf(
    "/system/bin/su",
    "/system/xbin/su",
    "/sbin/su",
    "/su/bin/su",
    "/data/local/xbin/su",
    "/data/local/bin/su",
)

/**
 * Provedor de plataforma que coleta sinais básicos de integridade sem bloquear emuladores.
 */
class AndroidSecurityEnvironmentProvider @Inject constructor() : SecurityEnvironmentProvider {

    /**
     * Inspeciona tags de build, caminhos conhecidos de `su` e conexão ativa de depurador.
     *
     * @return [EnvironmentSecurityReport] refletindo o estado atual do ambiente.
     */
    override fun inspect(): EnvironmentSecurityReport {
        val isTestKeys = Build.TAGS?.contains(TEST_KEYS_TAG, ignoreCase = true) == true
        val hasSuBinary = KNOWN_SU_PATHS.any { path -> File(path).exists() }
        val isDebuggerConnected = Debug.isDebuggerConnected()

        return EnvironmentSecurityReport(
            isTestKeysBuild = isTestKeys,
            hasSuBinaryDetected = hasSuBinary,
            isDebuggerAttached = isDebuggerConnected,
        )
    }
}
