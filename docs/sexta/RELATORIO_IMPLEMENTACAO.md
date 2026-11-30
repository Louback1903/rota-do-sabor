# Relatório de Implementação — Sistemas Distribuídos

Registro técnico de **como** o serviço distribuído foi construído. A visão geral (pedido, arquitetura, testes e roteiro) está no [README desta pasta](README.md); aqui ficam os detalhes.

| Campo | Valor |
|---|---|
| Aluno | Thiago Louback |
| Disciplina | Sistemas Distribuídos (sexta-feira) |
| Base | App Rota do Sabor 2.0, o mesmo da cadeira de Programação e Dispositivos Móveis |
| Versão atual | 2.2.0 |

## 1. Tecnologias usadas

| Parte | Tecnologia | Onde |
|---|---|---|
| App Android | Kotlin, Jetpack Compose, FirebaseAuth, Firestore, SQLite | [app/](../../app/) |
| API REST (3 réplicas) | Node.js + Express, banco `node:sqlite` embutido | [app.js](../../backend-sd/src/app.js), [server.js](../../backend-sd/src/server.js) |
| Conferência do token | Módulo `crypto` do Node, sem biblioteca extra | [firebaseToken.js](../../backend-sd/src/firebaseToken.js) |
| Balanceador | Módulo `http` do Node | [balanceador.js](../../backend-sd/src/balanceador.js) |
| Orquestração local | Sobe o balanceador e as 3 réplicas e aceita comandos | [cluster.js](../../backend-sd/src/cluster.js) |
| Área do restaurante | Login do dono, planta do salão, sessão compartilhada | [salao.js](../../backend-sd/src/salao.js) |
| Regras da nuvem | Firebase Security Rules | [firestore.rules](../../firebase/firestore.rules) |

## 2. Funcionalidades implementadas

| # | Funcionalidade | Conceito | Arquivo principal |
|---|---|---|---|
| F1 | App envia o token do login Google em cada reserva | Segurança do Firebase | [ReservasApi.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/ReservasApi.kt), [Firebase.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/Firebase.kt) |
| F2 | Servidor confere a assinatura do token com as chaves públicas do Google | Segurança do Firebase | `firebaseToken.js` |
| F3 | Reserva gravada no nome do **uid** (identificador único da conta) que vem do token | Autenticação | `app.js` |
| F4 | Regras do Firestore conferem dono e conteúdo dos dados | Segurança do Firebase | `firestore.rules` |
| F5 | Impressões SHA-1/SHA-256 cadastradas e chave de API restringível | Chaves do Firebase | [PASSO_A_PASSO_FIREBASE_SEXTA.md](PASSO_A_PASSO_FIREBASE_SEXTA.md) |
| F6 | Chave do app (`X-API-Key`) e limite de 300 pedidos por minuto | Segurança / gateway | `app.js`, `balanceador.js` |
| F7 | 3 réplicas atrás do balanceador, em rodízio | Balanceamento de carga | `balanceador.js`, `cluster.js` |
| F8 | Réplica caída sai da fila e volta sozinha; pedido refeito em outra | Failover | `balanceador.js` |
| F9 | Mesma mesa para duas pessoas: só uma consegue (409) | Controle de concorrência | `reservarComTransacao` em `app.js` |
| F10 | Timeout, até 3 tentativas e idempotência | Tolerância a falhas | [Resiliencia.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/Resiliencia.kt), [ReservaRepository.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/ReservaRepository.kt) |
| F11 | Lista de restaurantes: servidor → cópia salva → lista fixa | Tolerância a falhas | [RestauranteRepository.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/RestauranteRepository.kt) |
| F12 | Reservas da conta trazidas do servidor ao entrar | Sincronização | [AppViewModel.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/viewmodel/AppViewModel.kt) |
| F13 | Sessão do dono no banco único, válida em qualquer réplica (2.2.0) | Estado compartilhado | `salao.js` |
| F14 | Reserva pela mesa escolhida na planta, dentro da mesma transação (2.2.0) | Concorrência | `salao.js`, [SalaoApi.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/SalaoApi.kt) |

## 3. Como o token do Firebase é conferido

O servidor faz, passo a passo, o mesmo que o Firebase Admin SDK faria. Foi escrito à mão para cada etapa ficar visível na explicação.

| Passo | O que o servidor confere | Se falhar |
|---|---|---|
| 1 | O token tem o formato **JWT** (três partes separadas por ponto) | 401 |
| 2 | O cabeçalho do token indica o algoritmo **RS256** (assinatura com par de chaves) | 401 (inclusive `alg: none`) |
| 3 | A assinatura bate com uma das **chaves públicas** do Google (guardadas em memória pelo tempo indicado no `Cache-Control`) | 401 |
| 4 | O projeto do token (`aud` e `iss`) é o projeto do app no Firebase | 401 |
| 5 | O token está dentro da validade (`exp` e `iat`) | 401 |
| 6 | O campo `sub` traz o uid, que vira o dono da reserva | — |
| — | Não foi possível baixar as chaves do Google | 503 (o app tenta de novo) |

