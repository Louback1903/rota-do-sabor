# Resumo formal da sexta — Sistemas Distribuídos
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from formal import *  # noqa: F401,F403

SD = "backend-sd/"
DISCIPLINA = "Sistemas Distribuídos"
h = cabecalho(DISCIPLINA, "ROTA DO SABOR: SERVIÇO DISTRIBUÍDO DE RESERVAS COM BALANCEAMENTO DE CARGA E "
                          "SEGURANÇA FIREBASE", "Relatório técnico do Projeto N2")

h.append(Paragraph("1 INTRODUÇÃO", H1))
h.append(Paragraph(
    "O presente relatório descreve a aplicação de conceitos de Sistemas Distribuídos ao projeto <b>Rota do "
    "Sabor</b>, aplicativo Android de guia gastronômico do Recife adotado como trabalho integrador da N2 de três "
    "disciplinas. A funcionalidade de reserva de mesas passou a ser atendida por um serviço distribuído, composto por "
    "um balanceador de carga e três réplicas da API, que compartilham um banco de dados único e verificam a "
    "autenticação Google de cada usuário.", P))

h.append(Paragraph("2 REQUISITOS SOLICITADOS E ATENDIMENTO", H1))
h.append(Paragraph(
    "Foi solicitado um projeto real que implementasse <b>ao menos dois conceitos de Sistemas Distribuídos no projeto "
    "mobile</b>, tendo sido citados como exemplos <i>Chaves e Segurança do Firebase</i> e <i>Balanceamento de "
    "Carga</i>. Ambos foram implementados e complementados por três conceitos de reforço, conforme o Quadro 1.", P))
h += quadro(1, "Conceitos implementados e forma de comprovação", [
    ["Conceito", "Implementação", "Comprovação"],
    ["<b>Chaves e Segurança do Firebase</b> (solicitado)",
     "O aplicativo envia o token de identidade do Google em cada reserva; o servidor verifica a assinatura com as "
     "chaves públicas do Google, o projeto e a validade. Complementam: regras do Firestore, impressões SHA-1/SHA-256 "
     "e chave de acesso do aplicativo.", "token inválido: HTTP 401"],
    ["<b>Balanceamento de Carga</b> (solicitado)",
     "Balanceador na porta 3000 distribui as requisições entre três réplicas por rodízio, verifica a saúde de cada "
     "uma a cada dois segundos e redireciona em caso de falha.", "registros alternando réplicas"],
    ["Controle de concorrência", "Reserva gravada em transação no banco único: a mesma mesa, dia e horário aceita "
     "apenas uma reserva.", "conflito: HTTP 409"],
    ["Tolerância a falhas", "Tempo limite, novas tentativas com espera crescente, idempotência e limite de "
     "requisições.", "réplica desligada sem interrupção"],
    ["Estado compartilhado", "Sessão da área do restaurante armazenada no banco único, reconhecida por qualquer "
     "réplica.", "login e painel em réplicas distintas"],
], [3.8, 9.4, 3.8])

h.append(Paragraph("3 FUNCIONAMENTO", H1))
h.append(Paragraph(
    "A Figura 1 apresenta a arquitetura do serviço; em seguida, descreve-se o percurso de uma reserva.", P))
h += figura(1, "Arquitetura do serviço distribuído de reservas", """
 Aplicativo (celular)                    Computador servidor — backend-sd/

 POST /reservas                                     ┌──► réplica api-1 :3001 ──┐
 + token do Google  ──► Balanceador :3000 ──────────┼──► réplica api-2 :3002 ──┼──► banco de dados único
 + chave do aplicativo  rodízio · saúde · failover  └──► réplica api-3 :3003 ──┘    (transação)
 + chave de idempotência                                           │
                                                                   └──► chaves públicas do Google
""")
h += topicos([
    "O usuário autentica-se com o Google e o Firebase emite um token de identidade (JWT) assinado.",
    "Ao confirmar a mesa, o aplicativo envia a requisição ao balanceador, com o token e a chave do aplicativo.",
    "O balanceador seleciona a próxima réplica disponível; se ela não responder, a requisição é repetida em outra.",
    "A réplica valida o token com as chaves públicas do Google; tokens falsos ou expirados são recusados (HTTP 401).",
    "A reserva é registrada em transação no banco único; havendo conflito de mesa, a resposta é HTTP 409.",
    "O aplicativo informa a confirmação (HTTP 201) ou o conflito; sem servidor disponível, a reserva não é realizada.",
])

