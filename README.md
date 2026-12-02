# CâmbioPulse

Aplicativo Android **100% Kotlin + Jetpack Compose + Material 3** para monitoramento de cotações de moedas e criptomoedas em tempo real, visualização histórica em gráfico nativo (`Canvas`) e conversão monetária **Offline-First**.

Desenvolvido com foco em boas práticas de engenharia Android para portfólio técnico (nível Pleno): arquitetura multi-módulo, **Room como Single Source of Truth (SSOT)**, precisão financeira com `BigDecimal`, injeção de dependência com Hilt, análise estática com Detekt, suíte de testes unitários com Turbine e pipeline de CI no GitHub Actions.

---

## Funcionalidades

- **Watchlist de Cotações (Online + Offline-First):** acompanha USD, EUR, GBP, CAD, ARS, BTC e ETH em BRL via [AwesomeAPI Economia](https://economia.awesomeapi.com.br/) (pública, sem necessidade de API Key).
- **Busca com Debounce & Filtros:** busca instantânea com `debounce(300ms)` e filtros por `Todos`, `Favoritos`, `Moedas` e `Cripto`.
- **Favoritos Persistentes:** pares favoritados são salvos em tabela isolada no Room para nunca serem sobrescritos durante sincronizações da API.
- **Modo Offline Resiliente:** exibe o último cache salvo e apresenta banner discreto quando não há conexão.
- **Gráfico Histórico Interativo em `Canvas`:** consulta série diária (`7D`, `15D`, `30D`) com animação de entrada, gradiente e inspeção de pontos por toque/arraste, além de cards de Máxima, Mínima e Variação do período.
- **Conversor 100% Offline:** converte valores entre quaisquer moedas cacheadas (incluindo BRL e conversões cruzadas como USD → EUR) utilizando exclusivamente `BigDecimal`.

---

## Arquitetura Multi-Módulo

```mermaid
graph TD
    app[":app<br/>Navigation, Hilt, Theme"] --> fRates[":feature:rates<br/>Watchlist + Detalhe/Canvas"]
    app --> fConv[":feature:converter<br/>Conversor Offline"]
    app --> cData[":core:data"]
    fRates --> cModel[":core:model<br/>Pure Kotlin JVM"]
    fRates --> cData
    fConv --> cModel
    fConv --> cData
    cData --> cModel
    cData --> cNet[":core:network<br/>Retrofit + Serialization"]
    cData --> cDb[":core:database<br/>Room SSOT"]
    cNet --> cModel
    cDb --> cModel
```

### Fluxo Offline-First (Single Source of Truth)

```mermaid
sequenceDiagram
    participant UI as Compose UI
    participant VM as ViewModel (UDF)
    participant Repo as OfflineFirstRatesRepository
    participant DB as Room (SSOT)
    participant API as AwesomeAPI

    UI->>VM: Abre tela / Pull-to-Refresh
    VM->>Repo: observeRates()
    Repo-->>VM: Flow<List<CurrencyRate>> (cache imediato)
    VM->>Repo: syncRates()
    Repo->>API: GET /json/last/{pairs}
    alt Sucesso
        API-->>Repo: RateDto Map
        Repo->>DB: upsertRates(entities)
        DB-->>VM: Emite lista atualizada automaticamente
    else Sem rede / Erro HTTP
        API-->>Repo: IOException / HttpException
        Repo-->>VM: Result.failure (mantém cache + banner offline)
    end
```

---

## Decisões Técnicas (ADRs)

1. **Tabela isolada para favoritos (`favorite_pairs` + `LEFT JOIN`):** evita que operações de `upsert` na tabela `rates` sobrescrevam as preferências do usuário.
2. **`BigDecimal` para valores monetários:** elimina erros de precisão binária de `Double`/`Float` tanto na conversão cruzada quanto na exibição.
3. **Gráfico nativo em Jetpack Compose `Canvas`:** evita dependências pesadas de terceiros e demonstra domínio de desenho 2D, animações e gestos táteis (`pointerInput`).
4. **KSP no lugar de `kapt`:** compilação mais rápida para Hilt e Room com Kotlin 2.1+.
5. **Segurança e Sandbox (Princípio do Menor Privilégio):** solicita apenas `INTERNET` e `ACCESS_NETWORK_STATE`, bloqueia tráfego HTTP não criptografado (`usesCleartextTraffic="false"`), desativa `allowBackup` e restringe logs HTTP a `BuildConfig.DEBUG`.
6. **Qualidade automatizada:** `Detekt` configurado com regra `MagicNumber` ativa e CI no GitHub Actions validando lint estático, testes unitários e build Debug.

---

## Stack Tecnológica

- **Linguagem & Build:** Kotlin 2.1.20 · Gradle Kotlin DSL · Version Catalog (`libs.versions.toml`) · KSP
- **UI:** Jetpack Compose · Material 3 (Light/Dark + Dynamic Color) · Compose `Canvas` · Navigation Compose *type-safe*
- **Arquitetura & Estado:** Clean Architecture pragmática · UDF (`UiState` / `UiEvent`) · Coroutines · `StateFlow`
- **DI & Dados:** Hilt · Retrofit 2 · OkHttp 4 · `kotlinx.serialization` · Room (SSOT)
- **Testes & Qualidade:** JUnit 4 · `kotlinx-coroutines-test` · Turbine · Fakes em memória · Detekt · GitHub Actions

---

## Estrutura do Projeto

```text
cambio-pulse/
├── .github/workflows/ci.yml
├── config/detekt/detekt.yml
├── gradle/libs.versions.toml
├── app/                     # Shell, Theme, BottomBar e NavHost type-safe
├── core/
│   ├── model/               # Domínio JVM puro e CurrencyConverter (BigDecimal)
│   ├── network/             # AwesomeAPI + Retrofit + OkHttp (HTTPS only)
│   ├── database/            # Room (rates, favorite_pairs, history_points)
│   └── data/                # OfflineFirstRatesRepository + Mappers + Fakes
└── feature/
    ├── rates/               # Watchlist + RateDetailScreen + RateLineChart (Canvas)
    └── converter/           # Conversor monetário offline
```

---

## Como Executar e Testar

### Pré-requisitos
- **Android Studio** (Meerkat / Narwhal ou superior, já inclui **JDK 17** e **Android SDK**)
- Dispositivo Android físico (Android 8.0+ / API 26+) ou Emulador (AVD)

### Comandos de Verificação (Terminal)

```powershell
# Análise estática (inclui verificação de números mágicos e regras Compose)
.\gradlew.bat detekt

# Testes unitários JVM (domínio, repositório offline-first e ViewModels com Turbine)
.\gradlew.bat testDebugUnitTest :core:model:test

# Build do APK de debug
.\gradlew.bat assembleDebug
```

---

## Capturas de Tela

> *Seção reservada para screenshots e GIFs após a execução no emulador/dispositivo.*
