# Relatório de Implementação — Rota do Sabor

**Disciplina:** Sistemas Distribuídos · **Professor:** Legilmo Oliveira
**Aluno:** Thiago Louback · **Projeto:** N2 (parte única) · **Entrega:** 04/12/2026

## 1. Objetivo

O pedido foi implementar **2 conceitos de Sistemas Distribuídos** no projeto de Mobile, com os exemplos **Chaves e Segurança do Firebase** e **Balanceamento de Carga**, e entregar um relatório de implementação.

A base é o app **Rota do Sabor 2.0**, o mesmo da disciplina de Programação e Dispositivos Móveis. Ele já tinha login com Google (FirebaseAuth), Firestore, SQLite, API REST e mapa. Sobre ele foram implementados **os dois conceitos citados pelo professor**, e mais dois de reforço: controle de concorrência e tolerância a falhas.

O visual e as regras do app foram mantidos. Só mudaram o texto do botão ("Reservando...") e as mensagens de erro da reserva.

## 2. Visão geral da solução

```
 Celular (Rota do Sabor 2.0)                       PC (servidor, pasta backend-sd/)
┌────────────────────────┐ token do Google  ┌───────────────────────────────────────────────┐
│ Login Google ─► Firebase│ + chave do app   │ Balanceador :3000 (round-robin, saúde,        │
│ Auth (token de ID)      │────────────────► │  failover, limite de pedidos)                 │
│ SQLite + Firestore      │   HTTP + JSON    │     │            │            │               │
│ retry + modo offline    │                  │  api-1 :3001  api-2 :3002  api-3 :3003        │
└───────────┬────────────┘                  │  (cada cópia confere o token do Firebase)     │
            │ regras de segurança            │        └──── banco SQLite único (transação) ──┘
            ▼                                └───────────────────────────────────────────────┘
   Firebase (rota-do-sabor-f38e4)   ◄─── chaves públicas do Google (conferência da assinatura)
```

| Parte | Tecnologia | Onde |
|---|---|---|
| App Android 2.0 | Kotlin, Jetpack Compose, FirebaseAuth, Firestore, SQLite | `app/` |
| API REST (3 cópias) | Node.js 24 + Express 4, SQLite embutido | `backend-sd/src/app.js` |
| Conferência do token Firebase | Node.js `crypto` (sem biblioteca extra) | `backend-sd/src/firebaseToken.js` |
| Balanceador / gateway | Node.js `http` | `backend-sd/src/balanceador.js`, `cluster.js` |
| Regras do Firestore | Firebase Security Rules | `firebase/firestore.rules` |

## 3. Funcionalidades implementadas

| # | Funcionalidade | Conceito de SD | Arquivo principal |
|---|---|---|---|
| F1 | App manda o token do login Google em cada pedido de reserva | Segurança do Firebase | `HttpReservasApi`, `Firebase.kt` |
| F2 | Servidor confere a assinatura do token com as chaves públicas do Google (projeto e validade) | Segurança do Firebase | `firebaseToken.js` |
| F3 | Reserva gravada no nome do uid do token; ninguém reserva, vê ou cancela no nome de outra pessoa | Segurança / autenticação | `app.js` (`donoDoPedido`) |
| F4 | Regras do Firestore conferem dono **e** conteúdo (1 a 12 pessoas, horários válidos, só campos conhecidos) | Segurança do Firebase | `firebase/firestore.rules` |
| F5 | Chaves SHA-1/SHA-256 cadastradas e chave de API restringível ao app | Chaves do Firebase | `docs/sexta/PASSO_A_PASSO_FIREBASE_SEXTA.md` |
| F6 | Chave do app (`X-API-Key`) e limite de 300 pedidos/min (429) | Segurança / API gateway | `app.js`, `balanceador.js` |
| F7 | 3 cópias da API atrás de um balanceador round-robin | Balanceamento de carga | `balanceador.js`, `cluster.js` |
| F8 | Cópia caída sai da fila e volta sozinha; pedido refeito em outra cópia | Failover / transparência | `balanceador.js` |
| F9 | Mesma mesa para duas pessoas → só uma consegue (409) | Controle de concorrência | `reservarComTransacao` |
| F10 | Timeout, 3 tentativas com espera crescente, idempotência na reserva | Tolerância a falhas | `Resiliencia.kt`, `ReservaRepository.kt` |
| F11 | Restaurantes: servidor → cache SQLite → lista fixa (o app nunca trava) | Tolerância a falhas | `RestauranteRepository.kt` |
| F12 | Reservas da conta trazidas do servidor ao entrar | Sincronização | `AppViewModel.sincronizarReservas` |

