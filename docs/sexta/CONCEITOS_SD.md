# Rota do Sabor — Conceitos de Sistemas Distribuídos (Projeto N2, sexta)

Resumo rápido para a apresentação. O relatório completo está em [`RELATORIO_IMPLEMENTACAO.md`](RELATORIO_IMPLEMENTACAO.md)
(e `.docx`). Base: app Rota do Sabor **2.0** (o da quinta, com Firebase).

| # | Conceito | O que mostrar | Onde está |
|---|---|---|---|
| 1 | **Chaves e Segurança do Firebase** (pedido do professor) | token do login Google conferido no servidor (401 se falso); regras do Firestore; SHA-1/SHA-256; chave de API restrita | `backend-sd/src/firebaseToken.js`, `firebase/firestore.rules`, `data/Firebase.kt`, `docs/sexta/PASSO_A_PASSO_FIREBASE_SEXTA.md` |
| 2 | **Balanceamento de Carga** (pedido do professor) | 3 cópias da API, round-robin, saúde, failover (`derrubar 2`) | `backend-sd/src/balanceador.js`, `cluster.js` |
| 3 | Controle de concorrência (reforço) | mesma mesa para 2 pessoas → 409 | `reservarComTransacao` em `backend-sd/src/app.js` |
| 4 | Tolerância a falhas (reforço) | timeout, retry, idempotência, lista salva sem servidor | `Resiliencia.kt`, `ReservaRepository.kt`, `RestauranteRepository.kt` |
| 5 | Estado compartilhado (2.2.0) | login do restaurante numa cópia (api-1) vale nas outras (painel na api-2); reserva por mesa da planta na mesma transação | `backend-sd/src/salao.js`, `docs/RESTAURANTE_TESTE.md` |

## Rotas da API (porta 3000, todas com `X-API-Key`, menos `/saude`)

| Rota | Faz | Respostas |
|---|---|---|
| `GET /saude` | a cópia está no ar? | 200 |
| `GET /restaurantes` | 14 restaurantes | 200 · 401 |
| `POST /reservas` | cria reserva (com token Google: no nome do uid) | 201 · 200 (repetida) · 400 · 401 · 403 · 409 · 503 |
| `GET /reservas` | reservas da conta (token) ou `?usuario=email` (conta local) | 200 · 401 · 403 |
| `DELETE /reservas/{id}` | cancela e libera a mesa | 204 · 403 · 404 |
| `GET /balanceador/status` | cópias no ar e pedidos atendidos | 200 |
| `GET /restaurantes/{id}/mesas` | planta do salão (2.2.0) | 200 · 404 |
| `POST /dono/login` · `GET /dono/painel` · `PUT /dono/mesas` | área do restaurante (2.2.0), com `X-Dono-Token` | 200 · 401 · 403 |

## Como rodar
1. `cd backend-sd` → `npm install` (1ª vez) → `npm run cluster`.
2. Celular no cabo USB (ou emulador): `adb reverse tcp:3000 tcp:3000`.
3. Rodar o app pelo Android Studio (precisa de `app/google-services.json` e `backend-sd/.chave`).
4. Roteiro da apresentação: seção 11 do relatório.
