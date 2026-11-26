# Rota do Sabor

App Android (Kotlin + Jetpack Compose) — guia de restaurantes do Recife, com favoritos, reserva de mesa, perfil e "Como chegar".
Projeto N2 da disciplina de Configuração e Manutenção de SW (Thiago Louback).

## Situação atual
| Item | Onde |
|---|---|
| Versão atual | **2.0.1** — histórico em [CONTROLE_DE_VERSOES.md](docs/CONTROLE_DE_VERSOES.md) |
| API publicada (Render) | https://rota-do-sabor-api.onrender.com — saúde em `/saude`, documentação interativa em `/docs` |
| Código da API | [`backend/`](backend/) (FastAPI + PostgreSQL no Render; SQLite nos testes) |
| Login e nuvem | Firebase: login com Google (FirebaseAuth) e Firestore |
| Integração contínua | GitHub Actions: testes, lint e build do app + testes da API a cada Pull Request |

Desde a 2.0.0 a base do app é a versão feita na disciplina de Programação e Dispositivos Móveis (quinta-feira), integrada aqui por Pull Request. O app lê a **lista de restaurantes da API do Render** (com cópia salva no aparelho para usar sem internet), guarda favoritos, reservas e perfil no **SQLite** do aparelho e, com login Google, também no **Firestore**. Tem aba **Mapa** e mantém a sessão ao reabrir.

## Limitações conhecidas
- **Login:** só o **Google** é real. O login por e-mail é validado no aparelho, e **Facebook e Apple** continuam em demonstração (conta de exemplo).
- **Sair apaga os dados do aparelho** (perfil, favoritos e reservas), para proteger quem usa um celular compartilhado. Com a conta Google, tudo volta da nuvem ao entrar de novo; com a conta por e-mail, os dados não voltam.
- **Firebase fora do Git:** o arquivo `app/google-services.json` fica só no computador do aluno. Sem ele (por exemplo, no CI) o app compila e o botão Google entra em modo demonstração. No APK de release, o Google só funciona com a SHA-1 da chave de release cadastrada no Firebase ([DEPLOY.md](docs/DEPLOY.md)).
- **Reservas:** ficam no aparelho e, com Google, na nuvem da pessoa; ainda não avisam o restaurante. A API do Render mantém rotas de reserva (da 1.1.0), sem autenticação, que o app 2.0.0 não usa mais.
- **Plano gratuito do Render:** a API "dorme" sem uso (a primeira resposta pode levar ~1 min) e o banco gratuito expira depois de algumas semanas.
- **Só Android:** não há versão para iPhone (iOS).

## Como rodar
```bash
./gradlew testDebugUnitTest assembleDebug     # testes + APK de debug
cd backend && pip install -r requirements-dev.txt && pytest -q   # testes da API
```
O APK de debug fica em `app/build/outputs/apk/debug/`. Os dois tipos de APK usam a API do Render. O APK de **release** (assinado) é gerado conforme [DEPLOY.md](docs/DEPLOY.md).

## Fluxo de trabalho no Git
- `main`: sempre estável; cada versão recebe uma tag (`v1.0.0`, `v1.1.0`, `v1.1.1`, `v2.0.0`, `v2.0.1`...), regra SemVer.
- Mudanças em branches `feature/*`, `fix/*`, `release/*`, `docs/*` ou `chore/*`, integradas por **Pull Request** (modelo em `.github/pull_request_template.md`).
- Commits em português, 1 assunto por commit, citando o ID da mudança (ex.: `CM-010`).

## Documentos (`docs/`)
- [CONTROLE_DE_VERSOES.md](docs/CONTROLE_DE_VERSOES.md) — versão + alterações de cada uma
- [CONTROLE_DE_MUDANCAS.md](docs/CONTROLE_DE_MUDANCAS.md) — Interface, Back-end, Correção de bug, Funcionalidade (e quem faz o quê: manual x automação)
- [TESTE_DE_ACEITACAO.md](docs/TESTE_DE_ACEITACAO.md) — roteiro para o usuário final aprovar + resultado do teste no aparelho
- [DEPLOY.md](docs/DEPLOY.md) — deploy da API no Render e do APK assinado
- [CHANGELOG.md](CHANGELOG.md) — resumo por versão
