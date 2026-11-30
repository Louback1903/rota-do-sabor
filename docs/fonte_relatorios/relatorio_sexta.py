# Relatório da sexta — Sistemas Distribuídos (o que agrega, código, ligações e hospedagem)
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from base import *  # noqa: F401,F403

SD = "backend-sd/"
h = []
h.append(Paragraph("Rota do Sabor", T))
h.append(Paragraph("Relatório do que foi agregado · Sistemas Distribuídos (sexta-feira)", ST))
h.append(identificacao("Sistemas Distribuídos", "sexta-feira",
                       "O serviço de reservas distribuído (balanceador + 3 cópias da API + banco único) e a segurança "
                       "do Firebase de ponta a ponta"))

h.append(Paragraph("1. O pedido e o que foi feito", H1))
h.append(Paragraph(
    "O professor pediu <b>2 conceitos de Sistemas Distribuídos no projeto mobile</b> e deu como exemplos "
    "<i>Chaves e Segurança do Firebase</i> e <i>Balanceamento de Carga</i>. Os dois foram feitos e ligados ao app, "
    "com mais 2 conceitos de reforço. Na versão 2.2.0, a área do restaurante usa os mesmos conceitos.", P))
h.append(tabela([
    ["Conceito", "Como aparece no projeto", "Prova"],
    ["<b>1. Chaves e Segurança do Firebase</b>",
     "O app manda o token do login Google em cada reserva; o servidor confere a assinatura com as chaves públicas do "
     "Google, o projeto e a validade. A reserva fica no nome do uid verdadeiro. Também: regras do Firestore mais "
     "fortes, SHA-1/SHA-256 do app e chave do app (X-API-Key).", "token falso ou vencido → <b>401</b>"],
    ["<b>2. Balanceamento de Carga</b>",
     "Um balanceador na porta 3000 reparte os pedidos entre 3 cópias da API (rodízio), tira da fila a cópia que cai "
     "(verificação de saúde) e repete o pedido em outra (failover).", "log mostra api-1, api-2, api-3 atendendo"],
    ["Reforço: concorrência", "Reserva dentro de uma transação no banco único: duas pessoas na mesma mesa, só uma "
                              "consegue.", "mesa repetida → <b>409</b>"],
    ["Reforço: tolerância a falhas", "Timeout, nova tentativa com espera crescente, chave de idempotência (repetir "
                                     "não duplica) e limite de pedidos.", "cópia derrubada, app segue; excesso → <b>429</b>"],
    ["Reforço (2.2.0): estado compartilhado", "O login do restaurante cria uma sessão guardada no banco único. "
     "Qualquer cópia reconhece a sessão, então o balanceador pode mandar cada pedido para uma cópia diferente. "
     "A reserva pela planta usa a mesma transação: cada mesa só tem 1 reserva por dia e horário.",
     "login na api-1, painel na api-2 (<b>200</b>)"],
], [3.8, 9.6, 3.6]))

h.append(Paragraph("2. Onde esta parte está no ecossistema", H1))
h.append(ecossistema("sexta"))
h.append(legenda_ecossistema())
h.append(Paragraph(
    "O serviço de reservas (em destaque) recebe as reservas do app e consulta as chaves públicas do Google para "
    "conferir o token. Ele não substitui a API do catálogo da segunda: o catálogo continua no Render e as reservas "
    "passam a ser distribuídas.", NOTA))

