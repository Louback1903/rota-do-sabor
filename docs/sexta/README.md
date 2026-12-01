# Sistemas Distribuídos — Rota do Sabor (Projeto N2)

← [Página inicial](../../README.md) · **Relatório principal** · [Roteiro](ROTEIRO.md) · [Conceitos](CONCEITOS_SD.md) · [Implementação](RELATORIO_IMPLEMENTACAO.md) · [Firebase](PASSO_A_PASSO_FIREBASE_SEXTA.md)

Objetivo: mostrar os conceitos de Sistemas Distribuídos implementados no app Rota do Sabor, onde estão no código e como provar cada um.

Em linguagem simples:

- O Rota do Sabor é o app Android da cadeira de Mobile (quinta) para achar restaurantes de Recife e reservar mesa.
- Nesta cadeira, as reservas passaram a ser atendidas por um serviço distribuído: 3 cópias do servidor atrás de um "porteiro" (o balanceador) que reparte os pedidos.
- Se uma cópia cai, as outras atendem; duas pessoas nunca ficam com a mesma mesa; ninguém reserva no nome de outra conta Google.
- O serviço roda na nuvem (Render) e no PC; no PC dá para derrubar uma cópia ao vivo.

Comece por aqui: [ROTEIRO.md](ROTEIRO.md) (ordem de leitura e demonstração de 04/12, passo a passo).

