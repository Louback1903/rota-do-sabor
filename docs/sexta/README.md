# Sistemas Distribuídos — Rota do Sabor (Projeto N2)

Relatório principal da cadeira de sexta-feira. Ele mostra o que foi pedido, o que foi feito e como provar cada parte.

| Campo | Valor |
|---|---|
| Aluno | Thiago Louback |
| Disciplina | Sistemas Distribuídos |
| Dia da aula | Sexta-feira |
| Entrega | 04/12/2026 |
| Projeto | Rota do Sabor: app Android de restaurantes do Recife, com reserva de mesa |
| Versão | 2.2.0 |
| Repositório | https://github.com/Louback1903/rota-do-sabor |

Outros documentos desta pasta:

| Documento | Para que serve |
|---|---|
| [CONCEITOS_SD.md](CONCEITOS_SD.md) | Mapa rápido: conceito → código → prova (bom para a apresentação) |
| [RELATORIO_IMPLEMENTACAO.md](RELATORIO_IMPLEMENTACAO.md) | Detalhe técnico: rotas, segurança do token, decisões e histórico |
| [PASSO_A_PASSO_FIREBASE_SEXTA.md](PASSO_A_PASSO_FIREBASE_SEXTA.md) | Como configurar as chaves e as regras do Firebase no console |
| [evidencias_demo.txt](evidencias_demo.txt) | Registro da execução real do servidor com `curl` |
| [evidencias/](evidencias/) | Prints do teste no celular |

## O sistema em poucas palavras

- O app Rota do Sabor deixa a pessoa escolher um restaurante e reservar uma mesa.
- A reserva não fica só no celular: ela vai para um **serviço distribuído** (vários processos trabalhando juntos como se fossem um só servidor).
- Esse serviço tem um **balanceador de carga** (programa que divide os pedidos entre várias cópias do servidor) e **3 réplicas** (cópias iguais) da API.
- As 3 réplicas usam o mesmo banco de dados. Por isso, qualquer uma delas pode atender qualquer pedido.
- Cada reserva leva o **token do Firebase** (um "crachá digital" assinado pelo Google que prova quem é o usuário). O servidor confere esse crachá antes de aceitar.

## O que foi pedido x o que foi entregue

O professor pediu um projeto real com **pelo menos 2 conceitos de Sistemas Distribuídos** dentro do projeto mobile. Os exemplos citados foram **Chaves e Segurança do Firebase** e **Balanceamento de Carga**. Os dois foram feitos, e mais três conceitos de reforço.

| Conceito | Como foi feito | Arquivo | Como provar |
|---|---|---|---|
| **Chaves e Segurança do Firebase** (pedido) | O app manda o token do login Google em cada reserva. O servidor confere a assinatura com as chaves públicas do Google, o projeto e a validade. Também há regras do Firestore, impressões SHA-1/SHA-256 e a chave do app (`X-API-Key`) | [firebaseToken.js](../../backend-sd/src/firebaseToken.js), [firestore.rules](../../firebase/firestore.rules), [Firebase.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/Firebase.kt) | Token falso ou vencido recebe **401**; teste `firebase.test.js` (13 testes) |
| **Balanceamento de Carga** (pedido) | Balanceador na porta 3000 divide os pedidos entre api-1, api-2 e api-3 em **rodízio** (um de cada vez, em ordem). Confere a saúde de cada réplica a cada 2 s e desvia de quem caiu | [balanceador.js](../../backend-sd/src/balanceador.js), [cluster.js](../../backend-sd/src/cluster.js) | Cabeçalho `X-Instancia` alterna api-1, api-2, api-3; comando `derrubar 2` não para o app |
| **Controle de concorrência** (reforço) | A reserva é gravada dentro de uma **transação** (bloco de operações que acontece por inteiro ou não acontece). A mesma mesa, no mesmo dia e horário, só aceita uma reserva | [app.js](../../backend-sd/src/app.js) (`reservarComTransacao`) | Segunda pessoa na mesma mesa recebe **409** |
| **Tolerância a falhas** (reforço) | **Timeout** (tempo máximo de espera), novas tentativas com espera crescente, **idempotência** (repetir o pedido não cria reserva duplicada) e limite de 300 pedidos por minuto | [Resiliencia.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/Resiliencia.kt), [ReservasApi.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/ReservasApi.kt), [balanceador.js](../../backend-sd/src/balanceador.js) | Com uma réplica desligada o app continua reservando e cancelando |
| **Estado compartilhado** (reforço, versão 2.2.0) | A sessão do dono do restaurante fica no banco único. Assim, o login feito numa réplica vale nas outras | [salao.js](../../backend-sd/src/salao.js) | Login atendido pela api-1 e painel atendido pela api-2 com a mesma sessão |

