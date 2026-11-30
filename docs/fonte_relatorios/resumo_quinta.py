# Resumo formal da quinta — Programação e Dispositivos Móveis
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from formal import *  # noqa: F401,F403

DISCIPLINA = "Programação e Dispositivos Móveis"
h = cabecalho(DISCIPLINA, "ROTA DO SABOR: APLICATIVO ANDROID DE GUIA GASTRONÔMICO DO RECIFE",
              "Relatório técnico do Projeto N2")

h.append(Paragraph("1 INTRODUÇÃO", H1))
h.append(Paragraph(
    "O presente relatório descreve o aplicativo <b>Rota do Sabor</b>, um guia gastronômico do Recife desenvolvido "
    "para a plataforma Android. O aplicativo permite consultar restaurantes por categoria, visualizar fotos e "
    "detalhes, registrar favoritos, localizar os estabelecimentos em mapa, traçar rotas e reservar mesas escolhendo "
    "o lugar na planta do salão. O mesmo projeto foi adotado como trabalho integrador da N2 de três disciplinas; "
    "nesta disciplina, foi desenvolvido o aplicativo propriamente dito, conforme o roteiro da 2ª unidade.", P))

h.append(Paragraph("2 REQUISITOS SOLICITADOS E ATENDIMENTO", H1))
h.append(Paragraph(
    "O roteiro apresentado em sala (22/10/2026) definiu cinco itens para a 2ª unidade. O Quadro 1 relaciona cada "
    "requisito à solução implementada e aos arquivos correspondentes.", P))
h += quadro(1, "Requisitos da disciplina e solução implementada", [
    ["Requisito", "Solução implementada", "Arquivos principais"],
    ["Autenticação com Google", "Seleção de conta pelo Credential Manager, obtenção do token de identidade e acesso "
     "ao FirebaseAuth, que fornece identificador, nome, e-mail e foto do usuário.",
     kt("auth/AuthRepository.kt") + "<br/>" + kt("auth/AuthViewModel.kt")],
    ["Controle de sessão", "Sessão persistida no aparelho; ao reabrir, o aplicativo segue direto para a tela "
     "inicial. A saída encerra a sessão no Firebase e no Google e limpa a pilha de telas.",
     kt("data/SessaoRepository.kt") + "<br/>" + kt("navigation/AppNavigation.kt")],
    ["Consumo de APIs", "Lista de restaurantes obtida de API REST publicada no Render, com novas tentativas; "
     "reservas enviadas ao serviço de reservas em formato JSON.",
     kt("data/RestauranteRepository.kt") + "<br/>" + kt("data/ReservasApi.kt")],
    ["Persistência local (SQLite)", "Banco <font face='Mono'>rotadosabor.db</font> com perfil, favoritos, reservas "
     "e cópia da última lista recebida, o que permite o uso sem conexão.", kt("data/BancoLocal.kt")],
    ["Persistência em nuvem (Firebase)", "Com autenticação Google, perfil, favoritos e reservas são gravados também "
     "no Cloud Firestore e recuperados em novo acesso.",
     kt("data/NuvemRepository.kt") + "<br/>" + kt("data/ArmazenamentoCombinado.kt")],
    ["Mapas", "Mapa do OpenStreetMap (biblioteca osmdroid) com um marcador por restaurante e acesso a rotas no "
     "Google Maps ou Waze.", kt("screens/MapaScreen.kt") + "<br/>" + kt("screens/ComoChegar.kt")],
], [3.4, 8.8, 4.8])
h.append(Paragraph(
    "Foram observadas, ainda, as orientações complementares da disciplina: a arquitetura de autenticação "
    "View → ViewModel → AuthRepository → Credential Manager → token → FirebaseAuth e o cadastro das impressões "
    "digitais SHA-1 e SHA-256 do certificado do aplicativo no Firebase, obtidas pelo comando "
    "<font face='Mono'>signingReport</font> do Gradle.", P))

h.append(Paragraph("3 DESENVOLVIMENTO", H1))
h.append(Paragraph("O projeto foi conduzido em etapas incrementais, cada uma registrada como versão:", P))
h += topicos([
    "<b>Primeira unidade (até 28/10/2026):</b> construção das telas de login, cadastro, início, busca, detalhes, "
    "reserva, favoritos e perfil, com navegação e estado compartilhado. O estado aprovado foi preservado como base.",
    "<b>Versão 2.0 (26/11/2026):</b> implementação de todos os itens do roteiro da 2ª unidade, sem alteração do "
    "visual aprovado, com testes em aparelho Samsung Galaxy A25.",
    "<b>Versão 2.1.0 (27/11/2026):</b> integração com as demais disciplinas, passando o aplicativo a consumir o "
    "catálogo publicado e o serviço distribuído de reservas.",
    "<b>Versão 2.2.0 (29/11/2026):</b> inclusão da área do restaurante (painel com reservas do dia e planta do "
    "salão editável) e da escolha da mesa pelo cliente diretamente na planta.",
])

h.append(Paragraph("4 ARQUITETURA E COMPONENTES", H1))
h.append(Paragraph(
    "O aplicativo segue a separação em camadas apresentada em aula: as telas apenas exibem o estado e repassam as "
    "ações do usuário; os ViewModels mantêm o estado e coordenam as operações; os repositórios isolam cada fonte de "
    "dados. A Figura 1 resume essas ligações e o Quadro 2 descreve a responsabilidade de cada pacote.", P))