| Resumo | Valor |
|---|---|
| Aluno | Thiago Louback |
| Disciplina / professor | Sistemas Distribuídos (sexta-feira) / Legilmo Oliveira |
| Apresentação | Sexta, 04/12/2026 |
| Pedido | Pelo menos 2 conceitos de SD no projeto de Mobile (exemplos citados: Chaves e Segurança do Firebase; Balanceamento de Carga) |
| Entregue | Os 2 conceitos citados + 3 de reforço (concorrência, tolerância a falhas, estado compartilhado) |
| Versão do app | 2.3.1 (`versionCode` 9), PR [#13](https://github.com/Louback1903/rota-do-sabor/pull/13) mesclado em 01/12/2026; última tag: [`v2.3.1`](https://github.com/Louback1903/rota-do-sabor/tree/v2.3.1) |
| Serviço distribuído | Balanceador + 3 réplicas da API + banco SQLite único ([backend-sd/](../../backend-sd/)) |
| Onde roda | Nuvem (Render, desde a 2.3.0): `https://rota-do-sabor-reservas-b0yd.onrender.com`. Demonstração de falhas: PC |
| Testes automáticos | 48 do serviço de reservas (todos passando em 01/12/2026) + 45 do app + 8 da API do catálogo = 101 |
| Repositório | [github.com/Louback1903/rota-do-sabor](https://github.com/Louback1903/rota-do-sabor) |

A versão 2.3.1 só mudou o mapa e o perfil no app; nada de SD mudou desde a 2.3.0.

## 1. Pedido x entrega

O que o professor pediu, qual conceito atende, onde está no código e como provar.

| Pedido do professor → conceito | Onde está no código | Como provar (teste) | Como provar (demo) |
|---|---|---|---|
| 1º conceito citado: **Chaves e Segurança do Firebase** | App: [Firebase.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/Firebase.kt) `tokenDoFirebase`; [ReservasApi.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/ReservasApi.kt) `HttpReservasApi.chamar`. Servidor: [firebaseToken.js](../../backend-sd/src/firebaseToken.js) `verificarTokenFirebase`; [app.js](../../backend-sd/src/app.js) `chaveValida`, `donoDoPedido`. Nuvem: [firestore.rules](../../firebase/firestore.rules) | [firebase.test.js](../../backend-sd/test/firebase.test.js) (13 testes); [teste do app](../../app/src/test/java/br/edu/novaroma/rotadosabor/SistemasDistribuidosTest.kt) (token no cabeçalho) | Sem chave → 401; JWT forjado → 401; `google:<uid>` sem token → 403 ([Roteiro](ROTEIRO.md), passos 3, 11, 12) |
| 2º conceito citado: **Balanceamento de Carga** | [balanceador.js](../../backend-sd/src/balanceador.js) `escolher`, `encaminhar`, `verificarSaude`; [cluster.js](../../backend-sd/src/cluster.js) `subir`, `derrubar` | [balanceador.test.js](../../backend-sd/test/balanceador.test.js) (10 testes: rodízio, failover, health check) | `X-Instancia` alterna api-1/2/3; `derrubar 2` sem erro no app (passos 4, 13 a 16) |
| Reforço: **Controle de concorrência** | [app.js](../../backend-sd/src/app.js) `reservarComTransacao` (`BEGIN IMMEDIATE`) | [api.test.js](../../backend-sd/test/api.test.js) (20 pedidos → 1 reserva); [multiprocesso.test.js](../../backend-sd/test/multiprocesso.test.js) (2 processos reais) | Mesma mesa pelo `curl` e pelo celular → 409 (passos 7 e 8) |
| Reforço: **Tolerância a falhas** | App: [Resiliencia.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/Resiliencia.kt) `comRetry`; [ReservaRepository.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/ReservaRepository.kt) `reservar`. Servidor: [balanceador.js](../../backend-sd/src/balanceador.js) `encaminhar`, `limitado` | [teste do app](../../app/src/test/java/br/edu/novaroma/rotadosabor/SistemasDistribuidosTest.kt) (retry com a mesma chave); [api.test.js](../../backend-sd/test/api.test.js) (idempotência); [balanceador.test.js](../../backend-sd/test/balanceador.test.js) (429) | Mesma `Idempotency-Key` → 200 sem duplicar; réplica caída sem erro (passos 10, 13, 14) |
| Reforço: **Estado compartilhado** | [salao.js](../../backend-sd/src/salao.js) `exigirDono`, tabela `sessoes_restaurante` | [salao.test.js](../../backend-sd/test/salao.test.js) (9 testes); teste simulado: "sessão aceita por api-1, api-2" ([resultado](../segunda/teste_simulado/resultado_30-11-2026.txt)) | Login do dono numa réplica, painel servido por outra (passo 17) |

Por que é "no projeto de Mobile": o app Android ([app/](../../app/)) é o cliente que envia o token do Firebase, a chave do app e a `Idempotency-Key` e faz retry; o serviço [backend-sd/](../../backend-sd/) é o servidor das reservas desse mesmo app, no mesmo repositório. O app está descrito em [docs/quinta/README.md](../quinta/README.md).

## 2. Arquitetura

O mesmo cluster (`npm run cluster`) roda no PC e dentro de um container do Render.

```text
                          Render Web Service "rota-do-sabor-reservas" (1 container)
 App Android              +--------------------------------------------------------------+
 (Galaxy A25)   HTTPS     |                          +--> api-1  127.0.0.1:PORT+1 --+    |
 ------------> proxy  --> | Balanceador :PORT  ------+--> api-2  127.0.0.1:PORT+2 --+--> SQLite único
 Bearer <JWT>  Render     | round-robin, health      +--> api-3  127.0.0.1:PORT+3 --+    (node:sqlite,
 X-API-Key     (X-Forw-   | check, failover,                    |                        BEGIN IMMEDIATE)
 Idempotency-  arded-For) | rate limit por IP                   +--> certificados públicos do Google
 Key                      +--------------------------------------------------------------+
```

| Componente | Endereço | Função |
|---|---|---|
| App Android | — | Login Google; envia JWT + `X-API-Key` + `Idempotency-Key`; mostra 201/409 |
| Proxy reverso do Render | HTTPS público | Recebe o HTTPS e repassa ao balanceador com `X-Forwarded-For` |
| Balanceador ([balanceador.js](../../backend-sd/src/balanceador.js)) | `PORT` (3000 no PC; 10000 no Render) | Porta de entrada única: round-robin, health check, failover, rate limiting |
| api-1, api-2, api-3 ([server.js](../../backend-sd/src/server.js) + [app.js](../../backend-sd/src/app.js)) | `127.0.0.1`, `PORT+1` a `PORT+3` (3001-3003 no PC; 10001-10003 no Render) | Réplicas iguais: validam chave e token, gravam a reserva |
| Banco ([app.js](../../backend-sd/src/app.js) `abrirBanco`) | Arquivo `backend-sd/data/rota.db` | SQLite único em modo WAL, compartilhado pelas 3 réplicas |
| Orquestrador ([cluster.js](../../backend-sd/src/cluster.js)) | — | Sobe balanceador e réplicas; comandos `derrubar N`, `subir N`, `status`, `sair` |

As réplicas escutam só em `127.0.0.1`: de fora só se chega pelo balanceador.

## 3. Conceitos: problema, implementação e prova

Os exemplos de `curl` abaixo foram capturados em 30/11/2026 num cluster local (`$URL` = endereço do balanceador) e repetidos com o mesmo resultado em 01/12/2026.

### 3.1 Chaves e Segurança do Firebase

Em linguagem simples: o app manda um "crachá" assinado pelo Google (JWT); o servidor confere a assinatura e só aceita a reserva no nome de quem está no crachá.

| Camada | Mecanismo | Falha → resposta |
|---|---|---|
| Chave do app | Cabeçalho `X-API-Key`, comparação em tempo constante (`chaveValida`: SHA-256 + `timingSafeEqual`) | 401 |
| Identidade | JWT RS256: assinado com a chave privada do Google, conferido com o certificado público pelo `kid` (`verificarTokenFirebase`) | 401 |
| Claims | `aud` e `iss` = projeto Firebase; `exp`/`iat` com folga de 60 s; `sub` = uid | 401 |
| Certificados indisponíveis | Download dos certificados do Google falhou (timeout 5 s) | 503 (app faz retry) |
| Autorização | Reserva gravada como `google:<uid>` do token (`donoDoPedido`); conta local não pode usar o prefixo `google:` | 403 |
| Nuvem (Firestore) | Regras: só o dono (`request.auth.uid`), campos e valores válidos | Permissão negada |

```text
$ curl -i -X POST $URL/reservas -H "X-API-Key: <chave>" -H "Authorization: Bearer abc.def.ghi" \
       -H "Content-Type: application/json" -d '{"restauranteId":"bargaco", ...}'
HTTP/1.1 401 Unauthorized
x-instancia: api-3
{"erro":"Login do Google inválido ou vencido. Entre de novo."}
```

Prova: [firebase.test.js](../../backend-sd/test/firebase.test.js) (token verdadeiro → 201 no uid; forjado, alterado, vencido, de outro projeto, `alg: none`, mal formado → 401; sem certificados → 503); no app, [SistemasDistribuidosTest.kt](../../app/src/test/java/br/edu/novaroma/rotadosabor/SistemasDistribuidosTest.kt) `http_comLoginGoogleEnviaOTokenDoFirebaseEAChaveDoApp` e `http_contaLocalNaoEnviaAuthorization`. Configuração no console: [PASSO_A_PASSO_FIREBASE_SEXTA.md](PASSO_A_PASSO_FIREBASE_SEXTA.md).

### 3.2 Balanceamento de Carga

Em linguagem simples: o balanceador é a única porta de entrada e manda cada pedido para a próxima cópia que está viva.

| Parâmetro | Valor | Onde (`balanceador.js`) |
|---|---|---|
| Algoritmo | Round-robin, pula réplica com `saudavel: false` | `escolher` |
| Health check | `GET /saude` a cada 2000 ms, timeout 1500 ms | `verificarSaude` |
| Timeout para a réplica | 5000 ms (opção `timeoutMs`) | `criarBalanceador` |
| Failover | Erro de conexão → réplica sai da fila e o pedido vai para a próxima | `encaminhar` |
| Repetir POST | Só se o pedido não chegou à réplica ou se tem `Idempotency-Key` | `encaminhar` |
| Nenhuma réplica viva | 503 com `Retry-After: 2` | `encaminhar` |
| Observabilidade | Cabeçalhos `X-Instancia` e `X-Balanceador`; `GET /balanceador/status` | `estado` |

```text
$ for i in 1 2 3 4 5 6; do
    curl -s -D - -o /dev/null -H "X-API-Key: <chave>" $URL/restaurantes | grep x-instancia
  done
x-instancia: api-3
x-instancia: api-1
x-instancia: api-2
x-instancia: api-3
x-instancia: api-1
x-instancia: api-2
```

Prova: [balanceador.test.js](../../backend-sd/test/balanceador.test.js) (rodízio igual entre 3 cópias, failover de GET e de POST, 503 sem réplicas, réplica que volta reentra na fila, status).

### 3.3 Controle de concorrência

Em linguagem simples: "a mesa está livre?" e "grave a reserva" acontecem como um bloco só; quem chega depois recebe 409.

```text
Ana   -> POST /reservas (mesaId 5, 04/12, 20:00) -> api-2
         BEGIN IMMEDIATE -> mesa livre -> INSERT -> COMMIT              -> 201 Created
Carla -> POST /reservas (mesma mesa, mesmo horário) -> api-1
         espera o lock (busy_timeout até 5 s) -> mesa ocupada -> ROLLBACK -> 409 Conflict
```

```text
$ curl -i -X POST $URL/reservas -H "X-API-Key: <chave>" -H "Idempotency-Key: 7f1c-demo-ana" \
       -H "Content-Type: application/json" \
       -d '{"restauranteId":"bargaco","usuario":"ana@exemplo.com","data":"2026-12-04",
            "dia":"Sex. 04/12","horario":"20:00","mesa":"Mesa 5","pessoas":4,"mesaId":5}'
HTTP/1.1 201 Created
x-instancia: api-2
{"id":1,"restauranteId":"bargaco","restauranteNome":"Bargaço","usuario":"ana@exemplo.com",
 "data":"2026-12-04","dia":"Sex. 04/12","horario":"20:00","mesa":"Mesa 5 (4 lugares)","pessoas":4,
 "contaGoogle":false,"mesaId":5}

HTTP/1.1 409 Conflict
x-instancia: api-1
{"erro":"Essa mesa já está reservada nesse dia e horário. Escolha outra mesa ou horário."}
```

Prova: [api.test.js](../../backend-sd/test/api.test.js) (20 POST simultâneos → 1×201 e 19×409); [balanceador.test.js](../../backend-sd/test/balanceador.test.js) (o mesmo pelo balanceador, com 3 réplicas); [multiprocesso.test.js](../../backend-sd/test/multiprocesso.test.js) (30 POST em 2 processos reais → 1 reserva).

### 3.4 Tolerância a falhas

Em linguagem simples: se a rede falha, o app tenta de novo sem duplicar a reserva; se uma cópia cai, as outras assumem.

| Mecanismo | Valor | Onde |
|---|---|---|
| Timeout do app por pedido | 8 s | [ReservasApi.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/ReservasApi.kt) `HttpReservasApi`; [SalaoApi.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/SalaoApi.kt) |
| Acordar o serviço na nuvem | `GET /saude` ao abrir o app, timeout 90 s | `ReservasApi.kt` `acordarServidor`, chamado no `init` do [AppViewModel.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/viewmodel/AppViewModel.kt) |
| Retry com backoff exponencial | 3 tentativas, esperas de 400 ms e 800 ms; só para `FalhaDeRede` | [Resiliencia.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/Resiliencia.kt) `comRetry` |
| Idempotency key | UUID criado 1 vez por clique e reusado no retry; o servidor devolve 200 com a mesma reserva | [ReservaRepository.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/ReservaRepository.kt) `reservar`; `app.js` `reservarComTransacao` |
| Failover | Ver 3.2 | `balanceador.js` `encaminhar` |
| Rate limiting | 300 pedidos/min por IP (janela fixa de 60 s) → 429 + `Retry-After: 60` | `balanceador.js` `limitado` |
| IP real atrás do proxy | `CONFIAR_PROXY=1` → usa o 1º IP do `X-Forwarded-For` (opção `confiarProxy`) | `balanceador.js` `criarBalanceador` |
| Consistência antes de disponibilidade | Sem servidor, a reserva não é feita ("Sem conexão com o servidor") | `ReservaRepository.reservar` → `ResultadoReservar.SemConexao` |

Prova: [SistemasDistribuidosTest.kt](../../app/src/test/java/br/edu/novaroma/rotadosabor/SistemasDistribuidosTest.kt) (`retry_tentaDeNovoEComEsperaCrescente`, `reservar_conflito409VirouMensagemSemRetry`, `reservar_retryUsaAMesmaChaveDeIdempotencia`, `reservar_semConexaoNaoCriaReservaLocal`); [api.test.js](../../backend-sd/test/api.test.js) "IDEMPOTÊNCIA"; [balanceador.test.js](../../backend-sd/test/balanceador.test.js) "THROTTLING" e "THROTTLING atrás de proxy".

### 3.5 Estado compartilhado

Em linguagem simples: o login do dono do restaurante fica no banco único, então qualquer cópia reconhece a sessão. Código: [salao.js](../../backend-sd/src/salao.js).

| Item | Implementação |
|---|---|
| Login | `POST /dono/login` → token aleatório de 32 bytes; o banco guarda só o hash SHA-256 do token; validade de 12 h |
| Senha | Hash scrypt com sal; comparação em tempo constante (`timingSafeEqual`) |
| Validação | Cabeçalho `X-Dono-Token` → `exigirDono` consulta `sessoes_restaurante` |
| Autorização | Dono só vê e altera o próprio restaurante (403) |

Prova: [salao.test.js](../../backend-sd/test/salao.test.js) (login, sessão, 401 sem token, 403 entre restaurantes, numa réplica); entre réplicas, o teste simulado de 30/11 ("sessão aceita por api-1, api-2") e o teste no Galaxy A25 em 29/11 (login na api-1, painel na api-2). Não há teste automático com 2 réplicas para a sessão.

## 4. Contrato HTTP

| Código | Condição no servidor | Tratamento no app |
|---|---|---|
| 201 | Reserva criada | "Reserva confirmada" |
| 200 | Mesmo `Idempotency-Key` repetido | Mesma reserva, sem duplicar ("Reserva confirmada") |
| 204 | Reserva cancelada | Some da lista |
| 400 | Dados inválidos (ex.: 6 pessoas na Mesa 1, de 2 lugares) | Mostra o `erro` do servidor |
| 401 | Sem `X-API-Key`, ou JWT falso, alterado, vencido ou de outro projeto | Vira `FalhaDeRede`: retry e depois "Sem conexão com o servidor" |
| 403 | Dados de outra conta, ou `google:<uid>` sem token | Vira `FalhaDeRede`: retry e depois "Sem conexão com o servidor" |
| 404 | Reserva ou restaurante inexistente | No cancelamento, conta como cancelada |
| 409 | Mesa já reservada no dia e horário | Mostra o `erro` e recarrega a planta |
| 429 | Acima de 300 pedidos/min do mesmo IP | Retry; depois "Sem conexão" |
| 503 | Nenhuma réplica no ar, ou certificados do Google indisponíveis | Retry; depois "Sem conexão" |
| 504 | POST sem `Idempotency-Key` estourou o timeout no balanceador | Retry; depois "Sem conexão" |

Tratamento no app: [ReservasApi.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/ReservasApi.kt) (`criarReserva`, `chamar`, `chamarServidor`). Todas as rotas: [CONCEITOS_SD.md](CONCEITOS_SD.md#7-rotas-da-api).

## 5. Execução na nuvem (Render)

| Item | Valor |
|---|---|
| Serviço | Render Web Service `rota-do-sabor-reservas`, plano Free, criado no painel; o bloco do [render.yaml](../../render.yaml) documenta a mesma configuração |
| URL | `https://rota-do-sabor-reservas-b0yd.onrender.com` |
| Build / start | `npm ci` / `npm run cluster` (mesmo cluster do PC, dentro de 1 container) |
| Health check | `/saude` (passa pelo balanceador e é respondido por uma réplica) |
| Variáveis | `API_KEY` (secreta, só no painel; lida com `trim` em [chave.js](../../backend-sd/src/chave.js)), `FIREBASE_PROJECT_ID`, `CONFIAR_PROXY=1` |
| App | Aponta para a nuvem por padrão (`servidorUrl` em [build.gradle.kts](../../app/build.gradle.kts)) |
| Teste no celular (30/11/2026) | Galaxy A25 sem cabo: planta do salão carregada da nuvem e reserva confirmada |
| Publicação passo a passo | [docs/segunda/DEPLOY.md](../segunda/DEPLOY.md) |

Verificação feita em 01/12/2026, 12:33 (Recife):

```text
$ URL=https://rota-do-sabor-reservas-b0yd.onrender.com
$ curl -s $URL/saude
{"status":"ok","instancia":"api-2","reservas":0}
$ curl -i $URL/restaurantes                       (sem X-API-Key)
HTTP/1.1 401 Unauthorized
x-balanceador: sim
x-instancia: api-1
$ curl -s $URL/balanceador/status
{"balanceador":"ok","instancias":[
  {"nome":"api-1","endereco":"127.0.0.1:10001","saudavel":true,"atendidos":91},
  {"nome":"api-2","endereco":"127.0.0.1:10002","saudavel":true,"atendidos":90},
  {"nome":"api-3","endereco":"127.0.0.1:10003","saudavel":true,"atendidos":90}]}
```

`reservas: 0` porque o disco do plano Free é apagado quando o serviço reinicia. Os contadores equilibrados (91/90/90) mostram o round-robin; a sequência de `x-instancia` vista de fora pode pular nomes porque o health check do Render também passa pelo balanceador.

## 6. Limitações

| Limitação | Impacto | Mitigação |
|---|---|---|
| Render Free dorme após ~15 min sem uso | 1º pedido demora até ~50 s | `acordarServidor` ao abrir o app (timeout 90 s) |
| Disco efêmero no Render Free | Banco zera ao reiniciar: reservas de teste somem | Contas de teste e plantas são recriadas no start (`semearSalao`); a demo não depende de dados antigos |
| Render sem terminal interativo | `derrubar` / `subir` não existem na nuvem | Demonstração de falhas no PC ([ROTEIRO.md](ROTEIRO.md)) |
| 3 réplicas no mesmo container | Protege contra queda de processo, não de máquina | Proposta: réplicas em hosts separados + banco de rede |
| 1 balanceador e 1 arquivo SQLite | Pontos únicos de falha | Proposta: balanceador redundante; banco com replicação |
| `CONFIAR_PROXY=1` confia no 1º IP do `X-Forwarded-For` | Se o proxy repassar um valor enviado pelo cliente, o limite pode ser contornado | Proposta: usar o IP acrescentado pelo próprio proxy |
| `GET /balanceador/status` não exige `X-API-Key` | Expõe nomes, saúde e contadores das réplicas | Proposta: exigir chave fora da demonstração |
| `X-API-Key` vai dentro do APK | Pode ser extraída | A identidade vem do JWT, não da chave |
| HTTP sem TLS no modo local | Só liberado no build debug | A nuvem já usa HTTPS |
| Login Google depende da chave que assinou o APK | Um APK debug gerado em outro PC (outra chave) não consegue entrar com Google | Debug deste PC e release estão cadastrados no Firebase ([Parte 1](PASSO_A_PASSO_FIREBASE_SEXTA.md#parte-1--impressões-sha-1-e-sha-256)) |

## 7. Testes e evidências

| Evidência | Escopo | Resultado |
|---|---|---|
| `cd backend-sd` e `npm test` (5 arquivos, Node) | API, balanceador, processos reais, token do Firebase, área do restaurante | 48/48 passando (01/12/2026) |
| [SistemasDistribuidosTest.kt](../../app/src/test/java/br/edu/novaroma/rotadosabor/SistemasDistribuidosTest.kt) | Retry, 409 sem retry, idempotência, token no cabeçalho | 14 testes (de 45 do app) |
| [SalaoTest.kt](../../app/src/test/java/br/edu/novaroma/rotadosabor/SalaoTest.kt) | Planta do salão no app | 7 testes (de 45 do app) |
| [evidencias_demo.txt](evidencias_demo.txt) (26 e 27/11) | 401 sem chave, 401 com token forjado, 403, round-robin, 201/409, failover no celular, reserva no uid do token | Registrado |
| Galaxy A25 (26, 27 e 29/11) | 409, reserva, cancelamento com api-2 caída, login Google, estado compartilhado | Aprovado ([prints](evidencias/)) |
| Galaxy A25, sem cabo, nuvem (30/11) | Planta carregada do Render e reserva confirmada | Aprovado |
| Teste simulado (30/11) | 30 perfis, 3 restaurantes, 157 requisições, api-2 derrubada e religada | 77/77 verificações; corrida de 10 perfis: 1×201 e 9×409 |

| Arquivo de teste do serviço | Testes |
|---|---|
| [api.test.js](../../backend-sd/test/api.test.js) | 14 |
| [balanceador.test.js](../../backend-sd/test/balanceador.test.js) | 10 |
| [multiprocesso.test.js](../../backend-sd/test/multiprocesso.test.js) | 2 |
| [firebase.test.js](../../backend-sd/test/firebase.test.js) | 13 |
| [salao.test.js](../../backend-sd/test/salao.test.js) | 9 |
| Total | 48 |

O teste simulado usa perfis fictícios e não substitui o teste de aceitação com usuário real ([quadro](../segunda/teste_simulado/QUADRO_ESTATISTICO_TESTE_SIMULADO.pdf), [resultado](../segunda/teste_simulado/resultado_30-11-2026.txt)).

## 8. Demonstração de 04/12 (resumo)

A demo de derrubar e subir réplicas usa o cluster no PC, porque o Render não tem terminal interativo. Comandos exatos, resultados esperados e plano B: [ROTEIRO.md](ROTEIRO.md).

```text
cd backend-sd
npm run cluster                                             (balanceador :3000 + api-1..3 :3001-3003)
.\gradlew.bat installDebug "-PservidorUrl=http://127.0.0.1:3000"   (véspera: app apontando para o PC)
adb reverse tcp:3000 tcp:3000                               (porta 3000 do celular -> PC, pelo cabo USB)
```

| Passo | Ação | Resultado esperado | Conceito |
|---|---|---|---|
| 1 | `npm run cluster` | Log: balanceador e api-1, api-2, api-3 no ar | Balanceamento |
| 2 | `curl` sem `X-API-Key` | 401 | Segurança |
| 3 | 6 pedidos seguidos | `x-instancia` alterna api-1, api-2, api-3 | Round-robin |
| 4 | Celular escolhe a Mesa 5; `curl` reserva a mesma mesa antes; celular confirma | `curl` 201; celular 409 e a planta recarrega | Concorrência |
| 5 | Repetir o `curl` com a mesma `Idempotency-Key` | 200, mesmo `id` | Idempotência |
| 6 | `curl` com JWT forjado; `curl` com `google:<uid>` sem token | 401; 403 | Segurança Firebase |
| 7 | `derrubar 2`, usar o app, `status`, `subir 2` | Nada falha; api-2 `saudavel: false` e depois `api-2 voltou ao ar` | Failover e health check |
| 8 | Área do restaurante no celular | Login numa réplica, painel em outra | Estado compartilhado |
| 9 | `npm test` | 48/48 | Prova automática |
| 10 | `curl` em `/balanceador/status` do serviço na nuvem (URL na seção 5) | 3 réplicas saudáveis na nuvem | Nuvem |

## 9. Glossário

| Termo | Definição curta |
|---|---|
| Sistema distribuído | Programas em processos ou máquinas diferentes que cooperam por rede como se fossem um só |
| Cliente-servidor | O app (cliente) pede; o servidor decide e responde |
| API REST | Conjunto de endereços (rotas) que recebem pedidos HTTP com JSON |
| Balanceador de carga | Porta de entrada única que reparte os pedidos entre réplicas |
| Réplica | Cópia idêntica de um serviço rodando em paralelo (api-1, api-2, api-3) |
| Cluster | O conjunto balanceador + réplicas + banco |
| Round-robin | Distribuição em rodízio: cada pedido vai para a próxima réplica |
| Health check | Consulta periódica (`GET /saude`) para saber se a réplica está viva |
| Failover | Desvio automático para outra réplica quando uma falha |
| Ponto único de falha | Componente cuja queda derruba o sistema inteiro |
| Proxy reverso | Servidor intermediário que recebe o tráfego público e repassa ao serviço interno |
| `X-Forwarded-For` | Cabeçalho em que o proxy informa o IP original do cliente |
| Rate limiting | Limite de pedidos por cliente numa janela de tempo (429 ao passar) |
| Chave de API (`X-API-Key`) | Senha compartilhada entre o app e o servidor, enviada em todo pedido |
| Comparação em tempo constante | Comparar sem revelar, pelo tempo de resposta, quantos caracteres estavam certos (`timingSafeEqual`) |
| Firebase Auth | Serviço do Google que faz o login e emite o token da conta |
| JWT (token) | "Crachá" assinado no formato `cabeçalho.dados.assinatura` (base64url) |
| Assinatura RS256 | RSA com SHA-256: assina com a chave privada, confere com a chave pública |
| Chave pública / certificado | Publicada pelo Google para qualquer um conferir a assinatura; o `kid` diz qual chave assinou |
| Claims | Campos do JWT: `aud` (projeto), `iss` (emissor), `exp` (validade), `iat` (emissão), `sub` (uid) |
| uid | Identificador único da conta no Firebase |
| Firestore / regras | Banco na nuvem do Firebase; as regras dizem quem lê e grava cada documento |
| Impressão SHA-1 / SHA-256 | Hash do certificado que assina o APK; autoriza o login Google para aquele APK |
| Hash / scrypt / sal | Hash: resumo irreversível; scrypt: hash lento para senhas; sal: valor aleatório que torna hashes iguais diferentes |
| Transação ACID | Bloco de operações atômico, consistente, isolado e durável: tudo ou nada |
| `BEGIN IMMEDIATE` / lock | Início de transação que já pega o "cadeado" de escrita do banco |
| WAL | Modo do SQLite que permite leituras enquanto outra conexão escreve |
| Condição de corrida | Resultado depende da ordem de pedidos simultâneos |
| Idempotência / idempotency key | Repetir o mesmo pedido tem o mesmo efeito de fazê-lo uma vez; a chave identifica o pedido |
| Retry / backoff exponencial | Tentar de novo; espera que dobra a cada falha (400 ms, 800 ms) |
| Timeout | Tempo máximo de espera por uma resposta |
| Consistência x disponibilidade | Escolha entre responder sempre ou responder só o que é certo; o projeto escolhe consistência |
| Render / disco efêmero | Plataforma de nuvem usada; disco efêmero é apagado quando o serviço reinicia |
| `adb reverse` | Faz a porta do celular apontar para a porta do PC pelo cabo USB |
| 200 / 201 / 204 | OK / criado / feito, sem conteúdo |
| 400 / 401 / 403 / 404 | Dados inválidos / não autenticado / proibido / não encontrado |
| 409 / 429 | Conflito (mesa já reservada) / pedidos demais |
| 503 / 504 | Serviço indisponível / tempo esgotado no balanceador |

## 10. Referências

- TANENBAUM, A. S.; VAN STEEN, M. *Sistemas distribuídos: princípios e paradigmas*. 2. ed. São Paulo: Pearson Prentice Hall, 2007.
- FIREBASE. *Verify ID Tokens*. Disponível em: [https://firebase.google.com/docs/auth/admin/verify-id-tokens](https://firebase.google.com/docs/auth/admin/verify-id-tokens). Acesso em: 30 nov. 2026.
- FIREBASE. *Cloud Firestore Security Rules*. Disponível em: [https://firebase.google.com/docs/firestore/security/get-started](https://firebase.google.com/docs/firestore/security/get-started). Acesso em: 30 nov. 2026.

---

← [Página inicial](../../README.md) · **Relatório principal** · [Roteiro](ROTEIRO.md) · [Conceitos](CONCEITOS_SD.md) · [Implementação](RELATORIO_IMPLEMENTACAO.md) · [Firebase](PASSO_A_PASSO_FIREBASE_SEXTA.md) · Outras cadeiras: [quinta (app)](../quinta/README.md) · [segunda (deploy)](../segunda/DEPLOY.md)
