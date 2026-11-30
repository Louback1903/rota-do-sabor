# Resumo prático da quinta — Programação e Dispositivos Móveis (2 a 3 páginas)
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from base import *  # noqa: F401,F403

h = []
h.append(Paragraph("Rota do Sabor — Resumo prático", T))
h.append(Paragraph("Programação e Dispositivos Móveis (quinta-feira) · N2", ST))
h.append(identificacao("Programação e Dispositivos Móveis", "quinta-feira",
                       "O aplicativo Android: telas, login Google, sessão, APIs, SQLite, Firebase e mapa"))

h.append(Paragraph("1. O projeto em poucas palavras", H1))
h.append(Paragraph(
    "O <b>Rota do Sabor</b> é um guia gastronômico do Recife para Android. A pessoa encontra restaurantes reais por "
    "categoria, vê fotos e detalhes, favorita, <b>reserva mesa escolhendo na planta do salão</b>, vê tudo no "
    "<b>mapa</b> e abre a rota no Google Maps ou no Waze. O mesmo projeto serve às 3 disciplinas da N2: a quinta "
    "constrói o app; a segunda versiona, testa e publica; a sexta deixa as reservas distribuídas.", P))

h.append(Paragraph("2. O que o professor pediu e o que foi feito", H1))
h.append(tabela([
    ["Road Map da N2 (quadro de 22/10)", "Como ficou no app", "Arquivos principais"],
    ["<b>1. Google Auth</b>", "Botão “G” abre a escolha de conta (Credential Manager), recebe o token de identidade e "
     "entra no FirebaseAuth. O Perfil mostra nome, e-mail e foto da conta.",
     kt("auth/AuthRepository.kt") + " · " + kt("auth/AuthViewModel.kt")],
    ["<b>2. Controle de sessão</b>", "Quem entrou fica lembrado: fechar e abrir o app vai direto para a Home. "
     "“Sair” encerra a sessão no Firebase e no Google e limpa a pilha de telas.",
     kt("data/SessaoRepository.kt") + " · " + kt("navigation/AppNavigation.kt")],
    ["<b>3. APIs em Android</b>", "Lista de restaurantes vem da API REST publicada no Render (3 tentativas). "
     "Reservas vão para o serviço de reservas (balanceador). JSON lido e enviado pelo app.",
     kt("data/RestauranteRepository.kt") + " · " + kt("data/ReservasApi.kt")],
    ["<b>4a. Persistência local (SQLite)</b>", "Banco <font face='Mono'>rotadosabor.db</font> com perfil, favoritos, "
     "reservas e cache da API. Sem internet, o app mostra a última lista salva.", kt("data/BancoLocal.kt")],
    ["<b>4b. Persistência na nuvem (Firebase)</b>", "Com login Google, perfil, favoritos e reservas também vão para o "
     "Cloud Firestore e voltam ao entrar em outro aparelho.",
     kt("data/NuvemRepository.kt") + " · " + kt("data/ArmazenamentoCombinado.kt")],
    ["<b>5. Mapas</b>", "Aba Mapa (OpenStreetMap/osmdroid) com um pino por restaurante; tocar no pino abre os "
     "detalhes; “Como chegar” abre Google Maps ou Waze.", kt("screens/MapaScreen.kt") + " · " + kt("screens/ComoChegar.kt")],
    ["<b>Arquitetura do quadro</b>", "View → ViewModel → AuthRepository → Credential Manager → token → FirebaseAuth. "
     "As telas não falam direto com banco nem rede.", kt("viewmodel/AppViewModel.kt")],
    ["<b>SHA-1 / SHA-256</b>", "Tiradas com <font face='Mono'>./gradlew signingReport</font> e cadastradas no Firebase "
     "(debug e release) para o login Google funcionar.", gh("app/build.gradle.kts")],
], [3.6, 8.4, 5.0]))

h.append(Paragraph("3. Passo a passo de como o projeto foi construído", H1))
h += itens([
    "<b>1ª unidade (até 28/10):</b> telas de Login, Cadastro, Home, Busca, Detalhes, Reserva, Favoritos e Perfil, com "
    "navegação e estado compartilhado. Aprovado e guardado como base (<font face='Mono'>baseline-aprovado</font>).",
    "<b>Versão 2.0 (26/11):</b> todos os itens do Road Map (Google Auth, sessão, API, SQLite, Firestore e mapa), sem "
    "mudar o visual aprovado. Testada num Samsung Galaxy A25.",
    "<b>Versão 2.1.0 (27/11):</b> o app vira o centro do projeto das 3 disciplinas: lê o catálogo publicado (segunda) "
    "e reserva pelo servidor distribuído (sexta).",
    "<b>Versão 2.2.0 (29/11):</b> área do restaurante (“Sou restaurante parceiro”: reservas do dia e planta do salão "
    "editável) e o cliente escolhe a mesa tocando na planta.",
])

