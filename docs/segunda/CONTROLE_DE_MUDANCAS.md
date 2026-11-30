# Documento de Controle de Mudanças — Rota do Sabor

Registro de toda mudança feita no app, classificada nos tipos pedidos pelo professor:

| Tipo | O que cobre |
|---|---|
| **Interface** | layout, cor e texto |
| **Back-end** | banco de dados, API |
| **Correção de bug** | erro que já existia e foi consertado |
| **Adição de funcionalidade** | recurso novo para o usuário |
| _Configuração_ | _(complemento nosso)_ versão, build, CI — não muda o que o usuário vê; registrado para não ficar sem rastro |

Cada mudança tem um ID (`CM-001`, `CM-002`...) que aparece no [CONTROLE_DE_VERSOES.md](CONTROLE_DE_VERSOES.md), no [CHANGELOG.md](../../CHANGELOG.md) e na mensagem do commit / Pull Request.

## 1. Como uma mudança é feita (Manual x Automação)

| Passo | Quem faz | Tipo |
|---|---|---|
| 1. Pedir a mudança (dono do restaurante, usuário, professor, o próprio aluno) | pessoa | Manual |
| 2. Decidir se entra e em qual versão (SemVer) | aluno | Manual — tomada de decisão |
| 3. Criar branch `feature/...` ou `fix/...` e fazer a alteração | aluno | Manual |
| 4. Rodar testes, lint e gerar o APK a cada push/PR | GitHub Actions (`.github/workflows/ci.yml`) | **Automação** — 100% pela máquina |
| 5. Revisar o Pull Request (checklist do modelo de PR) e corrigir o código | aluno / revisor | Manual — intervenção humana |
| 6. Teste de aceitação com o usuário final ([TESTE_DE_ACEITACAO.md](TESTE_DE_ACEITACAO.md)) | usuário final | Manual — aprovar ou reprovar |
| 7. Registrar nos 3 documentos e criar a tag da versão | aluno | Manual |
| 8. Gerar o APK de release e publicar (Release) | aluno + script | Semi: ver [DEPLOY.md](DEPLOY.md) |

**Usuário final** neste projeto: moradores e visitantes do Recife que procuram onde comer e donos de restaurantes que querem divulgar seus estabelecimentos.

## 2. Registro de mudanças

Mudanças CM-001 a CM-008 foram feitas **antes** do Git, durante o desenvolvimento do app (setembro–outubro/2026). Não há commit de cada uma; as datas são aproximadas (baseadas nas datas dos arquivos) e entram todas na versão 1.0.0.