| Tipo de conta | Como reserva | O que não consegue fazer |
|---|---|---|
| Conta Google | Com token conferido; reserva fica no nome `google:<uid>` | Ver ou cancelar reserva de outra conta (403) |
| Conta local (e-mail e senha no app) | Só com a chave do app | Se passar por conta Google: pedir dados de `google:...` sem token dá 403 |

Para aceitar reservas **só** de contas Google, o servidor pode ser iniciado com `EXIGIR_LOGIN_GOOGLE=1`.

## 4. Como o balanceador decide

| Situação | Comportamento |
|---|---|
| Pedido normal | Vai para a próxima réplica saudável, em rodízio: 1, 2, 3, 1, 2, 3... |
| Réplica não responde à verificação de saúde (a cada 2 s) | Sai da fila até voltar a responder |
| Réplica escolhida falha no meio do pedido | O pedido vai para outra réplica |
| `POST` que falhou | Só é repetido em outra réplica se tiver `Idempotency-Key` (assim não duplica) |
| Mais de 300 pedidos por minuto | Responde 429 |
| Toda resposta | Leva o cabeçalho `X-Instancia`, que mostra qual réplica atendeu |

## 5. Como a concorrência é resolvida

| Etapa | Detalhe |
|---|---|
| Início | `BEGIN IMMEDIATE`: a réplica pega o "cadeado" de escrita do banco na hora |
| Espera | Se outra réplica já está gravando, esta espera até 5 s (`busy_timeout`) |
| Verificação | Confere se a mesa está livre naquele dia e horário |
| Gravação | Grava a reserva e fecha a transação |
| Conflito | Quem chega depois recebe 409 com a mensagem "Essa mesa já está reservada nesse dia e horário" |

Como contar e gravar viram um passo só, duas réplicas diferentes nunca entregam a mesma mesa, mesmo com pedidos simultâneos.

## 6. Decisões de projeto

| Decisão | Motivo |
|---|---|
| Usar o app da quinta (2.0) como base | Já tinha Firebase, que é o exemplo citado pelo professor |
| Conferir o token "à mão" com `crypto` | Sem biblioteca extra, e cada passo da segurança fica fácil de explicar |
| Servidor próprio, rodando localmente | Permite mostrar ao vivo o rodízio, a queda de uma réplica, o 409 e o 401 |
| Banco único com transação | Garante que todas as réplicas vejam os mesmos dados (consistência) |
| Recusar reserva sem servidor | Evita confirmar mesa que pode já ser de outra pessoa |
| `google-services.json` e `backend-sd/.chave` fora do Git | Configuração do projeto e chave do servidor não vão para o repositório |

## 7. Testes automáticos por arquivo

| Arquivo de teste | O que cobre | Quantidade |
|---|---|---|
| [api.test.js](../../backend-sd/test/api.test.js) | Rotas, chave do app, 409, idempotência | 14 |
| [balanceador.test.js](../../backend-sd/test/balanceador.test.js) | Rodízio, saúde, failover, limite | 9 |
| [multiprocesso.test.js](../../backend-sd/test/multiprocesso.test.js) | Réplicas em processos reais disputando o mesmo banco | 2 |
| [firebase.test.js](../../backend-sd/test/firebase.test.js) | Token verdadeiro, falso, alterado, vencido, de outro projeto, `alg: none`, mal formado | 13 |
| [salao.test.js](../../backend-sd/test/salao.test.js) | Login do dono, sessão compartilhada, planta, 403 entre restaurantes | 9 |
| **Total do serviço** | | **47** |
| [SistemasDistribuidosTest.kt](../../app/src/test/java/br/edu/novaroma/rotadosabor/SistemasDistribuidosTest.kt) | Retry, 409, idempotência, token no cabeçalho (no app) | 14 |
| [SalaoTest.kt](../../app/src/test/java/br/edu/novaroma/rotadosabor/SalaoTest.kt) | Planta do salão no app | 7 |

Os testes de segurança criam tokens no mesmo formato do Firebase, usando um par de chaves RSA de teste no lugar das chaves do Google.

## 8. Histórico da implementação

| Data | Versão | O que entrou |
|---|---|---|
| 26/11/2026 | — | Serviço distribuído, conferência do token e execução registrada com `curl` ([evidencias_demo.txt](evidencias_demo.txt)) |
| 26/11/2026 | — | Teste no celular: lista do servidor, 409, reserva confirmada, cancelamento com api-2 caída |
| 27/11/2026 | 2.1.0 | Integração no projeto único das 3 cadeiras; reserva com login Google testada no celular |
| 28/11/2026 | — | Regras novas do Firestore publicadas no console e testadas no celular |
| 29/11/2026 | 2.2.0 | Área do restaurante: estado compartilhado e reserva pela planta do salão |
| 30/11/2026 | — | Teste simulado com 30 perfis e 3 restaurantes (77/77 verificações) |
