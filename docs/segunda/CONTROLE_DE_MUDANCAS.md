# Documento de Controle de Mudanças — Rota do Sabor

Este documento registra **toda mudança feita no projeto**, do pedido até a versão em que ela entrou. Cada mudança recebe um **ID** (identificador único, como `CM-001`) e é classificada nos tipos pedidos pelo professor.

## 1. Tipos de mudança

| Tipo | O que cobre | Exemplo no projeto |
|---|---|---|
| **Interface** | Layout, cor e texto | Paleta Terra do Cariri (CM-001), aba Mapa (CM-019) |
| **Back-end** | Banco de dados e API | API no Render (CM-010), serviço de reservas (CM-026) |
| **Correção de bug** | Erro que já existia e foi consertado | Aba Home mostrando o Perfil (CM-013) |
| **Adição de funcionalidade** | Recurso novo para o usuário | Login com Google (CM-014), área do restaurante (CM-035) |
| Configuração (complemento nosso) | Versão, build, CI, segurança. Não muda o que o usuário vê, mas é registrado para não ficar sem rastro | Número da versão (CM-009), regras do Firestore (CM-030) |

Uma mudança pode ser **mista** (ter mais de um tipo). Nesse caso ela conta em cada tipo.

O ID aparece em quatro lugares, e é isso que garante a **rastreabilidade** (conseguir seguir uma mudança do pedido até o código):

| Onde | Exemplo |
|---|---|
| Este documento | Linha `CM-034` |
| [Controle de Versões](CONTROLE_DE_VERSOES.md) | "Área do restaurante no servidor (CM-034)" |
| [CHANGELOG.md](../../CHANGELOG.md) | Lista curta da versão 2.2.0 |
| Commit e Pull Request | `feat: area do restaurante e reserva pela planta do salao (2.2.0) - CM-033 a CM-035` |

## 2. Como uma mudança é feita (manual x automático)

| Passo | O que acontece | Quem faz | Manual ou automático |
|---|---|---|---|
| 1 | Pedir a mudança (dono de restaurante, usuário, professor ou o próprio aluno) | Pessoa | Manual |
| 2 | Decidir se entra e em qual versão (regra SemVer) | Aluno | Manual (tomada de decisão) |
| 3 | Criar um **branch** (ramo separado do código, ex.: `feature/...` ou `fix/...`) e fazer a alteração | Aluno | Manual |
| 4 | Rodar testes, **lint** (análise automática que procura erros e más práticas) e gerar o APK a cada envio | GitHub Actions ([ci.yml](../../.github/workflows/ci.yml)) | **Automático** |
| 5 | Revisar o Pull Request com a lista de verificação ([modelo de PR](../../.github/pull_request_template.md)) e corrigir o código | Aluno / revisor | Manual (intervenção humana) |
| 6 | Teste de aceitação com o usuário final ([TESTE_DE_ACEITACAO.md](TESTE_DE_ACEITACAO.md)) | Usuário final | Manual (aprovar ou reprovar) |
| 7 | Registrar nos documentos e criar a tag da versão | Aluno | Manual |
| 8 | Gerar o APK de release e publicar | Aluno + script | Semiautomático ([DEPLOY.md](DEPLOY.md)) |

**Usuário final** deste projeto: moradores e visitantes do Recife que procuram onde comer e donos de restaurantes que querem divulgar seus estabelecimentos.

## 3. Situação de uma mudança

| Situação | O que significa |
|---|---|
| Planejada | Ideia registrada, ainda não aprovada |
| Em revisão | Feita e aberta em Pull Request; falta o teste de aceitação |
| Aprovada | Passou na revisão e no teste de aceitação |
| Concluída | Já está numa versão lançada |
| Rejeitada | Decidiu-se não fazer |

## 4. Registro de mudanças

### 4.1 Versão 1.0.0 — antes do Git

As mudanças CM-001 a CM-008 foram feitas **antes** do Git, durante o desenvolvimento do app (setembro e outubro de 2026). Não há um commit para cada uma, e as datas são aproximadas (baseadas nas datas dos arquivos). Todas entram na versão 1.0.0.

| ID | Data | Tipo | Descrição | Arquivos principais | Versão | Situação |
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

### 4.2 Versões 1.1.0 e 1.1.1 — API no Render e primeira correção