| ID | Data | Tipo | Descrição | Arquivos principais | Versão | Status |
|---|---|---|---|---|---|---|
| CM-001 | out/2026 (aprox.) | Interface (cor) | Paleta "Terra do Cariri" (terracota, oliva, dourado) nos temas claro e escuro, com contraste de texto acima de 4,5:1 | `ui/theme/Color.kt`, `Theme.kt`, `res/values*/themes.xml` | 1.0.0 | Concluída |
| CM-002 | out/2026 (aprox.) | Interface (layout e texto) | Logomarca "Rota do Sabor" e ícone do app | `screens/LogoRotaDoSabor.kt`, `res/drawable/ic_logo_rota_do_sabor.xml`, `ic_launcher_*` | 1.0.0 | Concluída |
| CM-003 | out/2026 (aprox.) | Interface (layout) | Fotos reais dos 14 restaurantes (capa e galeria) no lugar de imagens de exemplo | `model/Fotos.kt`, `res/drawable/*.jpg` | 1.0.0 | Concluída |
| CM-004 | out/2026 (aprox.) | Adição de funcionalidade | Reserva de mesa: dia, horário e tipo de mesa; "Minhas reservas" no perfil com cancelamento | `screens/ReservationScreen.kt`, `model/Reserva.kt`, `state/AppState.kt` | 1.0.0 | Concluída |
| CM-005 | out/2026 (aprox.) | Adição de funcionalidade | Perfil: editar nome, telefone e endereço; adicionar, alterar e remover foto da galeria | `screens/ProfileScreen.kt`, `screens/FotoDePerfil.kt`, `state/AppState.kt` | 1.0.0 | Concluída |
| CM-006 | out/2026 (aprox.) | Adição de funcionalidade | "Como chegar": abre a rota no Google Maps (com opção de Waze) | `screens/ComoChegar.kt`, `screens/DetailsScreen.kt` | 1.0.0 | Concluída |
| CM-007 | out/2026 (aprox.) | Interface + funcionalidade | Botões de login social (Google, Facebook, Apple) nas telas de login e cadastro | `screens/BotaoLoginSocial.kt`, `LoginScreen.kt`, `RegisterScreen.kt`, `res/drawable/ic_login_*.xml` | 1.0.0 | Concluída |
| CM-008 | out/2026 (aprox.) | Correção de bug | Ao sair da conta, a pilha de telas é esvaziada (`popUpTo(0)`) e o logout limpa foto, perfil, favoritos e reservas; o botão Voltar não reabre mais telas de quem estava logado | `navigation/AppNavigation.kt`, `state/AppState.kt` | 1.0.0 | Concluída |
| CM-009 | 2026-10-28 | Configuração | `versionName` de "1.0" para "1.0.0" (padrão SemVer) e configuração para gerar APK de release assinado (chave fora do Git). Sem mudança visual | `app/build.gradle.kts`, `.gitignore` | 1.0.0 | Concluída |
| CM-010 | 2026-11-23 | Back-end (banco de dados + API) | API FastAPI + banco PostgreSQL publicados no Render (`https://rota-do-sabor-api.onrender.com`) com os 14 restaurantes e as reservas; o app lê a lista e grava/cancela reservas pela API e, se a API não responder, continua com os dados do aparelho. Reservas ficam guardadas no servidor por e-mail. Sem mudança visual | `backend/`, `render.yaml`, `app/.../data/*`, `state/AppState.kt`, `navigation/AppNavigation.kt`, `AndroidManifest.xml`, `app/build.gradle.kts` | 1.1.0 | Em revisão (PR #1 aceito; falta o teste de aceitação) |
| CM-012 | 2026-11-23 | Configuração | `versionName` 1.1.0 e `versionCode` 2 para o release da API; documentos atualizados | `app/build.gradle.kts`, `docs/`, `CHANGELOG.md` | 1.1.0 | Em revisão |
| CM-013 | 2026-11-25 | Correção de bug | Depois de confirmar uma reserva e tocar em "Ver minhas reservas", a aba Home mostrava o Perfil em vez da lista de restaurantes (só o Voltar do celular resolvia). Encontrado no teste funcional no Galaxy A25; já existia na 1.0.0. Agora a aba Home volta direto à lista. Testado de novo no aparelho: corrigido, e as outras abas continuam iguais | `navigation/BottomBar.kt`, `app/build.gradle.kts` (1.1.1) | 1.1.1 | Em revisão |

**Versão 2.0.0 — base trocada pela versão do app feita na disciplina de Programação e Dispositivos Móveis (quinta-feira, "versão 2.0", desenvolvida entre 22/10 e 25/11/2026).** O código veio daquele projeto e foi integrado aqui em 26/11/2026 pela branch `feature/base-quinta-2.0.0`; cada novidade dele foi registrada abaixo como uma mudança própria. O visual aprovado (cores, logomarca, fotos, telas) foi mantido.

| ID | Data | Tipo | Descrição | Arquivos principais | Versão | Status |
|---|---|---|---|---|---|---|
| CM-014 | 2026-11-26 | Adição de funcionalidade | **Login com Google de verdade:** o botão "G" abre a escolha de conta Google (Credential Manager), pega o token de identidade e entra no **FirebaseAuth**, que devolve nome, e-mail e foto da conta para o Perfil. Facebook e Apple continuam em demonstração | `auth/AuthRepository.kt`, `auth/AuthViewModel.kt`, `screens/LoginScreen.kt`, `screens/FotoDePerfil.kt` | 2.0.0 | Em revisão |
| CM-015 | 2026-11-26 | Adição de funcionalidade | **Controle de sessão:** quem entrou continua logado ao fechar e reabrir o app (abre direto na Home); "Sair" encerra a sessão, desconecta do Google e esvazia a pilha de telas | `data/SessaoRepository.kt`, `auth/AuthViewModel.kt`, `navigation/AppNavigation.kt` | 2.0.0 | Em revisão |
| CM-016 | 2026-11-26 | Back-end (banco de dados local) | **SQLite** no aparelho (`rotadosabor.db`, tabelas `perfil`, `favoritos`, `reservas` e `cache_api`): favoritos, reservas, perfil e foto continuam salvos depois de fechar o app | `data/BancoLocal.kt`, `state/Armazenamento.kt`, `state/AppState.kt`, `viewmodel/AppViewModel.kt` | 2.0.0 | Em revisão |
| CM-017 | 2026-11-26 | Back-end (banco de dados na nuvem) | **Firestore (Firebase):** com login Google, cada mudança também vai para a nuvem (`usuarios/{uid}` e `usuarios/{uid}/reservas`); ao entrar de novo com a mesma conta, os dados voltam | `data/NuvemRepository.kt`, `data/ArmazenamentoCombinado.kt`, `data/Firebase.kt` | 2.0.0 | Em revisão |
| CM-018 | 2026-11-26 | Back-end (API) | **Lista de restaurantes:** vem da API do Render (CM-010); sem internet usa a última resposta salva no SQLite e, por último, a lista fixa do app. **Reservas** deixam de ir para a API do Render e passam a ficar no aparelho (SQLite) e, com Google, na nuvem (Firestore). A API continua no ar com as rotas de reserva, mas o app não as usa mais | `data/RestauranteRepository.kt` (removidos `data/ApiRotaDoSabor.kt`, `ApiJson.kt`, `SincronizadorReservas.kt`) | 2.0.0 | Em revisão |
| CM-019 | 2026-11-26 | Interface (layout) + Adição de funcionalidade | **Aba Mapa** (OpenStreetMap, sem chave de API) com um pino por restaurante; tocar no pino abre os Detalhes. A barra inferior passa de 4 para 5 abas | `screens/MapaScreen.kt`, `navigation/BottomBar.kt`, `res/drawable/ic_pino_mapa.xml`, `model/DadosRestaurantes.kt` (coordenadas) | 2.0.0 | Em revisão |
| CM-020 | 2026-11-26 | Interface (texto) | Novos textos: na Home, de onde veio a lista ("Lista atualizada pelo servidor" / "Sem conexão: mostrando a última lista salva") com botão "Tentar de novo"; no Perfil, onde os dados estão salvos ("Dados salvos neste aparelho" / "Conta Google · dados salvos no aparelho e na nuvem"); no Login, "Entrando com o Google..." | `screens/HomeScreen.kt`, `screens/ProfileScreen.kt`, `screens/LoginScreen.kt` | 2.0.0 | Em revisão |
| CM-021 | 2026-11-26 | Configuração | `versionName` 2.0.0 e `versionCode` 4 (MAJOR: login real com servidor, pela regra SemVer do Controle de Versões); Firebase só liga se o `google-services.json` existir (o arquivo fica **fora do Git** e o CI compila sem ele); assinatura de release mantida; configuração de rede só para a API local de debug removida. A correção **CM-013** (aba Home) não existia no código da quinta e foi **reaplicada** | `app/build.gradle.kts`, `build.gradle.kts`, `gradle/libs.versions.toml`, `.gitignore`, `navigation/BottomBar.kt` | 2.0.0 | Em revisão |

**Versão 2.0.1 — correções achadas no teste completo no Galaxy A25 (26/11/2026).**

| ID | Data | Tipo | Descrição | Arquivos principais | Versão | Status |
|---|---|---|---|---|---|---|
| CM-022 | 2026-11-26 | Correção de bug | **Busca:** "cafe" não achava "Café" e um espaço no fim ("kojima ", comum com o corretor do teclado) dava "Nenhum resultado". Agora a busca ignora acentos, maiúsculas e espaços nas pontas (nome, categoria e bairro). 5 testes automáticos novos | `model/Busca.kt` (novo), `screens/SearchScreen.kt`, `test/.../BuscaTest.kt` | 2.0.1 | Em revisão |
| CM-023 | 2026-11-26 | Correção de bug (Interface) | **Tema claro:** o relógio e os ícones da barra de status ficavam claros sobre o fundo creme e quase sumiam. Agora ficam escuros no tema claro e claros no escuro. Já existia no app aprovado | `ui/theme/Theme.kt` | 2.0.1 | Em revisão |
| CM-024 | 2026-11-26 | Correção de bug | **Girar o celular** apagava o que a pessoa tinha digitado ou escolhido (texto da busca, categoria, e-mail no login e no cadastro, dia/horário/mesa da reserva, menu "Como chegar"). Agora isso é mantido. As senhas continuam **sem** ser guardadas, de propósito. Já existia no app aprovado | `screens/SearchScreen.kt`, `HomeScreen.kt`, `LoginScreen.kt`, `RegisterScreen.kt`, `ReservationScreen.kt`, `DetailsScreen.kt`, `model/Reserva.kt` | 2.0.1 | Em revisão |
| CM-025 | 2026-11-26 | Configuração | `versionName` 2.0.1 e `versionCode` 5 | `app/build.gradle.kts` | 2.0.1 | Em revisão |
| CM-026 | 2026-11-27 | Back-end (API) | **Serviço de reservas (Sistemas Distribuídos)** em `backend-sd/` (Node.js + Express): **balanceador** na porta 3000 distribui entre **3 cópias da API** (rodízio, verificação de saúde e troca automática quando uma cópia cai); banco único com **transação** (reserva duplicada → **409**); confere o **token do Firebase** em cada reserva (falso ou vencido → **401**); **chave do app** (`X-API-Key`) e **limite de pedidos** (429). 38 testes automáticos. Veio do projeto da sexta | `backend-sd/src/*.js`, `backend-sd/test/*.js` | 2.1.0 | Em revisão |
| CM-027 | 2026-11-27 | Adição de funcionalidade + Back-end | **Reservas pelo servidor:** o app reserva e cancela pelo serviço de reservas, mandando o token do login Google; ao entrar, traz as reservas da conta que estão no servidor. Quem decide se a mesa está livre é o servidor. **Mudança de comportamento:** sem conexão com o servidor a reserva **não** é feita (antes ficava só no aparelho), para nunca confirmar mesa que já foi de outra pessoa. A reserva confirmada continua sendo gravada no SQLite e, com Google, no Firestore | `data/ReservaRepository.kt`, `data/ReservasApi.kt`, `data/Resiliencia.kt` (novos), `data/Firebase.kt` (`tokenDoFirebase`), `viewmodel/AppViewModel.kt`, `state/AppState.kt`, `navigation/AppNavigation.kt`, `model/Reserva.kt` | 2.1.0 | Em revisão |
| CM-028 | 2026-11-27 | Back-end (API) | **Tolerância a falhas na lista de restaurantes:** continua vindo da API do Render (CM-010), agora com até 3 tentativas e espera crescente (2 s, 4 s) antes de usar a última lista salva | `data/RestauranteRepository.kt` | 2.1.0 | Em revisão |
| CM-029 | 2026-11-27 | Interface (texto) | Textos da reserva pelo servidor: botão "Reservando...", aviso "A mesa é conferida no servidor na hora de confirmar", mensagens de mesa ocupada (409) e de sem conexão; no Perfil, aviso quando o cancelamento não chega ao servidor | `screens/ReservationScreen.kt`, `screens/ProfileScreen.kt` | 2.1.0 | Em revisão |
| CM-030 | 2026-11-27 | Configuração (segurança) | **Chaves e segurança do Firebase:** regras do Firestore mais fortes em `firebase/firestore.rules` (cada pessoa só mexe nos próprios dados e os campos são conferidos); guia para publicar as regras e restringir a chave de API ao app; endereço do balanceador e chave do app entram por `BuildConfig` (a chave fica fora do Git); HTTP sem criptografia liberado **só** no build de debug, para o servidor local | `firebase/firestore.rules`, `docs/sexta/PASSO_A_PASSO_FIREBASE_SEXTA.md`, `app/build.gradle.kts`, `app/src/debug/AndroidManifest.xml` | 2.1.0 | Em revisão |
| CM-031 | 2026-11-27 | Configuração | **Projeto único para as 3 disciplinas** (quinta: Programação e Dispositivos Móveis; segunda: Configuração e Manutenção de SW; sexta: Sistemas Distribuídos): documentos separados em `docs/quinta`, `docs/segunda` e `docs/sexta`; CI ganha o job do serviço de reservas; `.gitignore` cobre `backend-sd/`; `versionName` 2.1.0 e `versionCode` 6 | `docs/`, `.github/workflows/ci.yml`, `.gitignore`, `app/build.gradle.kts`, `README.md` | 2.1.0 | Em revisão |
| CM-032 | 2026-11-27 | Correção de bug | Achado no teste no celular: uma reserva antiga, feita na 2.0 só no aparelho, podia ter o **mesmo número** de uma reserva nova do servidor. A nova apagava a antiga, e cancelar a antiga podia cancelar a outra no servidor. Agora "Minhas reservas" **espelha o servidor** (sai o que ele não tem, como uma reserva cancelada em outro aparelho) e o cancelamento confere no servidor antes de apagar | `state/AppState.kt` (`espelharServidor`), `model/Reserva.kt` (`mesmaQue`), `viewmodel/AppViewModel.kt`, teste novo em `SistemasDistribuidosTest.kt` | 2.1.0 | Em revisão |
| CM-033 | 2026-11-29 | Interface (texto) | Mensagem do 409 agora diz "Essa mesa já está reservada nesse dia e horário. Escolha outra mesa ou horário." (antes: "por outra pessoa", errado quando a própria pessoa repetia) | `backend-sd/src/app.js`, `backend-sd/test/api.test.js` | 2.2.0 | Em revisão |
| CM-034 | 2026-11-29 | Back-end (API) | **Área do restaurante no servidor de reservas** (origem: CM-011): login do dono com senha guardada como hash **scrypt** com sal; **sessão guardada no banco compartilhado**, então qualquer cópia (api-1/2/3) confere o login; planta do salão (mesas com posição, lugares e tempo de espera); reserva por **mesa da planta** (cada mesa só tem 1 reserva por dia/horário, dentro da mesma transação); o dono só vê e mexe no próprio restaurante (403). Restaurantes selecionados são cadastrados pela equipe (`npm run conta-restaurante`); conta de teste do Bargaço em `docs/RESTAURANTE_TESTE.md`. Achado nos testes: cópias subindo juntas num banco novo disputavam a criação das colunas novas; a migração agora roda numa transação. 9 testes novos | `backend-sd/src/salao.js`, `backend-sd/src/contasTeste.json`, `backend-sd/src/contaRestaurante.js` (novos), `backend-sd/src/app.js`, `backend-sd/test/salao.test.js` | 2.2.0 | Em revisão |
| CM-035 | 2026-11-29 | Adição de funcionalidade + Interface | **No app:** botão "Sou restaurante parceiro" no login → **painel do restaurante** com a aba Reservas (dia, quem reservou e quantas mesas, horário, pessoas, cancelar) e a aba Salão e mesas (planta: arrastar, criar, renomear, mudar lugares, remover, marcar ocupada com 15/30/45/60 min de espera). **Na reserva do cliente:** a mesa é escolhida tocando na planta do salão (mesas já reservadas aparecem apagadas) e a pessoa diz quantas pessoas vão; sem servidor, volta a lista antiga e o app avisa. `versionName` 2.2.0, `versionCode` 7. 7 testes novos (`SalaoTest`) | `screens/DonoLoginScreen.kt`, `screens/DonoScreen.kt`, `screens/PlantaDoSalao.kt`, `viewmodel/DonoViewModel.kt`, `data/SalaoApi.kt`, `model/Salao.kt` (novos), `screens/ReservationScreen.kt`, `screens/LoginScreen.kt`, `navigation/AppNavigation.kt`, `data/ReservasApi.kt`, `data/ReservaRepository.kt`, `viewmodel/AppViewModel.kt`, `model/Reserva.kt` | 2.2.0 | Em revisão |

## 3. Resumo por tipo (versão 1.0.0)

| Tipo | Quantidade | IDs |
|---|---|---|
| Interface | 3 (+1 mista) | CM-001, CM-002, CM-003, CM-007 |
| Back-end | 0 | — (o app guarda tudo em memória; sem banco de dados nem API) |
| Correção de bug | 1 | CM-008 |
| Adição de funcionalidade | 3 (+1 mista) | CM-004, CM-005, CM-006, CM-007 |
| Configuração | 1 | CM-009 |

## 3.1 Resumo por tipo (versão 1.1.0)

| Tipo | Quantidade | IDs |
|---|---|---|
| Interface | 0 | — (nenhuma mudança visual: o app aprovado foi mantido) |
| Back-end | 1 | CM-010 (banco de dados + API) |
| Correção de bug | 0 | — |
| Adição de funcionalidade | 0 | — |
| Configuração | 1 | CM-012 |

## 3.2 Resumo por tipo (versão 1.1.1)

| Tipo | Quantidade | IDs |
|---|---|---|
| Interface | 0 | — |
| Back-end | 0 | — |
| Correção de bug | 1 | CM-013 (aba Home depois de "Ver minhas reservas") |
| Adição de funcionalidade | 0 | — |

## 3.3 Resumo por tipo (versão 2.0.0)

| Tipo | Quantidade | IDs |
|---|---|---|
| Interface | 2 (1 mista) | CM-019 (layout: aba Mapa), CM-020 (textos novos) |
| Back-end | 3 | CM-016 (SQLite), CM-017 (Firestore), CM-018 (API + cache) |
| Correção de bug | 1 | CM-013 mantida (reaplicada sobre a nova base, ver CM-021) |
| Adição de funcionalidade | 3 (1 mista) | CM-014 (login Google), CM-015 (sessão), CM-019 (mapa) |
| Configuração | 1 | CM-021 |

## 3.4 Resumo por tipo (versão 2.0.1)

| Tipo | Quantidade | IDs |
|---|---|---|
| Interface | 1 (mista) | CM-023 (cor dos ícones da barra de status) |
| Back-end | 0 | — |
| Correção de bug | 3 | CM-022 (busca), CM-023 (tema claro), CM-024 (girar a tela) |
| Adição de funcionalidade | 0 | — |
| Configuração | 1 | CM-025 |

## 3.5 Resumo por tipo (versão 2.1.0)

| Tipo | Quantidade | IDs |
|---|---|---|
| Interface | 1 | CM-029 (textos da reserva pelo servidor) |
| Back-end | 3 | CM-026 (serviço de reservas), CM-027 (reservas pelo servidor), CM-028 (retry da lista) |
| Correção de bug | 1 | CM-032 (número repetido entre reserva antiga e do servidor) |
| Adição de funcionalidade | 1 (mista) | CM-027 |
| Configuração | 2 | CM-030 (segurança do Firebase), CM-031 (projeto único) |

## 3.6 Resumo por tipo (versão 2.2.0)

| Tipo | Quantidade | IDs |
|---|---|---|
| Interface | 2 | CM-033 (mensagem do 409), CM-035 (painel e planta) |
| Back-end | 1 | CM-034 (área do restaurante no servidor) |
| Adição de funcionalidade | 1 (mista) | CM-035 |

## 3.7 Resumo geral (todas as versões, 1.0.0 a 2.2.0)

Mudanças mistas contam em mais de um tipo. CM-011 e CM-036 são apenas planejadas (seção 4).

| Tipo pedido | Quantidade | IDs |
|---|---|---|
| Interface (layout, cor e texto) | 10 | CM-001, CM-002, CM-003, CM-007, CM-019, CM-020, CM-023, CM-029, CM-033, CM-035 |
| Back-end (banco de dados e API) | 8 | CM-010, CM-016, CM-017, CM-018, CM-026, CM-027, CM-028, CM-034 |
| Correção de bugs | 6 | CM-008, CM-013, CM-022, CM-023, CM-024, CM-032 |
| Adição de funcionalidades | 9 | CM-004, CM-005, CM-006, CM-007, CM-014, CM-015, CM-019, CM-027, CM-035 |
| _Configuração (complemento)_ | 6 | CM-009, CM-012, CM-021, CM-025, CM-030, CM-031 |
| **Total de mudanças registradas** | **34** | CM-001 a CM-035 (exceto CM-011, planejada) |

## 4. Mudanças planejadas (ideias, ainda não aprovadas)

| ID | Tipo | Descrição | Observação |
|---|---|---|---|
| CM-011 | Adição de funcionalidade | Área para o dono do restaurante cadastrar e divulgar o próprio restaurante | **Parte feita na 2.2.0** (CM-034 e CM-035: painel, reservas e planta). Falta o dono editar a divulgação (fotos, descrição, cardápio) |
| CM-036 | Adição de funcionalidade | Página de cadastro para restaurantes pedirem para entrar (hoje a equipe cadastra pelo `npm run conta-restaurante`) | Ideia da 2.2.0 |

## 5. Modelo para registrar uma nova mudança

```
| CM-0XX | AAAA-MM-DD | Tipo | O que mudou (1 frase) | arquivos | versão alvo | Planejada / Em revisão / Aprovada / Concluída / Rejeitada |
```
Passos: abrir branch → fazer a mudança → Pull Request com o modelo preenchido → CI verde → revisão → teste de aceitação → merge → atualizar este documento, o CONTROLE_DE_VERSOES e o CHANGELOG → tag da versão.
