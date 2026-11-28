# API do Rota do Sabor

Servidor REST (Node.js + Express) com balanceador de carga, usado pelo app. Explicação dos conceitos de SD: [`../../docs/sexta/CONCEITOS_SD.md`](../../docs/sexta/CONCEITOS_SD.md).

```bash
npm install       # só na primeira vez
npm run cluster   # balanceador :3000 + 3 cópias (:3001-3003) + banco único  ← usar na demonstração
npm start         # só UMA cópia na porta 3000 (sem balanceador)
npm test          # 38 testes (API, balanceador, 2 processos reais e segurança do token do Firebase)
```

Requer Node 22.13 ou mais novo (usa o SQLite embutido `node:sqlite`).

- **Chave de API:** criada automaticamente em `.chave` na primeira execução (fora do Git). O app recebe a mesma chave ao ser compilado, então rode o servidor uma vez antes de compilar. Para usar outra: variável `API_KEY`.
- **Token do Firebase:** com login Google o app manda `Authorization: Bearer <token>`; `src/firebaseToken.js` confere a assinatura com as chaves públicas do Google (precisa de internet no PC). Projeto lido de `../app/google-services.json` ou `FIREBASE_PROJECT_ID`.
- **Variáveis:** `PORT` (padrão 3000), `INSTANCIAS` (padrão 3), `MESAS_POR_TIPO` (padrão 1), `LIMITE_POR_MINUTO` (padrão 300), `DB_PATH`, `FIREBASE_PROJECT_ID`, `EXIGIR_LOGIN_GOOGLE=1` (só contas Google reservam).
- **Celular no cabo USB:** `adb reverse tcp:3000 tcp:3000` (o app usa `http://127.0.0.1:3000`).
- **Dados:** reservas em `data/rota.db`. Para zerar, pare o servidor e apague a pasta `data/`.
- **No terminal do cluster:** `derrubar N`, `subir N`, `status`, `sair`.
- `src/restaurantes.json` tem os mesmos 14 restaurantes do app (mesmos `id`, que ligam às fotos).
