# Relatório da quinta — Programação e Dispositivos Móveis (o app: criação, ideia e código)
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from base import *  # noqa: F401,F403

h = []
h.append(Paragraph("Rota do Sabor", T))
h.append(Paragraph("Relatório do projeto e do código · Programação e Dispositivos Móveis (quinta-feira)", ST))
h.append(identificacao("Programação e Dispositivos Móveis", "quinta-feira",
                       "O aplicativo Android inteiro: telas, navegação, login Google, sessão, SQLite, Firebase, "
                       "consumo de API e mapa"))

# 1 ---------------------------------------------------------------------------------------------
h.append(Paragraph("1. A ideia", H1))
h.append(Paragraph(
    "O <b>Rota do Sabor</b> é um guia gastronômico do Recife para Android. A pessoa encontra restaurantes reais da "
    "cidade separados por categoria (frutos do mar, nordestina, doceria…), vê fotos e detalhes, marca favoritos, "
    "<b>reserva mesa</b>, vê todos no <b>mapa</b> e abre a rota no Google Maps ou no Waze.", P))
h.append(Paragraph(
    "<b>Para quem:</b> moradores e visitantes do Recife que procuram onde comer, e donos de restaurantes que querem "
    "ser encontrados. <b>Visual:</b> paleta “Terra do Cariri” (terracota, oliva e dourado), inspirada no Nordeste, "
    "com tema escuro como principal e contraste de texto acima de 4,5:1 para quem enxerga pouco.", P))

# 2 ---------------------------------------------------------------------------------------------
h.append(Paragraph("2. Como o projeto foi pensado e criado", H1))
h.append(tabela([
    ["Quando", "Etapa", "O que foi feito"],
    ["1ª unidade (até 28/10)", "App base",
     "Telas de Login, Cadastro, Home, Busca, Detalhes, Reserva, Favoritos e Perfil, com navegação entre elas e "
     "estado compartilhado. Aprovado e guardado no Git com a marca <font face='Mono'>baseline-aprovado</font>."],
    ["22/10", "Road Map da N2 (quadro)",
     "Google Auth, controle de sessão, APIs em Android, persistência SQLite + Firebase e mapas, na arquitetura "
     "View → ViewModel → AuthRepository → Credential Manager → token → FirebaseAuth."],
    ["Novembro", "Versão 2.0 (26/11)",
     "Todos os itens do Road Map, sem mudar o visual aprovado. Testada num celular real (Samsung Galaxy A25) e "
     "apresentada em 26/11."],
    ["27/11", "Versão 2.1.0 — projeto único",
     "O app passa a ser o centro do projeto das 3 disciplinas: lê o catálogo publicado na disciplina de segunda e "
     "reserva pelo servidor distribuído da disciplina de sexta."],
    ["29/11", "Versão 2.2.0 — área do restaurante",
     "“Sou restaurante parceiro” no login abre o painel do restaurante (reservas do dia e planta do salão). "
     "O cliente passa a escolher a mesa tocando na planta."],
], [3.0, 3.6, 10.4]))
h.append(Paragraph("Decisões que guiaram o código", H2))
h += itens([
    "<b>Funciona sem internet:</b> a lista de restaurantes segue a ordem API → última resposta salva no SQLite → "
    "lista fixa no app. O app nunca abre vazio.",
    "<b>Arquitetura do quadro:</b> as telas não falam com banco nem com rede; quem faz isso são os ViewModels e os "
    "repositórios.",
    "<b>Dados sempre no aparelho e, com Google, também na nuvem:</b> cada mudança vai para o SQLite e, se a pessoa "
    "entrou com o Google, também para o Firestore.",
    "<b>Firebase opcional:</b> sem o arquivo <font face='Mono'>google-services.json</font> o app compila e o botão "
    "Google entra em modo demonstração. O arquivo e as chaves ficam fora do Git.",
    "<b>Código fácil de seguir:</b> todo arquivo começa com um comentário curto dizendo de onde vem e para onde vai "
    "(ex.: “← vem de DetailsScreen → AppState.reservas → Perfil”).",
])