## 4. Conceito 1 — Chaves e Segurança do Firebase

**Chaves SHA-1/SHA-256.** O Firebase só libera o login com Google para o app assinado com a chave cadastrada no projeto. Um app com o mesmo nome de pacote e outra assinatura é recusado.

**Token de identidade conferido no servidor.** Depois do login, o FirebaseAuth entrega ao app um **token (JWT)** assinado pelo Google com uma chave privada. Em cada reserva, o app manda esse token no cabeçalho `Authorization: Bearer ...`. Cada cópia do servidor faz o mesmo que o Firebase Admin SDK, escrito à mão para ficar visível:

1. confere a **assinatura RS256** com as **chaves públicas** que o Google publica (guardadas em memória pelo tempo do `Cache-Control`);
2. confere o **projeto** (`aud`/`iss` = `rota-do-sabor-f38e4`), a **validade** (`exp`, `iat`) e o **dono** (`sub` = uid).

Um token falso, alterado, vencido ou de outro projeto recebe **401**. A reserva é gravada no nome do **uid verdadeiro**, mesmo que o app envie outro nome. Se o servidor não consegue baixar as chaves do Google, responde **503** e o app tenta de novo.

**Regras de segurança do Firestore.** Na quinta, as regras diziam só *quem* pode mexer: cada pessoa nos próprios dados. Agora dizem também *o que* pode ser gravado: lista fechada de campos, de 1 a 12 pessoas, horários válidos e textos com tamanho máximo.

**Chave de API do Firebase.** A chave não é segredo, porque vai dentro de todo APK. O que protege os dados são as regras e o token. O passo a passo ensina a restringir a chave ao pacote do app com a SHA-1.

**Contas locais.** O login por e-mail e senha não passa pelo Firebase. Ele continua podendo reservar usando só a chave do app, mas **não consegue se passar por uma conta Google**: pedir os dados de um usuário `google:...` sem token recebe **403**. Com `EXIGIR_LOGIN_GOOGLE=1`, o servidor aceita reservas só de contas Google.

## 5. Conceito 2 — Balanceamento de carga

O app fala só com o **balanceador** (porta 3000), que é a porta de entrada única, como um API gateway. Ele reparte os pedidos entre **3 cópias idênticas** da API:

- **Round-robin:** 1, 2, 3, 1, 2, 3...
- **Verificação de saúde:** a cada 2 s chama `GET /saude` de cada cópia; a que cai sai da fila e volta sozinha.
- **Failover:** se a cópia escolhida não responde, o pedido vai para outra. Um `POST` só é refeito quando é seguro (tem `Idempotency-Key`).
- **Replicação com consistência:** as cópias usam o **mesmo banco** com transação. Por isso o token e a reserva valem em qualquer cópia (transparência de replicação).

## 6. Conceitos de reforço

- **Controle de concorrência:** a decisão "a mesa está livre?" fica no servidor, numa transação `BEGIN IMMEDIATE`. Contar as reservas e gravar a nova são um passo só, mesmo com 3 processos. Quem chega depois recebe **409** e vê *"Esse horário já foi reservado por outra pessoa"*.
- **Tolerância a falhas:**
  - Timeout de 3 s e até 3 tentativas com espera crescente (0,4 s e 0,8 s).
  - Cada clique em "Confirmar reserva" tem uma chave de idempotência, para o retry não duplicar a reserva.
  - Sem servidor, o app continua navegando com a lista salva, mas **não reserva**: consistência vem antes de disponibilidade.

