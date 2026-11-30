# Relatório da segunda — Configuração e Manutenção de SW (o que agrega, código, ligações e hospedagem)
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from base import *  # noqa: F401,F403

h = []
h.append(Paragraph("Rota do Sabor", T))
h.append(Paragraph("Relatório do que foi agregado · Configuração e Manutenção de SW (segunda-feira)", ST))
h.append(identificacao("Configuração e Manutenção de SW", "segunda-feira",
                       "Versionamento no Git/GitHub, integração contínua, a API do catálogo publicada no Render "
                       "(deploy), o APK assinado e os documentos de controle de versões e de mudanças"))

h.append(Paragraph("1. O que esta disciplina agrega ao projeto", H1))
h += itens([
    "<b>Git + GitHub:</b> todo o projeto (app, 2 servidores e documentos) vive num só repositório, com branches, "
    "Pull Requests e uma tag por versão.",
    "<b>Integração contínua (GitHub Actions):</b> a cada envio, a máquina testa e compila as 3 partes do "
    "ecossistema.",
    "<b>Deploy:</b> a <b>API do catálogo</b> (FastAPI + PostgreSQL) está publicada no <b>Render</b> e é de onde o app "
    "tira a lista de restaurantes. O APK de release é assinado com uma chave que fica fora do Git.",
    "<b>Controle de versões e de mudanças:</b> cada mudança tem um ID (CM-001 a CM-035), tipo (Interface, Back-end, "
    "Correção de bug, Funcionalidade, Configuração), versão SemVer e estado.",
    "<b>Manual x automação</b> e <b>teste de aceitação</b> com o usuário final.",
])

h.append(Paragraph("2. Onde esta parte está no ecossistema", H1))
h.append(ecossistema("segunda"))
h.append(legenda_ecossistema())
h.append(Paragraph(
    "Em destaque: a API do catálogo (que o app consulta) e o GitHub (que guarda, testa e versiona tudo, inclusive "
    "o código das disciplinas de quinta e de sexta).", NOTA))

h.append(Paragraph("3. As peças do código", H1))
h.append(tabela([
    ["Arquivo / pasta", "O que é e o que agrega", "Onde se liga", "Onde roda"],
    [gh("backend/app/main.py"), "API REST (FastAPI): rotas de restaurantes, saúde e documentação automática em /docs.",
     "O app chama <font face='Mono'>GET /restaurantes</font>", "Render"],
    [gh("backend/app/database.py"), "Banco: SQLite no PC/testes e PostgreSQL no Render (variável "
                                    "<font face='Mono'>DATABASE_URL</font>). Cria as tabelas e carrega os dados.",
     "main.py", "Render (PostgreSQL)"],
    [gh("backend/app/schemas.py"), "Formato e validação dos dados de entrada e saída (Pydantic).", "main.py", "Render"],
    [gh("backend/app/seed_restaurantes.json"), "Restaurantes iniciais do banco.", "database.py", "Render"],
    [gh("backend/tests/"), "8 testes automáticos da API (pytest).", "CI: job backend", "GitHub Actions"],
    [gh("render.yaml"), "Blueprint do Render: cria a API e o banco de uma vez, com verificação de saúde em "
                        "<font face='Mono'>/saude</font>.", "Render ← GitHub", "Render"],
    [gh(".github/workflows/ci.yml"), "Pipeline de CI com 3 jobs (app, API do catálogo, serviço de reservas).",
     "Roda a cada push e PR", "GitHub Actions"],
    [gh(".github/pull_request_template.md"), "Checklist de todo Pull Request (ID da mudança, testes, documentos).",
     "GitHub", "GitHub"],
    [gh("app/build.gradle.kts"), "Número da versão (2.2.0 / código 7) e assinatura do APK de release lendo "
                                 "<font face='Mono'>keystore.properties</font> (fora do Git).", "Gradle", "PC / CI"],
    [gh(".gitignore") + " · " + gh(".gitattributes"), "Mantêm chaves, senhas e arquivos gerados fora do Git; "
                                                     "imagens, PDFs e DOCX tratados como binários.", "Git", "—"],
    [gh("docs/segunda/"), "Controle de versões, controle de mudanças, deploy e teste de aceitação.", "—", "GitHub"],
    [gh("CHANGELOG.md"), "Resumo de cada versão (formato Keep a Changelog).", "—", "GitHub"],
], [4.3, 6.9, 3.4, 2.4]))

