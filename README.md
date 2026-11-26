# Rota do Sabor

App Android (Kotlin + Jetpack Compose) — guia de restaurantes do Recife, com favoritos, reserva de mesa, perfil e "Como chegar".
Projeto N2 da disciplina de Configuração e Manutenção de SW (Thiago Louback).

## Situação atual
| Item | Onde |
|---|---|
| Versão atual | **1.1.1** (tag `v1.1.1`) — histórico em [CONTROLE_DE_VERSOES.md](docs/CONTROLE_DE_VERSOES.md) |
| API publicada (Render) | https://rota-do-sabor-api.onrender.com — saúde em `/saude`, documentação interativa em `/docs` |
| Código da API | [`backend/`](backend/) (FastAPI + PostgreSQL no Render; SQLite nos testes) |
| Integração contínua | GitHub Actions: testes, lint e build do app + testes da API a cada Pull Request |

O app lê os restaurantes e grava/cancela reservas pela API. Sem internet (ou com a API fora do ar), continua funcionando com os dados do aparelho.

## Limitações conhecidas
- **Login simulado:** o login por e-mail e os botões **Google, Facebook e Apple** não usam conta real — entram com uma conta de exemplo, sem pedir senha do Google. Isso é do app aprovado (CM-007) e não faz parte dos requisitos desta disciplina. (O login com Google de verdade, via Firebase, é feito no projeto da disciplina de Programação e Dispositivos Móveis.)
- **Sem autenticação no servidor:** as reservas ficam ligadas ao e-mail informado no app; quem souber o e-mail consegue consultá-las pela API. Aceitável para fins acadêmicos; num app real seria preciso login de verdade.
- **Plano gratuito do Render:** a API "dorme" sem uso (a primeira resposta pode levar ~1 min) e o banco gratuito expira depois de algumas semanas.
- **Só Android:** não há versão para iPhone (iOS).

## Como rodar
```bash
./gradlew testDebugUnitTest assembleDebug     # testes + APK de debug
cd backend && pip install -r requirements-dev.txt && pytest -q   # testes da API
```
O APK de debug fica em `app/build/outputs/apk/debug/` e aponta para a API local (`10.0.2.2:8000`, só no emulador). O APK de **release** (assinado, aponta para o Render) é gerado conforme [DEPLOY.md](docs/DEPLOY.md).

## Fluxo de trabalho no Git
- `main`: sempre estável; cada versão recebe uma tag (`v1.0.0`, `v1.1.0`, `v1.1.1`...), regra SemVer.
- Mudanças em branches `feature/*`, `fix/*`, `release/*`, `docs/*` ou `chore/*`, integradas por **Pull Request** (modelo em `.github/pull_request_template.md`).
- Commits em português, 1 assunto por commit, citando o ID da mudança (ex.: `CM-010`).

## Documentos (`docs/`)
- [CONTROLE_DE_VERSOES.md](docs/CONTROLE_DE_VERSOES.md) — versão + alterações de cada uma
- [CONTROLE_DE_MUDANCAS.md](docs/CONTROLE_DE_MUDANCAS.md) — Interface, Back-end, Correção de bug, Funcionalidade (e quem faz o quê: manual x automação)
- [TESTE_DE_ACEITACAO.md](docs/TESTE_DE_ACEITACAO.md) — roteiro para o usuário final aprovar + resultado do teste no aparelho
- [DEPLOY.md](docs/DEPLOY.md) — deploy da API no Render e do APK assinado
- [CHANGELOG.md](CHANGELOG.md) — resumo por versão