## 7. Decisões de projeto

| Decisão | Motivo |
|---|---|
| Base = app da quinta 2.0 | É o padrão dos 3 projetos e já tem Firebase, o exemplo citado pelo professor. |
| Conferir o token "à mão" com `crypto` | Sem biblioteca extra, e cada passo da segurança fica visível para explicar. |
| Servidor próprio, local | Dá para mostrar ao vivo o balanceamento, a queda de uma cópia, o 409 e o 401. |
| Restaurantes vindos do balanceador (e não do Render) | A apresentação funciona sem depender da internet. |
| `google-services.json` e `backend-sd/.chave` fora do Git | Configuração do projeto e chave do servidor não vão para o repositório. |

## 8. Testes e resultados

| Conjunto | Qtde | Resultado |
|---|---|---|
| Servidor: API (`api.test.js`) | 14 | passaram |
| Servidor: balanceador (`balanceador.test.js`) | 9 | passaram |
| Servidor: processos reais (`multiprocesso.test.js`) | 2 | passaram |
| Servidor: **segurança do Firebase** (`firebase.test.js`) | 13 | passaram |
| App: regras do app (`AppStateTest`) e persistência (`PersistenciaTest`), herdados da quinta | 18 | passaram |
| App: SD — retry, 409, idempotência, token no cabeçalho (`SistemasDistribuidosTest`) | 13 | passaram |
| `assembleDebug` e `lintDebug` | — | sem erros |

Os testes de segurança fabricam tokens no mesmo formato do Firebase, com um par de chaves RSA de teste no lugar das do Google:

- um token verdadeiro cria a reserva no nome do uid, mesmo que o app mande outro nome;
- um token assinado por outra chave, com os dados alterados, vencido, de outro projeto, com `alg: none` ou mal formado recebe **401**;
- cada conta Google só vê e cancela as próprias reservas, e uma conta local não se passa por conta Google;
- o token passa pelo balanceador e qualquer cópia confere;
- sem acesso às chaves do Google o servidor responde **503**.

## 9. Evidências da execução real

Arquivo completo: [`evidencias_demo.txt`](evidencias_demo.txt). Execução de `npm run cluster` + `curl` em 26/11/2026:

```
sem chave do app: 401 · chave errada: 401 · chave certa: 200
token falsificado (kid real do Google, assinado por outra chave): 401
   log: [api-1] token recusado: Assinatura do token inválida.
conta local pedindo dados de "google:uid-da-vitima" sem token: 403
round-robin (6 pedidos): api-1, api-2, api-3, api-1, api-2, api-3
Ana 201 (api-1) · Carla mesma mesa 409 (api-2)
```

**Teste no celular real** (Samsung A25 no cabo USB, 26 e 27/11/2026). Prints em `docs/evidencias/`:

| Passo no app | O que o balanceador registrou | Resultado na tela |
|---|---|---|
| Abrir o app | `GET /restaurantes -> api-1 (200)` | "Lista atualizada pelo servidor" |
| Entrar (conta local) | `GET /reservas?usuario=... -> api-2 (200)` | reservas da conta sincronizadas |
| Bargaço · Hoje · 20:00 · Mesa para 4 (já da Ana) | `POST /reservas -> api-1 (409)` | "Esse horário já foi reservado por outra pessoa..." |
| Mesma mesa às 21:00 | `POST /reservas -> api-2 (201)` | "Reserva confirmada" |
| api-2 derrubada → Cancelar no Perfil | `api-2 caiu (saiu da fila)` · `DELETE -> api-3 (204)` | reserva cancelada sem erro (failover) |
| **Login com Google** (27/11) → Parraxaxá · Hoje · 20:00 · Mesa para 2 | `POST /reservas -> api-2 (201)`; no banco: `usuario = google:<uid>`, `conta_google = 1` | "Reserva confirmada" (print 5): o servidor conferiu o token do Firebase com as chaves do Google |

## 10. Limitações conhecidas