h.append(Paragraph("4. API do catálogo (hospedada no Render)", H1))
h.append(tabela([
    ["Rota", "O que faz", "Quem usa"],
    [link(f"{API}/saude", "GET /saude"), "Confere se a API está no ar", "Render (verificação de saúde)"],
    [link(f"{API}/restaurantes", "GET /restaurantes"), "Lista de restaurantes (filtro opcional ?categoria=)",
     "App: " + kt("data/RestauranteRepository.kt")],
    [link(f"{API}/restaurantes/kojima", "GET /restaurantes/{id}"), "Um restaurante", "—"],
    ["GET /reservas/opcoes · POST, GET e DELETE /reservas", "Rotas de reserva da versão 1.1.0",
     "Mantidas, mas o app não usa desde a 2.0.0: as reservas agora vão para o serviço distribuído da sexta."],
    [link(f"{API}/docs", "GET /docs"), "Documentação interativa (Swagger)", "Professor / desenvolvedor"],
], [5.2, 5.4, 6.4]))
h.append(Paragraph(
    "<b>Como o app se conecta:</b> em " + kt("data/RestauranteRepository.kt") + " o endereço padrão é "
    f"<font face='Mono'>{API}</font>. São até 3 tentativas com espera crescente (2 s, 4 s), porque o plano "
    "gratuito do Render “dorme” sem uso. A resposta é salva no SQLite e, se a API não responder, o app usa a "
    "última lista salva.", P))

h.append(Paragraph("5. Deploy", H1))
h.append(tabela([
    ["O quê", "Como", "Onde está descrito"],
    ["API do catálogo", "Render lê o " + gh("render.yaml", "render.yaml") + " do GitHub: instala "
     "<font face='Mono'>requirements.txt</font>, sobe com <font face='Mono'>uvicorn</font> e liga ao PostgreSQL "
     "gratuito. Cada mudança na main pode ser publicada de novo.", gh("docs/segunda/DEPLOY.md")],
    ["APK de release", "Assinado com <font face='Mono'>rotadosabor-release.jks</font>; senhas em "
     "<font face='Mono'>keystore.properties</font>. Os dois ficam só no PC do aluno. A SHA-1 da chave de release "
     "foi cadastrada no Firebase para o login Google funcionar no APK final.", gh("docs/segunda/DEPLOY.md")],
    ["APK de debug", "Gerado pelo CI a cada mudança e guardado como artefato do GitHub Actions.",
     gh(".github/workflows/ci.yml")],
], [3.0, 10.0, 4.0]))

h.append(Paragraph("6. Versionamento no Git", H1))
h.append(Paragraph(
    "<b>Regras:</b> a branch <font face='Mono'>main</font> está sempre estável. Cada mudança é feita numa branch "
    "(<font face='Mono'>feature/</font>, <font face='Mono'>fix/</font>, <font face='Mono'>release/</font>, "
    "<font face='Mono'>docs/</font>, <font face='Mono'>chore/</font>) e entra por Pull Request. Cada versão SemVer "
    "ganha uma tag. Os commits são em português e citam o ID da mudança.", P))
