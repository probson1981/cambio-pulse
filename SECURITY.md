# Política de Segurança — CâmbioPulse

O **CâmbioPulse** aplica controles inspirados no padrão **OWASP MASVS (Mobile Application Security Verification Standard)** para proteger a integridade dos dados exibidos, a privacidade do usuário e o ambiente de execução.

## 1. Modelo de Sandbox em 3 Níveis
1. **Android Application Sandbox:** processo isolado por UID Linux exclusivo e armazenamento privado inacessível a outros apps, com backup em nuvem e D2D bloqueados (`data_extraction_rules.xml` e `backup_rules.xml`).
2. **Princípio do Menor Privilégio:** apenas `INTERNET` e `ACCESS_NETWORK_STATE` declaradas no `AndroidManifest.xml`, e somente `MainActivity` exportada.
3. **Execução e CI Isolados:** testes unitários executados em memória com Fakes e pipeline do GitHub Actions com permissão mínima (`permissions: contents: read`).

## 2. Controles Implementados
- **Segurança de Transporte (`network_security_config.xml`):** proíbe tráfego HTTP sem criptografia (`cleartextTrafficPermitted="false"`) e confia apenas nas Autoridades Certificadoras do sistema (`<certificates src="system" />`), mitigando proxies MITM com certificados instalados manualmente.
- **Anti-Path Injection / SSRF (`PairCodeValidator`):** códigos de pares enviados à API são validados pela expressão regular `^[A-Z]{2,6}-[A-Z]{2,6}$` antes de qualquer requisição.
- **Proteção contra Memory DoS (`MaxResponseSizeInterceptor` + `callTimeout`):** limita cada resposta HTTP a `1 MiB` (tanto via `Content-Length` quanto em respostas *chunked*) e impõe timeout total de chamada de `30s`.
- **Anti-Cache Poisoning (`RatesMapper`):** descarta payloads externos com cotações não positivas (`bid <= 0`), timestamps inválidos ou códigos fora do padrão, além de remover caracteres de controle ISO e limitar nomes a 60 caracteres.
- **Anti-SQL Injection (Room):** todas as consultas em `RateDao` usam parâmetros tipados (`:pairCode`, `:periodDays`).
- **Anti-Tapjacking (`MainActivity`):** `window.decorView.filterTouchesWhenObscured = true` descarta toques quando há janelas sobrepostas.
- **Endurecimento de Release (`proguard-rules.pro`):** R8 ativo (`isMinifyEnabled = true`, `isShrinkResources = true`), `HttpLoggingInterceptor` restrito a `BuildConfig.DEBUG` e remoção de `android.util.Log` em release.
- **Inspetor de Integridade Informativo (`AndroidSecurityEnvironmentProvider`):** sinaliza `test-keys`, binários `su` ou depurador acoplado na tela de Privacidade sem bloquear testes em emuladores.
- **Cadeia de Suprimentos:** `Dependabot` configurado semanalmente para Gradle e GitHub Actions.

## 3. Decisões Documentadas para Evolução Corporativa
- **Certificate Pinning:** pinning estático no certificado folha de APIs públicas que renovam a cada ~90 dias causa indisponibilidade em produção; em ambientes corporativos com backend próprio, recomenda-se pinning em CA intermediária/raiz com *backup pin* e rotação remota.
- **Google Play Integrity API:** recomendada para aplicações publicadas na Play Store com backend próprio para atestação criptográfica do dispositivo e do binário.

## 4. Divulgação Responsável
Caso encontre qualquer vulnerabilidade neste projeto, abra uma *Security Advisory* privada no repositório ou entre em contato diretamente com o mantenedor antes da divulgação pública.
