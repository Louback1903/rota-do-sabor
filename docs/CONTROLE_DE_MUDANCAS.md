# Documento de Controle de Mudanças — Rota do Sabor

Registro de toda mudança feita no app, classificada nos tipos pedidos pelo professor:

| Tipo | O que cobre |
|---|---|
| **Interface** | layout, cor e texto |
| **Back-end** | banco de dados, API |
| **Correção de bug** | erro que já existia e foi consertado |
| **Adição de funcionalidade** | recurso novo para o usuário |
| _Configuração_ | _(complemento nosso)_ versão, build, CI — não muda o que o usuário vê; registrado para não ficar sem rastro |

Cada mudança tem um ID (`CM-001`, `CM-002`...) que aparece no [CONTROLE_DE_VERSOES.md](CONTROLE_DE_VERSOES.md), no [CHANGELOG.md](../CHANGELOG.md) e na mensagem do commit / Pull Request.

## 1. Como uma mudança é feita (Manual x Automação)

| Passo | Quem faz | Tipo |
|---|---|---|
| 1. Pedir a mudança (dono do restaurante, usuário, professor, o próprio aluno) | pessoa | Manual |
| 2. Decidir se entra e em qual versão (SemVer) | aluno | Manual — tomada de decisão |
| 3. Criar branch `feature/...` ou `fix/...` e fazer a alteração | aluno | Manual |
| 4. Rodar testes, lint e gerar o APK a cada push/PR | GitHub Actions (`.github/workflows/ci.yml`) | **Automação** — 100% pela máquina |
| 5. Revisar o Pull Request (checklist do modelo de PR) e corrigir o código | aluno / revisor | Manual — intervenção humana |
| 6. Teste de aceitação com o usuário final ([TESTE_DE_ACEITACAO.md](TESTE_DE_ACEITACAO.md)) | usuário final | Manual — aprovar ou reprovar |
| 7. Registrar nos 3 documentos e criar a tag da versão | aluno | Manual |
| 8. Gerar o APK de release e publicar (Release) | aluno + script | Semi: ver [DEPLOY.md](DEPLOY.md) |

**Usuário final** neste projeto: moradores e visitantes do Recife que procuram onde comer e donos de restaurantes que querem divulgar seus estabelecimentos.

## 2. Registro de mudanças

Mudanças CM-001 a CM-008 foram feitas **antes** do Git, durante o desenvolvimento do app (setembro–outubro/2026). Não há commit de cada uma; as datas são aproximadas (baseadas nas datas dos arquivos) e entram todas na versão 1.0.0.