h.append(Paragraph("3. Como o serviço funciona e onde está hospedado", H1))
h.append(codigo("""
 Celular (app)                              PC do aluno  —  backend-sd/  (npm run cluster)
 ─────────────                              ───────────────────────────────────────────────
 POST /reservas                       ┌──► api-1  :3001 ┐
 Authorization: Bearer <token>  ──►  Balanceador :3000 ──► api-2  :3002 ├──► banco SQLite único
 X-API-Key: <chave do app>            └──► api-3  :3003 ┘    (transação: 409 se a mesa já foi)
 Idempotency-Key: <id>               rodízio · saúde a cada 2 s · failover · 300 pedidos/min
                                                  │
                                                  └──► chaves públicas do Google (confere o token)
"""))
h += itens([
    "<b>Hospedagem:</b> roda no PC do aluno, com Node.js (sem biblioteca extra além do Express). As cópias escutam só "
    "em 127.0.0.1: de fora do PC só se chega pelo balanceador.",
    "<b>Como o celular alcança o PC:</b> pelo cabo USB com <font face='Mono'>adb reverse tcp:3000 tcp:3000</font> "
    "(padrão), ou pelo Wi-Fi com <font face='Mono'>servidorUrl=http://IP-DO-PC:3000</font> no "
    "<font face='Mono'>gradle.properties</font>.",
    "<b>Fora do Git:</b> o banco (<font face='Mono'>backend-sd/data/</font>) e a chave do app "
    "(<font face='Mono'>backend-sd/.chave</font>, criada pelo próprio servidor e lida pelo Gradle na compilação).",
    "<b>Testado pelo GitHub Actions:</b> job <font face='Mono'>reservas-sd</font> em " +
    gh(".github/workflows/ci.yml", "ci.yml") + ".",
])

h.append(Paragraph("4. O código do servidor", H1))
h.append(tabela([
    ["Arquivo", "O que agrega", "Liga com"],
    [gh(SD + "src/cluster.js", "cluster.js"), "Sobe o conjunto: balanceador + 3 cópias. Comandos da demonstração: "
     "<font face='Mono'>derrubar 2</font>, <font face='Mono'>subir 2</font>, <font face='Mono'>status</font>.",
     "balanceador.js, server.js"],
    [gh(SD + "src/balanceador.js", "balanceador.js"), "<b>Balanceamento de carga</b>: rodízio entre cópias saudáveis, "
     "verificação de saúde, failover e limite de pedidos por minuto (429).", "cópias api-1/2/3"],
    [gh(SD + "src/server.js", "server.js"), "Inicia uma cópia da API (porta via PORT).", "app.js, chave.js"],
    [gh(SD + "src/app.js", "app.js"), "API REST: rotas, chave do app, conferência do token, <b>transação</b> da "
     "reserva (409) e idempotência.", "firebaseToken.js, banco único"],
    [gh(SD + "src/firebaseToken.js", "firebaseToken.js"), "<b>Segurança do Firebase</b>: confere o JWT do login "
     "Google (assinatura RS256 com a chave pública do Google, projeto <font face='Mono'>rota-do-sabor-f38e4</font>, "
     "validade e uid). Feito à mão com o módulo crypto do Node para ficar visível.", "chaves públicas do Google"],
    [gh(SD + "src/salao.js", "salao.js"), "<b>2.2.0</b> · Área do restaurante: login do dono (senha com hash "
     "scrypt), sessão no banco compartilhado (12 h), planta do salão, tempo de espera e cadastro de restaurantes "
     "selecionados (<font face='Mono'>npm run conta-restaurante</font>).", "app.js, banco único"],
    [gh(SD + "src/chave.js", "chave.js"), "Cria ou lê a chave do app (X-API-Key).", "app/build.gradle.kts"],
    [gh(SD + "src/restaurantes.json", "restaurantes.json"), "Lista de restaurantes para validar as reservas.", "app.js"],
    [gh(SD + "test/", "test/"), "47 testes: API (14), balanceador (9), token do Firebase (13), várias cópias ao "
     "mesmo tempo (2) e área do restaurante (9).", "CI"],
], [3.4, 10.0, 3.6]))

