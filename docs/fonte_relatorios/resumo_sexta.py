# Resumo prático da sexta — Sistemas Distribuídos (2 a 3 páginas)
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from base import *  # noqa: F401,F403

SD = "backend-sd/"
h = []
h.append(Paragraph("Rota do Sabor — Resumo prático", T))
h.append(Paragraph("Sistemas Distribuídos (sexta-feira) · N2", ST))
h.append(identificacao("Sistemas Distribuídos", "sexta-feira",
                       "O serviço de reservas distribuído (balanceador + 3 cópias) e a segurança com o Firebase, "
                       "ligados ao app mobile"))

h.append(Paragraph("1. O projeto em poucas palavras", H1))
h.append(Paragraph(
    "O <b>Rota do Sabor</b> é um app Android de restaurantes do Recife. O professor pediu um <b>projeto real com pelo "
    "menos 2 conceitos de Sistemas Distribuídos no projeto mobile</b>, com os exemplos <i>Chaves e Segurança do "
    "Firebase</i> e <i>Balanceamento de Carga</i>. As <b>reservas de mesa</b> do app passaram a ir para um serviço "
    "distribuído: um balanceador reparte os pedidos entre 3 cópias da API, que dividem um banco único e conferem o "
    "login Google de cada pessoa.", P))

h.append(Paragraph("2. O que o professor pediu e o que foi feito", H1))
h.append(tabela([
    ["Conceito", "Como aparece no projeto", "Prova"],
    ["<b>1. Chaves e Segurança do Firebase</b> (pedido)",
     "O app envia o token do login Google em cada reserva; o servidor confere a assinatura com as chaves públicas do "
     "Google, o projeto e a validade. Regras do Firestore publicadas; SHA-1/SHA-256; chave do app (X-API-Key).",
     "token falso → <b>401</b>"],
    ["<b>2. Balanceamento de Carga</b> (pedido)",
     "Balanceador na porta 3000 reparte os pedidos entre api-1, api-2 e api-3 (rodízio), confere a saúde a cada 2 s "
     "e tira da fila a cópia que cai (failover).", "log mostra as 3 cópias"],
    ["3. Controle de concorrência (reforço)", "Reserva dentro de uma transação no banco único: a mesma mesa, dia e "
     "horário só aceita uma pessoa.", "mesa repetida → <b>409</b>"],
    ["4. Tolerância a falhas (reforço)", "Timeout, nova tentativa com espera crescente, idempotência (repetir não "
     "duplica) e limite de pedidos.", "cópia derrubada, app segue"],
    ["5. Estado compartilhado (2.2.0)", "Login do restaurante guardado no banco único: qualquer cópia reconhece a "
     "sessão.", "login na api-1, painel na api-2"],
], [3.8, 9.6, 3.6]))

h.append(Paragraph("3. Como funciona (passo a passo de uma reserva)", H1))
h.append(codigo("""
 Celular (app)          PC do aluno — backend-sd/ (npm run cluster)
 POST /reservas
                                             ┌──► api-1 :3001 ──┐
 + token do Google  ──► Balanceador :3000 ───┼──► api-2 :3002 ──┼──► banco SQLite único
 + X-API-Key            rodízio · saúde      └──► api-3 :3003 ──┘    (transação: 409 se a mesa já foi)
 + Idempotency-Key      failover
"""))
h += itens([
    "<b>1.</b> A pessoa entra com o Google; o Firebase entrega um <b>token</b> (JWT) assinado pelo Google.",
    "<b>2.</b> Ao confirmar a mesa, o app envia o pedido ao <b>balanceador</b> com o token e a chave do app.",
    "<b>3.</b> O balanceador escolhe a próxima cópia saudável (rodízio). Se ela não responde, tenta outra.",
    "<b>4.</b> A cópia confere o token com as <b>chaves públicas do Google</b> (falso ou vencido → 401).",
    "<b>5.</b> A reserva é gravada numa <b>transação</b> no banco único: se a mesa já foi, responde 409.",
    "<b>6.</b> O app mostra “Reserva confirmada” (201) ou “mesa já reservada” (409). Sem servidor, avisa e não "
    "reserva.",
])

