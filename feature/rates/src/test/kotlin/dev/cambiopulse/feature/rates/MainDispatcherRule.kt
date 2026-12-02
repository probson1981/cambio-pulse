/**
 * Testes `:feature:rates` — Regra JUnit para substituir `Dispatchers.Main` em testes.
 *
 * Garante execução determinística de `viewModelScope` usando [UnconfinedTestDispatcher].
 *
 * Conteúdo:
 * - [MainDispatcherRule]: regra JUnit reutilizada nos testes de ViewModels.
 */
package dev.cambiopulse.feature.rates

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/**
 * Regra JUnit que configura e restaura `Dispatchers.Main` ao redor de cada teste.
 *
 * @property testDispatcher Dispatcher de teste utilizado durante a execução.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val testDispatcher: TestDispatcher = UnconfinedTestDispatcher(),
) : TestWatcher() {

    /**
     * Define [testDispatcher] como dispatcher principal antes do início do teste.
     *
     * @param description Metadados JUnit do caso de teste em execução.
     * @return Sem retorno.
     */
    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    /**
     * Restaura o dispatcher principal original ao término do teste.
     *
     * @param description Metadados JUnit do caso de teste finalizado.
     * @return Sem retorno.
     */
    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