| ID | Data | Tipo | Descrição | Arquivos principais | Versão | Status |
|---|---|---|---|---|---|---|
| CM-001 | out/2026 (aprox.) | Interface (cor) | Paleta "Terra do Cariri" (terracota, oliva, dourado) nos temas claro e escuro, com contraste de texto acima de 4,5:1 | `ui/theme/Color.kt`, `Theme.kt`, `res/values*/themes.xml` | 1.0.0 | Concluída |
| CM-002 | out/2026 (aprox.) | Interface (layout e texto) | Logomarca "Rota do Sabor" e ícone do app | `screens/LogoRotaDoSabor.kt`, `res/drawable/ic_logo_rota_do_sabor.xml`, `ic_launcher_*` | 1.0.0 | Concluída |
| CM-003 | out/2026 (aprox.) | Interface (layout) | Fotos reais dos 14 restaurantes (capa e galeria) no lugar de imagens de exemplo | `model/Fotos.kt`, `res/drawable/*.jpg` | 1.0.0 | Concluída |
| CM-004 | out/2026 (aprox.) | Adição de funcionalidade | Reserva de mesa: dia, horário e tipo de mesa; "Minhas reservas" no perfil com cancelamento | `screens/ReservationScreen.kt`, `model/Reserva.kt`, `state/AppState.kt` | 1.0.0 | Concluída |
| CM-005 | out/2026 (aprox.) | Adição de funcionalidade | Perfil: editar nome, telefone e endereço; adicionar, alterar e remover foto da galeria | `screens/ProfileScreen.kt`, `screens/FotoDePerfil.kt`, `state/AppState.kt` | 1.0.0 | Concluída |
| CM-006 | out/2026 (aprox.) | Adição de funcionalidade | "Como chegar": abre a rota no Google Maps (com opção de Waze) | `screens/ComoChegar.kt`, `screens/DetailsScreen.kt` | 1.0.0 | Concluída |
| CM-007 | out/2026 (aprox.) | Interface + funcionalidade | Botões de login social (Google, Facebook, Apple) nas telas de login e cadastro | `screens/BotaoLoginSocial.kt`, `LoginScreen.kt`, `RegisterScreen.kt`, `res/drawable/ic_login_*.xml` | 1.0.0 | Concluída |
| CM-008 | out/2026 (aprox.) | Correção de bug | Ao sair da conta, a pilha de telas é esvaziada (`popUpTo(0)`) e o logout limpa foto, perfil, favoritos e reservas; o botão Voltar não reabre mais telas de quem estava logado | `navigation/AppNavigation.kt`, `state/AppState.kt` | 1.0.0 | Concluída |
| CM-009 | 2026-10-28 | Configuração | `versionName` de "1.0" para "1.0.0" (padrão SemVer) e configuração para gerar APK de release assinado (chave fora do Git). Sem mudança visual | `app/build.gradle.kts`, `.gitignore` | 1.0.0 | Concluída |
| CM-010 | 2026-11-23 | Back-end (banco de dados + API) | API FastAPI + banco PostgreSQL publicados no Render (`https://rota-do-sabor-api.onrender.com`) com os 14 restaurantes e as reservas; o app lê a lista e grava/cancela reservas pela API e, se a API não responder, continua com os dados do aparelho. Reservas ficam guardadas no servidor por e-mail. Sem mudança visual | `backend/`, `render.yaml`, `app/.../data/*`, `state/AppState.kt`, `navigation/AppNavigation.kt`, `AndroidManifest.xml`, `app/build.gradle.kts` | 1.1.0 | Em revisão (PR #1 aceito; falta o teste de aceitação) |
| CM-012 | 2026-11-23 | Configuração | `versionName` 1.1.0 e `versionCode` 2 para o release da API; documentos atualizados | `app/build.gradle.kts`, `docs/`, `CHANGELOG.md` | 1.1.0 | Em revisão |
| CM-013 | 2026-11-25 | Correção de bug | Depois de confirmar uma reserva e tocar em "Ver minhas reservas", a aba Home mostrava o Perfil em vez da lista de restaurantes (só o Voltar do celular resolvia). Encontrado no teste funcional no Galaxy A25; já existia na 1.0.0. Agora a aba Home volta direto à lista. Testado de novo no aparelho: corrigido, e as outras abas continuam iguais | `navigation/BottomBar.kt`, `app/build.gradle.kts` (1.1.1) | 1.1.1 | Em revisão |

## 3. Resumo por tipo (versão 1.0.0)

| Tipo | Quantidade | IDs |
|---|---|---|
| Interface | 3 (+1 mista) | CM-001, CM-002, CM-003, CM-007 |
| Back-end | 0 | — (o app guarda tudo em memória; sem banco de dados nem API) |
| Correção de bug | 1 | CM-008 |
| Adição de funcionalidade | 3 (+1 mista) | CM-004, CM-005, CM-006, CM-007 |
| Configuração | 1 | CM-009 |

## 3.1 Resumo por tipo (versão 1.1.0)

| Tipo | Quantidade | IDs |
|---|---|---|
| Interface | 0 | — (nenhuma mudança visual: o app aprovado foi mantido) |
| Back-end | 1 | CM-010 (banco de dados + API) |
| Correção de bug | 0 | — |
| Adição de funcionalidade | 0 | — |
| Configuração | 1 | CM-012 |

## 3.2 Resumo por tipo (versão 1.1.1)

| Tipo | Quantidade | IDs |
|---|---|---|
| Interface | 0 | — |
| Back-end | 0 | — |
| Correção de bug | 1 | CM-013 (aba Home depois de "Ver minhas reservas") |
| Adição de funcionalidade | 0 | — |

## 4. Mudanças planejadas (ideias, ainda não aprovadas)

| ID | Tipo | Descrição | Observação |
|---|---|---|---|
| CM-011 | Adição de funcionalidade | Área para o dono do restaurante cadastrar e divulgar o próprio restaurante | Atende o público "donos de restaurantes" |

## 5. Modelo para registrar uma nova mudança

```
| CM-0XX | AAAA-MM-DD | Tipo | O que mudou (1 frase) | arquivos | versão alvo | Planejada / Em revisão / Aprovada / Concluída / Rejeitada |
```
Passos: abrir branch → fazer a mudança → Pull Request com o modelo preenchido → CI verde → revisão → teste de aceitação → merge → atualizar este documento, o CONTROLE_DE_VERSOES e o CHANGELOG → tag da versão.
