# Configuração e Manutenção de Sistemas Cloud — Projeto N2

[Relatório](README.md) · [Controle de Versões](CONTROLE_DE_VERSOES.md) · [Controle de Mudanças](CONTROLE_DE_MUDANCAS.md) · [Deploy](DEPLOY.md) · [Teste de Aceitação](TESTE_DE_ACEITACAO.md) · [Página inicial](../../README.md)

Objetivo: mostrar, item por item, como o projeto Rota do Sabor atende ao pedido da cadeira de segunda-feira e onde está a prova de cada item.

## Em poucas palavras

- **O que é:** o Rota do Sabor é um app Android de restaurantes do Recife. O mesmo projeto serve às 3 cadeiras; esta (segunda-feira) cuida de **como o projeto é guardado, versionado e publicado**.
- **Parte 1 (Git):** todo o código fica num repositório Git no GitHub. Cada mudança é feita num ramo separado (branch), revisada num pedido de junção (pull request) e só então entra na linha principal (`main`). Cada versão ganha um número (ex.: 2.2.0) e uma etiqueta (tag).
- **Parte 2 (Deploy):** os dois servidores do app estão publicados no Render (funcionam pela internet, sem o PC do aluno) e o app é entregue como APK (instalador Android).
- **Documentos pedidos:** [Controle de Versões](CONTROLE_DE_VERSOES.md) (cada versão e o que mudou nela) e [Controle de Mudanças](CONTROLE_DE_MUDANCAS.md) (cada mudança, classificada nos 4 tipos do quadro).

## Resumo

