# Rota do Sabor

App Android (Kotlin + Jetpack Compose) — guia de restaurantes do Recife, com favoritos, reserva de mesa, perfil e "Como chegar".
Projeto N2 da disciplina de Configuração e Manutenção de SW (Thiago Louback).

## Como rodar
```bash
./gradlew testDebugUnitTest assembleDebug     # testes + APK de debug
```
O APK fica em `app/build/outputs/apk/debug/`. Também dá para abrir no Android Studio e rodar no emulador.

## Fluxo de trabalho no Git
- `main`: sempre estável; cada versão recebe uma tag (`v1.0.0`, `v1.1.0`...), regra SemVer.
- Mudanças em branches `feature/*`, `fix/*`, `docs/*` ou `chore/*`, integradas por **Pull Request** (modelo em `.github/pull_request_template.md`).
- Commits em português, 1 assunto por commit, citando o ID da mudança (ex.: `CM-010`).

## Documentos (`docs/`)
- [CONTROLE_DE_VERSOES.md](docs/CONTROLE_DE_VERSOES.md) — versão + alterações de cada uma
- [CONTROLE_DE_MUDANCAS.md](docs/CONTROLE_DE_MUDANCAS.md) — Interface, Back-end, Correção de bug, Funcionalidade (e quem faz o quê: manual x automação)
- [TESTE_DE_ACEITACAO.md](docs/TESTE_DE_ACEITACAO.md) — roteiro para o usuário final aprovar
- [DEPLOY.md](docs/DEPLOY.md) — como gerar e publicar o APK
- [CHANGELOG.md](CHANGELOG.md) — resumo por versão