| ID | Data | Tipo | Descrição | Arquivos principais | Versão | Situação |
|---|---|---|---|---|---|---|
| CM-010 | 2026-11-23 | Back-end (banco de dados + API) | API FastAPI + banco PostgreSQL publicados no Render (`https://rota-do-sabor-api.onrender.com`) com os 14 restaurantes e as reservas. O app lê a lista e grava/cancela reservas pela API; se a API não responder, continua com os dados do aparelho. Reservas guardadas no servidor por e-mail. Sem mudança visual | `backend/`, `render.yaml`, `app/.../data/*`, `state/AppState.kt`, `navigation/AppNavigation.kt`, `AndroidManifest.xml`, `app/build.gradle.kts` | 1.1.0 | Em revisão (PR #1 aceito; falta o teste de aceitação) |
| CM-012 | 2026-11-23 | Configuração | `versionName` 1.1.0 e `versionCode` 2 para o release da API; documentos atualizados | `app/build.gradle.kts`, `docs/`, `CHANGELOG.md` | 1.1.0 | Em revisão |
| CM-013 | 2026-11-25 | Correção de bug | Depois de confirmar uma reserva e tocar em "Ver minhas reservas", a aba Home mostrava o Perfil em vez da lista (só o Voltar do celular resolvia). Achado no teste no Galaxy A25; já existia na 1.0.0. Agora a aba Home volta direto à lista. Retestado no aparelho: corrigido, e as outras abas continuam iguais | `navigation/BottomBar.kt`, `app/build.gradle.kts` (1.1.1) | 1.1.1 | Em revisão |

### 4.3 Versão 2.0.0 — base trocada pela versão da quinta

O código veio do app feito na disciplina de Programação e Dispositivos Móveis (quinta-feira, "versão 2.0", desenvolvida entre 22/10 e 25/11/2026). Foi integrado em 26/11/2026 pelo ramo `feature/base-quinta-2.0.0`, e cada novidade virou uma mudança própria. O visual aprovado (cores, logomarca, fotos, telas) foi mantido.

| ID | Data | Tipo | Descrição | Arquivos principais | Versão | Situação |
|---|---|---|---|---|---|---|
| CM-014 | 2026-11-26 | Adição de funcionalidade | **Login com Google de verdade:** o botão "G" abre a escolha de conta Google (Credential Manager), pega o token de identidade e entra no **FirebaseAuth**, que devolve nome, e-mail e foto para o Perfil. Facebook e Apple continuam em demonstração | `auth/AuthRepository.kt`, `auth/AuthViewModel.kt`, `screens/LoginScreen.kt`, `screens/FotoDePerfil.kt` | 2.0.0 | Em revisão |
| CM-015 | 2026-11-26 | Adição de funcionalidade | **Controle de sessão:** quem entrou continua logado ao fechar e reabrir o app (abre direto na Home); "Sair" encerra a sessão, desconecta do Google e esvazia a pilha de telas | `data/SessaoRepository.kt`, `auth/AuthViewModel.kt`, `navigation/AppNavigation.kt` | 2.0.0 | Em revisão |
| CM-016 | 2026-11-26 | Back-end (banco de dados local) | **SQLite** no aparelho (`rotadosabor.db`, tabelas `perfil`, `favoritos`, `reservas` e `cache_api`): favoritos, reservas, perfil e foto continuam salvos depois de fechar o app | `data/BancoLocal.kt`, `state/Armazenamento.kt`, `state/AppState.kt`, `viewmodel/AppViewModel.kt` | 2.0.0 | Em revisão |
| CM-017 | 2026-11-26 | Back-end (banco de dados na nuvem) | **Firestore (Firebase):** com login Google, cada mudança também vai para a nuvem (`usuarios/{uid}` e `usuarios/{uid}/reservas`); ao entrar de novo com a mesma conta, os dados voltam | `data/NuvemRepository.kt`, `data/ArmazenamentoCombinado.kt`, `data/Firebase.kt` | 2.0.0 | Em revisão |
| CM-018 | 2026-11-26 | Back-end (API) | **Lista de restaurantes:** vem da API do Render (CM-010); sem internet usa a última resposta salva no SQLite e, por último, a lista fixa do app. **Reservas** deixam de ir para a API do Render e passam a ficar no aparelho (SQLite) e, com Google, na nuvem (Firestore). A API continua no ar com as rotas de reserva, mas o app não as usa mais | `data/RestauranteRepository.kt` (removidos `data/ApiRotaDoSabor.kt`, `ApiJson.kt`, `SincronizadorReservas.kt`) | 2.0.0 | Em revisão |
| CM-019 | 2026-11-26 | Interface (layout) + Adição de funcionalidade | **Aba Mapa** (OpenStreetMap, sem chave de API) com um pino por restaurante; tocar no pino abre os Detalhes. A barra inferior passa de 4 para 5 abas | `screens/MapaScreen.kt`, `navigation/BottomBar.kt`, `res/drawable/ic_pino_mapa.xml`, `model/DadosRestaurantes.kt` (coordenadas) | 2.0.0 | Em revisão |
| CM-020 | 2026-11-26 | Interface (texto) | Novos textos: na Home, de onde veio a lista ("Lista atualizada pelo servidor" / "Sem conexão: mostrando a última lista salva") com "Tentar de novo"; no Perfil, onde os dados estão salvos ("Dados salvos neste aparelho" / "Conta Google · dados salvos no aparelho e na nuvem"); no Login, "Entrando com o Google..." | `screens/HomeScreen.kt`, `screens/ProfileScreen.kt`, `screens/LoginScreen.kt` | 2.0.0 | Em revisão |
| CM-021 | 2026-11-26 | Configuração | `versionName` 2.0.0 e `versionCode` 4 (MAJOR: login real com servidor); Firebase só liga se o `google-services.json` existir (o arquivo fica **fora do Git** e o CI compila sem ele); assinatura de release mantida; configuração de rede só para a API local de debug removida. A correção **CM-013** não existia no código da quinta e foi **reaplicada** | `app/build.gradle.kts`, `build.gradle.kts`, `gradle/libs.versions.toml`, `.gitignore`, `navigation/BottomBar.kt` | 2.0.0 | Em revisão |

### 4.4 Versão 2.0.1 — correções do teste completo no Galaxy A25 (26/11/2026)

| ID | Data | Tipo | Descrição | Arquivos principais | Versão | Situação |
|---|---|---|---|---|---|---|
| CM-022 | 2026-11-26 | Correção de bug | **Busca:** "cafe" não achava "Café" e um espaço no fim ("kojima ", comum com o corretor do teclado) dava "Nenhum resultado". Agora a busca ignora acentos, maiúsculas e espaços nas pontas (nome, categoria e bairro). 5 testes automáticos novos | `model/Busca.kt` (novo), `screens/SearchScreen.kt`, `test/.../BuscaTest.kt` | 2.0.1 | Em revisão |
| CM-023 | 2026-11-26 | Correção de bug (Interface) | **Tema claro:** relógio e ícones da barra de status ficavam claros sobre o fundo creme e quase sumiam. Agora ficam escuros no tema claro e claros no escuro. Já existia no app aprovado | `ui/theme/Theme.kt` | 2.0.1 | Em revisão |
| CM-024 | 2026-11-26 | Correção de bug | **Girar o celular** apagava o que a pessoa tinha digitado ou escolhido (busca, categoria, e-mail no login e no cadastro, dia/horário/mesa da reserva, menu "Como chegar"). Agora isso é mantido. As senhas continuam **sem** ser guardadas, de propósito. Já existia no app aprovado | `screens/SearchScreen.kt`, `HomeScreen.kt`, `LoginScreen.kt`, `RegisterScreen.kt`, `ReservationScreen.kt`, `DetailsScreen.kt`, `model/Reserva.kt` | 2.0.1 | Em revisão |
| CM-025 | 2026-11-26 | Configuração | `versionName` 2.0.1 e `versionCode` 5 | `app/build.gradle.kts` | 2.0.1 | Em revisão |

### 4.5 Versão 2.1.0 — projeto único das 3 disciplinas

| ID | Data | Tipo | Descrição | Arquivos principais | Versão | Situação |
|---|---|---|---|---|---|---|
| CM-026 | 2026-11-27 | Back-end (API) | **Serviço de reservas (Sistemas Distribuídos)** em `backend-sd/` (Node.js + Express): **balanceador** na porta 3000 distribui entre **3 cópias da API** (rodízio, verificação de saúde e troca automática quando uma cópia cai); banco único com **transação** (reserva duplicada → **409**); confere o **token do Firebase** em cada reserva (falso ou vencido → **401**); **chave do app** (`X-API-Key`) e **limite de pedidos** (429). 38 testes automáticos. Veio do projeto da sexta | `backend-sd/src/*.js`, `backend-sd/test/*.js` | 2.1.0 | Em revisão |
| CM-027 | 2026-11-27 | Adição de funcionalidade + Back-end | **Reservas pelo servidor:** o app reserva e cancela pelo serviço de reservas, mandando o token do login Google; ao entrar, traz as reservas da conta. Quem decide se a mesa está livre é o servidor. **Mudança de comportamento:** sem conexão com o servidor a reserva **não** é feita, para nunca confirmar mesa que já foi de outra pessoa. A reserva confirmada continua gravada no SQLite e, com Google, no Firestore | `data/ReservaRepository.kt`, `data/ReservasApi.kt`, `data/Resiliencia.kt` (novos), `data/Firebase.kt` (`tokenDoFirebase`), `viewmodel/AppViewModel.kt`, `state/AppState.kt`, `navigation/AppNavigation.kt`, `model/Reserva.kt` | 2.1.0 | Em revisão |
| CM-028 | 2026-11-27 | Back-end (API) | **Tolerância a falhas na lista de restaurantes:** continua vindo da API do Render (CM-010), agora com até 3 tentativas e espera crescente (2 s, 4 s) antes de usar a última lista salva | `data/RestauranteRepository.kt` | 2.1.0 | Em revisão |
| CM-029 | 2026-11-27 | Interface (texto) | Textos da reserva pelo servidor: botão "Reservando...", aviso "A mesa é conferida no servidor na hora de confirmar", mensagens de mesa ocupada (409) e de sem conexão; no Perfil, aviso quando o cancelamento não chega ao servidor | `screens/ReservationScreen.kt`, `screens/ProfileScreen.kt` | 2.1.0 | Em revisão |
| CM-030 | 2026-11-27 | Configuração (segurança) | **Chaves e segurança do Firebase:** regras do Firestore mais fortes em `firebase/firestore.rules` (cada pessoa só mexe nos próprios dados e os campos são conferidos); guia para publicar as regras e restringir a chave de API ao app; endereço do balanceador e chave do app entram por `BuildConfig` (a chave fica fora do Git); HTTP sem criptografia liberado **só** no build de debug, para o servidor local | `firebase/firestore.rules`, `docs/sexta/PASSO_A_PASSO_FIREBASE_SEXTA.md`, `app/build.gradle.kts`, `app/src/debug/AndroidManifest.xml` | 2.1.0 | Em revisão |
| CM-031 | 2026-11-27 | Configuração | **Projeto único para as 3 disciplinas** (quinta: Programação e Dispositivos Móveis; segunda: Configuração e Manutenção de SW; sexta: Sistemas Distribuídos): documentos separados em `docs/quinta`, `docs/segunda` e `docs/sexta`; CI ganha o job do serviço de reservas; `.gitignore` cobre `backend-sd/`; `versionName` 2.1.0 e `versionCode` 6 | `docs/`, `.github/workflows/ci.yml`, `.gitignore`, `app/build.gradle.kts`, `README.md` | 2.1.0 | Em revisão |
| CM-032 | 2026-11-27 | Correção de bug | Achado no teste no celular: uma reserva antiga, feita na 2.0 só no aparelho, podia ter o **mesmo número** de uma reserva nova do servidor. A nova apagava a antiga, e cancelar a antiga podia cancelar a outra no servidor. Agora "Minhas reservas" **espelha o servidor** e o cancelamento confere no servidor antes de apagar | `state/AppState.kt` (`espelharServidor`), `model/Reserva.kt` (`mesmaQue`), `viewmodel/AppViewModel.kt`, teste novo em `SistemasDistribuidosTest.kt` | 2.1.0 | Em revisão |

### 4.6 Versão 2.2.0 — área do restaurante

| ID | Data | Tipo | Descrição | Arquivos principais | Versão | Situação |
|---|---|---|---|---|---|---|
| CM-033 | 2026-11-29 | Interface (texto) | Mensagem do 409 agora diz "Essa mesa já está reservada nesse dia e horário. Escolha outra mesa ou horário." (antes dizia "por outra pessoa", errado quando a própria pessoa repetia) | `backend-sd/src/app.js`, `backend-sd/test/api.test.js` | 2.2.0 | Em revisão |
| CM-034 | 2026-11-29 | Back-end (API) | **Área do restaurante no servidor de reservas** (origem: CM-011): login do dono com senha guardada como **hash scrypt com sal** (a senha nunca fica salva em texto); **sessão guardada no banco compartilhado**, então qualquer cópia (api-1/2/3) confere o login; planta do salão (mesas com posição, lugares e tempo de espera); reserva por **mesa da planta** (cada mesa só tem 1 reserva por dia e horário, na mesma transação); o dono só vê e mexe no próprio restaurante (403). Restaurantes cadastrados pela equipe (`npm run conta-restaurante`); contas de teste em `docs/RESTAURANTE_TESTE.md`. Achado nos testes: cópias subindo juntas num banco novo disputavam a criação das colunas novas; a migração agora roda numa transação. 9 testes novos | `backend-sd/src/salao.js`, `backend-sd/src/contasTeste.json`, `backend-sd/src/contaRestaurante.js` (novos), `backend-sd/src/app.js`, `backend-sd/test/salao.test.js` | 2.2.0 | Em revisão |
| CM-035 | 2026-11-29 | Adição de funcionalidade + Interface | **No app:** botão "Sou restaurante parceiro" no login → **painel do restaurante** com a aba Reservas (dia, quem reservou, quantas mesas, horário, pessoas, cancelar) e a aba Salão e mesas (planta: arrastar, criar, renomear, mudar lugares, remover, marcar ocupada com 15/30/45/60 min de espera). **Na reserva do cliente:** a mesa é escolhida tocando na planta (mesas reservadas aparecem apagadas) e a pessoa diz quantas pessoas vão; sem servidor, volta a lista antiga e o app avisa. `versionName` 2.2.0, `versionCode` 7. 7 testes novos (`SalaoTest`) | `screens/DonoLoginScreen.kt`, `screens/DonoScreen.kt`, `screens/PlantaDoSalao.kt`, `viewmodel/DonoViewModel.kt`, `data/SalaoApi.kt`, `model/Salao.kt` (novos), `screens/ReservationScreen.kt`, `screens/LoginScreen.kt`, `navigation/AppNavigation.kt`, `data/ReservasApi.kt`, `data/ReservaRepository.kt`, `viewmodel/AppViewModel.kt`, `model/Reserva.kt` | 2.2.0 | Em revisão |

### 4.7 Versão 2.3.0 — reservas na nuvem (o app funciona sem cabo)

Motivo: na 2.2.0 o serviço de reservas rodava só no PC do aluno, e o celular chegava nele pelo cabo USB (`adb reverse`). Se o PC, o servidor ou o cabo caíssem, a reserva mostrava "servidor fora do ar". Para a apresentação pública de 03/12/2026, qualquer pessoa precisa conseguir reservar pela internet.

| ID | Data | Tipo | Descrição | Arquivos principais | Versão | Situação |
|---|---|---|---|---|---|---|
| CM-037 | 2026-11-30 | Back-end (API) + Configuração | **Serviço de reservas publicado no Render**, no mesmo Blueprint da API do catálogo: balanceador + 3 cópias num só serviço (`npm run cluster`), chave do app pela variável `API_KEY`, verificação de saúde em `/saude`. **Limite de pedidos atrás de proxy:** na nuvem todos chegam pelo proxy do Render, então o balanceador passa a contar o limite pelo IP real (`X-Forwarded-For`, ligado por `CONFIAR_PROXY=1`); sem isso, o público inteiro dividiria os 300 pedidos/min. 1 teste novo (48 no serviço) | `render.yaml`, `backend-sd/src/balanceador.js`, `backend-sd/src/cluster.js`, `backend-sd/test/balanceador.test.js` | 2.3.0 | Em revisão |
| CM-038 | 2026-11-30 | Configuração + Back-end (API) | **App aponta para a nuvem:** endereço padrão do serviço de reservas passa a ser `https://rota-do-sabor-reservas-b0yd.onrender.com` (demonstração no PC continua com `-PservidorUrl=http://127.0.0.1:3000`). Ao abrir, o app "acorda" o serviço (`GET /saude`), porque no plano gratuito ele dorme sem uso; tempo limite dos pedidos de 3–4 s para 8 s (rede móvel). `versionName` 2.3.0, `versionCode` 8 | `app/build.gradle.kts`, `data/ReservasApi.kt`, `data/SalaoApi.kt`, `viewmodel/AppViewModel.kt` | 2.3.0 | Em revisão |
| CM-039 | 2026-11-30 | Correção de bug + Configuração + Back-end (API) | **Publicação no Render, ajustes finais:** (1) o servidor ignora espaços e quebras de linha em volta da `API_KEY`, que o painel do Render pode guardar junto com a chave; (2) o nome `rota-do-sabor-reservas.onrender.com` já era de outra conta, então o Render deu o endereço `rota-do-sabor-reservas-b0yd.onrender.com` e o app passou a usá-lo. Testado no Galaxy A25 **sem cabo**: planta do salão carregou e a reserva foi criada na nuvem | `backend-sd/src/chave.js`, `app/build.gradle.kts`, `docs/segunda/DEPLOY.md` | 2.3.0 | Em revisão |

## 5. Resumo por tipo

### 5.1 Por versão

| Tipo | 1.0.0 | 1.1.0 | 1.1.1 | 2.0.0 | 2.0.1 | 2.1.0 | 2.2.0 | 2.3.0 |
|---|---|---|---|---|---|---|---|---|
| Interface | 4 (CM-001, 002, 003, 007) | 0 | 0 | 2 (CM-019, 020) | 1 (CM-023) | 1 (CM-029) | 2 (CM-033, 035) | 0 |
| Back-end | 0 | 1 (CM-010) | 0 | 3 (CM-016, 017, 018) | 0 | 3 (CM-026, 027, 028) | 1 (CM-034) | 3 (CM-037, 038, 039) |
| Correção de bug | 1 (CM-008) | 0 | 1 (CM-013) | 1 (CM-013 reaplicada) | 3 (CM-022, 023, 024) | 1 (CM-032) | 0 | 1 (CM-039) |
| Adição de funcionalidade | 4 (CM-004, 005, 006, 007) | 0 | 0 | 3 (CM-014, 015, 019) | 0 | 1 (CM-027) | 1 (CM-035) | 0 |
| Configuração | 1 (CM-009) | 1 (CM-012) | 0 | 1 (CM-021) | 1 (CM-025) | 2 (CM-030, 031) | 0 | 3 (CM-037, 038, 039) |

Observações:

- Na 1.0.0 não há Back-end porque o app guardava tudo em memória, sem banco de dados nem API.
- Na 1.1.0 não houve mudança visual: o app aprovado foi mantido.
- A CM-013 aparece na 1.1.1 e é reaplicada na 2.0.0. No total geral ela conta uma vez só.

### 5.2 Total geral (1.0.0 a 2.3.0)

Mudanças mistas contam em mais de um tipo. CM-011 e CM-036 são só planejadas (seção 6).

| Tipo pedido | Quantidade | IDs |
|---|---|---|
| Interface (layout, cor e texto) | 10 | CM-001, CM-002, CM-003, CM-007, CM-019, CM-020, CM-023, CM-029, CM-033, CM-035 |
| Back-end (banco de dados e API) | 11 | CM-010, CM-016, CM-017, CM-018, CM-026, CM-027, CM-028, CM-034, CM-037, CM-038, CM-039 |
| Correção de bugs | 7 | CM-008, CM-013, CM-022, CM-023, CM-024, CM-032, CM-039 |
| Adição de funcionalidades | 9 | CM-004, CM-005, CM-006, CM-007, CM-014, CM-015, CM-019, CM-027, CM-035 |
| Configuração (complemento) | 9 | CM-009, CM-012, CM-021, CM-025, CM-030, CM-031, CM-037, CM-038, CM-039 |
| **Total de mudanças registradas** | **37** | CM-001 a CM-039 (exceto CM-011 e CM-036, planejadas) |

## 6. Mudanças planejadas (ideias ainda não aprovadas)

| ID | Tipo | Descrição | Observação |
|---|---|---|---|
| CM-011 | Adição de funcionalidade | Área para o dono do restaurante cadastrar e divulgar o próprio restaurante | **Parte feita na 2.2.0** (CM-034 e CM-035: painel, reservas e planta). Falta o dono editar a divulgação (fotos, descrição, cardápio) |
| CM-036 | Adição de funcionalidade | Página de cadastro para restaurantes pedirem para entrar (hoje a equipe cadastra pelo `npm run conta-restaurante`) | Ideia da 2.2.0 |

## 7. Como registrar uma nova mudança

Modelo de linha:

```text
| CM-0XX | AAAA-MM-DD | Tipo | O que mudou (1 frase) | arquivos | versão alvo | Planejada / Em revisão / Aprovada / Concluída / Rejeitada |
```

| Ordem | Passo |
|---|---|
| 1 | Abrir um branch |
| 2 | Fazer a mudança |
| 3 | Abrir o Pull Request com o modelo preenchido |
| 4 | Esperar o CI ficar verde |
| 5 | Revisar |
| 6 | Fazer o teste de aceitação |
| 7 | Fazer o merge |
| 8 | Atualizar este documento, o Controle de Versões e o CHANGELOG |
| 9 | Criar a tag da versão |