| Campo | Valor |
|---|---|
| Aluno | Thiago Louback |
| Disciplina | Configuração e Manutenção de Sistemas Cloud (segunda-feira); no Classroom: `2026.2-ConfigManutSistemasCloud` |
| Projeto | Rota do Sabor: app Android, guia de restaurantes do Recife (mesmo projeto das 3 cadeiras) |
| Versão atual | 2.3.1 (`versionCode` 9), no branch `feature/2.3.1-feedback` (commit [`e5e5306`](https://github.com/Louback1903/rota-do-sabor/commit/e5e5306)), entra pelo PR #13 |
| Versão na `main` | 2.3.0 (`versionCode` 8), merge do [PR #12](https://github.com/Louback1903/rota-do-sabor/pull/12) ([`ff761c4`](https://github.com/Louback1903/rota-do-sabor/commit/ff761c4)) |
| Última tag | [`v2.2.0`](https://github.com/Louback1903/rota-do-sabor/tree/v2.2.0); `v2.3.0` e `v2.3.1` serão criadas depois do merge do PR #13 |
| Repositório | https://github.com/Louback1903/rota-do-sabor |
| API do catálogo (Render) | https://rota-do-sabor-api.onrender.com (rotas em `/docs`) |
| Serviço de reservas (Render) | https://rota-do-sabor-reservas-b0yd.onrender.com |
| Mudanças registradas | 39 (IDs CM-001 a CM-041; CM-011 e CM-036 são só planejadas) |
| Testes automáticos | 101 = 45 do app + 8 da API do catálogo + 48 do serviço de reservas |
| Aceitação com usuário final | Pendente |

## 1. Pedido do professor x entrega

| Pedido (quadro) | Nota | Entrega | Evidência |
|---|---|---|---|
| **Parte 1 — Git: versionamento** do projeto mobile | 5,0 | Repositório único (app, servidores, documentos); branch por mudança; 12 pull requests mesclados (#1 a #12) e o #13 da 2.3.1; CI em cada PR; tag por versão (SemVer) | [Commits](https://github.com/Louback1903/rota-do-sabor/commits/main) · [Pull requests](https://github.com/Louback1903/rota-do-sabor/pulls?q=is%3Apr) · [Tags](https://github.com/Louback1903/rota-do-sabor/tags) · [Network](https://github.com/Louback1903/rota-do-sabor/network) · seção 2 |
| **Parte 2 — Deploy** (Render / AppStore / PlayStore) | 5,0 | **Render:** API do catálogo e serviço de reservas no ar. **Android:** APK 2.3.1 de debug distribuído aos testadores; APK de release assinado gerado, com a SHA cadastrada no Firebase. **Play Store e App Store:** não publicados (motivo na seção 3.2) | [DEPLOY.md](DEPLOY.md) · [render.yaml](../../render.yaml) · seção 3 |
| **Documento de controle de versões** (versão + as alterações dela) | Exigido | 9 versões (1.0.0 a 2.3.1), cada uma com Adicionado / Alterado / Corrigido | [CONTROLE_DE_VERSOES.md](CONTROLE_DE_VERSOES.md) · [CHANGELOG.md](../../CHANGELOG.md) |
| **Documento de controle de mudanças** | Exigido | 39 mudanças com ID, data, tipo, arquivos, versão, status e evidência (PR/commit) | [CONTROLE_DE_MUDANCAS.md](CONTROLE_DE_MUDANCAS.md) |
| Tipo **Interface** (layout, cor e texto) | — | 11 mudanças (ex.: paleta, aba Mapa, textos da reserva, nomes nos pinos) | [Controle de Mudanças, seção 6](CONTROLE_DE_MUDANCAS.md) |
| Tipo **Back-end** (banco de dados, API) | — | 12 mudanças (ex.: API no Render, SQLite, Firestore, serviço de reservas na nuvem) | [Controle de Mudanças, seção 6](CONTROLE_DE_MUDANCAS.md) |
| Tipo **Correção de bugs** | — | 9 mudanças (ex.: aba Home, busca sem acento, `API_KEY` com espaço, perfil que não salvava) | [Controle de Mudanças, seção 6](CONTROLE_DE_MUDANCAS.md) |
| Tipo **Adição de funcionalidades** | — | 9 mudanças (ex.: login Google, sessão, mapa, área do restaurante) | [Controle de Mudanças, seção 6](CONTROLE_DE_MUDANCAS.md) |
| **Manual x Automação** (aula) | — | O que é manual e o que é automático neste projeto | Seção 4 |

- Uma mudança mista (ex.: Interface + Correção de bug) conta em cada tipo; por isso a soma dos tipos passa de 39.
- 9 mudanças do tipo **Configuração** (versão, CI, segurança) ficam registradas como complemento aos 4 tipos.

## 2. Parte 1 — Versionamento com Git

### 2.1 Estrutura do repositório

Um único repositório Git guarda o código, a configuração de deploy e os documentos das 3 cadeiras.

```text
rota-do-sabor/
|-- app/                    app Android (Kotlin + Jetpack Compose)
|-- backend/                API do catálogo (FastAPI + PostgreSQL) -> Render
|-- backend-sd/             serviço de reservas (Node.js: balanceador + 3 cópias) -> Render
|-- firebase/               regras de segurança do Firestore
|-- docs/segunda/           documentos desta cadeira (relatório, versões, mudanças, deploy, aceitação)
|-- .github/workflows/      CI (ci.yml)
|-- render.yaml             Blueprint do Render (serviços descritos em arquivo)
`-- CHANGELOG.md            histórico curto das versões
```

### 2.2 Fluxo de trabalho

Desde a 1.1.0, toda mudança entra na `main` por branch e pull request (PR #1 a #12). Na 1.0.0, os 2 branches iniciais foram mesclados localmente, sem PR ([`b6c191c`](https://github.com/Louback1903/rota-do-sabor/commit/b6c191c), [`98a9d90`](https://github.com/Louback1903/rota-do-sabor/commit/98a9d90)).

```text
main ----o-------------------------------o (merge) ---- tag vX.Y.Z
          \                             /
           feature/... ou fix/... --o--o     commits "tipo: descrição - CM-0XX"
                                     |
                       pull request + CI (testes, lint, build) + checklist
```

| Etapa | Convenção | Exemplo real |
|---|---|---|
| Branch | `feature/`, `fix/`, `docs/`, `chore/`, `release/` | `fix/chave-render` ([PR #11](https://github.com/Louback1903/rota-do-sabor/pull/11)) |
| Commit | `tipo: descrição - CM-0XX` (`feat`, `fix`, `docs`, `chore`, `test`, `config`) | [`ad43994`](https://github.com/Louback1903/rota-do-sabor/commit/ad43994) "fix: ignora espacos e quebras de linha em volta da API_KEY (Render) - CM-039" |
| Pull request | Modelo com tipo da mudança e checklist ([pull_request_template.md](../../.github/pull_request_template.md)) | [PR #11](https://github.com/Louback1903/rota-do-sabor/pull/11) |
| CI | Jobs `build` (app), `backend` (API) e `reservas-sd` ([ci.yml](../../.github/workflows/ci.yml)) | [Aba Actions](https://github.com/Louback1903/rota-do-sabor/actions) |
| Tag | `vMAJOR.MINOR.PATCH`, anotada | [`v2.2.0`](https://github.com/Louback1903/rota-do-sabor/tree/v2.2.0) |
| Limpeza | Branch mesclado é apagado do GitHub; o histórico fica no PR e no commit de merge | Branches antigos apagados em 01/12/2026 (no GitHub só existe `main`) |

### 2.3 Linha do tempo

| Versão | Data | Conteúdo | PR | Tag | Status |
|---|---|---|---|---|---|
| 1.0.0 | 2026-10-28 | Base aprovada na 1ª unidade; SemVer, documentos, CI e assinatura | Merges locais, sem PR | [`baseline-aprovado`](https://github.com/Louback1903/rota-do-sabor/tree/baseline-aprovado), [`v1.0.0`](https://github.com/Louback1903/rota-do-sabor/tree/v1.0.0) | Lançada |
| 1.1.0 | 2026-11-23 | API + banco de dados no Render | [#1](https://github.com/Louback1903/rota-do-sabor/pull/1), [#2](https://github.com/Louback1903/rota-do-sabor/pull/2) | [`v1.1.0`](https://github.com/Louback1903/rota-do-sabor/tree/v1.1.0) | Em revisão |
| 1.1.1 | 2026-11-25 | Correção da aba Home (CM-013) | [#3](https://github.com/Louback1903/rota-do-sabor/pull/3) | [`v1.1.1`](https://github.com/Louback1903/rota-do-sabor/tree/v1.1.1) | Em revisão |
| 2.0.0 | 2026-11-26 | Login Google, sessão, SQLite, Firestore, Mapa | [#4](https://github.com/Louback1903/rota-do-sabor/pull/4) | [`v2.0.0`](https://github.com/Louback1903/rota-do-sabor/tree/v2.0.0) | Em revisão |
| 2.0.1 | 2026-11-26 | Busca sem acento, tema claro, girar a tela | [#5](https://github.com/Louback1903/rota-do-sabor/pull/5) | [`v2.0.1`](https://github.com/Louback1903/rota-do-sabor/tree/v2.0.1) | Em revisão |
| 2.1.0 | 2026-11-27 | Integração das 3 cadeiras (serviço de reservas, segurança) | [#6](https://github.com/Louback1903/rota-do-sabor/pull/6) (+ [#7](https://github.com/Louback1903/rota-do-sabor/pull/7), [#8](https://github.com/Louback1903/rota-do-sabor/pull/8), só documentos) | [`v2.1.0`](https://github.com/Louback1903/rota-do-sabor/tree/v2.1.0) | Em revisão |
| 2.2.0 | 2026-11-30 | Área do restaurante, reserva pela planta do salão | [#9](https://github.com/Louback1903/rota-do-sabor/pull/9) | [`v2.2.0`](https://github.com/Louback1903/rota-do-sabor/tree/v2.2.0) | Em revisão |
| 2.3.0 | 2026-11-30 | Reservas na nuvem; trim da `API_KEY`; endereço real do Render | [#10](https://github.com/Louback1903/rota-do-sabor/pull/10), [#11](https://github.com/Louback1903/rota-do-sabor/pull/11), [#12](https://github.com/Louback1903/rota-do-sabor/pull/12) | Pendente (no merge `ff761c4`) | Em revisão |
| 2.3.1 | 2026-11-30 | Feedback dos testadores: mapa com nomes e cartão; perfil salva com aviso | #13 (branch `feature/2.3.1-feedback`) | Pendente | Em revisão |

- **Em revisão** = implementada e revisada por PR, mas ainda sem o teste de aceitação com usuário final real.
- **Data** = dia do merge e da tag (o código da 2.2.0 é de 29/11; o merge foi em 30/11, à 01h37).
- Detalhe de cada versão: [CONTROLE_DE_VERSOES.md](CONTROLE_DE_VERSOES.md).

### 2.4 Comandos de conferência

```bash
git log --oneline --graph main           # merges dos PRs na linha principal
git tag                                  # baseline-aprovado, v1.0.0 ... v2.2.0
git log v2.2.0..ff761c4 --oneline        # o que entrou na 2.3.0
git log --oneline --grep "CM-039"        # rastrear uma mudança pelo ID
```

## 3. Parte 2 — Deploy

### 3.1 O que está publicado

| Alvo | Plataforma | Como é publicado | Situação |
|---|---|---|---|
| API do catálogo (`backend/`) + PostgreSQL | Render, plano Free | Blueprint [render.yaml](../../render.yaml); republica sozinho a cada push na `main` | No ar: https://rota-do-sabor-api.onrender.com |
| Serviço de reservas (`backend-sd/`) | Render, plano Free, região Virginia | Web Service criado no painel (`npm ci` / `npm run cluster`, health check `/saude`) | No ar: https://rota-do-sabor-reservas-b0yd.onrender.com |
| App Android (release) | APK assinado com a chave do aluno | `./gradlew assembleRelease`, chave fora do Git | Gerado (2.3.1, `versionCode` 9); SHA cadastrada no Firebase; não distribuído (testadores já têm o debug) |
| App Android (testadores e demo) | APK 2.3.1 de debug | `./gradlew assembleDebug` (assinatura de debug) | Distribuído aos testadores |
| Play Store | Google Play | — | Não publicado (seção 3.2) |
| App Store | Apple | — | Não se aplica (seção 3.2) |

- O APK enviado aos testadores e usado na demonstração é o **2.3.1 de debug** (`RotaDoSabor-2.3.1.apk`). O de release é gerado e assinado, e a impressão digital (SHA) da chave de release está cadastrada no Firebase (conferido em 01/12/2026). Ele não foi distribuído porque tem outra assinatura: quem tem o debug precisaria desinstalar ([DEPLOY.md, seção 4.2](DEPLOY.md)).

### 3.2 Por que não Play Store nem App Store

| Loja | Motivo |
|---|---|
| Google Play | Exige conta de desenvolvedor paga (taxa única de US$ 25) e, para conta pessoal nova, um teste fechado com pelo menos 12 testadores durante 14 dias antes da publicação. Não cabe no prazo da N2; a entrega equivalente é o APK assinado, instalado direto no celular |
| Apple App Store | O app é Android nativo (Kotlin + Jetpack Compose). Publicar na App Store exigiria uma versão iOS, um Mac com Xcode e a conta Apple Developer (US$ 99 por ano) |

### 3.3 Limitações do plano Free do Render

| Limitação | Efeito |
|---|---|
| Serviço dorme após ~15 min sem uso | Primeiro pedido leva até ~50 s; o app acorda o serviço de reservas ao abrir (CM-038) |
| Disco efêmero (serviço de reservas) | Reservas somem quando o serviço reinicia |
| Banco Free da API do catálogo | Expira após algumas semanas |

Configuração, variáveis de ambiente, incidentes e rollback: [DEPLOY.md](DEPLOY.md).

## 4. Manual x Automação

Conceito da aula: **manual** é o que depende de decisão ou intervenção humana (ex.: pull request, correção de código, teste de aceitação); **automação** é o que a máquina executa 100%, numa sequência bem definida de passos curtos (ex.: CI).

| Atividade no projeto | Modo | Quem executa | Evidência |
|---|---|---|---|
| Decidir o que muda e em qual versão; registrar o ID `CM-0XX` | Manual | Aluno | [Controle de Mudanças](CONTROLE_DE_MUDANCAS.md) |
| Escrever e corrigir o código; fazer os commits | Manual | Aluno | [Commits](https://github.com/Louback1903/rota-do-sabor/commits/main) |
| Abrir o pull request, preencher o checklist, revisar e mesclar | Manual | Aluno (autor e revisor) | [pull_request_template.md](../../.github/pull_request_template.md) · [Pull requests](https://github.com/Louback1903/rota-do-sabor/pulls?q=is%3Apr) |
| Testes, lint e build a cada push na `main` e a cada PR | **Automático** | GitHub Actions: jobs `build`, `backend`, `reservas-sd` | [ci.yml](../../.github/workflows/ci.yml) · [Actions](https://github.com/Louback1903/rota-do-sabor/actions) |
| Republicar o serviço no Render quando um push na `main` muda a pasta dele | **Automático** | Render (deploy contínuo) | [render.yaml](../../render.yaml) |
| Criar o serviço de reservas e cadastrar as variáveis de ambiente | Manual (uma vez) | Aluno, no painel do Render | [DEPLOY.md, seção 3](DEPLOY.md) |
| Criar a tag da versão e gerar o APK de release | Manual | Aluno (a chave de assinatura é secreta) | [DEPLOY.md, seção 4](DEPLOY.md) |
| Teste no aparelho (roteiro) | Manual | Desenvolvedor | [TESTE_DE_ACEITACAO.md, seção 6](TESTE_DE_ACEITACAO.md) |
| Teste simulado (30 perfis) | Automático na execução, disparado à mão | Script [simular30.js](teste_simulado/simular30.js) | [Quadro estatístico](teste_simulado/QUADRO_ESTATISTICO_TESTE_SIMULADO.pdf) |
| **Teste de aceitação** (aprova ou reprova a versão) | Manual | **Usuário final** | [TESTE_DE_ACEITACAO.md](TESTE_DE_ACEITACAO.md) |

## 5. Arquivos de configuração

| Arquivo | Função |
|---|---|
| [.github/workflows/ci.yml](../../.github/workflows/ci.yml) | CI: testes, lint e APK de debug (app); testes da API; testes do serviço de reservas |
| [.github/pull_request_template.md](../../.github/pull_request_template.md) | Checklist manual de cada PR |
| [render.yaml](../../render.yaml) | Blueprint: API, banco e referência do serviço de reservas |
| [app/build.gradle.kts](../../app/build.gradle.kts) | `versionName`/`versionCode`, assinatura, `SERVIDOR_URL` e `API_KEY` via `BuildConfig` |
| [backend/app/main.py](../../backend/app/main.py) | API do catálogo: `/restaurantes`, `/saude`, `/docs` |
| [backend/app/database.py](../../backend/app/database.py) | SQLite nos testes, PostgreSQL em produção (`DATABASE_URL`) |
| [backend-sd/src/chave.js](../../backend-sd/src/chave.js) | Leitura da `API_KEY` (variável de ambiente ou arquivo `.chave`), com trim |
| [.gitignore](../../.gitignore) | Mantém fora do Git `*.jks`, `keystore.properties`, `google-services.json`, `backend-sd/.chave` |
| [CHANGELOG.md](../../CHANGELOG.md) | Histórico curto por versão (Keep a Changelog) |

## 6. Testes e qualidade

| Verificação | Resultado |
|---|---|
| Testes automáticos | 101 = 45 do app + 8 da API do catálogo + 48 do serviço de reservas |
| Lint | 0 erros (só avisos de rotina) |
| CI | Executado em cada PR e em cada push na `main` ([Actions](https://github.com/Louback1903/rota-do-sabor/actions)) |
| Aparelho (Galaxy A25, Android 16) | Roteiros de 25 a 30/11; 2.1.0: 22 OK, 1 não testado, 0 falhas |
| 2.3.0 sem cabo (30/11) | Planta carregada da nuvem; reserva confirmada (servidor de 0 para 1 reserva) |
| 2.3.1 no aparelho (30/11) | Mapa com nomes e cartão do pino; perfil salvo após fechar e reabrir |
| Teste simulado (30/11) | 30 perfis fictícios, 157 requisições, 77/77 verificações; **não substitui** o usuário final |
| Aceitação com usuário final real | **Não feita** (caixa APROVADO desmarcada) |

Roteiro e registros: [TESTE_DE_ACEITACAO.md](TESTE_DE_ACEITACAO.md).

## 7. Pendências

| Item | Situação |
|---|---|
| PR #13 (2.3.1) | A abrir a partir de `feature/2.3.1-feedback` |
| Tags `v2.3.0` e `v2.3.1` | Criar depois do merge do PR #13 (`v2.3.0` no merge `ff761c4`) |
| Teste de aceitação com usuário final real | Pendente; perfis simulados não contam |
| Status das versões | 1.1.0 a 2.3.1 "Em revisão" até a aceitação |
| Distribuir o APK de release | Opcional: SHA já cadastrada; exige que os testadores desinstalem o debug |
| Play Store | Não publicada (seção 3.2) |
| Persistência das reservas na nuvem | Disco efêmero no plano Free |

## 8. Roteiro de apresentação

| Ordem | Abrir | Mostrar |
|---|---|---|
| 1 | [Repositório](https://github.com/Louback1903/rota-do-sabor) | Um repositório: app, servidores, documentos |
| 2 | [Network](https://github.com/Louback1903/rota-do-sabor/network) | Branch por mudança e merge |
| 3 | [Pull requests](https://github.com/Louback1903/rota-do-sabor/pulls?q=is%3Apr) (ex.: [#11](https://github.com/Louback1903/rota-do-sabor/pull/11)) | Descrição, checklist, CI |
| 4 | [Actions](https://github.com/Louback1903/rota-do-sabor/actions) | Parte automática (CI) |
| 5 | [Tags](https://github.com/Louback1903/rota-do-sabor/tags) | SemVer `v1.0.0` a `v2.2.0` (mais `v2.3.0` e `v2.3.1` após o PR #13) |
| 6 | [CONTROLE_DE_VERSOES.md](CONTROLE_DE_VERSOES.md) | Versões e alterações |
| 7 | [CONTROLE_DE_MUDANCAS.md](CONTROLE_DE_MUDANCAS.md) | Os 4 tipos de mudança |
| 8 | `/saude` dos dois serviços e o app no celular | Deploy no Render funcionando sem cabo |
| 9 | [TESTE_DE_ACEITACAO.md](TESTE_DE_ACEITACAO.md) | Parte manual: aceitação |

Abrir os dois `/saude` alguns minutos antes para acordar os serviços.

## 9. Outras cadeiras do mesmo projeto

| Cadeira | O que construiu | Relatório |
|---|---|---|
| Programação e Dispositivos Móveis (quinta) | O app Android: login Google, sessão, SQLite, Firebase, API, mapa | [docs/quinta](../quinta/README.md) |
| Sistemas Distribuídos (sexta) | Serviço de reservas com balanceador, 3 cópias e segurança do Firebase | [docs/sexta](../sexta/README.md) |

## 10. Glossário

| Termo | Definição curta |
|---|---|
| Git | Programa que guarda o histórico de todas as versões do código |
| Commit | Registro de uma alteração, com mensagem e um código único (hash) |
| Branch | Ramo de trabalho separado da `main`, onde a mudança é feita sem afetar o que funciona |
| Pull request (PR) | Pedido para juntar um branch na `main`, com revisão e CI antes |
| Merge | Junção de um branch na `main` |
| Tag | Etiqueta fixa num commit que marca uma versão (ex.: `v2.2.0`) |
| SemVer | Numeração `MAJOR.MINOR.PATCH`: grande mudança, função nova, correção |
| CI | Integração contínua: testes, lint e build feitos pela máquina a cada mudança |
| Lint | Análise automática do código que aponta erros e más práticas |
| Build | Compilação e empacotamento (ex.: gerar o APK) |
| Deploy | Publicação do software para uso |
| Blueprint | `render.yaml`: serviços do Render descritos em arquivo |
| Health check | Rota (`/saude`) que indica se o serviço está no ar |
| Variável de ambiente | Configuração lida fora do código (ex.: `API_KEY`) |
| Rollback | Voltar à última versão estável |
| APK assinado | Instalador Android marcado com a chave digital do autor |
| Rastreabilidade | Seguir uma mudança do pedido até o código publicado |
| Teste de aceitação | O usuário final usa a versão e decide se aprova ou reprova |
| Manual x automação | Com decisão humana x executado 100% pela máquina |

## 11. Referências

- CHACON, S.; STRAUB, B. *Pro Git*. 2. ed. Apress, 2014. Disponível em: https://git-scm.com/book/pt-br/v2.
- PRESTON-WERNER, T. *Versionamento Semântico 2.0.0*. Disponível em: https://semver.org/lang/pt-BR/.
- LACAN, O. *Keep a Changelog*. Disponível em: https://keepachangelog.com/pt-BR/1.1.0/.
- GITHUB. *GitHub Actions documentation*. Disponível em: https://docs.github.com/actions.
- RENDER. *Render documentation*. Disponível em: https://render.com/docs.

---

[Relatório](README.md) · [Controle de Versões](CONTROLE_DE_VERSOES.md) · [Controle de Mudanças](CONTROLE_DE_MUDANCAS.md) · [Deploy](DEPLOY.md) · [Teste de Aceitação](TESTE_DE_ACEITACAO.md) · [Página inicial](../../README.md)