# 3 ---------------------------------------------------------------------------------------------
h.append(Paragraph("3. Onde o app está no ecossistema", H1))
h.append(Paragraph(
    "O app (em destaque) é a peça que a pessoa usa. Ele se liga ao Firebase (login e nuvem), à API do catálogo da "
    "disciplina de segunda (publicada no Render) e ao serviço de reservas da disciplina de sexta (balanceador + 3 "
    "cópias). O GitHub da disciplina de segunda testa e compila tudo a cada mudança.", P))
h.append(ecossistema("quinta"))
h.append(legenda_ecossistema())

# 4 ---------------------------------------------------------------------------------------------
h.append(Paragraph("4. Arquitetura do app", H1))
h.append(codigo("""
 Telas (View, Jetpack Compose)  ── screens/*.kt
      │ eventos (toques)                ▲ estado (o que mostrar)
      ▼                                 │
 ViewModels ── AuthViewModel (login e sessão)   AppViewModel (dados das telas)
      │                                 │
      ▼                                 ▼
 AuthRepository                    AppState (perfil, favoritos, reservas)
  1) Credential Manager              │
  2) token de identidade Google      ├─ BancoLocal ............ SQLite no aparelho
  3) FirebaseAuth → uid, nome,       ├─ NuvemRepository ....... Firestore (só com Google)
     e-mail, foto                    ├─ RestauranteRepository . API do catálogo (segunda) → cache → lista fixa
                                     └─ ReservaRepository ..... serviço de reservas (sexta)
"""))
h.append(Paragraph(
    "<b>View</b> = arquivos de <font face='Mono'>screens/</font>. <b>ViewModel</b> = <font face='Mono'>AuthViewModel"
    "</font> e <font face='Mono'>AppViewModel</font>: sobrevivem a girar a tela. <b>Repository</b> = classes de "
    "<font face='Mono'>auth/</font> e <font face='Mono'>data/</font>: cada uma fala com uma fonte de dados.", P))

h.append(Paragraph("5. Tecnologias", H1))
h.append(tabela([
    ["Tecnologia", "Versão", "Para quê"],
    ["Kotlin + Jetpack Compose (Material 3)", "Kotlin 2.2.10", "Linguagem e telas declarativas"],
    ["Navigation Compose", "—", "Rotas entre telas e barra inferior"],
    ["Lifecycle ViewModel", "2.8.7", "Estado que sobrevive a girar a tela"],
    ["Credential Manager + Google ID", "1.5.0 / 1.1.1", "Escolha da conta Google e token de identidade"],
    ["Firebase (BOM)", "34.10.0", "FirebaseAuth (login) e Cloud Firestore (nuvem)"],
    ["SQLite (SQLiteOpenHelper) + SharedPreferences", "Android", "Dados no aparelho e sessão"],
    ["osmdroid", "6.1.20", "Mapa do OpenStreetMap, sem chave de API"],
    ["Android Gradle Plugin", "9.1.0", "Build, assinatura e BuildConfig"],
], [6.4, 3.0, 7.6]))

# 6 ---------------------------------------------------------------------------------------------

h.append(Paragraph("6. O código, pasta por pasta", H1))
h.append(Paragraph(
    f"Todo o código Kotlin fica em {gh(KT)}. Cada nome de arquivo abaixo é um link para ele no GitHub.", P))