h.append(tabela([
    ["Versão (tag)", "Data", "O que entrou", "Mudanças", "Pull Request"],
    [link(f"{REPO}/tree/baseline-aprovado", "baseline-aprovado"), "28/10", "Estado do app aprovado na 1ª unidade", "—",
     "—"],
    [link(f"{REPO}/tree/v1.0.0", "v1.0.0"), "28/10", "Melhorias da 1ª unidade registradas (paleta, logo, fotos, reserva, perfil, Como chegar, login social, sair) + SemVer, documentos, CI e assinatura de release",
     "CM-001 a CM-009", "branches locais"],
    [link(f"{REPO}/tree/v1.1.0", "v1.1.0"), "23/11", "API FastAPI no Render e o app ligado a ela", "CM-010 e CM-012",
     link(f"{REPO}/pull/1", "#1") + " · " + link(f"{REPO}/pull/2", "#2")],
    [link(f"{REPO}/tree/v1.1.1", "v1.1.1"), "25/11", "Correção: aba Home volta à lista", "CM-013",
     link(f"{REPO}/pull/3", "#3")],
    [link(f"{REPO}/tree/v2.0.0", "v2.0.0"), "26/11", "Base do app da quinta: login Google, sessão, SQLite, Firestore, "
     "Mapa", "CM-014 a CM-021", link(f"{REPO}/pull/4", "#4")],
    [link(f"{REPO}/tree/v2.0.1", "v2.0.1"), "26/11", "Busca sem acento, ícones no tema claro, girar a tela",
     "CM-022 a CM-025", link(f"{REPO}/pull/5", "#5")],
    [link(f"{REPO}/tree/v2.1.0", "v2.1.0"), "27/11", "<b>Projeto único das 3 disciplinas</b>: serviço de reservas da sexta, segurança do "
     "Firebase, CI do serviço de reservas, documentos por disciplina", "CM-026 a CM-032",
     link(f"{REPO}/pull/6", "#6") + " · documentos " + link(f"{REPO}/pull/7", "#7") + " e " +
     link(f"{REPO}/pull/8", "#8")],
    [link(f"{REPO}/tree/v2.2.0", "v2.2.0"), "29/11", "<b>Área do restaurante</b>: o dono entra com e-mail e senha, "
     "vê quem reservou e quantas mesas, monta a planta do salão e marca mesas ocupadas com tempo de espera; o cliente "
     "escolhe a mesa na planta", "CM-033 a CM-035", link(f"{REPO}/pull/9", "#9")],
], [2.8, 1.2, 6.6, 2.6, 3.8]))
h.append(Paragraph(
    "Estado das versões 2.0.0 a 2.2.0: <b>em revisão</b> até o teste de aceitação com o usuário final "
    "(" + gh("docs/segunda/TESTE_DE_ACEITACAO.md", "TESTE_DE_ACEITACAO.md") + "). Depois dele passam a "
    "<i>Lançada</i>.", NOTA))

h.append(Paragraph("7. Controle de mudanças das versões 2.1.0 e 2.2.0", H1))
h.append(tabela([
    ["ID", "Tipo", "Mudança"],
    ["CM-026", "Back-end", "Serviço de reservas (Node): balanceador, 3 cópias, transação (409), token do Firebase (401)"],
    ["CM-027", "Funcionalidade + Back-end", "App reserva e cancela pelo servidor; sem servidor não reserva"],
    ["CM-028", "Back-end", "Lista de restaurantes com 3 tentativas e espera crescente"],
    ["CM-029", "Interface", "Textos de “Reservando…”, mesa ocupada e sem conexão"],
    ["CM-030", "Configuração (segurança)", "Regras do Firestore, chave do app e endereço do balanceador via BuildConfig"],
    ["CM-031", "Configuração", "Projeto único: documentos por disciplina, CI, .gitignore, versão 2.1.0"],
    ["CM-032", "Correção de bug", "Achado no teste no celular: “Minhas reservas” passa a espelhar o servidor (reserva antiga do aparelho não se mistura com outra de mesmo número)"],
    ["CM-033", "Interface (texto)", "<b>2.2.0</b> · Mensagem da mesa já reservada (409) corrigida, achada no teste "
                                    "de aceitação da 2.1.0"],
    ["CM-034", "Back-end", "<b>2.2.0</b> · Área do restaurante no servidor: login do dono (senha com hash), sessão no "
                           "banco compartilhado, planta do salão, tempo de espera, reserva por mesa da planta"],
    ["CM-035", "Funcionalidade + Interface", "<b>2.2.0</b> · No app: “Sou restaurante parceiro” → painel com "
                                             "reservas do dia e planta editável; cliente escolhe a mesa na planta"],
], [1.8, 4.2, 11.0]))
h.append(Paragraph(
    "Histórico completo em " + gh("docs/segunda/CONTROLE_DE_MUDANCAS.md", "CONTROLE_DE_MUDANCAS.md") + " e " +
    gh("docs/segunda/CONTROLE_DE_VERSOES.md", "CONTROLE_DE_VERSOES.md") + ".", NOTA))

