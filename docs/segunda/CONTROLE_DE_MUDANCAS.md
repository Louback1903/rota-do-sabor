# Documento de Controle de Mudanças — Rota do Sabor

[Relatório](README.md) · [Controle de Versões](CONTROLE_DE_VERSOES.md) · [Controle de Mudanças](CONTROLE_DE_MUDANCAS.md) · [Deploy](DEPLOY.md) · [Teste de Aceitação](TESTE_DE_ACEITACAO.md) · [Página inicial](../../README.md)

Objetivo: registrar cada mudança do projeto (ID, data, tipo, arquivos, versão, status e evidência no Git), do pedido até a versão em que entrou.

## Em poucas palavras

- Toda mudança ganha um **ID** (`CM-001`, `CM-002`...) e é classificada nos **4 tipos pedidos**: Interface (layout, cor e texto), Back-end (banco de dados e API), Correção de bugs e Adição de funcionalidades.
- Cada linha diz **o que mudou, quando, em quais arquivos, em qual versão** e **onde está a prova** no GitHub (pull request e commit, clicáveis).
- Foram **39 mudanças** registradas entre a 1.0.0 e a 2.3.1. O total por tipo está na seção 6.

## Resumo

| Campo | Valor |
|---|---|
| Projeto | Rota do Sabor (app Android + API do catálogo + serviço de reservas) |
| Disciplina | Configuração e Manutenção de Sistemas Cloud — Projeto N2 |
| IDs usados | CM-001 a CM-041 |
| Mudanças registradas | 39 (CM-011 e CM-036 são só planejadas) |
| Versões cobertas | 1.0.0 a 2.3.1 |
| Status | CM-001 a CM-009: Concluída · CM-010 a CM-041: Em revisão (mescladas; falta o teste de aceitação) |
| Última atualização | 2026-12-01 |
| Documentos ligados | [Controle de Versões](CONTROLE_DE_VERSOES.md) · [CHANGELOG.md](../../CHANGELOG.md) · [Teste de Aceitação](TESTE_DE_ACEITACAO.md) · [Deploy](DEPLOY.md) |

## 1. Tipos de mudança

Os quatro primeiros tipos são os exigidos pelo professor; Configuração é um complemento para manter rastro de build, CI e segurança.

| Tipo (como aparece na tabela) | Escopo | Exemplos |
|---|---|---|
| **Interface** | Layout, cor, texto | Paleta Terra do Cariri (CM-001), aba Mapa (CM-019) |
| **Back-end** | Banco de dados e API | API no Render (CM-010), serviço de reservas (CM-026) |
| **Correção de bug** | Defeito existente corrigido | Aba Home mostrando o Perfil (CM-013) |
| **Funcionalidade** | Adição de funcionalidade para o usuário | Login com Google (CM-014), área do restaurante (CM-035) |
| Configuração (complemento) | Versão, build, CI, segurança; sem efeito visível | `versionName` SemVer (CM-009), regras do Firestore (CM-030) |

- Mudança **mista** tem mais de um tipo (ex.: "Interface + Correção de bug") e conta em cada um (seção 6).
- O ID `CM-0XX` é a chave de **rastreabilidade** (seguir a mudança do pedido até o código publicado).

## 2. Rastreabilidade

O mesmo ID aparece em todos os artefatos abaixo.

```text
CM-039
  |-- CONTROLE_DE_MUDANCAS.md   linha CM-039 (tipo, arquivos, status)
  |-- CONTROLE_DE_VERSOES.md    versão 2.3.0 -> "Corrigido ... (CM-039)"
  |-- CHANGELOG.md              [2.3.0] -> Corrigido (CM-039)
  |-- commit                    ad43994 "fix: ignora espacos ... API_KEY (Render) - CM-039"
  `-- pull request              #11 (fix/chave-render) e #12 (fix/url-render)