grupos = [
    ("Entrada e tema", [
        ("MainActivity.kt", "Primeiro código executado: aplica o tema e abre a navegação."),
        ("ui/theme/Color.kt", "Paleta “Terra do Cariri” dos temas claro e escuro."),
        ("ui/theme/Theme.kt", "Aplica cores e textos no app todo; escolhe claro ou escuro pelo sistema."),
        ("ui/theme/Type.kt", "Tamanhos de texto."),
    ]),
    ("auth/ — login com Google (Road Map: Google Auth e sessão)", [
        ("auth/AuthRepository.kt", "Fala com o Credential Manager (escolha da conta), recebe o token de identidade e "
                                   "entra no FirebaseAuth. Devolve uid, nome, e-mail e foto."),
        ("auth/AuthViewModel.kt", "Estado da tela de login (carregando, erro) e controle da sessão: ao abrir o app, "
                                  "confere se ainda há alguém logado."),
    ]),
    ("data/ — dados (Road Map: APIs, SQLite, Firebase)", [
        ("data/SessaoRepository.kt", "Lembra quem está logado entre uma abertura e outra (SharedPreferences)."),
        ("data/BancoLocal.kt", "Banco SQLite <font face='Mono'>rotadosabor.db</font>: tabelas perfil, favoritos, "
                               "reservas e cache_api."),
        ("data/NuvemRepository.kt", "Firestore: <font face='Mono'>usuarios/{uid}</font> (perfil e favoritos) e "
                                    "<font face='Mono'>usuarios/{uid}/reservas/{id}</font>."),
        ("data/ArmazenamentoCombinado.kt", "Grava sempre no SQLite e, com login Google, também no Firestore."),
        ("data/Firebase.kt", "Utilidades: o Firebase está configurado? Espera tarefas sem travar a tela; "
                             "<font face='Mono'>tokenDoFirebase()</font> pega o token usado nas reservas."),
        ("data/RestauranteRepository.kt", "Busca <font face='Mono'>GET /restaurantes</font> na API do catálogo "
                                          "(Render), com 3 tentativas; sem resposta usa o cache e depois a lista fixa."),
        ("data/ReservasApi.kt", "Chamadas HTTP ao serviço de reservas (sexta), com token, chave do app e timeout."),
        ("data/ReservaRepository.kt", "Traduz a resposta do servidor para a tela: confirmada, mesa ocupada, "
                                      "inválida ou sem conexão."),
        ("data/Resiliencia.kt", "Tenta de novo quando a rede falha, com espera crescente."),
        ("data/SalaoApi.kt", "Planta do salão e painel do restaurante no serviço de reservas; guarda a sessão do "
                             "restaurante (SharedPreferences “sessao_dono”)."),
    ]),
    ("model/ — dados do domínio", [
        ("model/Restaurante.kt", "Restaurante e Categoria (texto, ícone e cor)."),
        ("model/DadosRestaurantes.kt", "Lista fixa de restaurantes reais do Recife com coordenadas (último recurso)."),
        ("model/Reserva.kt", "Reserva, opções de dia, horário e mesa."),
        ("model/Salao.kt", "Mesa da planta (posição, lugares, ocupada), reserva vista pelo restaurante e regras da "
                           "planta (resumo, lugar livre para mesa nova)."),
        ("model/Busca.kt", "Busca sem diferença de acento, maiúscula ou espaço."),
        ("model/Fotos.kt", "Acha capa e galeria de cada restaurante em res/drawable."),
    ]),
    ("state/ e viewmodel/ — estado das telas", [
        ("state/AppState.kt", "Quem está logado, perfil, favoritos e reservas. Toda mudança é gravada no "
                              "armazenamento."),
        ("state/Armazenamento.kt", "Contrato de onde salvar e a função <font face='Mono'>juntar()</font>, que une "
                                   "dados do aparelho e da nuvem sem perder nada."),
        ("viewmodel/AppViewModel.kt", "Dono dos dados das telas: cria SQLite, nuvem, API do catálogo e serviço de "
                                      "reservas; carrega a lista, reserva, cancela e sincroniza."),
        ("viewmodel/DonoViewModel.kt", "Painel do restaurante: login, reservas do dia, mover/criar/editar mesas, "
                                       "tempo de espera e salvar a planta."),
    ]),
    ("navigation/ — rotas", [
        ("navigation/AppNavigation.kt", "Mapa de todas as telas; decide a tela inicial pela sessão; faz o “Sair”."),
        ("navigation/BottomBar.kt", "Barra inferior: Home, Busca, Mapa, Favoritos e Perfil."),
    ]),
    ("screens/ — telas e componentes", [
        ("screens/LoginScreen.kt", "Login: e-mail (validado no aparelho), Google (real) e Facebook/Apple "
                                   "(demonstração)."),
        ("screens/RegisterScreen.kt", "Cadastro (valida os campos)."),
        ("screens/HomeScreen.kt", "Lista com filtro de categorias e aviso de onde veio a lista."),
        ("screens/SearchScreen.kt", "Busca por nome, categoria ou bairro."),
        ("screens/DetailsScreen.kt", "Detalhes, galeria, “Reservar mesa” e “Como chegar”."),
        ("screens/ReservationScreen.kt", "Escolha de dia, horário, mesa na planta do salão e pessoas; o servidor "
                                         "confirma ou recusa."),
        ("screens/PlantaDoSalao.kt", "Desenho da planta: o cliente toca numa mesa livre; o restaurante arrasta."),
        ("screens/DonoLoginScreen.kt", "Login do restaurante parceiro (e-mail e senha)."),
        ("screens/DonoScreen.kt", "Painel do restaurante: abas Reservas e Salão e mesas."),
        ("screens/FavoritesScreen.kt", "Restaurantes marcados com coração."),
        ("screens/MapaScreen.kt", "Mapa do Recife com um pino por restaurante; tocar abre os detalhes."),
        ("screens/ProfileScreen.kt", "Dados da pessoa, foto, minhas reservas (cancelar) e Sair."),
        ("screens/ComoChegar.kt", "Escolha entre Google Maps, Waze ou outro app de mapas."),
        ("screens/CartaoDeRestaurante.kt · FiltroDeCategorias.kt · FotoDePerfil.kt · LogoRotaDoSabor.kt · "
         "BotaoLoginSocial.kt", "Componentes reaproveitados pelas telas."),
    ]),
]
for titulo, arquivos in grupos:
    linhas = [["Arquivo", "O que compõe no projeto"]]
    for arq, desc in arquivos:
        nome = kt(arq) if " · " not in arq else gh(KT + "screens/", f"<font face='Mono'>{arq}</font>")
        linhas.append([nome, desc])
    h.append(KeepTogether([Paragraph(titulo, H2), tabela(linhas, [6.3, 10.7])]))

