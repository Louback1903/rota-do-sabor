# Resumo prático da segunda — Configuração e Manutenção de SW (2 a 3 páginas)
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from base import *  # noqa: F401,F403

h = []
h.append(Paragraph("Rota do Sabor — Resumo prático", T))
h.append(Paragraph("Configuração e Manutenção de Software (segunda-feira) · N2", ST))
h.append(identificacao("Configuração e Manutenção de Software", "segunda-feira",
                       "Versionamento no Git/GitHub, integração contínua, deploy da API no Render, APK assinado e os "
                       "documentos de controle de versões e de mudanças"))

h.append(Paragraph("1. O projeto em poucas palavras", H1))
h.append(Paragraph(
    "O <b>Rota do Sabor</b> é um app Android de restaurantes do Recife (lista, favoritos, mapa e reserva de mesa). "
    "É o projeto único da N2 de 3 disciplinas. Nesta disciplina, o trabalho é <b>cuidar do ciclo de vida</b> do "
    "projeto: guardar cada versão no Git, testar automaticamente, publicar (deploy) e registrar o que mudou.", P))

h.append(Paragraph("2. O que o professor pediu e o que foi feito", H1))
h.append(tabela([
    ["Pedido (quadros de 19/10 e 26/10)", "Como ficou no projeto", "Onde ver"],
    ["<b>Parte 1 (5,0): Git — versionamento</b> do projeto mobile",
     "Repositório único com app + 2 servidores + documentos. Cada mudança numa branch, entra por <b>Pull Request</b> "
     "(#1 a #9) e cada versão ganha uma <b>tag</b> (v1.0.0 até v2.2.0).",
     link(f"{REPO}/pulls?q=is%3Apr", "Pull Requests") + " · " + link(f"{REPO}/tags", "tags")],
    ["<b>Parte 2 (5,0): Deploy</b>",
     "API do catálogo (FastAPI + PostgreSQL) publicada no <b>Render</b>; o app lê dela a lista de restaurantes. APK "
     "de release assinado com chave guardada fora do Git.",
     link(f"{API}/restaurantes", "API no ar") + " · " + gh("docs/segunda/DEPLOY.md", "DEPLOY.md")],
    ["<b>Documento de controle de versões</b> (versão + alterações)",
     "Cada versão SemVer com data, autor, o que entrou, tipo e estado; formato Keep a Changelog.",
     gh("docs/segunda/CONTROLE_DE_VERSOES.md", "CONTROLE_DE_VERSOES.md") + " · " + gh("CHANGELOG.md")],
    ["<b>Documento de controle de mudanças</b> (Interface, Back-end, Correção de bugs, Adição de funcionalidades)",
     "35 mudanças com ID (CM-001 a CM-035), tipo, descrição, arquivos, versão e estado; mais as mudanças planejadas.",
     gh("docs/segunda/CONTROLE_DE_MUDANCAS.md", "CONTROLE_DE_MUDANCAS.md")],
    ["<b>Manual x automação</b>",
     "Automação: o GitHub Actions testa e compila tudo a cada envio. Manual: decidir a mudança, revisar o Pull "
     "Request e o <b>teste de aceitação</b> com o usuário final.",
     gh(".github/workflows/ci.yml", "ci.yml") + " · " + gh("docs/segunda/TESTE_DE_ACEITACAO.md",
                                                            "TESTE_DE_ACEITACAO.md")],
], [4.6, 8.2, 4.2]))

