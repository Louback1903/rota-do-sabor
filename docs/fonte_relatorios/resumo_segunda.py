# Resumo formal da segunda — Configuração e Manutenção de Software
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from formal import *  # noqa: F401,F403

DISCIPLINA = "Configuração e Manutenção de Software"
h = cabecalho(DISCIPLINA, "ROTA DO SABOR: VERSIONAMENTO, INTEGRAÇÃO CONTÍNUA E IMPLANTAÇÃO",
              "Relatório técnico do Projeto N2")

h.append(Paragraph("1 INTRODUÇÃO", H1))
h.append(Paragraph(
    "O presente relatório descreve as práticas de configuração e manutenção de software aplicadas ao projeto "
    "<b>Rota do Sabor</b>, aplicativo Android de guia gastronômico do Recife adotado como trabalho integrador da N2 "
    "de três disciplinas. Nesta disciplina, o foco recai sobre o ciclo de vida do software: o controle de versões "
    "no Git, a verificação automatizada, a implantação (deploy) dos serviços e o registro formal das versões e das "
    "mudanças.", P))

h.append(Paragraph("2 REQUISITOS SOLICITADOS E ATENDIMENTO", H1))
h.append(Paragraph(
    "Conforme apresentado em sala (19/10 e 26/10/2026), a N2 compõe-se de duas partes de 5,0 pontos — versionamento "
    "com Git e implantação —, acompanhadas dos documentos de controle de versões e de controle de mudanças. O "
    "Quadro 1 relaciona cada requisito ao que foi realizado.", P))
h += quadro(1, "Requisitos da disciplina e solução implementada", [
    ["Requisito", "Solução implementada", "Evidência"],
    ["Parte 1 (5,0): versionamento com Git do projeto mobile",
     "Repositório único no GitHub com o aplicativo, os dois servidores e a documentação. Cada alteração é feita em "
     "ramo próprio, incorporada por Pull Request (nove até o momento) e marcada com tag de versão (v1.0.0 a v2.2.0).",
     link(f"{REPO}/pulls?q=is%3Apr", "Pull Requests") + "<br/>" + link(f"{REPO}/tags", "Tags")],
    ["Parte 2 (5,0): implantação (deploy)",
     "API do catálogo (FastAPI e PostgreSQL) publicada na plataforma Render, consumida pelo aplicativo; APK de "
     "distribuição assinado com chave mantida fora do repositório.",
     link(f"{API}/restaurantes", "API publicada") + "<br/>" + gh("docs/segunda/DEPLOY.md", "DEPLOY.md")],
    ["Documento de controle de versões",
     "Registro de cada versão no padrão de versionamento semântico, com data, autor, conteúdo, tipo e situação.",
     gh("docs/segunda/CONTROLE_DE_VERSOES.md", "CONTROLE_DE_VERSOES.md")],
    ["Documento de controle de mudanças",
     "Trinta e cinco mudanças identificadas (CM-001 a CM-035), classificadas nos tipos solicitados — interface, "
     "back-end, correção de defeito e adição de funcionalidade — com arquivos afetados, versão e situação.",
     gh("docs/segunda/CONTROLE_DE_MUDANCAS.md", "CONTROLE_DE_MUDANCAS.md")],
    ["Atividades manuais e automatizadas",
     "Automação: verificação e compilação a cada envio pelo GitHub Actions. Atividades manuais: decisão sobre a "
     "mudança, revisão do Pull Request e teste de aceitação com o usuário final.",
     gh(".github/workflows/ci.yml", "ci.yml") + "<br/>" + gh("docs/segunda/TESTE_DE_ACEITACAO.md",
                                                            "TESTE_DE_ACEITACAO.md")],
], [4.2, 8.6, 4.2])

h.append(Paragraph("3 PROCESSO DE MUDANÇA ADOTADO", H1))
h.append(Paragraph(
    "Toda alteração percorre o mesmo fluxo, combinando etapas manuais e automatizadas, conforme a Figura 1.", P))
