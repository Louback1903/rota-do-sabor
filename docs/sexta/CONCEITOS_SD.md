# Conceitos de Sistemas Distribuídos no Rota do Sabor

← [Relatório principal](README.md) · [Roteiro](ROTEIRO.md) · **Conceitos** · [Implementação](RELATORIO_IMPLEMENTACAO.md) · [Firebase](PASSO_A_PASSO_FIREBASE_SEXTA.md) · [Página inicial](../../README.md)

Objetivo: mapa rápido para a apresentação, ligando cada conceito ao código e à prova executável.

Em linguagem simples:

- Cada linha da tabela da seção 1 responde: qual problema o conceito resolve, em que arquivo ele está e como provar que funciona.
- As seções 2 a 6 mostram o pedido HTTP e a resposta de cada conceito.
- A seção 7 lista todas as rotas da API. Termos técnicos: [glossário](README.md#9-glossário).

| Resumo | Valor |
|---|---|
| Conceitos pedidos | Chaves e Segurança do Firebase; Balanceamento de Carga |
| Reforços | Controle de concorrência; Tolerância a falhas; Estado compartilhado |
| Onde | App Android ([app/](../../app/), projeto de Mobile) + serviço de reservas ([backend-sd/](../../backend-sd/): balanceador + api-1/2/3 + SQLite único) |
| Execução | Nuvem (Render, `https://rota-do-sabor-reservas-b0yd.onrender.com`) e PC (`npm run cluster`) |
| Prova automática | `cd backend-sd` e `npm test` → 48 testes passando (01/12/2026) |

## 1. Mapa conceito → código → prova

| # | Conceito | Problema que resolve | Implementação (arquivo: função) | Teste | Demo ([Roteiro](ROTEIRO.md)) |
|---|---|---|---|---|---|
| 1 | Chaves e Segurança do Firebase (pedido) | Identidade forjada; acesso sem o app | [firebaseToken.js](../../backend-sd/src/firebaseToken.js): `verificarTokenFirebase`; [app.js](../../backend-sd/src/app.js): `chaveValida`, `donoDoPedido`; [Firebase.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/Firebase.kt): `tokenDoFirebase`; [firestore.rules](../../firebase/firestore.rules) | [firebase.test.js](../../backend-sd/test/firebase.test.js) (13); [api.test.js](../../backend-sd/test/api.test.js) "SEGURANÇA" | JWT forjado → 401; sem `X-API-Key` → 401; `google:<uid>` sem token → 403 |
| 2 | Balanceamento de Carga (pedido) | Gargalo e ponto único de falha em 1 servidor | [balanceador.js](../../backend-sd/src/balanceador.js): `escolher`, `encaminhar`, `verificarSaude`; [cluster.js](../../backend-sd/src/cluster.js): `subir`, `derrubar` | [balanceador.test.js](../../backend-sd/test/balanceador.test.js) (10) | `X-Instancia`: api-1, api-2, api-3 em rodízio; `derrubar 2` sem erro no app |
| 3 | Controle de concorrência | Mesma mesa para duas pessoas (condição de corrida) | [app.js](../../backend-sd/src/app.js): `reservarComTransacao` | [api.test.js](../../backend-sd/test/api.test.js) "CONCORRÊNCIA"; [multiprocesso.test.js](../../backend-sd/test/multiprocesso.test.js) | 20 POST simultâneos → 1×201 e 19×409; celular recebe 409 |
| 4 | Tolerância a falhas | Réplica caída, rede lenta, resposta perdida, excesso de pedidos | [Resiliencia.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/Resiliencia.kt): `comRetry`; [ReservaRepository.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/ReservaRepository.kt): `reservar`; [ReservasApi.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/ReservasApi.kt): `acordarServidor`; [balanceador.js](../../backend-sd/src/balanceador.js): `encaminhar`, `limitado` | [SistemasDistribuidosTest.kt](../../app/src/test/java/br/edu/novaroma/rotadosabor/SistemasDistribuidosTest.kt) (14); [api.test.js](../../backend-sd/test/api.test.js) "IDEMPOTÊNCIA"; [balanceador.test.js](../../backend-sd/test/balanceador.test.js) "FAILOVER", "THROTTLING" | Retry com a mesma idempotency key → 200; réplica derrubada sem erro |
| 5 | Estado compartilhado | Sessão criada numa réplica desconhecida nas outras | [salao.js](../../backend-sd/src/salao.js): `exigirDono`, tabela `sessoes_restaurante` | [salao.test.js](../../backend-sd/test/salao.test.js) (9, numa réplica); entre réplicas: [teste simulado](../segunda/teste_simulado/resultado_30-11-2026.txt) | Login do dono numa réplica, painel em outra |

## 2. Chaves e Segurança do Firebase

Três camadas independentes: chave do app, JWT do Firebase e regras do Firestore. Configuração: [PASSO_A_PASSO_FIREBASE_SEXTA.md](PASSO_A_PASSO_FIREBASE_SEXTA.md).

| Etapa | O que é conferido | Falha |
|---|---|---|
| `X-API-Key` | Igual à `API_KEY` do servidor (hash SHA-256 + `timingSafeEqual`, em `chaveValida`) | 401 |
| Formato | JWT com 3 partes base64url | 401 |
| Algoritmo | `alg` = RS256 (rejeita `alg: none`) | 401 |
| Assinatura | Certificado público do Google pelo `kid`, com cache pelo `Cache-Control: max-age` (`criarBuscadorDeChaves`) | 401 |
| Claims | `aud` = projeto, `iss` = `https://securetoken.google.com/<projeto>`, `exp`/`iat` com folga de 60 s, `sub` não vazio | 401 |
| Certificados | Download do Google falhou (timeout 5 s) | 503 |
| Dono | Reserva gravada no `sub` (uid) do token, ignorando o e-mail enviado pelo app (`donoDoPedido`) | — |

```text
POST /reservas                                     HTTP/1.1 401 Unauthorized
X-API-Key: <chave>                                 x-instancia: api-3
Authorization: Bearer abc.def.ghi                  {"erro":"Login do Google inválido ou vencido. Entre de novo."}

GET /reservas?usuario=google:uid-da-vitima         HTTP/1.1 403 Forbidden
X-API-Key: <chave>        (sem Authorization)      {"erro":"Conta Google exige o token de login."}
```

## 3. Balanceamento de Carga

| Item | Valor |
|---|---|
| Algoritmo | Round-robin entre réplicas saudáveis (`escolher`) |
| Health check | `GET /saude` a cada 2 s, timeout 1,5 s (`verificarSaude`) |
| Failover | Erro de conexão → réplica sai da fila; pedido segue para a próxima (`encaminhar`) |
| POST com falha | Repetido em outra réplica só com `Idempotency-Key` ou se não chegou à réplica; senão 504 |
| Sem réplica viva | 503 + `Retry-After: 2` |
| Nuvem | Mesmo `npm run cluster` dentro do container do Render |

Captura num cluster local de teste com `PORT=3100` (réplicas 3101-3103), api-2 derrubada:

```text
$ curl -s $URL/balanceador/status
{"balanceador":"ok","instancias":[
  {"nome":"api-1","endereco":"127.0.0.1:3101","saudavel":true,"atendidos":8},
  {"nome":"api-2","endereco":"127.0.0.1:3102","saudavel":false,"atendidos":5},
  {"nome":"api-3","endereco":"127.0.0.1:3103","saudavel":true,"atendidos":8}]}

[balanceador] api-2 falhou (ECONNREFUSED); tentando outra cópia
[balanceador] GET /restaurantes -> api-3 (200)
```

## 4. Controle de concorrência

| Etapa | Comando / regra (`reservarComTransacao`) |
|---|---|
| Lock | `BEGIN IMMEDIATE` (lock de escrita no início da transação) |
| Espera | `PRAGMA busy_timeout = 5000` (em `abrirBanco`) |
| Verificação | Mesa da planta: no máximo 1 reserva por `restaurante_id + data + horario + mesa_id` |
| Resultado | `COMMIT` → 201; mesa ocupada → `ROLLBACK` → 409 |

```text
HTTP/1.1 409 Conflict
x-instancia: api-1
{"erro":"Essa mesa já está reservada nesse dia e horário. Escolha outra mesa ou horário."}
```

## 5. Tolerância a falhas

| Mecanismo | Valor | Onde |
|---|---|---|
| Timeout do app | 8 s por pedido | `HttpReservasApi`, `SalaoApi` |
| Acordar a nuvem | `GET /saude` ao abrir o app, timeout 90 s | `acordarServidor` |
| Retry | 3 tentativas, backoff 400 ms → 800 ms, só para `FalhaDeRede` | `comRetry` |
| Idempotency key | UUID por clique, reusado no retry | `ReservaRepository.reservar` |
| Timeout balanceador → réplica | 5 s | `criarBalanceador` |
| Rate limiting | 300/min por IP → 429 + `Retry-After: 60` | `limitado` |
| IP real atrás do proxy | `CONFIAR_PROXY=1` → 1º IP do `X-Forwarded-For` | `criarBalanceador({ confiarProxy })` |
| Sem servidor | Reserva recusada (consistência antes de disponibilidade) | `ResultadoReservar.SemConexao` |

```text
1ª tentativa  POST /reservas  Idempotency-Key: 7f1c-demo-ana  -> 201 Created  (id 1)
retry         POST /reservas  Idempotency-Key: 7f1c-demo-ana  -> 200 OK       (id 1, sem duplicar)
```

Teste de rate limiting atrás de proxy ([balanceador.test.js](../../backend-sd/test/balanceador.test.js), limite 2/min):

```text
X-Forwarded-For: 200.1.1.1, 10.0.0.1   -> 200, 200, 429
X-Forwarded-For: 200.2.2.2, 10.0.0.1   -> 200   (outro cliente, contador próprio)
```

## 6. Estado compartilhado

| Item | Valor ([salao.js](../../backend-sd/src/salao.js)) |
|---|---|
| Rota | `POST /dono/login` → `{token, restauranteId, restauranteNome}` |
| Armazenamento | Hash SHA-256 do token em `sessoes_restaurante`, no SQLite único; validade de 12 h |
| Uso | Cabeçalho `X-Dono-Token` em `/dono/...`; qualquer réplica valida (`exigirDono`) |
| Senha | Hash scrypt com sal |
| Prova entre réplicas | Teste simulado de 30/11: "sessão aceita por api-1, api-2"; Galaxy A25 em 29/11: login na api-1, painel na api-2 |

## 7. Rotas da API

Todas exigem `X-API-Key` (sem ela: 401), exceto `GET /saude` e `GET /balanceador/status`. Pelo balanceador, qualquer rota pode responder 429 (limite) ou 503 (nenhuma réplica).

| Rota | Função | Respostas |
|---|---|---|
| `GET /saude` | Health check da réplica | 200 |
| `GET /balanceador/status` | Réplicas, saúde e contadores (responde o balanceador) | 200 |
| `GET /restaurantes` | Lista dos 14 restaurantes | 200, 401 |
| `GET /restaurantes/{id}` | Um restaurante | 200, 401, 404 |
| `GET /restaurantes/{id}/mesas?data=&horario=` | Planta do salão com mesas reservadas | 200, 401, 404 |
| `POST /reservas` | Cria reserva | 201, 200, 400, 401, 403, 409, 503 |
| `GET /reservas?usuario=` | Reservas da conta | 200, 400, 401, 403, 503 |
| `DELETE /reservas/{id}?usuario=` | Cancela e libera a mesa | 204, 400, 401, 403, 404, 503 |
| `POST /dono/login` | Abre a sessão do dono | 200, 401 |
| `POST /dono/sair` | Encerra a sessão | 204, 401 |
| `GET /dono/painel?data=` | Reservas do dia e mesas do restaurante | 200, 401 |
| `PUT /dono/mesas` | Salva a planta inteira (em transação) | 200, 400, 401 |
| `PATCH /dono/mesas/{id}` | Tempo de espera da mesa (0 a 240 min) | 200, 400, 401, 404 |
| `DELETE /dono/reservas/{id}` | Cancela reserva do próprio restaurante | 204, 401, 403, 404 |

Rotas de clientes: [app.js](../../backend-sd/src/app.js). Rotas de `/restaurantes/{id}/mesas` e `/dono/...`: [salao.js](../../backend-sd/src/salao.js) `registrarRotasDoSalao`.

## 8. Ligação com as aulas

| Aula | Assunto | No projeto |
|---|---|---|
| 01 | Cliente-servidor, falhas parciais, sincronização | App ↔ serviço; reservas da conta trazidas ao entrar (`sincronizarReservas`) |
| 02 | Transparência, escalabilidade horizontal, balanceamento, API gateway | Balanceador + 3 réplicas, local e na nuvem |
| 03 | Condição de corrida, transações, timeout e retry | `BEGIN IMMEDIATE`; `comRetry` |
| 04 | REST, códigos HTTP, idempotência | Rotas acima; `Idempotency-Key`; reserva ligada ao uid |

## 9. Glossário rápido

| Termo | Definição curta |
|---|---|
| JWT / RS256 | Token assinado; RS256 = RSA + SHA-256 (chave privada assina, pública confere) |
| `kid` | Identificador da chave que assinou o token |
| Réplica | Cópia idêntica do servidor (api-1, api-2, api-3) |
| Round-robin | Rodízio: cada pedido vai para a próxima réplica |
| Health check / failover | Teste periódico de vida / desvio automático para outra réplica |
| Idempotency key | Identificador do pedido; repetir não duplica |
| Rate limiting | Limite de pedidos por cliente por janela de tempo |
| `X-Forwarded-For` | IP original do cliente, informado pelo proxy reverso |
| Transação ACID | Bloco atômico, consistente, isolado e durável |
| 401 / 403 / 409 / 429 | Não autenticado / proibido / conflito / pedidos demais |

Glossário completo: [relatório principal](README.md#9-glossário).

---

← [Relatório principal](README.md) · [Roteiro](ROTEIRO.md) · **Conceitos** · [Implementação](RELATORIO_IMPLEMENTACAO.md) · [Firebase](PASSO_A_PASSO_FIREBASE_SEXTA.md) · [Página inicial](../../README.md)