h.append(Paragraph("Fora do código Kotlin", H2))
h.append(tabela([
    ["Arquivo", "O que compõe no projeto"],
    [gh("app/build.gradle.kts"), "Versão do app (2.2.0 / código 7), dependências, Firebase opcional, assinatura de "
                                 "release e os campos <font face='Mono'>BuildConfig</font> do serviço de reservas."],
    [gh("app/src/main/AndroidManifest.xml"), "Permissão de internet e a tela de entrada."],
    [gh("app/src/main/res/"), "Logo, ícones do login, pino do mapa, fotos dos restaurantes e temas."],
    [gh("gradle/libs.versions.toml"), "Versões de todas as bibliotecas num lugar só."],
], [6.3, 10.7]))

# 7 ---------------------------------------------------------------------------------------------
h.append(Paragraph("7. Os fluxos principais", H1))
fluxos = [
    "<b>Abrir o app:</b> MainActivity → AppNavigation pergunta ao AuthViewModel se há sessão "
    "(SessaoRepository + FirebaseAuth). Com sessão abre na Home; sem sessão, no Login.",
    "<b>Entrar com o Google:</b> toque no “G” → AuthViewModel → AuthRepository → Credential Manager mostra as "
    "contas → token de identidade → FirebaseAuth → uid, nome, e-mail e foto → AppViewModel baixa os dados da nuvem "
    "e as reservas do servidor e junta com os do aparelho.",
    "<b>Carregar restaurantes:</b> AppViewModel → RestauranteRepository → API do Render (3 tentativas) → salva no "
    "cache SQLite. Sem resposta: cache; sem cache: lista fixa. A Home mostra de onde veio.",
    "<b>Reservar:</b> ReservationScreen → AppViewModel.reservar → ReservaRepository → serviço de reservas com o "
    "token. 201: grava no SQLite e no Firestore e mostra “Reserva confirmada”. 409: “horário já reservado”. "
    "Sem conexão: avisa e não reserva.",
    "<b>Área do restaurante:</b> Login → “Sou restaurante parceiro” → DonoLoginScreen → DonoViewModel → SalaoApi "
    "(POST /dono/login) → sessão salva → DonoScreen com as reservas do dia e a planta. Arrastar uma mesa muda só no "
    "aparelho até “Salvar planta”.",
    "<b>Sair:</b> encerra a sessão no Firebase e no Google, apaga os dados do aparelho e esvazia a pilha de telas. "
    "Com Google, tudo volta ao entrar de novo.",
]
for i, f in enumerate(fluxos, 1):
    h.append(Paragraph(f"{i}. {f}", P))