## Arquitetura

```text
 Celular (app)                          Computador servidor (pasta backend-sd/)

 Login Google -> token        +--> api-1 :3001 --+
 POST /reservas --> Balanceador :3000 --+--> api-2 :3002 --+--> banco SQLite único
 + token + X-API-Key   rodízio, saúde,  +--> api-3 :3003 --+    (transação)
 + Idempotency-Key     failover, limite        |
                                               +--> chaves públicas do Google
```

| Componente | Porta | Função |
|---|---|---|
| App Android | — | Faz login com Google, envia o token e mostra o resultado da reserva |
| Balanceador | 3000 | Porta de entrada única. Divide os pedidos, confere a saúde das réplicas e aplica o limite de pedidos |
| api-1 | 3001 | Réplica da API: confere a chave do app e o token, grava a reserva |
| api-2 | 3002 | Réplica igual à api-1 |
| api-3 | 3003 | Réplica igual à api-1 |
| Banco SQLite | — | Banco único, compartilhado pelas 3 réplicas (`node:sqlite`) |
| Firebase / Google | — | Emite o token do login e publica as chaves públicas usadas na conferência |

## Caminho de uma reserva

| Passo | Quem faz | O que acontece |
|---|---|---|
| 1 | Usuário | Entra com a conta Google no app |
| 2 | Firebase | Entrega ao app um token de identidade (**JWT**, formato de token assinado digitalmente) |
| 3 | Usuário | Escolhe restaurante, dia, horário e a mesa na planta do salão, e toca em "Confirmar" |
| 4 | App | Envia `POST /reservas` ao balanceador com o token, a chave do app e uma chave de idempotência |
| 5 | Balanceador | Escolhe a próxima réplica saudável. Se ela não responder, tenta outra |
| 6 | Réplica | Confere a chave do app e a assinatura do token com as chaves públicas do Google |
| 7 | Réplica | Abre a transação, verifica se a mesa está livre e grava a reserva |
| 8 | App | Mostra "Reserva confirmada" (201) ou o motivo da recusa (409, 401, sem conexão) |

## Respostas do servidor

| Código HTTP | Quando acontece | O que o app mostra |
|---|---|---|
| 201 | Reserva criada | Reserva confirmada |
| 200 | Mesmo pedido repetido com a mesma chave de idempotência | A mesma reserva, sem duplicar |
| 400 | Dados inválidos (ex.: 6 pessoas numa mesa de 2 lugares) | Mensagem de erro do servidor |
| 401 | Sem chave do app, ou token falso, alterado ou vencido | "Login do Google inválido ou vencido. Entre de novo." |
| 403 | Tentar ver ou cancelar dados de outra pessoa | Pedido recusado |
| 409 | A mesa já tem reserva nesse dia e horário | "Essa mesa já está reservada nesse dia e horário. Escolha outra mesa ou horário." |
| 429 | Mais de 300 pedidos por minuto | O app tenta de novo; se não der, avisa que não conseguiu |
| 503 | O servidor não conseguiu baixar as chaves do Google | O app tenta de novo |
| Sem resposta | Servidor desligado ou sem rede | "Sem conexão com o servidor. A reserva não foi feita; tente de novo em instantes." |

## Testes e evidências

| Tipo | O que foi verificado | Resultado |
|---|---|---|
| Testes automáticos do serviço (Node) | API, balanceador, processos reais, segurança do token e área do restaurante | **47 testes**, todos passando |
| Testes automáticos do app (Kotlin) | Retry, 409, idempotência e token no cabeçalho (`SistemasDistribuidosTest`) | **14 testes**, todos passando |
| Teste no celular (Galaxy A25, 26 e 27/11/2026) | Lista vinda do servidor, mesa ocupada (409), reserva confirmada, cancelamento com api-2 desligada, reserva com login Google | Aprovado ([prints](evidencias/)) |
| Teste no celular (Galaxy A25, 29/11/2026) | Reserva pela planta, login do restaurante na api-1 e painel servido pela api-2 | Aprovado |
| Execução com `curl` | 401 sem chave, 401 com token falsificado, rodízio api-1/2/3, 201 e 409 na mesma mesa | Registrado em [evidencias_demo.txt](evidencias_demo.txt) |
| **Teste simulado** com 30 perfis e 3 restaurantes (30/11/2026) | 157 requisições, api-2 derrubada e religada no meio, corrida de 10 perfis na mesma mesa | 77/77 verificações; na corrida, 1×201 e 9×409 |

