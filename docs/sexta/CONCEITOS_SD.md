# Conceitos de Sistemas Distribuídos no Rota do Sabor

Mapa rápido para a apresentação: cada conceito, onde ele está no código e como provar que funciona.
O relatório completo está no [README desta pasta](README.md).

## Mapa conceito → código → prova

| # | Conceito | Em uma frase | Onde está | Prova ao vivo |
|---|---|---|---|---|
| 1 | **Chaves e Segurança do Firebase** (pedido) | O servidor só aceita a reserva se o **token** (crachá digital do login Google) tiver assinatura válida do Google | [firebaseToken.js](../../backend-sd/src/firebaseToken.js), [firestore.rules](../../firebase/firestore.rules), [Firebase.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/Firebase.kt) | Token falso via `curl` → **401** |
| 2 | **Balanceamento de Carga** (pedido) | Um **balanceador** (porta de entrada única) divide os pedidos entre 3 **réplicas** (cópias iguais) da API | [balanceador.js](../../backend-sd/src/balanceador.js), [cluster.js](../../backend-sd/src/cluster.js) | `X-Instancia` alterna api-1, api-2, api-3; `derrubar 2` e o app continua |
| 3 | **Controle de concorrência** (reforço) | A reserva acontece dentro de uma **transação** (tudo ou nada), então a mesma mesa não vai para duas pessoas | [app.js](../../backend-sd/src/app.js) (`reservarComTransacao`) | Segunda pessoa na mesma mesa → **409** |
| 4 | **Tolerância a falhas** (reforço) | Se algo falha, o sistema tenta de novo com cuidado e não duplica nada | [Resiliencia.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/Resiliencia.kt), [ReservaRepository.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/ReservaRepository.kt), [RestauranteRepository.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/RestauranteRepository.kt) | Réplica desligada: reserva e cancelamento seguem funcionando |
| 5 | **Estado compartilhado** (reforço, 2.2.0) | A sessão do restaurante fica no banco único, então todas as réplicas reconhecem o mesmo login | [salao.js](../../backend-sd/src/salao.js) | Login na api-1, painel na api-2 |

## Mecanismos de tolerância a falhas

| Mecanismo | O que faz | Valor usado |
|---|---|---|
| **Timeout** | Desiste de esperar uma resposta lenta | 3 s no app; 5 s no balanceador |
| **Retry** (nova tentativa) | Tenta de novo quando a falha é de comunicação | Até 3 tentativas, espera de 0,4 s e depois 0,8 s |
| **Idempotência** | O mesmo clique repetido não cria duas reservas | Cabeçalho `Idempotency-Key` |
| **Verificação de saúde** | Pergunta se cada réplica está viva | `GET /saude` a cada 2 s |
| **Failover** | Manda o pedido para outra réplica se a escolhida falhar | Automático no balanceador |
| **Limite de pedidos** | Protege o servidor de excesso de chamadas | 300 por minuto (resposta 429) |
| **Lista salva no aparelho** | Sem servidor, o app ainda mostra os restaurantes | Cópia no SQLite do celular |

**Decisão importante:** sem servidor, o app **não** faz a reserva. É melhor recusar do que confirmar uma mesa que pode já ser de outra pessoa (consistência antes de disponibilidade).

## Rotas da API (porta 3000)

Todas exigem a chave do app (`X-API-Key`), menos `/saude`.

| Rota | O que faz | Respostas possíveis |
|---|---|---|
| `GET /saude` | Diz se a réplica está no ar | 200 |
| `GET /restaurantes` | Lista os 14 restaurantes | 200, 401 |
| `GET /restaurantes/{id}/mesas` | Planta do salão (mesas e se estão reservadas) | 200, 404 |
| `POST /reservas` | Cria a reserva | 201, 200 (repetida), 400, 401, 403, 409, 503 |
| `GET /reservas` | Reservas da própria conta | 200, 401, 403 |
| `DELETE /reservas/{id}` | Cancela e libera a mesa | 204, 403, 404 |
| `GET /balanceador/status` | Réplicas no ar e pedidos atendidos por cada uma | 200 |
| `POST /dono/login`, `POST /dono/sair` | Entrada e saída do dono do restaurante | 200, 401 |
| `GET /dono/painel` | Reservas do dia do restaurante | 200, 401 |
| `PUT /dono/mesas`, `PATCH /dono/mesas/{id}` | Edita a planta e marca mesa ocupada com tempo de espera | 200, 401, 403 |
| `DELETE /dono/reservas/{id}` | O restaurante cancela uma reserva própria | 204, 403 |

As rotas `/dono/...` usam o cabeçalho `X-Dono-Token` (a sessão do restaurante).

## Ligação com as aulas

| Aula | Assunto | Onde aparece no projeto |
|---|---|---|
| 01 | Cliente-servidor, falhas parciais, sincronização | App ↔ servidor; reservas da conta trazidas ao entrar |
| 02 | Transparência, escalabilidade horizontal, balanceamento, API gateway | Balanceador na porta 3000 com 3 réplicas |
| 03 | Condição de corrida, transações, timeout e retry | `BEGIN IMMEDIATE` no banco; `Resiliencia.kt` |
| 04 | REST, códigos HTTP, idempotência, nomeação | Rotas acima; `Idempotency-Key`; reserva ligada ao uid do Google |