h.append(Paragraph("4. O que cada parte do código faz e como se liga", H1))
h.append(tabela([
    ["Parte", "O que faz", "Liga com"],
    [gh(SD + "src/cluster.js", "cluster.js"), "Sobe o balanceador + 3 cópias; comandos <font face='Mono'>derrubar 2"
     "</font>, <font face='Mono'>subir 2</font>, <font face='Mono'>status</font>.", "balanceador, server"],
    [gh(SD + "src/balanceador.js", "balanceador.js"), "<b>Balanceamento</b>: rodízio, saúde, failover e limite de "
     "pedidos (429).", "api-1/2/3"],
    [gh(SD + "src/app.js", "app.js"), "API REST das reservas: chave do app, token, <b>transação</b> (409) e "
     "idempotência.", "firebaseToken, banco"],
    [gh(SD + "src/firebaseToken.js", "firebaseToken.js"), "<b>Segurança</b>: confere o JWT do Google (RS256, projeto, "
     "validade, uid).", "chaves do Google"],
    [gh(SD + "src/salao.js", "salao.js"), "2.2.0: área do restaurante, sessão no banco compartilhado e planta do salão.",
     "app.js, banco"],
    [gh("firebase/firestore.rules"), "Regras do Firestore: cada pessoa só lê e grava os próprios dados.",
     "Firebase"],
    [kt("data/ReservasApi.kt") + " · " + kt("data/ReservaRepository.kt"), "Lado do app: envia token, chave e "
     "idempotência; traduz 201/409/sem conexão para a tela.", "balanceador"],
    [kt("data/Resiliencia.kt"), "Nova tentativa com espera crescente (não repete 409).", "ReservaRepository"],
    [kt("data/Firebase.kt"), "<font face='Mono'>tokenDoFirebase()</font>: pega o token do login atual.",
     "FirebaseAuth"],
], [5.6, 8.0, 3.4]))
h.append(Paragraph(
    "<b>47 testes automáticos</b> do servidor (API, balanceador, token, várias cópias ao mesmo tempo, área do "
    "restaurante) e 14 do app para as reservas, rodando no GitHub Actions a cada mudança.", P))

h.append(Paragraph("5. Como demonstrar", H1))
h.append(codigo("""
cd backend-sd
npm run cluster                  # balanceador :3000 + api-1, api-2, api-3
adb reverse tcp:3000 tcp:3000    # em outro terminal, celular no cabo USB
"""))
h += itens([
    "<b>Balanceamento:</b> fazer 2 ou 3 ações no app e mostrar no terminal cópias diferentes atendendo.",
    "<b>Failover:</b> digitar <font face='Mono'>derrubar 2</font> e reservar: continua funcionando; depois "
    "<font face='Mono'>subir 2</font>.",
    "<b>Concorrência:</b> reservar a mesma mesa, dia e horário de novo → aviso de mesa já reservada (409).",
    "<b>Segurança:</b> mostrar a reserva no nome do uid do Google e as regras em " +
    link(FB + "/firestore/rules", "Firebase → Regras") + ".",
])
h.append(Paragraph(
    "Relatório completo: " + gh("docs/sexta/RELATORIO_SEXTA_SISTEMAS_DISTRIBUIDOS.pdf", "RELATORIO_SEXTA") +
    " · Código: " + link(REPO), NOTA))

gerar(os.path.join(RAIZ, "docs", "sexta", "RESUMO_SEXTA_SISTEMAS_DISTRIBUIDOS.pdf"),
      "Rota do Sabor — Resumo de Sistemas Distribuídos",
      "Thiago Louback · Rota do Sabor · Sistemas Distribuídos · Faculdade Nova Roma", h)
