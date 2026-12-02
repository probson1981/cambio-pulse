/**
 * Testes `:feature:converter` — Regra JUnit para substituir `Dispatchers.Main`.
 *
 * Garante execução determinística do `viewModelScope` durante os testes do conversor.
 *
 * Conteúdo:
 * - [MainDispatcherRule]: regra JUnit utilizando [UnconfinedTestDispatcher].
 */
package dev.cambiopulse.feature.converter

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/**
 * Regra JUnit que configura e restaura `Dispatchers.Main` em volta de cada teste.
 *
 * @property testDispatcher Dispatcher de teste utilizado durante a execução.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val testDispatcher: TestDispatcher = UnconfinedTestDispatcher(),
) : TestWatcher() {

    /**
     * Configura [testDispatcher] como dispatcher principal antes do teste.
     *
     * @param description Metadados JUnit do caso de teste.
     * @return Sem retorno.
     */
    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    /**
     * Restaura o dispatcher principal ao finalizar o teste.
     *
     * @param description Metadados JUnit do caso de teste.
     * @return Sem retorno.
     */
    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
