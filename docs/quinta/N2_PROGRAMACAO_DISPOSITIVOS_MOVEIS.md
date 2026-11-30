# Guia técnico do aplicativo — Rota do Sabor

Complemento do [relatório da cadeira](README.md). Aqui o foco é o código: o que cada arquivo faz, como os dados circulam e como compilar e configurar o app.

Todos os caminhos abaixo partem de `app/src/main/java/br/edu/novaroma/rotadosabor/`.

## 1. Ficha técnica

| Item | Valor |
|---|---|
| Linguagem | Kotlin |
| Interface | Jetpack Compose com Material 3 |
| Pacote | `br.edu.novaroma.rotadosabor` |
| Versão | 2.2.0 (`versionCode` 7) |
| Android mínimo / alvo | `minSdk` 24 / `targetSdk` 36 |
| Login | Credential Manager + FirebaseAuth |
| Bancos | SQLite (aparelho) e Cloud Firestore (nuvem) |
| Mapa | osmdroid (OpenStreetMap) |
| Testes | 44 testes unitários em `app/src/test` |

## 2. Telas

| Tela | Arquivo | O que faz |
|---|---|---|
| Login | [LoginScreen.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/LoginScreen.kt) | E-mail e senha, botões sociais e acesso "Sou restaurante parceiro" |
| Cadastro | [RegisterScreen.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/RegisterScreen.kt) | Criação de conta local |
| Home | [HomeScreen.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/HomeScreen.kt) | Lista de restaurantes, filtro por categoria e aviso de origem da lista |
| Busca | [SearchScreen.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/SearchScreen.kt) | Busca por nome, categoria ou bairro, sem diferença de acento |
| Mapa | [MapaScreen.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/MapaScreen.kt) | Mapa do Recife com um pino por restaurante |
| Detalhes | [DetailsScreen.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/DetailsScreen.kt) | Fotos, endereço, favoritar, "Como chegar" e "Reservar" |
| Reserva | [ReservationScreen.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/ReservationScreen.kt) | Dia, horário, número de pessoas e escolha da mesa na planta |
| Planta do salão | [PlantaDoSalao.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/PlantaDoSalao.kt) | Desenho das mesas, usado pelo cliente e pelo dono |
| Favoritos | [FavoritesScreen.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/FavoritesScreen.kt) | Restaurantes marcados com o coração |
| Perfil | [ProfileScreen.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/ProfileScreen.kt) | Dados pessoais, foto, "Minhas reservas" e Sair |
| Login do restaurante | [DonoLoginScreen.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/DonoLoginScreen.kt) | Entrada do dono com e-mail e senha |
| Painel do restaurante | [DonoScreen.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/DonoScreen.kt) | Abas Reservas e Salão e mesas |

Componentes reaproveitados: [CartaoDeRestaurante.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/CartaoDeRestaurante.kt), [FiltroDeCategorias.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/FiltroDeCategorias.kt), [ComoChegar.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/ComoChegar.kt), [FotoDePerfil.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/FotoDePerfil.kt), [BotaoLoginSocial.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/BotaoLoginSocial.kt) e [LogoRotaDoSabor.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/LogoRotaDoSabor.kt).

## 3. Navegação

O arquivo [AppNavigation.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/navigation/AppNavigation.kt) define as **rotas** (nomes de cada tela para o sistema de navegação).

| Rota | Tela | Observação |
|---|---|---|
| `login`, `cadastro` | Login e Cadastro | Tela inicial quando não há sessão |
| `home`, `busca`, `mapa`, `favoritos`, `perfil` | Abas da barra inferior | Barra em [BottomBar.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/navigation/BottomBar.kt) |
| `detalhes/{id}`, `reservar/{id}` | Detalhes e Reserva | `{id}` é o restaurante escolhido |
| `dono_login`, `dono` | Área do restaurante | Sessão do dono vencida volta para `dono_login` |

Ao entrar ou sair, a navegação usa `popUpTo(0)`: apaga a pilha de telas, então o botão Voltar não reabre telas da conta anterior.

## 4. Camada de dados

| Arquivo | Fonte de dados | Responsabilidade |
|---|---|---|
| [AuthRepository.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/auth/AuthRepository.kt) | Google + FirebaseAuth | Pede a conta ao Credential Manager, troca o token no FirebaseAuth e faz o logout |
| [SessaoRepository.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/SessaoRepository.kt) | Aparelho | Guarda se há sessão aberta e por qual provedor (e-mail, Google ou demonstração) |
| [BancoLocal.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/BancoLocal.kt) | SQLite | Tabelas `perfil`, `favoritos`, `reservas` e `cache_api` |
| [NuvemRepository.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/NuvemRepository.kt) | Cloud Firestore | Documento `usuarios/{uid}` e subcoleção `usuarios/{uid}/reservas` |
| [ArmazenamentoCombinado.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/ArmazenamentoCombinado.kt) | SQLite + Firestore | Grava nos dois e junta os dados ao fazer login |
| [RestauranteRepository.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/RestauranteRepository.kt) | API do catálogo (Render) | Lista de restaurantes com novas tentativas, cache e lista fixa |
| [ReservasApi.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/ReservasApi.kt) | Serviço de reservas | Chamadas HTTP de reserva |
| [ReservaRepository.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/ReservaRepository.kt) | Serviço de reservas | Traduz as respostas (201, 409, falha de rede) para a tela |
| [SalaoApi.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/SalaoApi.kt) | Serviço de reservas | Planta do salão e área do restaurante |
| [Resiliencia.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/Resiliencia.kt) | — | Novas tentativas com espera crescente, sem repetir quando a resposta é um conflito |
| [Firebase.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/Firebase.kt) | Firebase | Liga o Firebase só se o `google-services.json` existir e fornece o token do usuário |

