# Rota do Sabor

App Android (Kotlin + Jetpack Compose): um guia de restaurantes do Recife. Tem favoritos, reserva de mesa, perfil, mapa e "Como chegar".
**Projeto único da N2 de 3 disciplinas** da Faculdade Nova Roma (Thiago Louback):

| Disciplina | O que ela pede | O que ela pôs no projeto | Documentos |
|---|---|---|---|
| **Programação e Dispositivos Móveis** (quinta) | Road Map: Google Auth, sessão, APIs, SQLite, Firebase, mapas | O app Android inteiro | [docs/quinta](docs/quinta/) |
| **Configuração e Manutenção de SW** (segunda) | Git, deploy, controle de versões e de mudanças, manual x automação | Git/GitHub, CI, API do catálogo publicada no Render, documentos | [docs/segunda](docs/segunda/) |
| **Sistemas Distribuídos** (sexta) | 2 conceitos de SD no projeto mobile | Serviço de reservas com balanceador, segurança do Firebase, concorrência e tolerância a falhas | [docs/sexta](docs/sexta/) |

## O ecossistema

```
                         ┌──────────────── Firebase (Google) ───────────────┐
                         │  Authentication (login Google) · Cloud Firestore  │
                         └──────▲──────────────────────────────▲────────────┘
                                │ token do login                │ chaves públicas
                                │ + dados da pessoa             │ (confere o token)
┌──────────────────────┐        │                               │
│   App Android        │────────┘                               │
│   (quinta)           │── GET /restaurantes ──► API do catálogo (segunda)
│   SQLite no aparelho │                         FastAPI + PostgreSQL · Render
│   Mapa (osmdroid)    │
│                      │── POST /reservas ─────► Balanceador :3000 (sexta)
└──────────────────────┘   (token + X-API-Key)    ├─► api-1 ┐
                                                  ├─► api-2 ├─► banco único (transação → 409)
                                                  └─► api-3 ┘
```

| Peça | Pasta | Onde roda |
|---|---|---|
| App Android | [`app/`](app/) | Celular (APK de debug ou release) |
| API do catálogo (restaurantes) | [`backend/`](backend/) | **Render**: https://rota-do-sabor-api.onrender.com (saúde em `/saude`, documentação em `/docs`) |
| Serviço de reservas (SD) | [`backend-sd/`](backend-sd/) | PC do aluno: balanceador na porta 3000 + 3 cópias (`npm run cluster`) |
| Login e nuvem | [`firebase/`](firebase/) (regras) | Firebase, projeto `rota-do-sabor-f38e4` |
| Integração contínua | [`.github/workflows/ci.yml`](.github/workflows/ci.yml) | GitHub Actions: testes, lint e build do app + testes das 2 APIs |

Versão atual: **2.2.0** (área do restaurante: painel do dono e reserva pela planta do salão). O histórico está em [CONTROLE_DE_VERSOES.md](docs/segunda/CONTROLE_DE_VERSOES.md).
Para testar como restaurante, use a conta de demonstração em [docs/RESTAURANTE_TESTE.md](docs/RESTAURANTE_TESTE.md).

## Limitações conhecidas
- **Login:** só o **Google** é real. O login por e-mail é validado no aparelho. **Facebook e Apple** continuam em demonstração.
- **Reservas precisam do serviço de reservas ligado.** Sem ele, o app avisa e não reserva. Assim nunca confirma uma mesa que já foi de outra pessoa.
- **Sair apaga os dados do aparelho.** Com a conta Google, tudo volta da nuvem e do servidor ao entrar de novo.
- **Arquivos fora do Git:**
  - `app/google-services.json`: sem ele (por exemplo, no CI), o botão Google entra em modo demonstração.
  - A chave de assinatura do APK.
  - `backend-sd/.chave`: a chave do app que o servidor de reservas cria sozinho.
- **Plano gratuito do Render:** a API "dorme" sem uso. A primeira resposta pode levar cerca de 1 minuto, e o app tenta 3 vezes antes de usar a lista salva.
- **Só Android.**

## Como rodar
```bash
./gradlew testDebugUnitTest assembleDebug          # testes + APK de debug do app
cd backend && pip install -r requirements-dev.txt && pytest -q   # API do catálogo
cd backend-sd && npm ci && npm test                # serviço de reservas
cd backend-sd && npm run cluster                   # sobe balanceador + 3 cópias
adb reverse tcp:3000 tcp:3000                      # celular no cabo USB alcança o PC
```
Pelo Wi-Fi, ponha `servidorUrl=http://IP-DO-PC:3000` no `gradle.properties` e gere o APK de novo. O APK de **release** (assinado) é gerado conforme [DEPLOY.md](docs/segunda/DEPLOY.md).

## Fluxo de trabalho no Git
- `main` está sempre estável. Cada versão recebe uma tag (`v1.0.0` … `v2.2.0`), pela regra SemVer.
- As mudanças são feitas em branches `feature/*`, `fix/*`, `release/*`, `docs/*` ou `chore/*` e entram por **Pull Request**. O modelo está em `.github/pull_request_template.md`.
- Commits em português, um assunto por commit, citando o ID da mudança (ex.: `CM-026`).

## Documentos (`docs/`)

Cada cadeira tem uma pasta. Ao abrir a pasta no GitHub, o **README** dela é o relatório principal. O PDF é a mesma coisa pronta para imprimir.

| Cadeira | Relatório principal | PDF | Outros documentos |
|---|---|---|---|
| **Quinta**: Programação e Dispositivos Móveis | [docs/quinta](docs/quinta/README.md) | [RELATORIO_QUINTA_PROGRAMACAO_MOVEL.pdf](docs/quinta/RELATORIO_QUINTA_PROGRAMACAO_MOVEL.pdf) | [Guia técnico do app](docs/quinta/N2_PROGRAMACAO_DISPOSITIVOS_MOVEIS.md) |
| **Segunda**: Configuração e Manutenção de Software | [docs/segunda](docs/segunda/README.md) | [RELATORIO_SEGUNDA_CONFIG_MANUTENCAO.pdf](docs/segunda/RELATORIO_SEGUNDA_CONFIG_MANUTENCAO.pdf) | [Controle de Versões](docs/segunda/CONTROLE_DE_VERSOES.md) ([PDF](docs/segunda/DOCUMENTO_CONTROLE_DE_VERSOES.pdf)) · [Controle de Mudanças](docs/segunda/CONTROLE_DE_MUDANCAS.md) ([PDF](docs/segunda/DOCUMENTO_CONTROLE_DE_MUDANCAS.pdf)) · [Deploy](docs/segunda/DEPLOY.md) · [Teste de aceitação](docs/segunda/TESTE_DE_ACEITACAO.md) |
| **Sexta**: Sistemas Distribuídos | [docs/sexta](docs/sexta/README.md) | [RELATORIO_SEXTA_SISTEMAS_DISTRIBUIDOS.pdf](docs/sexta/RELATORIO_SEXTA_SISTEMAS_DISTRIBUIDOS.pdf) | [Conceitos de SD](docs/sexta/CONCEITOS_SD.md) · [Relatório de implementação](docs/sexta/RELATORIO_IMPLEMENTACAO.md) · [Segurança do Firebase](docs/sexta/PASSO_A_PASSO_FIREBASE_SEXTA.md) |

- [CHANGELOG.md](CHANGELOG.md): resumo por versão.
- [docs/RESTAURANTE_TESTE.md](docs/RESTAURANTE_TESTE.md): contas de demonstração dos restaurantes.
- Os PDFs são gerados a partir dos `.md` por `python docs/fonte_relatorios/md_para_pdf.py`.
