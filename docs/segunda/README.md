# Configuração e Manutenção de Software — Projeto N2

Relatório da cadeira de segunda-feira. Aqui está o que o professor pediu, como cada item foi feito e onde comprovar.

| Campo | Valor |
|---|---|
| Aluno | Thiago Louback |
| Disciplina | Configuração e Manutenção de Software |
| Dia | Segunda-feira |
| Projeto | Rota do Sabor — projeto integrador da N2 (o mesmo projeto serve para as 3 cadeiras) |
| Versão atual | 2.2.0 (`versionCode` 7) |
| Repositório | https://github.com/Louback1903/rota-do-sabor |
| API publicada | https://rota-do-sabor-api.onrender.com (rotas em `/docs`) |

## 1. O projeto em poucas palavras

- **Rota do Sabor** é um app Android que funciona como guia de restaurantes do Recife: lista, busca, favoritos, mapa, rota e reserva de mesa.
- O app conversa com uma **API** (programa no servidor que entrega e recebe dados) publicada no **Render**, com banco PostgreSQL.
- Nesta cadeira, o foco não é a tela, e sim o **ciclo de vida do software**: como cada mudança é pedida, feita, testada, registrada e publicada.
- Todo o trabalho fica num único repositório no GitHub, com histórico completo desde a versão aprovada na primeira unidade.

## 2. O que foi pedido x o que foi entregue