h.append(Paragraph("8. Integração contínua", H1))
h.append(tabela([
    ["Job", "Parte do ecossistema", "O que a máquina faz", "Testes"],
    ["build", "App Android (quinta)", "Testes unitários, lint e APK de debug; guarda APK e relatórios", "44"],
    ["backend", "API do catálogo (segunda)", "Instala Python e roda pytest", "8"],
    ["reservas-sd", "Serviço de reservas (sexta)", "Instala Node 24 e roda npm test", "47"],
], [2.4, 4.2, 8.2, 2.2]))
h.append(Paragraph("Total: <b>99 testes automáticos</b> a cada push e Pull Request.", P))

h.append(Paragraph("9. Manual x automação", H1))
h.append(tabela([
    ["Passo", "Quem faz", "Tipo"],
    ["Pedir a mudança", "usuário, professor ou aluno", "Manual"],
    ["Decidir se entra e em qual versão (SemVer)", "aluno", "Manual (decisão)"],
    ["Criar a branch e alterar o código", "aluno", "Manual"],
    ["Testes, lint e build a cada push/PR", "GitHub Actions", "<b>Automação</b>"],
    ["Revisar o Pull Request (checklist)", "aluno / revisor", "Manual"],
    ["Teste de aceitação com o usuário final", "usuário final", "Manual"],
    ["Registrar nos documentos e criar a tag", "aluno", "Manual"],
    ["Publicar a API (Render) e gerar o APK de release", "Render + aluno", "Semiautomático"],
], [8.0, 4.5, 4.5]))

h.append(Paragraph("10. Links", H1))
h.append(tabela([
    ["O quê", "Link"],
    ["Repositório", link(REPO)],
    ["Pull Requests", link(f"{REPO}/pulls?q=is%3Apr") + " · versão 2.1.0: " + link(f"{REPO}/pull/6", "#6") +
     " · versão 2.2.0: " + link(f"{REPO}/pull/9", "#9")],
    ["Execuções do CI", link(f"{REPO}/actions")],
    ["Tags das versões", link(f"{REPO}/tags")],
    ["API publicada (Render)", link(f"{API}/restaurantes") + " · " + link(f"{API}/docs", "/docs")],
    ["Documentos da segunda", gh("docs/segunda/")],
    ["Relatórios das outras disciplinas", gh("docs/quinta/RELATORIO_QUINTA_PROGRAMACAO_MOVEL.pdf", "quinta") +
     " · " + gh("docs/sexta/RELATORIO_SEXTA_SISTEMAS_DISTRIBUIDOS.pdf", "sexta")],
], [5.5, 11.5]))
h.append(Spacer(1, 4))
h.append(Paragraph(
    "Observação: o repositório é privado. Para abrir os links do GitHub, o professor precisa ser adicionado como "
    "colaborador, ou o repositório precisa ser tornado público. A API do Render é pública.", NOTA))

gerar(os.path.join(RAIZ, "docs", "segunda", "RELATORIO_SEGUNDA_CONFIG_MANUTENCAO.pdf"),
      "Rota do Sabor — Relatório de Configuração e Manutenção de SW",
      "Rota do Sabor · Configuração e Manutenção de SW · Faculdade Nova Roma", h)