h.append(Paragraph("4 COMPONENTES E SUAS LIGAÇÕES", H1))
h += quadro(2, "Componentes do serviço e do aplicativo", [
    ["Componente", "Função", "Relaciona-se com"],
    [gh(SD + "src/cluster.js", "cluster.js"), "Inicializa o balanceador e as três réplicas; aceita comandos de "
     "demonstração (derrubar, subir, status).", "balanceador e réplicas"],
    [gh(SD + "src/balanceador.js", "balanceador.js"), "Balanceamento por rodízio, verificação de saúde, redirecionamento "
     "em falha e limite de requisições.", "réplicas api-1, 2 e 3"],
    [gh(SD + "src/app.js", "app.js"), "API REST de reservas: chave do aplicativo, validação do token, transação e "
     "idempotência.", "validação de token e banco"],
    [gh(SD + "src/firebaseToken.js", "firebaseToken.js"), "Validação do JWT do Google: assinatura RS256, projeto, "
     "validade e identificador do usuário.", "chaves públicas do Google"],
    [gh(SD + "src/salao.js", "salao.js"), "Área do restaurante: sessão compartilhada, planta do salão e tempo de espera.",
     "API e banco"],
    [gh("firebase/firestore.rules"), "Regras do Firestore: cada usuário acessa apenas os próprios dados.", "Firebase"],
    [kt("data/ReservasApi.kt") + "<br/>" + kt("data/ReservaRepository.kt"), "Cliente no aplicativo: envia token, chave "
     "e idempotência e interpreta as respostas 201, 409 e falha de rede.", "balanceador"],
    [kt("data/Resiliencia.kt"), "Novas tentativas com espera crescente, sem repetir conflitos.", "ReservaRepository"],
], [5.2, 8.4, 3.4])

h.append(Paragraph("5 VALIDAÇÃO", H1))
h.append(Paragraph(
    "O serviço dispõe de <b>47 testes automatizados</b> (API, balanceador, validação de token, execução simultânea "
    "de réplicas e área do restaurante) e o aplicativo, de 14 testes dedicados às reservas, executados a cada "
    "alteração pelo GitHub Actions. Em teste com aparelho Samsung Galaxy A25 (27 e 29/11/2026), observaram-se o "
    "atendimento alternado pelas réplicas, a recusa de mesa repetida (409), a continuidade do serviço com uma réplica "
    "desligada e o reconhecimento da mesma sessão por réplicas diferentes.", P))

h.append(Paragraph("6 CONSIDERAÇÕES FINAIS", H1))
h.append(Paragraph(
    "Os dois conceitos solicitados foram implementados e integrados ao aplicativo mobile, acompanhados de controle "
    "de concorrência, tolerância a falhas e estado compartilhado entre réplicas. Como limitação, o serviço é "
    "executado em computador local, acessado pelo aparelho via cabo USB ou rede Wi-Fi; a publicação em nuvem "
    "constitui evolução natural do trabalho.", P))

h += referencias([
    "TANENBAUM, A. S.; VAN STEEN, M. <i>Sistemas distribuídos: princípios e paradigmas</i>. 2. ed. São Paulo: "
    "Pearson Prentice Hall, 2007.",
    "FIREBASE. <i>Verify ID Tokens</i>. Disponível em: https://firebase.google.com/docs/auth/admin/verify-id-tokens. "
    "Acesso em: 30 nov. 2026.",
    "FIREBASE. <i>Cloud Firestore Security Rules</i>. Disponível em: "
    "https://firebase.google.com/docs/firestore/security/get-started. Acesso em: 30 nov. 2026.",
])

gerar_formal(os.path.join(RAIZ, "docs", "sexta", "RESUMO_SEXTA_SISTEMAS_DISTRIBUIDOS.pdf"),
             "Rota do Sabor — Relatório técnico de Sistemas Distribuídos", DISCIPLINA, h)