- **Login Google no celular:** testado no celular real em 27/11 com a conta Google do aluno: a reserva chegou ao servidor com o token conferido e ficou no nome do uid (`google:<uid>`). O caso de token falso foi provado pelos testes automáticos e pelo `curl`.
- **Regras do Firestore:** precisam ser publicadas pelo aluno no console. Não foram testadas com o emulador do Firebase; o passo a passo usa o simulador de regras do próprio console.
- **Sem HTTPS** no servidor local: `http` só é liberado na versão *debug*. Em produção seria obrigatório HTTPS.
- **Pontos únicos de falha:** há um só balanceador e um só arquivo de banco. Em produção seriam replicados.
- **Chave do app dentro do APK:** identifica o app, mas pode ser extraída. Quem identifica a **pessoa** é o token do Firebase.

## 11. Roteiro de teste e apresentação

- [ ] `cd backend` → `npm run cluster` (balanceador + 3 cópias, mostra `Firebase: rota-do-sabor-f38e4`).
- [ ] Celular no cabo USB → `adb reverse tcp:3000 tcp:3000` → abrir o app: lista de restaurantes "atualizada pelo servidor".
- [ ] Entrar com **Google** → reservar *Bargaço · Hoje · 20:00 · Mesa para 4* → "Reserva confirmada" (log: `POST /reservas -> 201`).
- [ ] Sair, entrar com **e-mail** (outra pessoa) e tentar a mesma mesa → mensagem de horário já reservado (409).
- [ ] No navegador: `http://localhost:3000/restaurantes` → 401 (sem chave); `http://localhost:3000/balanceador/status` → 3 cópias.
- [ ] `derrubar 2` no terminal do cluster → o app continua funcionando; `status` mostra `api-2` fora; `subir 2`.
- [ ] Token falso via `curl` (ver evidências) → 401.
- [ ] Console do Firebase: regras novas publicadas e simulador mostrando *Permitido/Negado*.
- [ ] `sair` no cluster → o app mostra a lista salva e não deixa reservar ("Sem conexão").

## 12. Como executar

```bash
cd backend-sd
npm install          # só na primeira vez (Node 22.13 ou mais novo)
npm run cluster      # balanceador + 3 cópias; deixe aberto
npm test             # 47 testes do servidor (em outro terminal)
adb reverse tcp:3000 tcp:3000   # celular no cabo USB (ou emulador)
```

App: abra a pasta no Android Studio. É preciso que `app/google-services.json` (o mesmo da quinta) e `backend-sd/.chave` existam, então suba o servidor uma vez antes de compilar. Para usar pelo Wi-Fi, coloque `servidorUrl=http://IP-DO-PC:3000` em `gradle.properties`. Testes: `./gradlew testDebugUnitTest assembleDebug lintDebug`.

## 13. Referência às aulas

- **Aula 01:** cliente-servidor, falhas parciais, sincronização.
- **Aula 02:** transparência (replicação, falha, concorrência), escalabilidade horizontal, **balanceamento de carga**, API gateway.
- **Aula 03:** race condition, transações, timeout + retry.
- **Aula 04:** REST, status HTTP (401, 403, 409, 429, 503), idempotência, nomeação (uid × e-mail × endereço).

## 14. Versão 2.2.0 — área do restaurante (29/11/2026)

- **Estado compartilhado entre as cópias:** o restaurante entra com e-mail e senha (senha guardada como hash scrypt). A sessão fica no banco único, então qualquer cópia (api-1, api-2, api-3) reconhece o login. No teste do celular, o login foi atendido pela api-1 e o painel pela api-2.
- **Concorrência na planta do salão:** o cliente escolhe a mesa tocando na planta; a reserva continua dentro da mesma transação, e cada mesa só tem 1 reserva por dia e horário (409).
- **Código:** `backend-sd/src/salao.js` (servidor), `data/SalaoApi.kt`, `viewmodel/DonoViewModel.kt`, `screens/PlantaDoSalao.kt` e `screens/DonoScreen.kt` (app). 9 testes novos no servidor e 7 no app.
- **Conta de teste:** `docs/RESTAURANTE_TESTE.md` (Bargaço).