**Aviso:** o teste simulado usa perfis fictícios criados por script. Ele mede o comportamento do servidor, mas **não substitui** o teste de aceitação com um usuário real. Detalhes em [QUADRO_ESTATISTICO_TESTE_SIMULADO.pdf](../segunda/teste_simulado/QUADRO_ESTATISTICO_TESTE_SIMULADO.pdf).

## Como rodar e demonstrar

```text
cd backend-sd
npm install                     (só na primeira vez)
npm run cluster                 (liga o balanceador e as 3 réplicas)
adb reverse tcp:3000 tcp:3000   (celular no cabo USB enxerga a porta 3000 do PC)
```

| Ordem | Ação | O que mostrar |
|---|---|---|
| 1 | `npm run cluster` | Terminal mostrando o balanceador e api-1, api-2, api-3 no ar |
| 2 | Abrir o app no celular | "Lista atualizada pelo servidor" na tela inicial |
| 3 | Entrar com Google e reservar uma mesa | "Reserva confirmada" e o log `POST /reservas -> api-N (201)` |
| 4 | Outra conta tenta a mesma mesa | Recusa com **409** (controle de concorrência) |
| 5 | Digitar `derrubar 2` no terminal | O app continua funcionando: o balanceador desvia da api-2 (failover) |
| 6 | Digitar `status` | api-2 aparece fora da fila |
| 7 | Digitar `subir 2` | api-2 volta sozinha para o rodízio |
| 8 | Abrir `http://localhost:3000/restaurantes` no navegador | **401**: sem a chave do app, a API não responde |
| 9 | Área do restaurante no app | Login numa réplica e painel em outra (estado compartilhado) |

Contas de teste dos restaurantes: [RESTAURANTE_TESTE.md](../RESTAURANTE_TESTE.md).

## Limitações e próximos passos

| Limitação atual | Por que importa | Próximo passo |
|---|---|---|
| O serviço de reservas roda no PC local | Sem o PC ligado, o app não reserva | Publicar o serviço em nuvem |
| Um só balanceador e um só arquivo de banco | São **pontos únicos de falha** (se caírem, tudo para) | Replicar o balanceador e usar banco com réplica |
| Servidor local usa HTTP, sem criptografia | Liberado só na versão de teste (debug) | HTTPS obrigatório em produção |
| A chave do app vai dentro do APK | Pode ser extraída do arquivo | Quem identifica a pessoa é o token do Firebase, não a chave |

## Glossário

| Termo | O que significa | Onde aparece no projeto |
|---|---|---|
| Sistema distribuído | Vários computadores ou processos que trabalham juntos e parecem um só sistema | Balanceador + 3 réplicas + banco |
| Balanceador de carga | Programa que divide os pedidos entre várias cópias do servidor | `balanceador.js`, porta 3000 |
| Réplica | Cópia idêntica de um serviço, rodando ao mesmo tempo que as outras | api-1, api-2, api-3 |
| Rodízio (round-robin) | Distribuir um pedido para cada réplica, em ordem | `balanceador.js` |
| Verificação de saúde | Perguntar de tempos em tempos se cada réplica está no ar | `GET /saude` a cada 2 s |
| Failover | Desviar para outra réplica quando uma falha | comando `derrubar 2` |
| Token (JWT) | Crachá digital assinado que prova quem é o usuário | `firebaseToken.js` |
| Assinatura RS256 | Tipo de assinatura digital com chave privada (quem assina) e chave pública (quem confere) | Conferência do token |
| Transação | Conjunto de operações que acontece por inteiro ou não acontece | `reservarComTransacao` em `app.js` |
| Controle de concorrência | Garantir que duas pessoas não fiquem com a mesma mesa | Resposta 409 |
| Idempotência | Repetir o mesmo pedido sem criar duplicatas | Cabeçalho `Idempotency-Key` |
| Timeout | Tempo máximo de espera por uma resposta | 3 s no app, 5 s no balanceador |
| Estado compartilhado | Informação guardada num lugar que todas as réplicas enxergam | Sessão do dono em `salao.js` |
| Hash scrypt | Forma segura de guardar senha: guarda-se uma "impressão" dela, nunca a senha | Login do restaurante |
| Regras do Firestore | Regras que dizem quem pode ler e gravar cada dado na nuvem | `firebase/firestore.rules` |

## Referências

- TANENBAUM, A. S.; VAN STEEN, M. *Sistemas distribuídos: princípios e paradigmas*. 2. ed. São Paulo: Pearson Prentice Hall, 2007.
- FIREBASE. *Verify ID Tokens*. Disponível em: https://firebase.google.com/docs/auth/admin/verify-id-tokens. Acesso em: 30 nov. 2026.
- FIREBASE. *Cloud Firestore Security Rules*. Disponível em: https://firebase.google.com/docs/firestore/security/get-started. Acesso em: 30 nov. 2026.
