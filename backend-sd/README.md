# Serviço de reservas (Sistemas Distribuídos)

Servidor REST em Node.js + Express que recebe as reservas do app. Um **balanceador de carga** distribui os pedidos entre **3 cópias** do servidor, que usam **um banco único**: se uma cópia cai, as outras continuam atendendo, e duas pessoas nunca ficam com a mesma mesa (a segunda recebe `409`).

- Cadeira: Sistemas Distribuídos (sexta). Explicação completa: [docs/sexta/README.md](../docs/sexta/README.md) · conceitos: [docs/sexta/CONCEITOS_SD.md](../docs/sexta/CONCEITOS_SD.md).
- No ar (Render): https://rota-do-sabor-reservas-b0yd.onrender.com — deploy descrito em [docs/segunda/DEPLOY.md](../docs/segunda/DEPLOY.md).

## Comandos

```bash
npm install                # só na primeira vez (Node 22.13 ou mais novo: usa o SQLite embutido node:sqlite)
npm run cluster            # balanceador :3000 + 3 cópias (:3001-3003) + banco único  ← usar na demonstração
npm start                  # só UMA cópia na porta 3000 (sem balanceador)
npm test                   # 48 testes: API, balanceador, processos reais, token do Firebase, área do restaurante
npm run conta-restaurante  # cria/atualiza contas de dono de restaurante
```

No terminal do cluster: `derrubar N`, `subir N`, `status`, `sair` (derrubar uma cópia ao vivo mostra a tolerância a falhas).

## Rotas

| Método | Rota | Para quê | Quem pode |
|---|---|---|---|
| GET | `/saude` | Conferir se a cópia está no ar (o app chama ao abrir para "acordar" o Render) | Livre |
| GET | `/balanceador/status` | Estado das 3 cópias vistas pelo balanceador | Livre |
| GET | `/restaurantes`, `/restaurantes/:id` | Os mesmos 14 restaurantes do app | Chave do app |
| GET | `/restaurantes/:id/mesas` | Planta do salão (mesas livres/ocupadas) | Chave do app |
| GET | `/reservas` | Reservas da pessoa | Chave do app + dono da conta |
| POST | `/reservas` | Criar reserva (`409` se a mesa já foi reservada) | Chave do app + dono da conta |
| DELETE | `/reservas/:id` | Cancelar a própria reserva | Chave do app + dono da conta |
| POST | `/dono/login`, `/dono/sair` | Entrar/sair na área do restaurante | Chave do app |
| GET | `/dono/painel` | Reservas e salão do restaurante | Sessão do dono |
| PUT / PATCH | `/dono/mesas`, `/dono/mesas/:id` | Montar o salão / marcar mesa ocupada | Sessão do dono |
| DELETE | `/dono/reservas/:id` | Restaurante cancela uma reserva | Sessão do dono |

## Segurança

- **Chave do app (`X-API-Key`):** lida da variável `API_KEY` ou do arquivo `.chave` (criado na primeira execução, fora do Git). O app recebe a mesma chave ao ser compilado, então rode o servidor uma vez antes de compilar o app.
- **Token do Firebase:** com login Google o app manda `Authorization: Bearer <token>`; [src/firebaseToken.js](src/firebaseToken.js) confere a assinatura com as chaves públicas do Google. Projeto lido de `../app/google-services.json` ou `FIREBASE_PROJECT_ID`.

## Variáveis de ambiente

| Variável | Padrão | Para quê |
|---|---|---|
| `PORT` | 3000 | Porta do balanceador |
| `INSTANCIAS` | 3 | Número de cópias |
| `DB_PATH` | `data/rota.db` | Banco único (SQLite) |
| `API_KEY` | arquivo `.chave` | Chave do app |
| `FIREBASE_PROJECT_ID` | do `google-services.json` | Projeto Firebase dos tokens |
| `LIMITE_POR_MINUTO` | 300 | Limite de pedidos por IP |
| `CONFIAR_PROXY` | desligado | `1` no Render: limite conta pelo IP real (`X-Forwarded-For`) |
| `MESAS_POR_TIPO` | 1 | Mesas por tipo em cada restaurante |
| `EXIGIR_LOGIN_GOOGLE` | desligado | `1`: só contas Google reservam |

## Uso local com o celular

- No cabo USB: `adb reverse tcp:3000 tcp:3000` e compile o app com `-PservidorUrl=http://127.0.0.1:3000`.
- Dados locais em `data/rota.db`; para zerar, pare o servidor e apague a pasta `data/`.
- `src/restaurantes.json` tem os mesmos 14 restaurantes do app (mesmos `id`, que ligam às fotos).