h.append(Paragraph("4. O que cada parte do código faz e como se liga", H1))
h.append(codigo("""
 TELA (screens/)            ViewModel (viewmodel/)        REPOSITÓRIOS (auth/ e data/)        ONDE OS DADOS FICAM
 ─────────────────          ──────────────────────        ────────────────────────────        ───────────────────
 LoginScreen ─────────────► AuthViewModel ──────────────► AuthRepository ─────────────────► Google + FirebaseAuth
 Home/Busca/Detalhes ─────► AppViewModel ───────────────► RestauranteRepository ──────────► API do Render → cache SQLite
 Favoritos/Perfil ────────► AppViewModel → AppState ────► ArmazenamentoCombinado ─────────► SQLite + Firestore
 ReservationScreen ───────► AppViewModel ───────────────► ReservaRepository + SalaoApi ───► serviço de reservas (PC)
 MapaScreen ──────────────► AppViewModel (lista) ───────► osmdroid ───────────────────────► mapa do OpenStreetMap
 DonoLogin/DonoScreen ────► DonoViewModel ──────────────► SalaoApi ───────────────────────► serviço de reservas (PC)
"""))
h.append(tabela([
    ["Pasta", "O que faz", "Liga com"],
    [gh(KT + "screens/", "screens/"), "As telas em Jetpack Compose. Só mostram o estado e avisam os toques.",
     "ViewModels"],
    [gh(KT + "viewmodel/", "viewmodel/"), "AppViewModel (dados das telas), AuthViewModel (login/sessão) e "
     "DonoViewModel (painel do restaurante). Sobrevivem a girar a tela.", "telas ↔ repositórios"],
    [gh(KT + "auth/", "auth/"), "Login com Google: Credential Manager → token → FirebaseAuth.", "Firebase"],
    [gh(KT + "data/", "data/"), "Um repositório por fonte de dados: SQLite, Firestore, API do catálogo, serviço de "
     "reservas, sessão. Também o “tentar de novo” (Resiliencia.kt).", "bancos e servidores"],
    [gh(KT + "state/", "state/"), "AppState: quem está logado, perfil, favoritos e reservas; toda mudança é gravada.",
     "AppViewModel, data/"],
    [gh(KT + "model/", "model/"), "Restaurante, Reserva, Mesa, busca sem acento e fotos.", "todo o app"],
    [gh(KT + "navigation/", "navigation/"), "Mapa das telas, barra inferior e tela inicial pela sessão.",
     "telas, AuthViewModel"],
], [3.2, 10.0, 3.8]))

h.append(Paragraph("5. Fluxos principais (o que acontece por trás)", H1))
h += itens([
    "<b>Abrir o app:</b> AppNavigation pergunta ao AuthViewModel se há sessão. Com sessão abre na Home; sem, no Login.",
    "<b>Entrar com Google:</b> “G” → Credential Manager → token → FirebaseAuth → uid, nome, e-mail e foto → os dados "
    "da nuvem e as reservas do servidor são juntados com os do aparelho.",
    "<b>Ver restaurantes:</b> API do Render → salva no SQLite. Sem internet: última lista salva; sem nada: lista fixa.",
    "<b>Reservar:</b> escolhe dia, horário e a mesa na planta → o servidor confirma (201) ou recusa a mesa já "
    "reservada (409) → a reserva vai para o SQLite e o Firestore.",
    "<b>Restaurante:</b> “Sou restaurante parceiro” → e-mail e senha → painel com quem reservou e a planta do salão.",
])

h.append(Paragraph("6. Testes e demonstração", H1))
h.append(Paragraph(
    "<b>44 testes automáticos do app</b> (estado, busca, persistência, reservas pelo servidor e planta do salão), "
    "lint sem erros e o GitHub Actions rodando tudo a cada mudança. Testado no Galaxy A25 (Android 16) em 27/11 e "
    "29/11, sem travamentos.", P))
h += itens([
    "<b>Google + sessão:</b> entrar com Google → Perfil com nome e foto → fechar e abrir: entra direto.",
    "<b>API + SQLite:</b> Home mostra “Lista atualizada pelo servidor”; no modo avião, “última lista salva”.",
    "<b>Firebase:</b> favoritar e mostrar o dado em " + link(FB + "/firestore", "Firebase → Firestore") + ".",
    "<b>Mapa:</b> aba Mapa → tocar num pino → Detalhes → “Como chegar”.",
])
h.append(Paragraph(
    "Relatório completo: " + gh("docs/quinta/RELATORIO_QUINTA_PROGRAMACAO_MOVEL.pdf", "RELATORIO_QUINTA") +
    " · Código: " + link(REPO), NOTA))

gerar(os.path.join(RAIZ, "docs", "quinta", "RESUMO_QUINTA_PROGRAMACAO_MOVEL.pdf"),
      "Rota do Sabor — Resumo de Programação e Dispositivos Móveis",
      "Thiago Louback · Rota do Sabor · Programação e Dispositivos Móveis · Faculdade Nova Roma", h)