### Chamadas ao serviço de reservas

| Método e rota | Para que serve | Quem chama |
|---|---|---|
| `GET /restaurantes/{id}/mesas` | Planta com as mesas já reservadas no dia e horário | Cliente e dono |
| `POST /reservas` | Cria a reserva | Cliente |
| `GET /reservas?usuario=` | Lista as reservas da conta | Cliente |
| `POST /dono/login` | Login do restaurante | Dono |
| `GET /dono/painel?data=` | Reservas do dia e mesas | Dono |
| `PUT /dono/mesas` | Salva a planta inteira | Dono |
| `PATCH /dono/mesas/{id}` | Marca a mesa ocupada com tempo de espera | Dono |
| `DELETE /dono/reservas/{id}` | Restaurante cancela uma reserva | Dono |
| `POST /dono/sair` | Encerra a sessão do dono no servidor | Dono |

### Cabeçalhos enviados

| Cabeçalho | Conteúdo | Para quê |
|---|---|---|
| `X-API-Key` | Chave do app, lida na compilação a partir de `backend-sd/.chave` | O servidor só aceita pedidos do app |
| `Authorization: Bearer` | Token do Firebase do usuário logado com Google | O servidor confere quem está reservando |
| `Idempotency-Key` | Identificador único do pedido | Se o pedido for repetido, a reserva não é criada duas vezes |

## 5. Estado e ViewModels

| Arquivo | O que guarda | Detalhe |
|---|---|---|
| [AppViewModel.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/viewmodel/AppViewModel.kt) | Lista de restaurantes, favoritos, reservas e perfil | Coordena os repositórios de dados |
| [AuthViewModel.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/auth/AuthViewModel.kt) | Estado do login (carregando, erro, logado) | Decide a tela inicial |
| [DonoViewModel.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/viewmodel/DonoViewModel.kt) | Conta do dono, reservas do dia e planta | Volta ao login do dono se a sessão vencer |
| [AppState.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/state/AppState.kt) | Regras do estado do usuário | "Minhas reservas" espelha o que o servidor tem |
| [Armazenamento.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/state/Armazenamento.kt) | Contrato de gravação | Permite trocar a forma de salvar sem mexer nas telas |

Ao girar a tela, os textos digitados e as escolhas são mantidos com `rememberSaveable` (função do Compose que salva o valor durante a rotação). As senhas, de propósito, não são guardadas.

## 6. Configuração do Firebase

| Item | Configuração |
|---|---|
| Projeto | "Rota do Sabor", plano gratuito Spark |
| App Android | `br.edu.novaroma.rotadosabor` |
| Autenticação | Provedor Google ativado |
| Firestore | Região `southamerica-east1`; cada usuário só lê e grava `usuarios/{seu uid}` |
| Arquivo de configuração | `app/google-services.json`, mantido fora do Git. Sem ele, o app compila e o botão Google entra em modo demonstração |
| SHA-1 (debug) | `22:63:91:C5:7E:1B:44:48:B9:DB:11:39:02:1D:68:9A:73:3E:25:07` |
| SHA-256 (debug) | `8D:58:FE:EF:84:44:E0:C5:97:9D:E3:CA:3B:54:27:3D:F8:CD:CC:70:A9:55:0A:20:63:0C:C7:64:8A:F9:A9:BA` |
| SHA da chave de release | Também cadastradas, para o login Google funcionar no APK assinado |

Como obter as impressões digitais:

| Método | Passo |
|---|---|
| Gradle (Android Studio) | Aba Gradle → app → Tasks → android → `signingReport` |
| Gradle (terminal) | `gradlew signingReport` |
| keytool | Ler o `debug.keystore` com a senha padrão `android` |

## 7. Como compilar e rodar

| Objetivo | Comando ou passo |
|---|---|
| Testes, lint e APK de debug | `gradlew testDebugUnitTest lintDebug assembleDebug` |
| Instalar no celular | `gradlew installDebug` com o aparelho conectado por USB |
| Usar o serviço de reservas por cabo | `adb reverse tcp:3000 tcp:3000` (o celular enxerga a porta 3000 do computador) |
| Usar o serviço de reservas por Wi-Fi | Definir `servidorUrl` no `gradle.properties` |
| Ligar o serviço de reservas | Na pasta `backend-sd`, `npm run cluster` |

## 8. Testes automatizados

| Arquivo | Testes | O que confere |
|---|---|---|
| [AppStateTest.kt](../../app/src/test/java/br/edu/novaroma/rotadosabor/AppStateTest.kt) | 8 | Login, favoritos, perfil, reservas, logout e consistência dos dados dos restaurantes |
| [BuscaTest.kt](../../app/src/test/java/br/edu/novaroma/rotadosabor/BuscaTest.kt) | 5 | Busca sem acento, sem diferença de maiúsculas e sem espaços nas pontas |
| [PersistenciaTest.kt](../../app/src/test/java/br/edu/novaroma/rotadosabor/PersistenciaTest.kt) | 10 | Dados que sobrevivem a fechar o app, junção aparelho + nuvem, leitura do JSON da API e coordenadas no Recife |
| [SalaoTest.kt](../../app/src/test/java/br/edu/novaroma/rotadosabor/SalaoTest.kt) | 7 | Mesas livres e menor espera, mesas por cliente, nome de mesa nova e mesas dentro da planta sem sobreposição |
| [SistemasDistribuidosTest.kt](../../app/src/test/java/br/edu/novaroma/rotadosabor/SistemasDistribuidosTest.kt) | 14 | Novas tentativas, conflito 409 sem repetição, sem conexão não reserva, idempotência, envio do token e espelho das reservas |
| **Total** | **44** | Todos passando; lint com 0 erros |