h.append(Paragraph("Rotas (todas passam pelo balanceador; menos /saude, todas exigem a chave do app)", H2))
h.append(tabela([
    ["Rota", "O que faz", "Respostas"],
    ["GET /saude", "A cópia está no ar? (usada pelo balanceador)", "200"],
    ["GET /restaurantes · GET /restaurantes/:id", "Restaurantes aceitos nas reservas", "200 · 404"],
    ["GET /reservas?usuario=", "Reservas da pessoa (o app sincroniza ao entrar)", "200 · 401"],
    ["POST /reservas", "Cria a reserva dentro de uma transação", "201 criada · 200 repetida (idempotência) · 400 · "
                                                                 "401 · 403 · <b>409 mesa ocupada</b>"],
    ["DELETE /reservas/:id", "Cancela e libera a mesa (só o dono)", "204 · 403 · 404"],
    ["GET /restaurantes/:id/mesas", "<b>2.2.0</b> · Planta do salão com as mesas já reservadas no dia/horário",
     "200 · 404"],
    ["POST /dono/login · POST /dono/sair", "<b>2.2.0</b> · Entrada e saída do restaurante (sessão no banco)",
     "200 · 401 · 204"],
    ["GET /dono/painel · PUT /dono/mesas · PATCH /dono/mesas/:id · DELETE /dono/reservas/:id",
     "<b>2.2.0</b> · Reservas do dia, salvar a planta, tempo de espera e cancelar (exige o cabeçalho "
     "<font face='Mono'>X-Dono-Token</font>)", "200 · 204 · 400 · 401 · 403"],
], [5.0, 6.4, 5.6]))

h.append(Paragraph("5. O código no app (onde o serviço se liga ao celular)", H1))
h.append(tabela([
    ["Arquivo", "O que agrega"],
    [kt("data/ReservasApi.kt"), "Cliente HTTP do serviço de reservas: endereço do balanceador, cabeçalhos "
     "<font face='Mono'>Authorization</font>, <font face='Mono'>X-API-Key</font> e <font face='Mono'>Idempotency-Key"
     "</font>, timeout de 3 s; erro de rede, 5xx e 429 viram “falha de rede”."],
    [kt("data/Resiliencia.kt"), "Nova tentativa com espera crescente (400 ms, 800 ms…); não repete 409."],
    [kt("data/ReservaRepository.kt"), "Junta cliente, retry e idempotência; traduz a resposta para a tela."],
    [kt("data/Firebase.kt"), "<font face='Mono'>tokenDoFirebase()</font>: pega o token do login Google atual."],
    [kt("viewmodel/AppViewModel.kt"), "<font face='Mono'>reservar</font>, <font face='Mono'>cancelarReserva</font> e "
     "<font face='Mono'>sincronizarReservas</font>."],
    [kt("screens/ReservationScreen.kt") + " · " + kt("screens/ProfileScreen.kt"),
     "“Reservando…”, mensagem de mesa ocupada (409), sem conexão e aviso no cancelamento."],
    [kt("data/RestauranteRepository.kt"), "Tolerância a falhas também no catálogo: 3 tentativas antes do cache."],
    [gh("app/build.gradle.kts"), "<font face='Mono'>BuildConfig.SERVIDOR_URL</font> e <font face='Mono'>"
     "BuildConfig.API_KEY</font> (lida de backend-sd/.chave): a chave não aparece no código-fonte."],
    [gh("app/src/debug/AndroidManifest.xml"), "HTTP sem criptografia liberado só no build de debug, para o "
     "servidor local."],
    [gh("app/src/test/java/br/edu/novaroma/rotadosabor/SistemasDistribuidosTest.kt", "SistemasDistribuidosTest.kt"),
     "14 testes: retry, 201, 409, sem conexão, idempotência, envio do token e lista igual à do servidor."],
    [kt("data/SalaoApi.kt") + " · " + kt("viewmodel/DonoViewModel.kt"), "<b>2.2.0</b> · Planta do salão e painel do "
     "restaurante pelo mesmo balanceador; sessão vencida (401) volta ao login."],
    [kt("screens/PlantaDoSalao.kt") + " · " + kt("screens/DonoScreen.kt"), "<b>2.2.0</b> · Desenho da planta "
     "(cliente toca, dono arrasta) e painel com as abas Reservas e Salão e mesas."],
], [6.2, 10.8]))

