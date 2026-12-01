# Relatório de Implementação — Sistemas Distribuídos

← [Relatório principal](README.md) · [Roteiro](ROTEIRO.md) · [Conceitos](CONCEITOS_SD.md) · **Implementação** · [Firebase](PASSO_A_PASSO_FIREBASE_SEXTA.md) · [Página inicial](../../README.md)

Objetivo: registrar como o serviço distribuído foi construído, com algoritmos, parâmetros, decisões, testes e histórico.

Em linguagem simples:

- Este documento é a "planta da obra": que tecnologia foi usada, o que cada parte faz e por que foi feito assim.
- Para entender o resultado sem detalhes técnicos, leia antes o [relatório principal](README.md). Termos técnicos: [glossário](README.md#9-glossário).

| Resumo | Valor |
|---|---|
| Aluno | Thiago Louback |
| Disciplina / professor | Sistemas Distribuídos (sexta-feira) / Legilmo Oliveira |
| Base | App Rota do Sabor 2.0 (cadeira de Programação e Dispositivos Móveis, [docs/quinta](../quinta/README.md)) |
| Versão atual | 2.3.1 (`versionCode` 9), PR [#13](https://github.com/Louback1903/rota-do-sabor/pull/13) mesclado em 01/12/2026 (tag [`v2.3.1`](https://github.com/Louback1903/rota-do-sabor/tree/v2.3.1)); a 2.3.1 só mudou mapa e perfil no app |
| Serviço | [backend-sd/](../../backend-sd/): Node.js ≥ 22.13, Express 4, `node:sqlite` |
| Implantação | PC (`npm run cluster`) e Render Web Service `rota-do-sabor-reservas` (desde a 2.3.0) |
| Testes | 48 do serviço + 45 do app (14 `SistemasDistribuidosTest` e 7 `SalaoTest` tratam de SD) + 8 da API do catálogo = 101 |

## 1. Stack

| Parte | Tecnologia | Arquivo |
|---|---|---|
| App Android | Kotlin, Jetpack Compose, FirebaseAuth, Firestore, SQLite | [app/](../../app/) |
| Cliente HTTP | `HttpURLConnection` + `org.json`, sem biblioteca externa | [ReservasApi.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/ReservasApi.kt), [SalaoApi.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/SalaoApi.kt) |
| API REST (réplica) | Express + `node:sqlite` (`DatabaseSync`) | [app.js](../../backend-sd/src/app.js), [server.js](../../backend-sd/src/server.js) |
| Validação do JWT | Módulo `crypto` do Node | [firebaseToken.js](../../backend-sd/src/firebaseToken.js) |
| Balanceador | Módulo `http` do Node | [balanceador.js](../../backend-sd/src/balanceador.js) |
| Orquestração | `child_process.fork` + `readline` | [cluster.js](../../backend-sd/src/cluster.js) |
| Chave do app | Variável `API_KEY` (com `trim`) ou arquivo `backend-sd/.chave` | [chave.js](../../backend-sd/src/chave.js) |
| Área do restaurante | Sessão no banco, scrypt, planta do salão | [salao.js](../../backend-sd/src/salao.js) |
| Regras da nuvem | Firestore Security Rules | [firestore.rules](../../firebase/firestore.rules) |
| Implantação | Web Service criado no painel do Render; o [render.yaml](../../render.yaml) documenta a mesma configuração | [docs/segunda/DEPLOY.md](../segunda/DEPLOY.md) |

## 2. Funcionalidades

| # | Funcionalidade | Conceito | Implementação (arquivo: função) |
|---|---|---|---|
| F1 | App envia `Authorization: Bearer <JWT>` em cada pedido de reserva | Segurança Firebase | `ReservasApi.kt`: `HttpReservasApi.chamar`; `Firebase.kt`: `tokenDoFirebase` |
| F2 | Servidor valida assinatura RS256 e claims | Segurança Firebase | `firebaseToken.js`: `verificarTokenFirebase` |
| F3 | Reserva gravada no uid do token (`google:<uid>`) | Autenticação | `app.js`: `donoDoPedido` |
| F4 | Regras do Firestore: dono + validação de campos | Segurança Firebase | `firestore.rules`: `dono`, `perfilValido`, `reservaValida` |
| F5 | SHA-1 e SHA-256 dos certificados debug e release cadastradas; chave de API restringível | Chaves Firebase | [PASSO_A_PASSO_FIREBASE_SEXTA.md](PASSO_A_PASSO_FIREBASE_SEXTA.md) |
| F6 | `X-API-Key` comparada em tempo constante | Segurança | `app.js`: `chaveValida` |
| F7 | 3 réplicas em round-robin | Balanceamento | `balanceador.js`: `escolher` |
| F8 | Health check e failover | Balanceamento | `balanceador.js`: `verificarSaude`, `encaminhar` |
| F9 | Rate limiting por IP, inclusive atrás de proxy | Tolerância a falhas | `balanceador.js`: `limitado`, opção `confiarProxy` |
| F10 | Mesma mesa para duas pessoas → 409 | Concorrência | `app.js`: `reservarComTransacao` |
| F11 | Timeout 8 s, retry com backoff, idempotency key | Tolerância a falhas | `Resiliencia.kt`: `comRetry`; `ReservaRepository.kt`: `reservar` |
| F12 | Acordar o serviço na nuvem ao abrir o app | Tolerância a falhas | `ReservasApi.kt`: `acordarServidor`; `AppViewModel.kt`: `init` |
| F13 | Reservas da conta trazidas ao entrar | Sincronização | [AppViewModel.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/viewmodel/AppViewModel.kt): `sincronizarReservas` |
| F14 | Sessão do dono no banco único | Estado compartilhado | `salao.js`: `exigirDono` |
| F15 | Reserva por mesa da planta na mesma transação | Concorrência | `app.js`: `reservarComTransacao` (consulta `mesaOcupada`) |
| F16 | Cluster completo rodando no Render | Implantação | `render.yaml`, `cluster.js` |

## 3. Validação do JWT do Firebase

Reimplementa os passos do Firebase Admin SDK para que cada verificação fique visível (`verificarTokenFirebase`).

| Passo | Verificação | Código | Falha |
|---|---|---|---|
| 1 | 3 partes `cabeçalho.dados.assinatura` | `partes.length !== 3` | 401 |
| 2 | `alg === 'RS256'` | `cabecalho.alg` | 401 |
| 3 | `kid` existe no conjunto de certificados do Google | `chaves[cabecalho.kid]` | 401 |
| 4 | Assinatura RSA-SHA256 confere | `crypto.verify('RSA-SHA256', ...)` | 401 |
| 5 | `aud` = projeto; `iss` = `https://securetoken.google.com/<projeto>` | `d.aud`, `d.iss` | 401 |
| 6 | `exp`, `iat` e `auth_time` válidos (folga de 60 s) | `FOLGA_RELOGIO_S` | 401 |
| 7 | `sub` não vazio, até 128 caracteres | `d.sub` | 401 |
| — | Certificados não baixados (timeout 5 s) | `ChavesIndisponiveis` | 503 |

| Item | Valor |
|---|---|
| Origem dos certificados | `https://www.googleapis.com/robot/v1/metadata/x509/securetoken@system.gserviceaccount.com` |
| Formato | Mapa `kid → certificado X.509 PEM` |
| Cache | Em memória pelo `Cache-Control: max-age` (padrão 3600 s), em `criarBuscadorDeChaves` |
| Projeto | `FIREBASE_PROJECT_ID` ou `app/google-services.json` (`lerProjetoFirebase`) |
| Modo restrito | `EXIGIR_LOGIN_GOOGLE=1`: sem token → 401 |

| Tipo de conta | Identificador gravado | Restrição |
|---|---|---|
| Conta Google | `google:<uid>` (do token) | Só vê e cancela as próprias reservas (403) |
| Conta local (e-mail/senha do app) | E-mail informado | Não pode usar o prefixo `google:` (403) |

## 4. Algoritmo do balanceador

```text
pedido chega
  ├─ /balanceador/status ............................. responde o estado (sem limite, sem chave)
  ├─ ip = 1º X-Forwarded-For (se CONFIAR_PROXY=1) ou IP do socket
  ├─ limitado(ip)? ................................... 429 + Retry-After: 60
  └─ encaminhar(excluidos = {})
       no = próxima réplica saudável fora de "excluidos" (round-robin)
       ├─ nenhuma ...................................... 503 + Retry-After: 2
       ├─ resposta ..................................... repassa + X-Balanceador: sim
       └─ erro
            ├─ conexão (ECONNREFUSED etc.) ............. saudavel = false; tenta a próxima
            ├─ idempotente (não-POST ou com chave) ..... tenta a próxima
            └─ POST sem chave .......................... 504
verificarSaude(): a cada 2 s, GET /saude em todas; 200 → volta à fila
```

| Parâmetro | Padrão | Variável |
|---|---|---|
| Porta do balanceador | 3000 (o Render define 10000) | `PORT` |
| Réplicas | 3 (portas `PORT+1` a `PORT+3`, só em `127.0.0.1`) | `INSTANCIAS` |
| Limite | 300 pedidos/min por IP | `LIMITE_POR_MINUTO` |
| Confiar no proxy | desligado (ligado no Render) | `CONFIAR_PROXY=1` |
| Banco | `backend-sd/data/rota.db` | `DB_PATH` |

## 5. Concorrência no banco

| Etapa | Implementação ([app.js](../../backend-sd/src/app.js)) |
|---|---|
| Criação do banco | `prepararBanco` roda uma vez no `cluster.js`, antes das réplicas |
| Modo do arquivo | `PRAGMA journal_mode = WAL` (em `abrirBanco`) |
| Espera por lock | `PRAGMA busy_timeout = 5000` |
| Seção crítica | `BEGIN IMMEDIATE` → idempotency key já existe? → mesa ocupada? → `INSERT` → `COMMIT` (`reservarComTransacao`) |
| Conflito | `ROLLBACK` → 409 |
| Partida simultânea | `comNovaTentativa`: até 30 tentativas de 100 ms em `SQLITE_BUSY` |

## 6. Implantação na nuvem (2.3.0)

| Item | Valor |
|---|---|
| Serviço | Render Web Service `rota-do-sabor-reservas`, plano Free, root `backend-sd`; criado no painel (o `render.yaml` serve de referência) |
| URL | `https://rota-do-sabor-reservas-b0yd.onrender.com` (o nome sem `-b0yd` pertence a outra conta, CM-039) |
| Build / start | `npm ci` / `npm run cluster` |
| Health check do Render | `/saude` |
| `API_KEY` | Definida no painel (`sync: false`); `chave.js` aplica `trim` (CM-039) |
| `FIREBASE_PROJECT_ID` | `rota-do-sabor-f38e4` |
| `CONFIAR_PROXY` | `1`: rate limit por IP real via `X-Forwarded-For` |
| App | `servidorUrl` padrão = URL do Render ([build.gradle.kts](../../app/build.gradle.kts)) |
| Build para demo local | `-PservidorUrl=http://127.0.0.1:3000` + `adb reverse tcp:3000 tcp:3000` ([ROTEIRO.md](ROTEIRO.md)) |
| Validação | 30/11/2026, Galaxy A25 sem cabo: planta carregada da nuvem e reserva confirmada; 01/12/2026: 3 réplicas saudáveis em `/balanceador/status` |

| Limitação do Render Free | Efeito | Mitigação |
|---|---|---|
| Dorme após ~15 min sem uso | 1º pedido leva até ~50 s | `acordarServidor` (timeout 90 s) ao abrir o app |
| Disco efêmero | Banco zera ao reiniciar | `semearSalao` recria contas de teste e plantas no start |
| Sem terminal interativo | Sem `derrubar` / `subir` | Demonstração de falhas no PC |

## 7. Decisões de projeto

| Decisão | Motivo |
|---|---|
| Validar o JWT com `crypto`, sem SDK | Cada etapa da segurança fica explícita no código e nos testes |
| Balanceador próprio (`http`) | Round-robin, health check, failover e 429 visíveis e testáveis |
| Banco único com transação | Todas as réplicas veem os mesmos dados (consistência forte) |
| Recusar reserva sem servidor | Evita confirmar mesa já reservada por outra pessoa |
| Mesmo cluster no PC e no Render | Nuvem para uso real; PC para demonstrar falhas ao vivo |
| `API_KEY` fora do Git | `backend-sd/.chave` no `.gitignore`; no Render, variável secreta |

## 8. Testes automáticos

`cd backend-sd` e `npm test` em 01/12/2026 (Node 24): 48 testes, 48 passando.

| Arquivo | Cobertura | Testes |
|---|---|---|
| [api.test.js](../../backend-sd/test/api.test.js) | Rotas, `X-API-Key`, 409, 20 POST simultâneos, idempotência, `X-Instancia` | 14 |
| [balanceador.test.js](../../backend-sd/test/balanceador.test.js) | Round-robin, failover (GET e POST), 503, health check, 429, 429 atrás de proxy, status, consistência | 10 |
| [multiprocesso.test.js](../../backend-sd/test/multiprocesso.test.js) | 30 POST em 2 processos reais → 1 reserva; 4 réplicas subindo juntas | 2 |
| [firebase.test.js](../../backend-sd/test/firebase.test.js) | JWT válido, forjado, alterado, vencido, outro projeto, `alg: none`, mal formado, 503, cache, token pelo balanceador | 13 |
| [salao.test.js](../../backend-sd/test/salao.test.js) | Login do dono, sessão, planta, 409 por mesa, 403 entre restaurantes | 9 |
| **Total do serviço** | | **48** |
| [SistemasDistribuidosTest.kt](../../app/src/test/java/br/edu/novaroma/rotadosabor/SistemasDistribuidosTest.kt) | Retry, 409 sem retry, mesma idempotency key no retry, token no cabeçalho | 14 |
| [SalaoTest.kt](../../app/src/test/java/br/edu/novaroma/rotadosabor/SalaoTest.kt) | Planta do salão no app | 7 |
| Demais testes do app | Estado, busca, persistência (fora de SD) | 24 |
| API do catálogo ([backend/tests](../../backend/tests/)) | Rotas da API FastAPI do catálogo (fora de SD) | 8 |
| **Total geral** | | **101** |

Os testes de segurança geram JWTs no formato do Firebase com um par de chaves RSA de teste (rodam sem internet). A sessão do dono entre réplicas não tem teste automático próprio; está provada pelo teste simulado de 30/11 e pelo teste no celular de 29/11.

## 9. Histórico

| Data | Versão | Entrega |
|---|---|---|
| 26/11/2026 | — | Serviço distribuído, validação do JWT, execução com `curl` ([evidencias_demo.txt](evidencias_demo.txt)) |
| 26/11/2026 | — | Celular: 409, reserva confirmada, cancelamento com api-2 caída |
| 27/11/2026 | 2.1.0 | Projeto único das 3 cadeiras; reserva com login Google no celular |
| 28/11/2026 | — | Regras do Firestore publicadas e testadas |
| 29/11/2026 | 2.2.0 | Área do restaurante: estado compartilhado e reserva pela planta |
| 30/11/2026 | — | Teste simulado: 30 perfis, 3 restaurantes, 77/77 verificações |
| 30/11/2026 | 2.3.0 | Cluster no Render, rate limit por `X-Forwarded-For`, `API_KEY` com `trim`, app na nuvem, timeouts de 8 s, acordar o serviço |
| 30/11/2026 | 2.3.1 | Só app: mapa e perfil (nada de SD mudou) |

Tags: [`v2.3.0`](https://github.com/Louback1903/rota-do-sabor/tree/v2.3.0) e [`v2.3.1`](https://github.com/Louback1903/rota-do-sabor/tree/v2.3.1) criadas em 01/12/2026.

A mensagem do 409 em `evidencias_demo.txt` é anterior à 2.2.0; o texto atual está em `app.js`.

---

← [Relatório principal](README.md) · [Roteiro](ROTEIRO.md) · [Conceitos](CONCEITOS_SD.md) · **Implementação** · [Firebase](PASSO_A_PASSO_FIREBASE_SEXTA.md) · [Página inicial](../../README.md)