h += figura(1, "Fluxo de uma mudança, do pedido à versão publicada", """
 1  Pedido de mudança ............................................ manual
 2  Registro no controle de mudanças (identificador, tipo, versão) . manual
 3  Criação de ramo (feature/, fix/, docs/) e commits citando o CM .. manual
 4  Abertura de Pull Request com lista de verificação .............. manual
 5  Testes, análise estática e compilação no GitHub Actions ........ AUTOMÁTICA
 6  Revisão e teste de aceitação com o usuário final ............... manual
 7  Incorporação ao ramo principal (merge) e criação da tag ........ manual
 8  Publicação da API pelo Render e geração do APK assinado ........ semiautomática
""")
h += quadro(2, "Versões publicadas", [
    ["Versão", "Data", "Conteúdo", "Mudanças"],
    ["1.0.0", "28/10/2026", "Base aprovada, versionamento semântico, documentos, CI e assinatura", "CM-001 a CM-009"],
    ["1.1.0 / 1.1.1", "23–25/11/2026", "API publicada no Render e correção de navegação", "CM-010 a CM-013"],
    ["2.0.0 / 2.0.1", "26/11/2026", "Autenticação Google, sessão, SQLite, Firestore, mapa e busca", "CM-014 a CM-025"],
    ["2.1.0", "27/11/2026", "Integração das três disciplinas (serviço de reservas e segurança)", "CM-026 a CM-032"],
    ["2.2.0", "29/11/2026", "Área do restaurante e reserva pela planta do salão", "CM-033 a CM-035"],
], [2.4, 2.6, 8.8, 3.2])

h.append(Paragraph("4 ARQUITETURA E COMPONENTES", H1))
h.append(Paragraph(
    "A Figura 2 apresenta o ecossistema do projeto, com destaque para os componentes sob responsabilidade desta "
    "disciplina; o Quadro 3 descreve cada um deles e sua ligação com os demais.", P))
h += figura(2, "Ecossistema do projeto (em destaque, a parte desta disciplina)", ecossistema("segunda"))
h += quadro(3, "Componentes de configuração, implantação e manutenção", [
    ["Componente", "Função", "Relaciona-se com"],
    [gh("backend/app/main.py"), "API REST do catálogo: rotas <font face='Mono'>/restaurantes</font>, "
     "<font face='Mono'>/saude</font> e documentação em <font face='Mono'>/docs</font>.", "aplicativo e Render"],
    [gh("backend/app/database.py"), "Banco SQLite em testes e PostgreSQL em produção (variável DATABASE_URL).",
     "API do catálogo"],
    [gh("render.yaml"), "Especificação da implantação: serviço, banco de dados e verificação de saúde.",
     "GitHub e Render"],
    [gh(".github/workflows/ci.yml"), "Integração contínua com três tarefas (aplicativo, catálogo e reservas), "
     "totalizando 99 testes.", "cada envio e Pull Request"],
    [gh(".github/pull_request_template.md"), "Lista de verificação manual de cada Pull Request.", "revisão"],
    [gh("app/build.gradle.kts"), "Número de versão (2.2.0, código 7) e assinatura do APK de distribuição.",
     "Gradle"],
    [gh(".gitignore"), "Exclusão de senhas, chaves e arquivos de configuração sensíveis do repositório.", "Git"],
], [5.0, 8.6, 3.4])

h.append(Paragraph("5 VALIDAÇÃO", H1))
h.append(Paragraph(
    "Cada envio ao repositório dispara 99 testes automatizados (44 do aplicativo, 8 da API do catálogo e 47 do "
    "serviço de reservas), além da análise estática e da compilação do APK. Todos os Pull Requests foram "
    "incorporados somente após a aprovação dessas verificações. O roteiro de teste de aceitação foi executado em "
    "aparelho Samsung Galaxy A25, com 22 itens aprovados e nenhum defeito em aberto; a aprovação final cabe ao "
    "usuário final, conforme o processo descrito.", P))

h.append(Paragraph("6 CONSIDERAÇÕES FINAIS", H1))
h.append(Paragraph(
    "O projeto atende às duas partes da N2 e aos documentos exigidos. O uso de ramos, Pull Requests, integração "
    "contínua e versionamento semântico tornou rastreável cada alteração, desde o pedido até a versão publicada, e "
    "permitiu integrar com segurança o trabalho das três disciplinas em um único repositório.", P))

h += referencias([
    "CHACON, S.; STRAUB, B. <i>Pro Git</i>. 2. ed. Apress, 2014. Disponível em: https://git-scm.com/book/pt-br/v2. "
    "Acesso em: 30 nov. 2026.",
    "GITHUB. <i>GitHub Actions documentation</i>. Disponível em: https://docs.github.com/actions. "
    "Acesso em: 30 nov. 2026.",
    "PRESTON-WERNER, T. <i>Versionamento Semântico 2.0.0</i>. Disponível em: https://semver.org/lang/pt-BR/. "
    "Acesso em: 30 nov. 2026.",
    "RENDER. <i>Render documentation</i>. Disponível em: https://render.com/docs. Acesso em: 30 nov. 2026.",
])

gerar_formal(os.path.join(RAIZ, "docs", "segunda", "RESUMO_SEGUNDA_CONFIG_MANUTENCAO.pdf"),
             "Rota do Sabor — Relatório técnico de Configuração e Manutenção de Software", DISCIPLINA, h)