h.append(Paragraph("6. Conceito 1 em detalhe — Chaves e Segurança do Firebase", H1))
passos = [
    "A pessoa entra com o Google no app (Credential Manager → FirebaseAuth). O Firebase entrega um <b>ID token</b> "
    "(JWT) assinado pela chave privada do Google.",
    "Em cada reserva o app envia <font face='Mono'>Authorization: Bearer &lt;token&gt;</font>.",
    "O servidor baixa as <b>chaves públicas</b> do Google, confere a assinatura RS256, o projeto (aud/iss), a "
    "validade (exp/iat) e pega o uid (sub). Token falso ou vencido → 401.",
    "A reserva é gravada no nome desse uid: ninguém consegue reservar ou cancelar no nome de outra pessoa (403).",
]
for i, p in enumerate(passos, 1):
    h.append(Paragraph(f"{i}. {p}", P))
h.append(tabela([
    ["Outra camada de segurança", "Onde"],
    ["Regras do Firestore: só a própria pessoa lê e grava <font face='Mono'>usuarios/{uid}</font>, e os campos são "
     "conferidos (ex.: reserva de 1 a 12 pessoas, só campos conhecidos)", gh("firebase/firestore.rules")],
    ["SHA-1 e SHA-256 do certificado do app cadastrados no Firebase: o Google só aceita login vindo do app assinado",
     link(f"{FB}/settings/general", "Configurações do projeto")],
    ["Chave de API do Firebase restrita ao pacote + SHA-1 do app (passo a passo no console)",
     gh("docs/sexta/PASSO_A_PASSO_FIREBASE_SEXTA.md")],
    ["Chave do app (X-API-Key) comparada em tempo constante; fora do Git", gh(SD + "src/chave.js")],
], [11.0, 6.0]))
h.append(Paragraph(
    "As regras foram publicadas no console em 28/11/2026 e testadas no celular: favorito e reserva gravados no "
    "Firestore sem erro de permissão. Restringir a chave de API é opcional e está no passo a passo.", NOTA))

h.append(Paragraph("7. Conceito 2 em detalhe — Balanceamento de Carga", H1))
h += itens([
    "<b>Rodízio (round-robin):</b> cada pedido vai para a próxima cópia saudável.",
    "<b>Verificação de saúde:</b> a cada 2 s o balanceador chama <font face='Mono'>/saude</font> de cada cópia; a "
    "que não responde sai da fila e volta sozinha quando responde.",
    "<b>Failover:</b> se a cópia escolhida falha no meio do pedido, o balanceador tenta outra na hora; o app nem "
    "percebe.",
    "<b>Transparência de replicação:</b> as 3 cópias usam o mesmo banco; para o app existe um servidor só.",
    "<b>Demonstração:</b> no terminal do cluster, <font face='Mono'>derrubar 2</font> desliga a api-2 e as reservas "
    "continuam pelas outras.",
])

h.append(Paragraph("8. Evidências", H1))
h.append(Paragraph(
    "Teste com o app unificado no celular (Galaxy A25, conta Google, 27/11/2026). Trecho do log do cluster:", P))
