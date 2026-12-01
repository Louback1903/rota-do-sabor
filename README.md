# Rota do Sabor

**Guia de restaurantes do Recife para Android**: encontre onde comer, veja fotos, salve favoritos, trace a rota e **reserve a mesa escolhendo o lugar na planta do salão**. O restaurante tem um painel próprio para acompanhar as reservas e organizar o salão.

[![CI](https://github.com/Louback1903/rota-do-sabor/actions/workflows/ci.yml/badge.svg)](https://github.com/Louback1903/rota-do-sabor/actions/workflows/ci.yml)
![Versão](https://img.shields.io/badge/vers%C3%A3o-2.3.1-8A4B12)
![Android](https://img.shields.io/badge/Android-Kotlin%20%2B%20Compose-3DDC84?logo=android&logoColor=white)
![API](https://img.shields.io/badge/API-FastAPI%20no%20Render-009688?logo=fastapi&logoColor=white)
![Reservas](https://img.shields.io/badge/reservas-Node.js%20%2B%20balanceador-339933?logo=nodedotjs&logoColor=white)
![Firebase](https://img.shields.io/badge/login-Firebase%20%2B%20Google-FFCA28?logo=firebase&logoColor=black)
![Testes](https://img.shields.io/badge/testes-101%20passando-2E7D32)

> Projeto integrador da N2 da **Faculdade Nova Roma** (Recife, 2026), feito por **Thiago Louback**. Um único projeto atende a **3 disciplinas**.

## Para o professor: comece por aqui

| Disciplina | Dia | O que esta disciplina construiu | Relatório |
|---|---|---|---|
| **Programação e Dispositivos Móveis** | quinta | O app Android: login Google, sessão, SQLite, Firebase, API, mapa | [docs/quinta](docs/quinta/README.md) · [PDF](docs/quinta/RELATORIO_QUINTA_PROGRAMACAO_MOVEL.pdf) · [Roteiro](docs/quinta/ROTEIRO.md) |
| **Configuração e Manutenção de Sistemas Cloud** | segunda | Git e GitHub, CI, deploy no Render, controle de versões e de mudanças | [docs/segunda](docs/segunda/README.md) · [PDF](docs/segunda/RELATORIO_SEGUNDA_CONFIG_MANUTENCAO.pdf) |
| **Sistemas Distribuídos** | sexta | Serviço de reservas com balanceador de carga, 3 réplicas e segurança do Firebase | [docs/sexta](docs/sexta/README.md) · [PDF](docs/sexta/RELATORIO_SEXTA_SISTEMAS_DISTRIBUIDOS.pdf) · [Roteiro](docs/sexta/ROTEIRO.md) |

Atalhos: [Commits](https://github.com/Louback1903/rota-do-sabor/commits/main) · [Pull Requests](https://github.com/Louback1903/rota-do-sabor/pulls?q=is%3Apr) · [Tags de versão](https://github.com/Louback1903/rota-do-sabor/tags) · [Integração contínua](https://github.com/Louback1903/rota-do-sabor/actions) · [API no ar](https://rota-do-sabor-api.onrender.com/docs)

## O app

| Início | Detalhes | Busca |
|:---:|:---:|:---:|
| <img src="docs/imagens/app_home.jpg" width="230" alt="Tela inicial com a lista de restaurantes"> | <img src="docs/imagens/app_detalhes.jpg" width="230" alt="Detalhes do restaurante"> | <img src="docs/imagens/app_busca.jpg" width="230" alt="Busca por nome, categoria ou bairro"> |
| **Mapa** | **Reserva pela planta do salão** | **Painel do restaurante** |
| <img src="docs/imagens/app_mapa.jpg" width="230" alt="Mapa de ruas com o nome do restaurante no pino e o cartão Ver restaurante"> | <img src="docs/imagens/app_planta_reserva.jpg" width="230" alt="Cliente escolhe a mesa na planta"> | <img src="docs/imagens/app_painel_restaurante.jpg" width="230" alt="Dono organiza o salão e marca mesa ocupada"> |

## Em números

| Versões | Mudanças registradas | Pull Requests | Testes automáticos | Restaurantes |
|:---:|:---:|:---:|:---:|:---:|
| **9** (1.0.0 → 2.3.1) | **39** (CM-001 a CM-041) | **13** (#13 = 2.3.1) | **101** (45 app · 8 catálogo · 48 reservas) | **14** do Recife |

## Como as peças conversam

```mermaid
flowchart LR
    APP["📱 App Android<br/>Kotlin + Compose<br/>SQLite no aparelho"]
    FB["🔐 Firebase<br/>Login Google + Firestore"]
    CAT["🍽️ API do catálogo<br/>FastAPI + PostgreSQL<br/>(Render)"]
    LB["⚖️ Balanceador :3000"]
    A1["api-1"]
    A2["api-2"]
    A3["api-3"]
    DB[("🗄️ Banco único<br/>transação → 409")]

    APP -- "login" --> FB
    APP -- "GET /restaurantes" --> CAT
    APP -- "POST /reservas<br/>token + chave do app" --> LB
    LB --> A1 & A2 & A3
    A1 & A2 & A3 --> DB
    A1 & A2 & A3 -. "confere o token" .-> FB
```

| Peça | Pasta | Disciplina | Onde roda |
|---|---|---|---|
| App Android | [`app/`](app/) | quinta | Celular |
| API do catálogo (restaurantes) | [`backend/`](backend/) | segunda | **Render**: https://rota-do-sabor-api.onrender.com (documentação em `/docs`) |
| Serviço de reservas | [`backend-sd/`](backend-sd/) | sexta | **Render**: https://rota-do-sabor-reservas-b0yd.onrender.com (balanceador + 3 réplicas, `npm run cluster`); também roda no PC na porta 3000 |
| Regras do Firestore | [`firebase/`](firebase/) | sexta | Firebase |
| Integração contínua | [`.github/workflows/ci.yml`](.github/workflows/ci.yml) | segunda | GitHub Actions: testes, lint e build a cada envio |
| Documentos das disciplinas | [`docs/`](docs/) | todas | Relatórios, controles de versão e de mudança, testes |

Para testar como restaurante, use as contas de demonstração em [docs/RESTAURANTE_TESTE.md](docs/RESTAURANTE_TESTE.md).

## Limitações conhecidas
- **Login:** só o **Google** é real. O login por e-mail é validado no aparelho. **Facebook e Apple** continuam em demonstração.
- **Reservas precisam do serviço de reservas ligado.** Sem ele, o app avisa e não reserva. Assim nunca confirma uma mesa que já foi de outra pessoa.
- **Sair apaga os dados do aparelho.** Com a conta Google, tudo volta da nuvem e do servidor ao entrar de novo.
- **Arquivos fora do Git:**
  - `app/google-services.json`: sem ele (por exemplo, no CI), o botão Google entra em modo demonstração.
  - A chave de assinatura do APK.
  - `backend-sd/.chave`: a chave do app que o servidor de reservas cria sozinho.
- **Plano gratuito do Render:** os serviços "dormem" sem uso. A primeira resposta pode levar até ~50 s; o app acorda o serviço de reservas ao abrir e usa a lista salva enquanto isso. O disco é temporário: reservas feitas na nuvem somem quando o serviço reinicia.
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
- `main` está sempre estável. Cada versão recebe uma tag (`v1.0.0` … `v2.2.0`; `v2.3.0` e `v2.3.1` são criadas após o merge do PR #13), pela regra SemVer. Branches já mescladas são apagadas depois do merge (o histórico fica no `main` e nos PRs).
- As mudanças são feitas em branches `feature/*`, `fix/*`, `release/*`, `docs/*` ou `chore/*` e entram por **Pull Request**. O modelo está em `.github/pull_request_template.md`.
- Commits em português, um assunto por commit, citando o ID da mudança (ex.: `CM-026`).

## Documentos (`docs/`)

Cada cadeira tem uma pasta. Ao abrir a pasta no GitHub, o **README** dela é o relatório principal. O PDF é a mesma coisa pronta para imprimir.

| Cadeira | Relatório principal | PDF | Outros documentos |
|---|---|---|---|
| **Quinta**: Programação e Dispositivos Móveis | [docs/quinta](docs/quinta/README.md) | [RELATORIO_QUINTA_PROGRAMACAO_MOVEL.pdf](docs/quinta/RELATORIO_QUINTA_PROGRAMACAO_MOVEL.pdf) | [Guia técnico do app](docs/quinta/N2_PROGRAMACAO_DISPOSITIVOS_MOVEIS.md) |
| **Segunda**: Configuração e Manutenção de Sistemas Cloud | [docs/segunda](docs/segunda/README.md) | [RELATORIO_SEGUNDA_CONFIG_MANUTENCAO.pdf](docs/segunda/RELATORIO_SEGUNDA_CONFIG_MANUTENCAO.pdf) | [Controle de Versões](docs/segunda/CONTROLE_DE_VERSOES.md) ([PDF](docs/segunda/DOCUMENTO_CONTROLE_DE_VERSOES.pdf)) · [Controle de Mudanças](docs/segunda/CONTROLE_DE_MUDANCAS.md) ([PDF](docs/segunda/DOCUMENTO_CONTROLE_DE_MUDANCAS.pdf)) · [Deploy](docs/segunda/DEPLOY.md) · [Teste de aceitação](docs/segunda/TESTE_DE_ACEITACAO.md) |
| **Sexta**: Sistemas Distribuídos | [docs/sexta](docs/sexta/README.md) | [RELATORIO_SEXTA_SISTEMAS_DISTRIBUIDOS.pdf](docs/sexta/RELATORIO_SEXTA_SISTEMAS_DISTRIBUIDOS.pdf) | [Conceitos de SD](docs/sexta/CONCEITOS_SD.md) · [Relatório de implementação](docs/sexta/RELATORIO_IMPLEMENTACAO.md) · [Segurança do Firebase](docs/sexta/PASSO_A_PASSO_FIREBASE_SEXTA.md) |

- [CHANGELOG.md](CHANGELOG.md): resumo por versão.
- [docs/RESTAURANTE_TESTE.md](docs/RESTAURANTE_TESTE.md): contas de demonstração dos restaurantes.
- Os PDFs são gerados a partir dos `.md` por `python docs/fonte_relatorios/md_para_pdf.py`.