| Pedido do professor | Como foi feito | Onde comprovar |
|---|---|---|
| **Parte 1 — Versionamento em Git** (projeto mobile ou próprio) | Repositório único com app, servidores e documentos. Cada mudança é feita num **branch** (ramo separado do código), entra por **Pull Request** (pedido de junção com revisão e testes) e ganha uma **tag** de versão (etiqueta fixa no histórico) | [Commits](https://github.com/Louback1903/rota-do-sabor/commits/main) · [Pull Requests](https://github.com/Louback1903/rota-do-sabor/pulls?q=is%3Apr) · [Tags](https://github.com/Louback1903/rota-do-sabor/tags) · [Gráfico de ramos](https://github.com/Louback1903/rota-do-sabor/network) |
| **Parte 2 — Deploy** (Render / App Store / Play Store) | API (FastAPI) + banco PostgreSQL publicados no **Render**, consumidos pelo app. APK de distribuição assinado com chave guardada fora do Git | [API no ar](https://rota-do-sabor-api.onrender.com/restaurantes) · [DEPLOY.md](DEPLOY.md) · [render.yaml](../../render.yaml) |
| **Documento de Controle de Versões** (versões + alterações de cada uma) | Todas as versões de 1.0.0 a 2.2.0, no padrão SemVer, com o que foi adicionado, alterado, corrigido e removido em cada uma | [CONTROLE_DE_VERSOES.md](CONTROLE_DE_VERSOES.md) |
| **Documento de Controle de Mudanças** | 34 mudanças registradas (CM-001 a CM-035), cada uma com data, tipo, arquivos, versão e situação | [CONTROLE_DE_MUDANCAS.md](CONTROLE_DE_MUDANCAS.md) |
| Tipo: **Interface** (layout, cor e texto) | 10 mudanças. Ex.: paleta Terra do Cariri, aba Mapa, textos da reserva | [Controle de Mudanças, seção 5](CONTROLE_DE_MUDANCAS.md) |
| Tipo: **Back-end** (banco de dados e API) | 8 mudanças. Ex.: API no Render, SQLite, Firestore, serviço de reservas | [Controle de Mudanças, seção 5](CONTROLE_DE_MUDANCAS.md) |
| Tipo: **Correção de bugs** | 6 mudanças. Ex.: aba Home mostrando o Perfil, busca sem acento, girar a tela | [Controle de Mudanças, seção 5](CONTROLE_DE_MUDANCAS.md) |
| Tipo: **Adição de funcionalidades** | 9 mudanças. Ex.: login com Google, sessão, mapa, área do restaurante | [Controle de Mudanças, seção 5](CONTROLE_DE_MUDANCAS.md) |

Mudanças mistas contam em mais de um tipo. Também registramos 6 mudanças de **Configuração** (versão, CI, segurança), que não mudam o que o usuário vê mas precisam de rastro.

## 3. Fluxo de uma mudança

Toda alteração segue o mesmo caminho. Isso é o que garante a **rastreabilidade** (conseguir seguir uma mudança do pedido até a versão publicada).

| Passo | O que acontece | Manual ou automático |
|---|---|---|
| 1 | Alguém pede a mudança (usuário, dono de restaurante, professor ou o próprio aluno) | Manual |
| 2 | O aluno decide se entra e em qual versão, e registra no Controle de Mudanças com um ID (`CM-0XX`) | Manual |
| 3 | Cria um branch (`feature/`, `fix/` ou `docs/`) e faz commits citando o ID | Manual |
| 4 | Abre um Pull Request com a lista de verificação | Manual |
| 5 | O **CI** (integração contínua: o GitHub roda testes, lint e build sozinho a cada envio) verifica tudo | **Automático** |
| 6 | Revisão do PR e teste de aceitação com o usuário final | Manual |
| 7 | **Merge** (junção ao ramo principal) e criação da tag da versão | Manual |
| 8 | O Render publica a API de novo; o aluno gera o APK assinado | Semiautomático |

```text
pedido → CM-0XX → branch → commits → Pull Request → CI verde → revisão/aceitação → merge → tag → deploy
```

## 4. Linha do tempo das versões

| Versão | Data | O que trouxe | PR / Tag |
|---|---|---|---|
| 1.0.0 | 28/10/2026 | Base aprovada na 1ª unidade; SemVer, documentos, CI e assinatura | `baseline-aprovado`, `v1.0.0` |
| 1.1.0 | 23/11/2026 | API + banco no Render | PR #1 · `v1.1.0` |
| 1.1.1 | 25/11/2026 | Correção da aba Home (CM-013) | `v1.1.1` |
| 2.0.0 | 26/11/2026 | Login Google, sessão, SQLite, Firestore, mapa | `v2.0.0` |
| 2.0.1 | 26/11/2026 | Busca sem acento, tema claro, girar a tela | `v2.0.1` |
| 2.1.0 | 27/11/2026 | Integração das 3 cadeiras (serviço de reservas e segurança) | PR #6 · `v2.1.0` |
| 2.2.0 | 29/11/2026 | Área do restaurante e reserva pela planta do salão | PR #9 · `v2.2.0` |

Todas as versões a partir da 1.1.0 estão **em revisão**: só passam a **Lançada** depois do teste de aceitação com um usuário final real. Detalhes em [CONTROLE_DE_VERSOES.md](CONTROLE_DE_VERSOES.md).

## 5. Ferramentas e arquivos de configuração

| Arquivo | Para que serve | Liga com |
|---|---|---|
| [.github/workflows/ci.yml](../../.github/workflows/ci.yml) | CI com 3 tarefas: app (testes, lint, APK de debug), API do catálogo e serviço de reservas | Cada push e Pull Request |
| [.github/pull_request_template.md](../../.github/pull_request_template.md) | Lista de verificação manual de cada Pull Request | Revisão |
| [render.yaml](../../render.yaml) | **Blueprint** do Render: descreve a API, o banco e a verificação de saúde (`/saude`) | GitHub e Render |
| [backend/app/main.py](../../backend/app/main.py) | API do catálogo: rotas `/restaurantes`, `/saude` e documentação em `/docs` | App e Render |
| [backend/app/database.py](../../backend/app/database.py) | Banco SQLite nos testes e PostgreSQL em produção (variável `DATABASE_URL`) | API do catálogo |
| [app/build.gradle.kts](../../app/build.gradle.kts) | Número da versão (2.2.0, código 7) e assinatura do APK de release | Gradle |
| [.gitignore](../../.gitignore) | Mantém fora do Git as senhas, chaves e arquivos sensíveis (`*.jks`, `keystore.properties`, `google-services.json`) | Git |
| [CHANGELOG.md](../../CHANGELOG.md) | Histórico curto das versões | Controle de Versões |

## 6. Deploy

| Parte | Onde | Como |
|---|---|---|
| API + banco de dados | Render (plano gratuito) | Blueprint `render.yaml`; cada push na `main` publica de novo sozinho |
| App Android | APK assinado (GitHub Release opcional) | `./gradlew assembleRelease` com a chave fora do Git |
| Play Store | — | Evolução futura (exige conta paga) |

Passo a passo completo, checklist e cuidados com a chave: [DEPLOY.md](DEPLOY.md).

## 7. Testes e qualidade

| Verificação | Resultado |
|---|---|
| Testes automáticos | **99** no total: 44 do app + 8 da API do catálogo + 47 do serviço de reservas, todos passando |
| Lint (análise estática do app) | 0 erros (só avisos de rotina) |
| CI no GitHub | Todos os Pull Requests entraram com o CI verde |
| Teste no aparelho (Galaxy A25, Android 16) | Roteiro executado de 25 a 30/11; na 2.1.0, 22 itens OK, 1 não testado, nenhuma falha |
| Teste simulado (30/11) | 30 perfis fictícios e 3 restaurantes, 157 requisições, **77 de 77** verificações aprovadas. **É simulado:** mede o sistema com vários usuários, mas não substitui a aprovação de um usuário real |
| Verificação geral no celular (30/11) | APK instalado igual ao último build; todas as telas OK; nenhum travamento nem erro do app |

Roteiro e registros completos: [TESTE_DE_ACEITACAO.md](TESTE_DE_ACEITACAO.md).

## 8. O que falta e limitações

| Item | Situação |
|---|---|
| Teste de aceitação com usuário final real | Pendente. É o passo manual que aprova a versão |
| Situação das versões | 1.1.0 a 2.2.0 continuam "em revisão" até essa aprovação |
| Render gratuito | A API dorme sem uso; a primeira resposta pode levar cerca de 1 minuto. O banco gratuito expira depois de algumas semanas |
| Play Store | Não publicada (exige conta de desenvolvedor paga) |

## 9. Como apresentar

| Ordem | O que abrir | O que falar |
|---|---|---|
| 1 | [Repositório](https://github.com/Louback1903/rota-do-sabor) | Um repositório só, com app, servidores e documentos |
| 2 | [Gráfico de ramos](https://github.com/Louback1903/rota-do-sabor/network) | Cada mudança num ramo próprio, depois o merge |
| 3 | [Pull Requests](https://github.com/Louback1903/rota-do-sabor/pulls?q=is%3Apr) e o [PR #9](https://github.com/Louback1903/rota-do-sabor/pull/9) | Nada entra direto no principal; o PR tem descrição, checklist e CI |
| 4 | [Actions](https://github.com/Louback1903/rota-do-sabor/actions) | Parte automática: 99 testes a cada envio |
| 5 | [Tags](https://github.com/Louback1903/rota-do-sabor/tags) | Versionamento semântico de v1.0.0 a v2.2.0 |
| 6 | [CONTROLE_DE_VERSOES.md](CONTROLE_DE_VERSOES.md) | Documento exigido: versões e alterações |
| 7 | [CONTROLE_DE_MUDANCAS.md](CONTROLE_DE_MUDANCAS.md) | Documento exigido: os 4 tipos de mudança |
| 8 | [API no ar](https://rota-do-sabor-api.onrender.com/docs) e o app no celular | Deploy funcionando: o app mostra "Lista atualizada pelo servidor" |
| 9 | [TESTE_DE_ACEITACAO.md](TESTE_DE_ACEITACAO.md) | Parte manual: aceitação com o usuário final |

Dica: abra a API alguns minutos antes, para ela "acordar".

## 10. Glossário

| Termo | O que significa | Onde aparece no projeto |
|---|---|---|
| Git | Sistema que guarda o histórico de todas as versões do código | Repositório inteiro |
| Commit | Um registro de alteração no histórico, com mensagem | Cada mudança cita o `CM-0XX` na mensagem |
| Branch (ramo) | Linha de trabalho separada, para mexer sem afetar o principal | `feature/area-do-restaurante`, `fix/cm-013-aba-home` |
| Pull Request (PR) | Pedido para juntar um ramo ao principal, com revisão e testes | PRs #1 a #9 |
| Merge | Juntar o ramo ao principal depois da aprovação | Fim de cada PR |
| Tag | Etiqueta fixa num ponto do histórico, usada para marcar versões | `v1.0.0` a `v2.2.0`, `baseline-aprovado` |
| SemVer | Regra de numeração `MAJOR.MINOR.PATCH` | Controle de Versões, seção 2 |
| CI (integração contínua) | O GitHub roda testes, lint e build sozinho a cada envio | `ci.yml`, aba Actions |
| Lint | Análise automática que procura erros e más práticas no código | Tarefa do CI do app |
| Deploy | Colocar o software no ar para uso | API no Render |
| API | Programa no servidor que entrega e recebe dados | `rota-do-sabor-api.onrender.com` |
| Blueprint | Arquivo que descreve os serviços; o Render cria tudo a partir dele | `render.yaml` |
| APK assinado | Instalador Android marcado com a chave do autor | `app-release.apk` |
| Rastreabilidade | Seguir uma mudança do pedido até a versão publicada | ID `CM-0XX` em documento, commit e PR |
| Teste de aceitação | Teste manual em que o usuário final aprova ou reprova a versão | `TESTE_DE_ACEITACAO.md` |

## 11. Referências

- CHACON, S.; STRAUB, B. *Pro Git*. 2. ed. Apress, 2014. Disponível em: https://git-scm.com/book/pt-br/v2.
- PRESTON-WERNER, T. *Versionamento Semântico 2.0.0*. Disponível em: https://semver.org/lang/pt-BR/.
- LACAN, O. *Keep a Changelog*. Disponível em: https://keepachangelog.com/pt-BR/1.1.0/.
- GITHUB. *GitHub Actions documentation*. Disponível em: https://docs.github.com/actions.
- RENDER. *Render documentation*. Disponível em: https://render.com/docs.