h.append(codigo("""
[balanceador] POST /reservas -> api-3 (201)        reserva confirmada
[api-1] POST /reservas -> 409                      mesma mesa de novo: recusada
[balanceador] POST /reservas -> api-1 (409)
[balanceador] DELETE /reservas/1?usuario=... -> api-2 (204)    cancelamento
api-2 derrubada.                                   comando "derrubar 2"
[balanceador] api-2 caiu (saiu da fila)
[balanceador] POST /reservas -> api-3 (201)        reserva continua funcionando (failover)
"""))
h.append(Paragraph("Cada pedido caiu numa cópia diferente (api-3, api-1, api-2): o rodízio funcionando. Com a api-2 desligada, o balanceador a tirou da fila e a reserva foi atendida pela api-3.", NOTA))
h.append(lado_a_lado([imagem("reserva_201.jpg", 4.4), imagem("reserva_409.jpg", 4.4)], [7.5, 7.5]))
h.append(Paragraph(
    "Mais evidências (lista do servidor, cancelamento com a api-2 caída, login Google) em " +
    gh("docs/sexta/evidencias/") + ".", NOTA))
h.append(Paragraph("Versão 2.2.0 — área do restaurante (Galaxy A25, 29/11/2026)", H2))
h.append(codigo("""
[balanceador] POST /dono/login -> api-1 (200)              restaurante entra
[balanceador] GET /dono/painel?data=2026-11-29 -> api-2 (200)  outra cópia reconhece a sessão
[balanceador] PATCH /dono/mesas/2 -> api-1 (200)           mesa 2 ocupada, ~30 min
[balanceador] PUT /dono/mesas -> api-2 (200)               planta salva
[balanceador] GET /restaurantes/bargaco/mesas?... -> api-3 (200)   cliente vê a planta
"""))
h.append(lado_a_lado([imagem("planta_cliente.jpg", 4.4), imagem("planta_dono.jpg", 4.4)], [7.5, 7.5]))
h.append(Paragraph(
    "À esquerda, o cliente escolhe a mesa na planta. À direita, o restaurante vê a planta com a mesa 2 ocupada "
    "(~30 min). Conta de teste do restaurante: " + gh("docs/RESTAURANTE_TESTE.md") + ".", NOTA))

h.append(Paragraph("9. Como rodar e demonstrar", H1))
h.append(codigo("""
cd backend-sd
npm ci            # instala o Express
npm test          # 47 testes
npm run cluster   # balanceador :3000 + api-1, api-2, api-3
adb reverse tcp:3000 tcp:3000     # em outro terminal, com o celular no cabo USB
"""))

h.append(Paragraph("10. Links", H1))
h.append(tabela([
    ["O quê", "Link"],
    ["Código do serviço de reservas", gh("backend-sd/")],
    ["Conceitos de SD (resumo)", gh("docs/sexta/CONCEITOS_SD.md")],
    ["Relatório de implementação (versão da sexta)", gh("docs/sexta/RELATORIO_IMPLEMENTACAO.md")],
    ["Passo a passo do Firebase", gh("docs/sexta/PASSO_A_PASSO_FIREBASE_SEXTA.md")],
    ["Restaurante de teste (2.2.0)", gh("docs/RESTAURANTE_TESTE.md")],
    ["Regras do Firestore", gh("firebase/firestore.rules")],
    ["Como o Google manda conferir o token", link("https://firebase.google.com/docs/auth/admin/verify-id-tokens")],
    ["Relatórios das outras disciplinas", gh("docs/quinta/RELATORIO_QUINTA_PROGRAMACAO_MOVEL.pdf", "quinta") +
     " · " + gh("docs/segunda/RELATORIO_SEGUNDA_CONFIG_MANUTENCAO.pdf", "segunda")],
], [6.0, 11.0]))
h.append(Spacer(1, 4))
h.append(Paragraph(
    "Observação: o repositório é privado. Para abrir os links do GitHub, o professor precisa ser adicionado como "
    "colaborador, ou o repositório precisa ser tornado público.", NOTA))

gerar(os.path.join(RAIZ, "docs", "sexta", "RELATORIO_SEXTA_SISTEMAS_DISTRIBUIDOS.pdf"),
      "Rota do Sabor — Relatório de Sistemas Distribuídos",
      "Rota do Sabor · Sistemas Distribuídos · Faculdade Nova Roma", h)
