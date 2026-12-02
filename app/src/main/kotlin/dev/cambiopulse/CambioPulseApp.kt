/**
 * Módulo `:app` — Classe Application raiz da aplicação CâmbioPulse.
 *
 * Responsável por inicializar o contêiner de injeção de dependência Hilt em
 * tempo de execução assim que o processo Android é criado.
 *
 * Conteúdo:
 * - [CambioPulseApp]: classe Application anotada com `@HiltAndroidApp`.
 */
package dev.cambiopulse

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Ponto de entrada de processo utilizado pelo Hilt para gerar o grafo de dependências.
 */
@HiltAndroidApp
class CambioPulseApp : Application()