```

```bash
# lista os commits de uma mudança
git log --oneline --grep "CM-039" main
```

## 3. Fluxo de uma mudança

Cada mudança passa pelas etapas abaixo. São automáticos o passo 4 (CI) e a republicação dos serviços no Render (parte do passo 7); o resto depende de decisão humana.

| Passo | Ação | Responsável | Modo |
|---|---|---|---|
| 1 | Pedido (usuário, dono de restaurante, professor ou aluno) | Pessoa | Manual |
| 2 | Decisão: entra ou não, em qual versão (SemVer); registro do ID | Aluno | Manual |
| 3 | **Branch** (ramo isolado: `feature/`, `fix/`, `docs/`, `chore/`) e **commits** citando o ID | Aluno | Manual |
| 4 | **CI** (integração contínua): testes, **lint** (análise estática) e build a cada push/PR | GitHub Actions ([ci.yml](../../.github/workflows/ci.yml)) | Automático |
| 5 | Revisão do **pull request** com o [checklist](../../.github/pull_request_template.md) e **merge** na `main` | Aluno / revisor | Manual |
| 6 | Registro nos documentos e **tag** da versão | Aluno | Manual |
| 7 | **Deploy**: Render republica a cada push na `main` que muda a pasta do serviço; APK de release gerado pelo aluno | Render + aluno | Automático (Render) + manual (APK) ([DEPLOY.md](DEPLOY.md)) |
| 8 | Teste de aceitação ([TESTE_DE_ACEITACAO.md](TESTE_DE_ACEITACAO.md)): aprovada → Concluída; reprovada → nova mudança | Usuário final | Manual |

```text
pedido -> CM-0XX -> branch -> commits -> pull request -> CI verde -> revisão -> merge -> tag -> deploy -> aceitação
```

## 4. Status de uma mudança

| Status | Critério |
|---|---|
| Planejada | Registrada, ainda não feita |
| Em revisão | Implementada e revisada em pull request (mesclada ou aguardando o merge); falta o teste de aceitação |
| Aprovada | Passou na revisão e no teste de aceitação |
| Concluída | Faz parte de uma versão lançada |
| Rejeitada | Decidiu-se não fazer |

## 5. Registro de mudanças

Links: PR = pull request no GitHub; código de 7 letras = commit. Os branches já mesclados foram apagados do GitHub em 01/12/2026; o PR e o commit guardam o histórico.

### 5.1 Versão 1.0.0 (antes do Git)

CM-001 a CM-008 foram feitas antes do Git (set–out/2026), sem commit próprio e com data aproximada pela data dos arquivos.

| ID | Data | Tipo | Descrição | Arquivos | Versão | Status | Evidência |
|---|---|---|---|---|---|---|---|
| CM-001 | out/2026 (aprox.) | Interface (cor) | Paleta "Terra do Cariri" (terracota, oliva, dourado) nos temas claro e escuro; contraste de texto acima de 4,5:1 | `ui/theme/Color.kt`, `Theme.kt`, `res/values*/themes.xml` | 1.0.0 | Concluída | Tag [`baseline-aprovado`](https://github.com/Louback1903/rota-do-sabor/tree/baseline-aprovado) |
| CM-002 | out/2026 (aprox.) | Interface (layout, texto) | Logomarca "Rota do Sabor" e ícone do app | `screens/LogoRotaDoSabor.kt`, `res/drawable/ic_logo_rota_do_sabor.xml`, `ic_launcher_*` | 1.0.0 | Concluída | Tag [`baseline-aprovado`](https://github.com/Louback1903/rota-do-sabor/tree/baseline-aprovado) |
| CM-003 | out/2026 (aprox.) | Interface (layout) | Fotos reais dos 14 restaurantes (capa e galeria) no lugar das imagens de exemplo | `model/Fotos.kt`, `res/drawable/*.jpg` | 1.0.0 | Concluída | Tag [`baseline-aprovado`](https://github.com/Louback1903/rota-do-sabor/tree/baseline-aprovado) |
| CM-004 | out/2026 (aprox.) | Funcionalidade | Reserva de mesa (dia, horário, tipo de mesa); "Minhas reservas" no Perfil com cancelamento | `screens/ReservationScreen.kt`, `model/Reserva.kt`, `state/AppState.kt` | 1.0.0 | Concluída | Tag [`baseline-aprovado`](https://github.com/Louback1903/rota-do-sabor/tree/baseline-aprovado) |
| CM-005 | out/2026 (aprox.) | Funcionalidade | Perfil: editar nome, telefone e endereço; adicionar, alterar e remover foto da galeria | `screens/ProfileScreen.kt`, `screens/FotoDePerfil.kt`, `state/AppState.kt` | 1.0.0 | Concluída | Tag [`baseline-aprovado`](https://github.com/Louback1903/rota-do-sabor/tree/baseline-aprovado) |
| CM-006 | out/2026 (aprox.) | Funcionalidade | "Como chegar": rota no Google Maps, com opção de Waze | `screens/ComoChegar.kt`, `screens/DetailsScreen.kt` | 1.0.0 | Concluída | Tag [`baseline-aprovado`](https://github.com/Louback1903/rota-do-sabor/tree/baseline-aprovado) |
| CM-007 | out/2026 (aprox.) | Interface + Funcionalidade | Botões de login social (Google, Facebook, Apple) em Login e Cadastro | `screens/BotaoLoginSocial.kt`, `LoginScreen.kt`, `RegisterScreen.kt`, `res/drawable/ic_login_*.xml` | 1.0.0 | Concluída | Tag [`baseline-aprovado`](https://github.com/Louback1903/rota-do-sabor/tree/baseline-aprovado) |
| CM-008 | out/2026 (aprox.) | Correção de bug | Logout esvazia a pilha de telas (`popUpTo(0)`) e limpa foto, perfil, favoritos e reservas; Voltar não reabre telas da sessão anterior | `navigation/AppNavigation.kt`, `state/AppState.kt` | 1.0.0 | Concluída | Tag [`baseline-aprovado`](https://github.com/Louback1903/rota-do-sabor/tree/baseline-aprovado) |
| CM-009 | 2026-10-28 | Configuração | `versionName` "1.0" → "1.0.0" (SemVer); assinatura de release opcional, lida de `keystore.properties` (fora do Git); documentos do N2, CI (`ci.yml`, job `build`) e modelo de pull request; sem mudança visual | `app/build.gradle.kts`, `.github/workflows/ci.yml`, `.github/pull_request_template.md`, `docs/`, `CHANGELOG.md`, `README.md` | 1.0.0 | Concluída | [`b76f894`](https://github.com/Louback1903/rota-do-sabor/commit/b76f894), [`56a81d6`](https://github.com/Louback1903/rota-do-sabor/commit/56a81d6) |

### 5.2 Versões 1.1.0 e 1.1.1 (API no Render e primeira correção)

| ID | Data | Tipo | Descrição | Arquivos | Versão | Status | Evidência |
|---|---|---|---|---|---|---|---|
| CM-010 | 2026-11-22 | Back-end (BD + API) | API FastAPI + PostgreSQL no Render (`https://rota-do-sabor-api.onrender.com`) com os 14 restaurantes e as reservas (por e-mail); o app lê a lista e grava/cancela reservas pela API e, sem resposta, usa os dados do aparelho; CI ganha o job `backend`. Sem mudança visual | `backend/`, `render.yaml`, `.github/workflows/ci.yml`, `app/.../data/*`, `state/AppState.kt`, `navigation/AppNavigation.kt`, `AndroidManifest.xml`, `app/build.gradle.kts` | 1.1.0 | Em revisão | [PR #1](https://github.com/Louback1903/rota-do-sabor/pull/1) ([`e905934`](https://github.com/Louback1903/rota-do-sabor/commit/e905934), [`c2658d3`](https://github.com/Louback1903/rota-do-sabor/commit/c2658d3), [`df8a78b`](https://github.com/Louback1903/rota-do-sabor/commit/df8a78b)) |
| CM-012 | 2026-11-23 | Configuração | `versionName` 1.1.0, `versionCode` 2; documentos atualizados | `app/build.gradle.kts`, `docs/`, `CHANGELOG.md` | 1.1.0 | Em revisão | [PR #2](https://github.com/Louback1903/rota-do-sabor/pull/2) ([`0302b49`](https://github.com/Louback1903/rota-do-sabor/commit/0302b49)) |
| CM-013 | 2026-11-25 | Correção de bug | Após "Ver minhas reservas", a aba Home mostrava o Perfil (só o Voltar resolvia); defeito existia desde a 1.0.0, achado no Galaxy A25. Corrigido e retestado no aparelho, demais abas inalteradas | `navigation/BottomBar.kt`, `app/build.gradle.kts` (1.1.1) | 1.1.1 | Em revisão | [PR #3](https://github.com/Louback1903/rota-do-sabor/pull/3) ([`40d274b`](https://github.com/Louback1903/rota-do-sabor/commit/40d274b)) |

### 5.3 Versão 2.0.0 (base trocada pela versão da quinta)

Código do app da disciplina de quinta ("versão 2.0", 22/10 a 25/11/2026), integrado em 26/11/2026 pelo branch `feature/base-quinta-2.0.0`, com o visual aprovado mantido ([relatório da quinta](../quinta/README.md)).

| ID | Data | Tipo | Descrição | Arquivos | Versão | Status | Evidência |
|---|---|---|---|---|---|---|---|
| CM-014 | 2026-11-26 | Funcionalidade | Login Google real: Credential Manager → token de identidade → **FirebaseAuth** (nome, e-mail e foto no Perfil). Facebook e Apple continuam em demonstração | `auth/AuthRepository.kt`, `auth/AuthViewModel.kt`, `screens/LoginScreen.kt`, `screens/FotoDePerfil.kt` | 2.0.0 | Em revisão | [PR #4](https://github.com/Louback1903/rota-do-sabor/pull/4) ([`1b327be`](https://github.com/Louback1903/rota-do-sabor/commit/1b327be)) |
| CM-015 | 2026-11-26 | Funcionalidade | Sessão persistente: reabrir o app vai direto à Home; "Sair" encerra a sessão, desconecta do Google e esvazia a pilha de telas | `data/SessaoRepository.kt`, `auth/AuthViewModel.kt`, `navigation/AppNavigation.kt` | 2.0.0 | Em revisão | [PR #4](https://github.com/Louback1903/rota-do-sabor/pull/4) ([`1b327be`](https://github.com/Louback1903/rota-do-sabor/commit/1b327be)) |
| CM-016 | 2026-11-26 | Back-end (BD local) | **SQLite** `rotadosabor.db` (tabelas `perfil`, `favoritos`, `reservas`, `cache_api`): favoritos, reservas, perfil e foto persistem após fechar o app | `data/BancoLocal.kt`, `state/Armazenamento.kt`, `state/AppState.kt`, `viewmodel/AppViewModel.kt` | 2.0.0 | Em revisão | [PR #4](https://github.com/Louback1903/rota-do-sabor/pull/4) ([`1b327be`](https://github.com/Louback1903/rota-do-sabor/commit/1b327be)) |
| CM-017 | 2026-11-26 | Back-end (BD nuvem) | **Firestore**: com login Google, cada mudança vai para `usuarios/{uid}` e `usuarios/{uid}/reservas`; os dados voltam no próximo login com a mesma conta | `data/NuvemRepository.kt`, `data/ArmazenamentoCombinado.kt`, `data/Firebase.kt` | 2.0.0 | Em revisão | [PR #4](https://github.com/Louback1903/rota-do-sabor/pull/4) ([`1b327be`](https://github.com/Louback1903/rota-do-sabor/commit/1b327be)) |
| CM-018 | 2026-11-26 | Back-end (API) | Lista: API do Render → cache no SQLite → lista fixa. Reservas saem da API do Render e passam a SQLite + Firestore (as rotas de reserva da API continuam no ar, sem uso pelo app) | `data/RestauranteRepository.kt` (removidos `data/ApiRotaDoSabor.kt`, `ApiJson.kt`, `SincronizadorReservas.kt`) | 2.0.0 | Em revisão | [PR #4](https://github.com/Louback1903/rota-do-sabor/pull/4) ([`1b327be`](https://github.com/Louback1903/rota-do-sabor/commit/1b327be)) |
| CM-019 | 2026-11-26 | Interface (layout) + Funcionalidade | Aba Mapa (OpenStreetMap, sem chave de API) com um pino por restaurante que abre os Detalhes; barra inferior de 4 para 5 abas | `screens/MapaScreen.kt`, `navigation/BottomBar.kt`, `res/drawable/ic_pino_mapa.xml`, `model/DadosRestaurantes.kt` | 2.0.0 | Em revisão | [PR #4](https://github.com/Louback1903/rota-do-sabor/pull/4) ([`1b327be`](https://github.com/Louback1903/rota-do-sabor/commit/1b327be)) |
| CM-020 | 2026-11-26 | Interface (texto) | Origem dos dados na tela: Home ("Lista atualizada pelo servidor" / "Sem conexão: mostrando a última lista salva" + "Tentar de novo"); Perfil ("Dados salvos neste aparelho" / "Conta Google · dados salvos no aparelho e na nuvem"); Login ("Entrando com o Google...") | `screens/HomeScreen.kt`, `screens/ProfileScreen.kt`, `screens/LoginScreen.kt` | 2.0.0 | Em revisão | [PR #4](https://github.com/Louback1903/rota-do-sabor/pull/4) ([`1b327be`](https://github.com/Louback1903/rota-do-sabor/commit/1b327be)) |
| CM-021 | 2026-11-26 | Configuração | `versionName` 2.0.0, `versionCode` 4 (MAJOR: login real); Firebase só ativa com `google-services.json` (fora do Git; o CI compila sem ele); assinatura de release mantida; config de rede da API local de debug removida; CM-013 reaplicada | `app/build.gradle.kts`, `build.gradle.kts`, `gradle/libs.versions.toml`, `.gitignore`, `navigation/BottomBar.kt` | 2.0.0 | Em revisão | [PR #4](https://github.com/Louback1903/rota-do-sabor/pull/4) ([`1b327be`](https://github.com/Louback1903/rota-do-sabor/commit/1b327be)) |

### 5.4 Versão 2.0.1 (correções do teste no Galaxy A25 em 26/11/2026)

| ID | Data | Tipo | Descrição | Arquivos | Versão | Status | Evidência |
|---|---|---|---|---|---|---|---|
| CM-022 | 2026-11-26 | Correção de bug | Busca: "cafe" não achava "Café" e "kojima " (espaço no fim) dava "Nenhum resultado". Agora ignora acentos, maiúsculas e espaços nas pontas (nome, categoria, bairro); 5 testes novos | `model/Busca.kt` (novo), `screens/SearchScreen.kt`, `test/.../BuscaTest.kt` | 2.0.1 | Em revisão | [PR #5](https://github.com/Louback1903/rota-do-sabor/pull/5) ([`3d401ef`](https://github.com/Louback1903/rota-do-sabor/commit/3d401ef)) |
| CM-023 | 2026-11-26 | Correção de bug + Interface (cor) | Tema claro: relógio e ícones da barra de status quase invisíveis sobre o fundo creme. Agora escuros no tema claro e claros no escuro; defeito já existia no app aprovado | `ui/theme/Theme.kt` | 2.0.1 | Em revisão | [PR #5](https://github.com/Louback1903/rota-do-sabor/pull/5) ([`3d401ef`](https://github.com/Louback1903/rota-do-sabor/commit/3d401ef)) |
| CM-024 | 2026-11-26 | Correção de bug | Girar o celular apagava busca, categoria, e-mail (login e cadastro), dia/horário/mesa e menu "Como chegar". Agora o estado é mantido; senhas não são guardadas, de propósito | `screens/SearchScreen.kt`, `HomeScreen.kt`, `LoginScreen.kt`, `RegisterScreen.kt`, `ReservationScreen.kt`, `DetailsScreen.kt`, `model/Reserva.kt` | 2.0.1 | Em revisão | [PR #5](https://github.com/Louback1903/rota-do-sabor/pull/5) ([`3d401ef`](https://github.com/Louback1903/rota-do-sabor/commit/3d401ef)) |
| CM-025 | 2026-11-26 | Configuração | `versionName` 2.0.1, `versionCode` 5 | `app/build.gradle.kts` | 2.0.1 | Em revisão | [PR #5](https://github.com/Louback1903/rota-do-sabor/pull/5) ([`3d401ef`](https://github.com/Louback1903/rota-do-sabor/commit/3d401ef)) |

### 5.5 Versão 2.1.0 (projeto único das 3 disciplinas)

O serviço de reservas veio da cadeira de sexta ([relatório de Sistemas Distribuídos](../sexta/README.md)).

| ID | Data | Tipo | Descrição | Arquivos | Versão | Status | Evidência |
|---|---|---|---|---|---|---|---|
| CM-026 | 2026-11-27 | Back-end (API) | Serviço de reservas `backend-sd/` (Node.js + Express, origem: cadeira de sexta): balanceador na porta 3000 com rodízio, health check e failover entre 3 cópias; banco único com transação (duplicada → 409); token do Firebase validado (falso/vencido → 401); `X-API-Key`; limite de pedidos (429). 38 testes | `backend-sd/src/*.js`, `backend-sd/test/*.js` | 2.1.0 | Em revisão | [PR #6](https://github.com/Louback1903/rota-do-sabor/pull/6) ([`b4a937a`](https://github.com/Louback1903/rota-do-sabor/commit/b4a937a)) |
| CM-027 | 2026-11-27 | Funcionalidade + Back-end | App reserva e cancela pelo serviço de reservas com o token do login Google e traz as reservas da conta ao entrar; o servidor decide se a mesa está livre. Sem conexão com o servidor a reserva não é feita; confirmada, fica no SQLite e, com Google, no Firestore | `data/ReservaRepository.kt`, `data/ReservasApi.kt`, `data/Resiliencia.kt` (novos), `data/Firebase.kt`, `viewmodel/AppViewModel.kt`, `state/AppState.kt`, `navigation/AppNavigation.kt`, `model/Reserva.kt` | 2.1.0 | Em revisão | [PR #6](https://github.com/Louback1903/rota-do-sabor/pull/6) ([`47f761a`](https://github.com/Louback1903/rota-do-sabor/commit/47f761a)) |
| CM-028 | 2026-11-27 | Back-end (API) | Lista de restaurantes com retry: até 3 tentativas com espera crescente (2 s, 4 s), depois a última lista salva | `data/RestauranteRepository.kt` | 2.1.0 | Em revisão | [PR #6](https://github.com/Louback1903/rota-do-sabor/pull/6) ([`47f761a`](https://github.com/Louback1903/rota-do-sabor/commit/47f761a)) |
| CM-029 | 2026-11-27 | Interface (texto) | Textos da reserva pelo servidor: "Reservando...", "A mesa é conferida no servidor na hora de confirmar", mensagens de 409 e de sem conexão; aviso no Perfil quando o cancelamento não chega ao servidor | `screens/ReservationScreen.kt`, `screens/ProfileScreen.kt` | 2.1.0 | Em revisão | [PR #6](https://github.com/Louback1903/rota-do-sabor/pull/6) ([`47f761a`](https://github.com/Louback1903/rota-do-sabor/commit/47f761a)) |
| CM-030 | 2026-11-27 | Configuração (segurança) | Regras do Firestore em `firebase/firestore.rules` (cada pessoa só acessa os próprios dados; campos validados); guia para publicar as regras e restringir a chave de API; URL do balanceador e chave do app via `BuildConfig` (chave fora do Git); HTTP sem TLS só no build de debug | `firebase/firestore.rules`, `docs/sexta/PASSO_A_PASSO_FIREBASE_SEXTA.md`, `app/build.gradle.kts`, `app/src/debug/AndroidManifest.xml` | 2.1.0 | Em revisão | [PR #6](https://github.com/Louback1903/rota-do-sabor/pull/6) ([`eeda0f2`](https://github.com/Louback1903/rota-do-sabor/commit/eeda0f2); guia em [`98d6906`](https://github.com/Louback1903/rota-do-sabor/commit/98d6906)); regras publicadas: [PR #8](https://github.com/Louback1903/rota-do-sabor/pull/8) ([`4c3d9a6`](https://github.com/Louback1903/rota-do-sabor/commit/4c3d9a6)) |
| CM-031 | 2026-11-27 | Configuração | Projeto único das 3 disciplinas: documentos em `docs/quinta`, `docs/segunda`, `docs/sexta`; CI com o job do serviço de reservas; `.gitignore` cobre `backend-sd/`; `versionName` 2.1.0, `versionCode` 6 | `docs/`, `.github/workflows/ci.yml`, `.gitignore`, `app/build.gradle.kts`, `README.md` | 2.1.0 | Em revisão | [PR #6](https://github.com/Louback1903/rota-do-sabor/pull/6) ([`98d6906`](https://github.com/Louback1903/rota-do-sabor/commit/98d6906), [`310eef3`](https://github.com/Louback1903/rota-do-sabor/commit/310eef3); CI e `.gitignore` em [`b4a937a`](https://github.com/Louback1903/rota-do-sabor/commit/b4a937a); versão em [`eeda0f2`](https://github.com/Louback1903/rota-do-sabor/commit/eeda0f2)) |
| CM-032 | 2026-11-27 | Correção de bug | Reserva antiga (2.0, só no aparelho) podia ter o mesmo número de uma nova do servidor: a nova apagava a antiga e cancelar a antiga podia cancelar a outra. Agora "Minhas reservas" espelha o servidor e o cancelamento confere antes de apagar | `state/AppState.kt` (`espelharServidor`), `model/Reserva.kt` (`mesmaQue`), `viewmodel/AppViewModel.kt`, `SistemasDistribuidosTest.kt` | 2.1.0 | Em revisão | [PR #6](https://github.com/Louback1903/rota-do-sabor/pull/6) ([`33e9bfd`](https://github.com/Louback1903/rota-do-sabor/commit/33e9bfd)) |

### 5.6 Versão 2.2.0 (área do restaurante)

| ID | Data | Tipo | Descrição | Arquivos | Versão | Status | Evidência |
|---|---|---|---|---|---|---|---|
| CM-033 | 2026-11-29 | Interface (texto) | Mensagem do 409: "Essa mesa já está reservada nesse dia e horário. Escolha outra mesa ou horário." (antes dizia "por outra pessoa", errado quando a própria pessoa repetia) | `backend-sd/src/app.js`, `backend-sd/test/api.test.js` | 2.2.0 | Em revisão | Planejada: [PR #8](https://github.com/Louback1903/rota-do-sabor/pull/8) ([`06832b9`](https://github.com/Louback1903/rota-do-sabor/commit/06832b9)); feita: [PR #9](https://github.com/Louback1903/rota-do-sabor/pull/9) ([`c382c4c`](https://github.com/Louback1903/rota-do-sabor/commit/c382c4c)) |
| CM-034 | 2026-11-29 | Back-end (API) | Área do restaurante no serviço de reservas (origem: CM-011): login do dono com hash scrypt + sal; sessão no banco compartilhado (qualquer cópia valida); planta do salão; reserva por mesa (1 por dia/horário, na mesma transação); dono só acessa o próprio restaurante (403); cadastro por `npm run conta-restaurante`; migração em transação. 9 testes novos | `backend-sd/src/salao.js`, `contasTeste.json`, `contaRestaurante.js` (novos), `backend-sd/src/app.js`, `backend-sd/test/salao.test.js` | 2.2.0 | Em revisão | [PR #9](https://github.com/Louback1903/rota-do-sabor/pull/9) ([`c382c4c`](https://github.com/Louback1903/rota-do-sabor/commit/c382c4c)) |
| CM-035 | 2026-11-29 | Funcionalidade + Interface | App: "Sou restaurante parceiro" → painel com abas Reservas e Salão e mesas (arrastar, criar, renomear, mudar lugares, remover, ocupada 15/30/45/60 min); cliente escolhe a mesa na planta e informa quantas pessoas vão (sem servidor, volta a lista antiga com aviso). `versionName` 2.2.0, `versionCode` 7; 7 testes novos (`SalaoTest`) | `screens/DonoLoginScreen.kt`, `screens/DonoScreen.kt`, `screens/PlantaDoSalao.kt`, `viewmodel/DonoViewModel.kt`, `data/SalaoApi.kt`, `model/Salao.kt` (novos), `screens/ReservationScreen.kt`, `screens/LoginScreen.kt`, `navigation/AppNavigation.kt`, `data/ReservasApi.kt`, `data/ReservaRepository.kt`, `viewmodel/AppViewModel.kt`, `model/Reserva.kt` | 2.2.0 | Em revisão | [PR #9](https://github.com/Louback1903/rota-do-sabor/pull/9) ([`c382c4c`](https://github.com/Louback1903/rota-do-sabor/commit/c382c4c)) |

| Detalhe | Conteúdo |
|---|---|
| CM-034: senha | Guardada só como hash scrypt com sal; nunca em texto |
| CM-034: planta | Mesas com posição, lugares e tempo de espera |
| CM-034: migração em transação | Achado nos testes: cópias subindo juntas num banco novo disputavam a criação das colunas |
| CM-034: contas de teste | [RESTAURANTE_TESTE.md](../RESTAURANTE_TESTE.md) |
| CM-035: aba Reservas | Dia, quem reservou, quantas mesas, horário, pessoas, cancelar |
| CM-035: planta do cliente | Mesas já reservadas aparecem apagadas |

### 5.7 Versão 2.3.0 (reservas na nuvem, app sem cabo)

Motivo: na 2.2.0 o serviço de reservas rodava só no PC e o celular o alcançava pelo cabo USB (`adb reverse`), o que não serve para a apresentação pública de 03/12/2026.

| ID | Data | Tipo | Descrição | Arquivos | Versão | Status | Evidência |
|---|---|---|---|---|---|---|---|
| CM-037 | 2026-11-30 | Back-end (API) + Configuração | Serviço de reservas no Render: balanceador + 3 cópias num só serviço (`npm run cluster`), chave via `API_KEY`, health check `/saude` (descrito em `render.yaml`; criado no painel como Web Service). Limite de pedidos conta pelo IP real (`X-Forwarded-For`, ativado por `CONFIAR_PROXY=1`), senão o público inteiro dividiria 300 pedidos/min; 1 teste novo (48 no serviço) | `render.yaml`, `backend-sd/src/balanceador.js`, `backend-sd/src/cluster.js`, `backend-sd/test/balanceador.test.js` | 2.3.0 | Em revisão | [PR #10](https://github.com/Louback1903/rota-do-sabor/pull/10) ([`2f73b35`](https://github.com/Louback1903/rota-do-sabor/commit/2f73b35)) |
| CM-038 | 2026-11-30 | Configuração + Back-end (API) | App aponta para a nuvem: `SERVIDOR_URL` padrão `https://rota-do-sabor-reservas-b0yd.onrender.com` (demo no PC: `-PservidorUrl=http://127.0.0.1:3000`); ao abrir, chama `GET /saude` para acordar o serviço; tempo limite dos pedidos de 3–4 s para 8 s; `versionName` 2.3.0, `versionCode` 8 | `app/build.gradle.kts`, `data/ReservasApi.kt`, `data/SalaoApi.kt`, `viewmodel/AppViewModel.kt` | 2.3.0 | Em revisão | [PR #10](https://github.com/Louback1903/rota-do-sabor/pull/10) ([`2f73b35`](https://github.com/Louback1903/rota-do-sabor/commit/2f73b35)); endereço final: [PR #12](https://github.com/Louback1903/rota-do-sabor/pull/12) |
| CM-039 | 2026-11-30 | Correção de bug + Configuração + Back-end (API) | (1) O servidor faz trim da `API_KEY`, que o painel do Render pode guardar com espaço ou quebra de linha (causava 401). (2) `rota-do-sabor-reservas.onrender.com` pertence a outra conta; o Render atribuiu o sufixo `-b0yd` e o app passou a usá-lo | `backend-sd/src/chave.js`, `app/build.gradle.kts`, `docs/segunda/DEPLOY.md` | 2.3.0 | Em revisão | [PR #11](https://github.com/Louback1903/rota-do-sabor/pull/11) ([`ad43994`](https://github.com/Louback1903/rota-do-sabor/commit/ad43994)), [PR #12](https://github.com/Louback1903/rota-do-sabor/pull/12) ([`3be54b0`](https://github.com/Louback1903/rota-do-sabor/commit/3be54b0)) |

Evidência da 2.3.0 no aparelho: Galaxy A25 sem cabo (`adb reverse` removido), planta do salão carregada da nuvem e reserva confirmada (servidor de 0 para 1 reserva).

### 5.8 Versão 2.3.1 (feedback dos testadores)

Motivo: pessoas que receberam o APK 2.3.0 relataram mapa difícil de ler, pinos sem nome e perfil que "não salvava".

| ID | Data | Tipo | Descrição | Arquivos | Versão | Status | Evidência |
|---|---|---|---|---|---|---|---|
| CM-040 | 2026-11-30 | Interface + Correção de bug | Feedback de testadores: mapa "com cara de antigo" e pinos sem nome. Fundo trocado do OpenStreetMap padrão para o mapa de ruas da Esri (World Street Map, sem chave de API); nome do restaurante numa etiqueta abaixo do pino a partir do zoom 15; tocar no pino abre um cartão (nome, categoria, bairro, "Ver restaurante") | `screens/MapaScreen.kt` | 2.3.1 | Em revisão | PR [#13](https://github.com/Louback1903/rota-do-sabor/pull/13) (commit [`e5e5306`](https://github.com/Louback1903/rota-do-sabor/commit/e5e5306), merge [`ee9e52f`](https://github.com/Louback1903/rota-do-sabor/commit/ee9e52f)) |
| CM-041 | 2026-11-30 | Correção de bug + Back-end (banco de dados) | Feedback de testadores: "Salvar dados" do Perfil parecia não gravar telefone e endereço. Causas: teclado cobria o botão, confirmação discreta e a junção com a nuvem podia devolver o dado antigo. Correção: `imePadding()`, aviso "Dados salvos" e botão "Dados salvos ✓"; perfil ganha `atualizadoEm` (SQLite versão 2 via `ALTER TABLE`, Firestore) e o mais recente vence; 1 teste novo (45 no app); `versionName` 2.3.1, `versionCode` 9 | `screens/ProfileScreen.kt`, `state/AppState.kt`, `state/Armazenamento.kt`, `data/BancoLocal.kt`, `data/NuvemRepository.kt`, `PersistenciaTest.kt`, `app/build.gradle.kts` | 2.3.1 | Em revisão | PR [#13](https://github.com/Louback1903/rota-do-sabor/pull/13) (commit [`e5e5306`](https://github.com/Louback1903/rota-do-sabor/commit/e5e5306), merge [`ee9e52f`](https://github.com/Louback1903/rota-do-sabor/commit/ee9e52f)) |

Evidência da 2.3.1 no aparelho (Galaxy A25): mapa da Esri carregado; toque no pino abre o cartão "Kojima · Japonesa · Pina"; nome aparece no zoom 15; endereço salvo continua após fechar e reabrir o app; apagar o endereço também fica salvo; 45 testes do app passando.

## 6. Resumo por tipo

### 6.1 Por versão

| Tipo | 1.0.0 | 1.1.0 | 1.1.1 | 2.0.0 | 2.0.1 | 2.1.0 | 2.2.0 | 2.3.0 | 2.3.1 |
|---|---|---|---|---|---|---|---|---|---|
| Interface | 4 (CM-001, 002, 003, 007) | 0 | 0 | 2 (CM-019, 020) | 1 (CM-023) | 1 (CM-029) | 2 (CM-033, 035) | 0 | 1 (CM-040) |
| Back-end | 0 | 1 (CM-010) | 0 | 3 (CM-016, 017, 018) | 0 | 3 (CM-026, 027, 028) | 1 (CM-034) | 3 (CM-037, 038, 039) | 1 (CM-041) |
| Correção de bug | 1 (CM-008) | 0 | 1 (CM-013) | 1 (CM-013 reaplicada) | 3 (CM-022, 023, 024) | 1 (CM-032) | 0 | 1 (CM-039) | 2 (CM-040, 041) |
| Funcionalidade | 4 (CM-004, 005, 006, 007) | 0 | 0 | 3 (CM-014, 015, 019) | 0 | 1 (CM-027) | 1 (CM-035) | 0 | 0 |
| Configuração | 1 (CM-009) | 1 (CM-012) | 0 | 1 (CM-021) | 1 (CM-025) | 2 (CM-030, 031) | 0 | 3 (CM-037, 038, 039) | 0 |

- 1.0.0 sem Back-end: o app guardava tudo em memória, sem banco nem API.
- 1.1.0 sem Interface: o app aprovado foi mantido.
- CM-013 aparece na 1.1.1 e é reaplicada na 2.0.0; no total conta uma vez.
- Na 2.2.0 e na 2.3.1 a troca de `versionName`/`versionCode` está dentro de CM-035 e CM-041, por isso Configuração = 0.

### 6.2 Total geral (1.0.0 a 2.3.1)

| Tipo pedido | Qtd. | IDs |
|---|---|---|
| Interface (layout, cor e texto) | 11 | CM-001, 002, 003, 007, 019, 020, 023, 029, 033, 035, 040 |
| Back-end (banco de dados e API) | 12 | CM-010, 016, 017, 018, 026, 027, 028, 034, 037, 038, 039, 041 |
| Correção de bugs | 9 | CM-008, 013, 022, 023, 024, 032, 039, 040, 041 |
| Adição de funcionalidades | 9 | CM-004, 005, 006, 007, 014, 015, 019, 027, 035 |
| Configuração (complemento) | 9 | CM-009, 012, 021, 025, 030, 031, 037, 038, 039 |
| **Mudanças registradas** | **39** | CM-001 a CM-041, exceto CM-011 e CM-036 (planejadas) |

A soma dos tipos (50) é maior que 39 porque 10 mudanças são mistas e contam em mais de um tipo (CM-007, 019, 023, 027, 035, 037, 038, 039, 040, 041).

## 7. Mudanças planejadas

| ID | Tipo | Descrição | Situação |
|---|---|---|---|
| CM-011 | Funcionalidade | Área para o dono cadastrar e divulgar o próprio restaurante | Parte feita na 2.2.0 (CM-034, CM-035: painel, reservas, planta); falta editar a divulgação (fotos, descrição, cardápio) |
| CM-036 | Funcionalidade | Página para restaurantes pedirem cadastro (hoje a equipe usa `npm run conta-restaurante`) | Ideia da 2.2.0 |

## 8. Como registrar uma nova mudança

Modelo de linha para a tabela da seção 5:

```text
| CM-0XX | AAAA-MM-DD | Tipo | O que mudou | arquivos | versão alvo | status | PR #NN (hash) |
```

```bash
git switch -c fix/descricao-curta
git commit -m "fix: descricao objetiva - CM-0XX"
git push -u origin fix/descricao-curta
# abrir o pull request, esperar o CI verde, revisar, fazer o merge
# atualizar este documento, CONTROLE_DE_VERSOES.md e CHANGELOG.md
git switch main && git pull
git tag -a vX.Y.Z -m "Versão X.Y.Z" && git push origin vX.Y.Z
```

## 9. Glossário

| Termo | Definição curta |
|---|---|
| Commit | Registro de uma alteração no histórico do Git, com mensagem e hash |
| Branch | Ramo de trabalho separado da `main` |
| Pull request (PR) | Pedido para juntar um branch na `main`, com revisão e CI |
| Merge | Junção de um branch na `main` |
| Tag | Etiqueta fixa num commit, usada para marcar versões (`v2.2.0`) |
| SemVer | Numeração `MAJOR.MINOR.PATCH` |
| CI | Integração contínua: testes, lint e build automáticos a cada push/PR |
| Lint | Análise estática que aponta erros e más práticas |
| Deploy | Publicação do software para uso |
| Health check | Rota que informa se o serviço está no ar (`/saude`) |
| Failover | Outra cópia assume quando uma cai |
| Rate limit | Limite de pedidos por cliente num intervalo (429 quando excede) |
| Rastreabilidade | Seguir uma mudança do pedido até o código publicado |

---

[Relatório](README.md) · [Controle de Versões](CONTROLE_DE_VERSOES.md) · [Controle de Mudanças](CONTROLE_DE_MUDANCAS.md) · [Deploy](DEPLOY.md) · [Teste de Aceitação](TESTE_DE_ACEITACAO.md) · [Página inicial](../../README.md)
