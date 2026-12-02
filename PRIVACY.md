# Política de Privacidade — CâmbioPulse

**Última atualização:** 2026-12-02

O **CâmbioPulse** foi projetado desde a origem com foco em **Privacy by Design** e minimização de dados, em conformidade com a **Lei Geral de Proteção de Dados Pessoais (LGPD — Lei nº 13.709/2018)**.

## 1. Dados Coletados (Minimização — Art. 6º, III)
- **Nenhum dado pessoal identificável (PII)** é coletado, solicitado ou armazenado pelo aplicativo (sem cadastro, e-mail, CPF, localização, contatos, microfone ou câmera).
- O aplicativo **não inclui** SDKs de anúncios, telemetria comportamental ou rastreamento de terceiros.

## 2. Comunicações de Rede (Transparência — Art. 6º, VI e Art. 9º)
- Para exibir cotações públicas e séries históricas, o app consulta exclusivamente a API pública da [AwesomeAPI Economia](https://economia.awesomeapi.com.br/) por meio de conexão **HTTPS criptografada**.
- Como em qualquer requisição HTTP na internet, o provedor da API recebe os metadados técnicos padrão da conexão (como endereço IP de origem e cabeçalho `User-Agent: CambioPulse-Android/1.0`).

## 3. Armazenamento Local e Backups
- As últimas cotações, séries históricas e pares favoritados ficam armazenados **exclusivamente no banco SQLite privado do aplicativo** (protegido pelo Android Application Sandbox).
- O backup automático em nuvem e a transferência entre aparelhos (D2D) estão **explicitamente desativados** (`allowBackup="false"`, `data_extraction_rules.xml` e `backup_rules.xml`).

## 4. Direito de Eliminação (Art. 18, VI)
- O usuário pode apagar imediatamente todo o cache local e todos os favoritos a qualquer momento acessando o ícone de **Privacidade e Segurança** na barra superior da tela inicial e tocando em **"Limpar cache e favoritos"**.