h += figura(1, "Ligações entre telas, ViewModels, repositórios e fontes de dados", """
 TELA (screens/)           VIEWMODEL (viewmodel/)      REPOSITÓRIO (auth/, data/)        FONTE DE DADOS
 LoginScreen ............. AuthViewModel ............. AuthRepository .................. Google + FirebaseAuth
 Home / Busca / Detalhes . AppViewModel .............. RestauranteRepository ........... API REST (Render) + SQLite
 Favoritos / Perfil ...... AppViewModel + AppState ... ArmazenamentoCombinado .......... SQLite + Cloud Firestore
 Reserva ................. AppViewModel .............. ReservaRepository / SalaoApi .... serviço de reservas
 Mapa .................... AppViewModel .............. osmdroid ........................ OpenStreetMap
 Área do restaurante ..... DonoViewModel ............. SalaoApi ........................ serviço de reservas
""")
h += quadro(2, "Responsabilidade de cada pacote do código-fonte", [
    ["Pacote", "Responsabilidade", "Relaciona-se com"],
    [gh(KT + "screens/", "screens/"), "Telas em Jetpack Compose; exibem o estado e comunicam as ações do usuário.",
     "ViewModels"],
    [gh(KT + "viewmodel/", "viewmodel/"), "AppViewModel (dados das telas), AuthViewModel (autenticação e sessão) e "
     "DonoViewModel (área do restaurante); preservam o estado na rotação da tela.", "telas e repositórios"],
    [gh(KT + "auth/", "auth/"), "Autenticação Google por meio do Credential Manager e do FirebaseAuth.", "Firebase"],
    [gh(KT + "data/", "data/"), "Um repositório por fonte de dados (SQLite, Firestore, API do catálogo, serviço de "
     "reservas, sessão) e a política de novas tentativas.", "bancos e servidores"],
    [gh(KT + "state/", "state/"), "Estado da aplicação: usuário, perfil, favoritos e reservas.", "AppViewModel"],
    [gh(KT + "model/", "model/"), "Entidades do domínio: restaurante, reserva, mesa e regras de busca.", "todo o app"],
    [gh(KT + "navigation/", "navigation/"), "Rotas, barra inferior e definição da tela inicial pela sessão.",
     "telas"],
], [2.8, 10.4, 3.8])

h.append(Paragraph("5 FUNCIONAMENTO DOS PRINCIPAIS FLUXOS", H1))
h += topicos([
    "<b>Abertura:</b> o componente de navegação consulta o AuthViewModel; havendo sessão, abre a tela inicial; caso "
    "contrário, a tela de login.",
    "<b>Autenticação:</b> o usuário escolhe a conta Google; o token obtido é validado pelo FirebaseAuth e os dados "
    "da nuvem são combinados com os do aparelho.",
    "<b>Consulta de restaurantes:</b> a lista é obtida da API e gravada no SQLite; sem conexão, utiliza-se a última "
    "lista salva.",
    "<b>Reserva:</b> o usuário seleciona dia, horário e mesa na planta do salão; o servidor confirma (HTTP 201) ou "
    "recusa mesa já ocupada (HTTP 409), e a reserva confirmada é gravada localmente e na nuvem.",
])

h.append(Paragraph("6 VALIDAÇÃO", H1))
h.append(Paragraph(
    "O aplicativo conta com <b>44 testes automatizados</b> (estado, busca, persistência, reservas e planta do "
    "salão), executados a cada alteração pelo GitHub Actions, além da análise estática (lint) sem erros. Os testes "
    "manuais foram realizados em aparelho Samsung Galaxy A25 com Android 16, nos dias 27 e 29/11/2026, abrangendo "
    "autenticação, sessão, uso sem conexão, mapa, reservas e área do restaurante, sem ocorrência de falhas.", P))

h.append(Paragraph("7 CONSIDERAÇÕES FINAIS", H1))
h.append(Paragraph(
    "Todos os itens do roteiro da 2ª unidade foram implementados e integrados a um produto funcional, mantendo o "
    "visual aprovado na unidade anterior. A organização em camadas facilitou a integração com o catálogo publicado "
    "e com o serviço distribuído de reservas, desenvolvidos nas demais disciplinas. Como limitações, registram-se a "
    "autenticação por Facebook e Apple em modo de demonstração e a dependência do serviço de reservas em execução "
    "local para a realização de reservas.", P))

h += referencias([
    "ANDROID DEVELOPERS. <i>Jetpack Compose</i>. Disponível em: https://developer.android.com/compose. "
    "Acesso em: 30 nov. 2026.",
    "ANDROID DEVELOPERS. <i>Credential Manager</i>. Disponível em: "
    "https://developer.android.com/identity/sign-in/credential-manager. Acesso em: 30 nov. 2026.",
    "FIREBASE. <i>Firebase Authentication e Cloud Firestore</i>. Disponível em: https://firebase.google.com/docs. "
    "Acesso em: 30 nov. 2026.",
    "OSMDROID. <i>osmdroid: OpenStreetMap-Tools for Android</i>. Disponível em: https://github.com/osmdroid/osmdroid. "
    "Acesso em: 30 nov. 2026.",
])

gerar_formal(os.path.join(RAIZ, "docs", "quinta", "RESUMO_QUINTA_PROGRAMACAO_MOVEL.pdf"),
             "Rota do Sabor — Relatório técnico de Programação e Dispositivos Móveis", DISCIPLINA, h)