# 8 ---------------------------------------------------------------------------------------------
h.append(Paragraph("8. Onde os dados ficam", H1))
h.append(tabela([
    ["Lugar", "O que guarda", "Arquivo"],
    ["SQLite do aparelho (rotadosabor.db)", "perfil, favoritos, reservas, cache da API", kt("data/BancoLocal.kt")],
    ["SharedPreferences “sessao”", "quem está logado e como entrou", kt("data/SessaoRepository.kt")],
    ["SharedPreferences “sessao_dono”", "sessão do restaurante parceiro (token do servidor)",
     kt("data/SalaoApi.kt")],
    ["Cloud Firestore (Firebase)", "usuarios/{uid} e usuarios/{uid}/reservas — só a própria pessoa lê e grava "
                                   f"({gh('firebase/firestore.rules', 'regras')})", kt("data/NuvemRepository.kt")],
    ["API do catálogo (Render)", "lista oficial de restaurantes", kt("data/RestauranteRepository.kt")],
    ["Serviço de reservas (PC)", "reservas de todas as pessoas, sem mesa repetida", kt("data/ReservaRepository.kt")],
], [4.6, 7.2, 5.2]))

# 9 ---------------------------------------------------------------------------------------------
h.append(Paragraph("9. Testes", H1))
h.append(tabela([
    ["Arquivo de teste", "Testes", "O que confere"],
    [gh("app/src/test/java/br/edu/novaroma/rotadosabor/AppStateTest.kt", "AppStateTest.kt"), "8",
     "Regras do estado: favoritos, reservas, perfil, login e sair."],
    [gh("app/src/test/java/br/edu/novaroma/rotadosabor/BuscaTest.kt", "BuscaTest.kt"), "5",
     "Busca sem acento, maiúscula ou espaço."],
    [gh("app/src/test/java/br/edu/novaroma/rotadosabor/PersistenciaTest.kt", "PersistenciaTest.kt"), "10",
     "Dados sobrevivem a fechar o app, junção aparelho + nuvem, sair apaga o aparelho, JSON da API, mapa."],
    [gh("app/src/test/java/br/edu/novaroma/rotadosabor/SistemasDistribuidosTest.kt", "SistemasDistribuidosTest.kt"),
     "14", "Reserva pelo servidor: 201, 409, sem conexão, retry, idempotência, envio do token do Firebase e lista igual à do servidor."],
    [gh("app/src/test/java/br/edu/novaroma/rotadosabor/SalaoTest.kt", "SalaoTest.kt"), "7",
     "Planta do salão: mesas livres agora, quem reservou quantas mesas, nome e lugar da mesa nova, arrastar sem sair "
     "da planta."],
    ["<b>Total</b>", "<b>44</b>", "Todos passando; lint sem erros; o GitHub Actions roda tudo a cada mudança."],
], [6.0, 1.4, 9.6]))
h.append(Spacer(1, 6))
h.append(Paragraph(
    "<b>Teste no celular (27/11/2026, Galaxy A25, conta Google, versão 2.1.0):</b> lista vinda do servidor; filtro "
    "de categoria; busca sem acento (“cafe” acha “Café”); detalhes, galeria e “Como chegar”; favoritar; girar a tela "
    "na reserva sem perder a escolha; reserva confirmada (201); mesma mesa recusada (409); reserva com uma cópia do "
    "servidor desligada (failover); sem servidor, aviso na reserva e no cancelamento; cancelamento (204); aba Mapa "
    "com toque no pino abrindo o restaurante. Um defeito achado nesse teste foi corrigido (CM-032).", P))