h.append(Paragraph("3. Passo a passo do processo (como cada mudança entra)", H1))
h.append(codigo("""
 1. Pedido de mudança ──► 2. Registro no controle de mudanças (CM-0XX, tipo, versão alvo)
                                   │
 3. Branch (feature/, fix/, docs/) ◄┘──► 4. Commit em português citando o CM
                                   │
 5. Pull Request com checklist ────┴──► 6. GitHub Actions: testa e compila (AUTOMÁTICO)
                                   │
 7. Revisão + teste de aceitação (MANUAL) ──► 8. Merge na main ──► 9. Tag da versão (vX.Y.Z)
                                   │
 10. Deploy: Render publica a API da main · APK de release assinado no PC
"""))
h.append(tabela([
    ["Versão", "Data", "O que entrou", "Mudanças"],
    ["v1.0.0", "28/10", "Base aprovada + SemVer, documentos, CI e assinatura de release", "CM-001 a CM-009"],
    ["v1.1.0 / v1.1.1", "23–25/11", "API no Render e app ligado a ela; correção da aba Home", "CM-010 a CM-013"],
    ["v2.0.0 / v2.0.1", "26/11", "Login Google, sessão, SQLite, Firestore, mapa; busca sem acento", "CM-014 a CM-025"],
    ["v2.1.0", "27/11", "Projeto único das 3 disciplinas (serviço de reservas, segurança)", "CM-026 a CM-032"],
    ["v2.2.0", "29/11", "Área do restaurante e reserva pela planta do salão", "CM-033 a CM-035"],
], [2.6, 1.8, 9.4, 3.2]))

h.append(Paragraph("4. O que cada parte faz e como se liga", H1))
h.append(ecossistema("segunda"))
h.append(legenda_ecossistema())
h.append(tabela([
    ["Parte", "O que faz", "Liga com"],
    [gh("backend/app/main.py"), "API REST do catálogo: <font face='Mono'>GET /restaurantes</font>, "
     "<font face='Mono'>/saude</font> e documentação em <font face='Mono'>/docs</font>.", "app (lista) e Render"],
    [gh("backend/app/database.py"), "SQLite no PC/testes e PostgreSQL no Render (variável DATABASE_URL).", "main.py"],
    [gh("render.yaml"), "Receita do deploy: cria a API e o banco no Render, com verificação de saúde.",
     "GitHub → Render"],
    [gh(".github/workflows/ci.yml"), "CI com 3 jobs: app Android, API do catálogo e serviço de reservas "
     "(<b>99 testes</b>).", "cada push e Pull Request"],
    [gh(".github/pull_request_template.md"), "Checklist manual de todo Pull Request (CM, testes, documentos).",
     "revisão"],
    [gh("app/build.gradle.kts"), "Número da versão (2.2.0 / código 7) e assinatura do APK lendo "
     "<font face='Mono'>keystore.properties</font> (fora do Git).", "Gradle"],
    [gh(".gitignore"), "Mantém senhas, chaves, <font face='Mono'>.jks</font> e "
     "<font face='Mono'>google-services.json</font> fora do Git.", "Git"],
    [kt("data/RestauranteRepository.kt"), "Lado do app: chama a API do Render com 3 tentativas e guarda no SQLite.",
     "API do catálogo"],
], [5.0, 8.6, 3.4]))

h.append(Paragraph("5. Como demonstrar", H1))
h += itens([
    "<b>Git:</b> mostrar os " + link(f"{REPO}/pulls?q=is%3Apr", "Pull Requests") + " fechados, as " +
    link(f"{REPO}/tags", "tags") + " e um commit citando o CM.",
    "<b>Automação:</b> " + link(f"{REPO}/actions", "Actions") + " com os 3 jobs verdes (build, backend, reservas-sd).",
    "<b>Deploy:</b> abrir " + link(f"{API}/restaurantes", "/restaurantes") + " e " + link(f"{API}/docs", "/docs") +
    " no navegador; no app, a Home mostra “Lista atualizada pelo servidor”.",
    "<b>Documentos:</b> controle de versões, controle de mudanças e o teste de aceitação.",
])
h.append(Paragraph(
    "Relatório completo: " + gh("docs/segunda/RELATORIO_SEGUNDA_CONFIG_MANUTENCAO.pdf", "RELATORIO_SEGUNDA") +
    " · Código: " + link(REPO), NOTA))

gerar(os.path.join(RAIZ, "docs", "segunda", "RESUMO_SEGUNDA_CONFIG_MANUTENCAO.pdf"),
      "Rota do Sabor — Resumo de Configuração e Manutenção de Software",
      "Thiago Louback · Rota do Sabor · Configuração e Manutenção de Software · Faculdade Nova Roma", h)