h.append(lado_a_lado([imagem("reserva_201.jpg", 4.6), imagem("reserva_409.jpg", 4.6)], [7.5, 7.5]))
h.append(Paragraph("À esquerda, reserva confirmada. À direita, a mesma mesa recusada pelo servidor.", NOTA))
h.append(Spacer(1, 6))
h.append(Paragraph(
    "<b>Teste no celular da 2.2.0 (29/11/2026):</b> o cliente escolheu a mesa 5 na planta para 3 pessoas (201); "
    "o restaurante entrou, viu a reserva com o nome de quem reservou, arrastou e criou mesas, marcou a mesa 2 "
    "ocupada por 30 min, salvou a planta, cancelou a reserva e saiu. A sessão continuou depois de fechar o app. "
    "Nenhum travamento.", P))
h.append(lado_a_lado([imagem("planta_cliente.jpg", 4.6), imagem("planta_dono.jpg", 4.6)], [7.5, 7.5]))
h.append(Paragraph("À esquerda, o cliente escolhe a mesa. À direita, o painel do restaurante.", NOTA))

# 10 --------------------------------------------------------------------------------------------
h.append(Paragraph("10. Como rodar e demonstrar", H1))
h.append(codigo("""
./gradlew testDebugUnitTest assembleDebug     # 44 testes + APK em app/build/outputs/apk/debug/
cd backend-sd && npm run cluster              # liga o serviço de reservas (para reservar)
adb reverse tcp:3000 tcp:3000                 # celular no cabo USB alcança o PC
"""))
h += itens([
    "<b>Login Google</b> → Perfil com nome, e-mail e foto da conta.",
    "<b>Sessão</b> → fechar o app pelos recentes e abrir: entra direto na Home.",
    "<b>API + SQLite</b> → “Lista atualizada pelo servidor”; no modo avião, “mostrando a última lista salva”.",
    "<b>Mapa</b> → aba Mapa → tocar num pino → Detalhes → “Como chegar”.",
    f"<b>Nuvem</b> → favoritar/reservar e mostrar em {link(FB + '/firestore', 'Firebase → Firestore')}.",
    "<b>Restaurante</b> → Login → “Sou restaurante parceiro” → conta de teste em " + gh("docs/RESTAURANTE_TESTE.md") +
    " → reservas do dia e planta do salão.",
])

h.append(Paragraph("11. Limitações", H1))
h += itens([
    "Facebook e Apple seguem em demonstração (o Road Map pediu só o Google).",
    "O login por e-mail é validado no aparelho (não usa o Firebase).",
    "Reservar exige o serviço de reservas ligado no PC; sem ele o app avisa e não reserva.",
    "O Render gratuito “dorme”: a primeira resposta pode levar cerca de 1 minuto (o app mostra a lista salva).",
    "A posição do Café Tão no mapa é aproximada.",
])

h.append(Paragraph("12. Links", H1))
h.append(tabela([
    ["O quê", "Link"],
    ["Repositório", link(REPO)],
    ["Código do app", gh("app/")],
    ["Documento da N2 (quinta)", gh("docs/quinta/N2_PROGRAMACAO_DISPOSITIVOS_MOVEIS.md")],
    ["API do catálogo usada pelo app", link(f"{API}/restaurantes")],
    ["Firebase: usuários e Firestore", link(f"{FB}/authentication/users", "Authentication") + " · " +
     link(f"{FB}/firestore", "Firestore") + " (acesso restrito ao aluno)"],
    ["Relatórios das outras disciplinas", gh("docs/segunda/RELATORIO_SEGUNDA_CONFIG_MANUTENCAO.pdf", "segunda") +
     " · " + gh("docs/sexta/RELATORIO_SEXTA_SISTEMAS_DISTRIBUIDOS.pdf", "sexta")],
], [5.5, 11.5]))

gerar(os.path.join(RAIZ, "docs", "quinta", "RELATORIO_QUINTA_PROGRAMACAO_MOVEL.pdf"),
      "Rota do Sabor — Relatório de Programação e Dispositivos Móveis",
      "Rota do Sabor · Programação e Dispositivos Móveis · Faculdade Nova Roma", h)
