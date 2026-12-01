# Programação e Dispositivos Móveis: Rota do Sabor (N2)

[Relatório](README.md) · [Guia técnico](N2_PROGRAMACAO_DISPOSITIVOS_MOVEIS.md) · [Roteiro da apresentação](ROTEIRO.md) · [Página inicial](../../README.md)

**Objetivo:** provar que o app Android Rota do Sabor cumpre os 5 itens do Road Map da 2ª unidade: Google Auth, sessão, APIs, persistência (SQLite e Firebase) e mapas.

## Em poucas palavras

- O Rota do Sabor é um guia de 14 restaurantes do Recife para celular Android.
- A pessoa entra com a conta Google, vê a lista (que vem de um servidor na internet), busca, vê os restaurantes no mapa, favorita e reserva mesa.
- Os dados ficam no celular (o app funciona sem internet) e na nuvem do Google (voltam ao entrar de novo, até em outro aparelho).
- Fechar e abrir o app mantém a pessoa logada; "Sair" encerra a sessão de verdade.
- Apresentação: quinta, 03/12/2026, seguindo o [roteiro](ROTEIRO.md). APK usado: `RotaDoSabor-2.3.1.apk` (build debug).

## Ficha

| Campo | Valor |
|---|---|
| Aluno | Thiago Louback |
| Disciplina | Programação e Dispositivos Móveis (quinta-feira) |
| Projeto | Rota do Sabor: guia gastronômico do Recife, 14 restaurantes |
| Versão | 2.3.1 (`versionCode` 9), 30/11/2026; tag [`v2.3.1`](https://github.com/Louback1903/rota-do-sabor/tree/v2.3.1) (PR [#13](https://github.com/Louback1903/rota-do-sabor/pull/13) mesclado em 01/12/2026) |
| Stack | Kotlin 2.2.10, Jetpack Compose (BOM 2024.09.00) + Material 3, Navigation Compose 2.8.7, AGP 9.1.0 |
| SDK | `minSdk` 24, `targetSdk` 36, `compileSdk` 36 (`minorApiLevel` 1) |
| Arquitetura | MVVM (tela, ViewModel e repositórios); estado exposto por `StateFlow` |
| Telas | 11 rotas de navegação (9 do cliente, 2 do restaurante) |
| Testes | 45 testes unitários JUnit 4 em 5 classes, todos passando |
| Permissões | Declaradas pelo app: `INTERNET`, `ACCESS_NETWORK_STATE`. Nenhuma de localização |
| Repositório | [github.com/Louback1903/rota-do-sabor](https://github.com/Louback1903/rota-do-sabor) |

## Pedido do professor x entrega

Road Map da 2ª unidade (quadro de 22/10/2026): 5 itens, mais o esquema do login (O1) e a obtenção do SHA-1/SHA-256 (O2).

| # | Pedido no quadro | Entregue | Código principal | Testes | Passo do roteiro |
|---|---|---|---|---|---|
| 1 | Google Auth (login com Google) | Sim, login real | [AuthRepository.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/auth/AuthRepository.kt) | 3 | 2, 3 |
| 2 | Controle de sessão | Sim | [SessaoRepository.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/SessaoRepository.kt), [AuthViewModel.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/auth/AuthViewModel.kt) | 3 | 1, 7, 12, 14 |
| 3 | APIs em Android | Sim, 2 APIs REST próprias no Render | [RestauranteRepository.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/RestauranteRepository.kt), [ReservasApi.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/ReservasApi.kt), [SalaoApi.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/SalaoApi.kt) | 13 | 4, 11, 13 |
| 4a | Persistência local (SQLite) | Sim | [BancoLocal.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/BancoLocal.kt) | 2 | 5 a 7, 12 |
| 4b | Persistência em nuvem (Firebase) | Sim, Cloud Firestore | [NuvemRepository.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/NuvemRepository.kt), [ArmazenamentoCombinado.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/ArmazenamentoCombinado.kt) | 4 | 3, 15, 16 |
| 5 | Mapas | Sim | [MapaScreen.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/MapaScreen.kt), [ComoChegar.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/ComoChegar.kt) | 1 | 9, 10 |
| O1 | Esquema View → ViewModel → AuthRepository → Credential Manager → FirebaseAuth | Sim, mesmas camadas | Pacote [auth/](../../app/src/main/java/br/edu/novaroma/rotadosabor/auth) | Revisão de código | 2 |
| O2 | Obter SHA-1 e SHA-256 | Sim, chave debug cadastrada no Firebase | `gradlew signingReport` | Login Google no APK | 2 |

Nomes dos testes por requisito: [guia técnico, seção 11](N2_PROGRAMACAO_DISPOSITIVOS_MOVEIS.md). Testes no aparelho: Galaxy A25 (Android 16).

## Requisitos em detalhe

Formato de cada item: o que é, como foi feito, onde está no código e como provar.

### 1. Google Auth

- **O que é:** entrar no app com a conta Google do celular, sem criar senha.
- **Como foi feito:** o Credential Manager abre a escolha de conta e devolve um token de identidade; o FirebaseAuth confere o token e libera nome, e-mail e foto.
- **Código:** `AuthRepository.entrarComGoogle()`, `AuthViewModel.entrarSocial()` (esquema completo logo abaixo).
- **Como provar:** ícone do Google ("Continuar com Google") → escolher a conta → Home; o Perfil mostra nome, e-mail e foto da conta. Testes: `http_comLoginGoogleEnviaOTokenDoFirebaseEAChaveDoApp`, `http_contaLocalNaoEnviaAuthorization`, `loginComGoogleUsaAFotoDaContaSoSeNaoHouverFoto`.

### 2. Controle de sessão

- **O que é:** o app lembra quem está logado entre uma abertura e outra, e "Sair" encerra de verdade.
- **Como foi feito:** `SessaoRepository` grava o provedor (`EMAIL`, `GOOGLE`...) em SharedPreferences. Na abertura, `AuthViewModel.sessaoAtiva` exige, para Google, que o FirebaseAuth ainda tenha o usuário (`currentUser`). Entrar e sair limpam a pilha de telas (`popUpTo(0)`).
- **Código:** [SessaoRepository.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/SessaoRepository.kt), `AuthViewModel.sessaoAtiva`, rota inicial em [AppNavigation.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/navigation/AppNavigation.kt).
- **Como provar:** fechar e reabrir o app: abre direto na Home. Perfil → Sair → tela de Login; o botão Voltar não reabre a conta. Testes: `login_guardaEmailENome`, `logout_limpaTudo`, `sairApagaOsDadosDoAparelho`.

### 3. APIs em Android

- **O que é:** o app busca e envia dados a servidores pela internet (REST com JSON).
- **Como foi feito:** cliente HTTP próprio (`HttpURLConnection` + `org.json`), sempre fora da thread da tela (`Dispatchers.IO`), com novas tentativas e tempo limite.
- **Código:** catálogo em `RestauranteRepository.buscar()` (`GET /restaurantes`); reservas em `HttpReservasApi` e planta do salão em `SalaoApi`; `acordarServidor()` (`GET /saude`) na abertura.
- **Como provar:** Home mostra "Lista atualizada pelo servidor"; reservar uma mesa mostra "Reserva confirmada". 13 testes (2 do catálogo, 11 das reservas).

### 4a. Persistência local (SQLite)

- **O que é:** banco de dados dentro do celular; funciona sem internet.
- **Como foi feito:** `BancoLocal` (`SQLiteOpenHelper`, arquivo `rotadosabor.db`, versão 2) guarda perfil, favoritos, reservas e a última resposta da API (`cache_api`).
- **Código:** [BancoLocal.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/BancoLocal.kt): `carregar()`, `salvarPerfil()`, `salvarCache()`, `lerCache()`.
- **Como provar:** modo avião → fechar e abrir o app → Home com "Sem conexão: mostrando a última lista salva". Perfil e favoritos continuam depois de reabrir. Testes: `dadosSobrevivemAFecharEAbrirOApp`, `novaReservaContinuaANumeracaoSalva`.

### 4b. Persistência em nuvem (Firebase)

- **O que é:** cópia dos dados da pessoa na nuvem do Google (Cloud Firestore), ligada à conta Google.
- **Como foi feito:** `ArmazenamentoCombinado` grava sempre no SQLite e, com login Google, também em `usuarios/{uid}`. Ao entrar, `juntar()` une aparelho e nuvem sem perder nada; no perfil vale o editado mais recente (`atualizadoEm`).
- **Código:** [NuvemRepository.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/NuvemRepository.kt), [ArmazenamentoCombinado.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/ArmazenamentoCombinado.kt), `juntar()` em [state/Armazenamento.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/state/Armazenamento.kt), regras em [firestore.rules](../../firebase/firestore.rules).
- **Como provar:** Sair (apaga o SQLite) e entrar de novo com Google: favoritos e perfil voltam da nuvem. Testes: `juntarAparelhoENuvemNaoPerdeNada`, `juntarNaoDuplicaReservaIgual`, `substituirPorDadosDaNuvemTrocaTudo`, `juntarUsaOPerfilMaisRecente`.

### 5. Mapas

- **O que é:** mapa do Recife com um pino por restaurante e rota até ele.
- **Como foi feito:** osmdroid com ruas da Esri (World Street Map, sem chave de API) dentro do Compose (`AndroidView`). Nome do restaurante abaixo do pino a partir do zoom 15; toque no pino abre um cartão. "Como chegar" abre Google Maps, Waze ou outro app por Intent.
- **Código:** [MapaScreen.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/MapaScreen.kt) (`MapaScreen`, `RotulosDosPinos`, `RUAS_ESRI`), [ComoChegar.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/ComoChegar.kt).
- **Como provar:** aba Mapa → aproximar → tocar no pino → "Ver restaurante" abre os Detalhes; "Como chegar" abre o app de mapas. Teste: `todosOsRestaurantesTemCoordenadasNoRecife`.

## Arquitetura do login (esquema do quadro)

As mesmas camadas do quadro, com os nomes reais das classes do projeto:

```text
QUADRO               PROJETO
View ............... LoginScreen  (ícone do Google, "Continuar com Google")
  |  ^               toque -> onLoginSocial(GOOGLE)
  v  |               a tela redesenha com StateFlow<AuthUiState> (carregando, erro)
ViewModel .......... AuthViewModel.entrarSocial() -> entrarComGoogle()  [viewModelScope]
  |  ^
  v  |  ResultadoLogin (Sucesso, Cancelado, Erro, NaoConfigurado)
AuthRepository ..... AuthRepository.entrarComGoogle(activityContext)
  |
  v  1. define o método de login (conta Google)
Credential Manager . CredentialManager.getCredential(GetSignInWithGoogleOption(webClientId))
  |
  v  2. token de identidade
                     GoogleIdTokenCredential.createFrom(credencial.data).idToken
  |
  v  3. envia o token
FirebaseAuth ....... signInWithCredential(GoogleAuthProvider.getCredential(token, null))
  |
  v  4. conta verificada: libera uid, nome, e-mail e URL da foto (UsuarioAutenticado)
Depois do login .... SessaoRepository.abrir(Provedor.GOOGLE)        -> sessão
                     AppViewModel.aoEntrar() -> Firestore usuarios/{uid} -> nuvem
                     navigate("home") { popUpTo(0) }                 -> Home
```

Detalhes (tratamento de erro, logout, token enviado ao servidor): [guia técnico, seção 1](N2_PROGRAMACAO_DISPOSITIVOS_MOVEIS.md).

## SHA-1 e SHA-256

O Google só aceita o login de um APK cuja assinatura (impressão digital SHA) esteja cadastrada no Firebase.

| Item | Situação |
|---|---|
| Método usado | Método 1 do quadro: `gradlew signingReport` (variante debug) |
| Método 2 (alternativa) | Keystore Explorer abrindo `~/.android/debug.keystore`, senha padrão `android`: mostra as mesmas impressões |
| SHA-1 debug | `22:63:91:C5:7E:1B:44:48:B9:DB:11:39:02:1D:68:9A:73:3E:25:07` |
| SHA-256 debug | `8D:58:FE:EF:84:44:E0:C5:97:9D:E3:CA:3B:54:27:3D:F8:CD:CC:70:A9:55:0A:20:63:0C:C7:64:8A:F9:A9:BA` |
| Cadastro no Firebase | SHA-1 e SHA-256 das chaves **debug** e **release** cadastradas (conferido no console do Firebase em 01/12/2026) |
| Chave de release | SHA-1 `B8:2B:41:C3:0D:2A:44:F6:C3:5B:D0:6B:26:60:DF:F8:EE:AD:51:59`; confere com o APK de release (`apksigner`) |
| APK da apresentação | O APK distribuído é o 2.3.1 de debug porque os testadores já têm o debug instalado: trocar para o de release exige desinstalar (assinaturas diferentes) |
| APK `RotaDoSabor-2.3.1.apk` | Assinado com o certificado debug acima (conferido com `apksigner`, 01/12/2026) |

Passo a passo do cadastro: [guia técnico, seção 10](N2_PROGRAMACAO_DISPOSITIVOS_MOVEIS.md). Assinatura de release e deploy: [DEPLOY.md](../segunda/DEPLOY.md).

## Versão 2.3.1: feedback dos testadores

Registro das mudanças: CM-040 e CM-041 no [controle de mudanças](../segunda/CONTROLE_DE_MUDANCAS.md).

| Problema relatado / causa | O que mudou | Onde |
|---|---|---|
| Mapa "com cara de antigo" | Fundo trocado para ruas da Esri (World Street Map, sem chave); o CARTO passou a exigir chave | `RUAS_ESRI` em [MapaScreen.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/MapaScreen.kt) |
| Pinos sem nome | Nome do restaurante numa etiqueta abaixo do pino a partir do zoom 15 | `Overlay` `RotulosDosPinos` |
| Pino sem ação útil | Toque no pino abre cartão: nome, "categoria • bairro", "Fechar" e "Ver restaurante" (abre `detalhes/{id}`) | `MapaScreen` |
| "Salvar dados" parecia não gravar: teclado cobria o botão | `imePadding()` na tela do Perfil | [ProfileScreen.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/ProfileScreen.kt) |
| Confirmação discreta | Aviso (Toast) "Dados salvos"; o botão passa a mostrar "Dados salvos" com sinal de visto | `ProfileScreen` |
| A junção com a nuvem podia devolver o dado antigo | Campo `atualizadoEm` no perfil (SQLite versão 2 via `ALTER TABLE`; Firestore); na junção vence o mais recente | `BancoLocal.onUpgrade`, `juntar()` |

## Arquitetura do app

Camadas com dependência em um sentido só: a tela nunca acessa banco ou rede diretamente.

```text
+--------------------------------------------------------------------------+
| UI (Jetpack Compose)          screens/*.kt, navigation/AppNavigation.kt  |
+------------------------------------+-------------------------------------+
                                     | eventos  /  StateFlow, mutableState
+------------------------------------v-------------------------------------+
| ViewModel   AppViewModel  AuthViewModel  DonoViewModel  (viewModelScope) |
+------------------------------------+-------------------------------------+
                                     | suspend / Dispatchers.IO
+------------------------------------v-------------------------------------+
| Repository  AuthRepository  SessaoRepository  ArmazenamentoCombinado     |
|             RestauranteRepository  ReservaRepository  SalaoApi           |
+------------------------------------+-------------------------------------+
                                     | SQL / HTTP / SDK
+------------------------------------v-------------------------------------+
| Fontes   SQLite ............ rotadosabor.db (perfil, favoritos, cache)   |
|          SharedPreferences . sessao, sessao_dono                         |
|          Firestore ......... usuarios/{uid}, usuarios/{uid}/reservas     |
|          API REST .......... catálogo FastAPI no Render                  |
|          Serviço reservas .. Node no Render (reservas, planta, painel)   |
|          Google ............ Credential Manager + FirebaseAuth           |
+--------------------------------------------------------------------------+
```

| Camada | Pacote | Responsabilidade |
|---|---|---|
| UI | [screens/](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens), [navigation/](../../app/src/main/java/br/edu/novaroma/rotadosabor/navigation) | Composables sem regra de negócio; rotas e barra inferior |
| ViewModel | [viewmodel/](../../app/src/main/java/br/edu/novaroma/rotadosabor/viewmodel), [auth/](../../app/src/main/java/br/edu/novaroma/rotadosabor/auth) | Estado da tela (`StateFlow`), coroutines em `viewModelScope` |
| Repository | [data/](../../app/src/main/java/br/edu/novaroma/rotadosabor/data), [auth/](../../app/src/main/java/br/edu/novaroma/rotadosabor/auth) | Um por fonte de dados; retry, cache e tradução de códigos HTTP |
| Estado | [state/](../../app/src/main/java/br/edu/novaroma/rotadosabor/state) | `AppState` (perfil, favoritos, reservas), contrato `Armazenamento` e `juntar()` |
| Modelo | [model/](../../app/src/main/java/br/edu/novaroma/rotadosabor/model) | `Restaurante`, `Reserva`, `Mesa`, regras de busca e da planta |

## Telas

| Tela (rota) | Arquivo | Função |
|---|---|---|
| Login (`login`) | [LoginScreen.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/LoginScreen.kt) | E-mail/senha, Google, acesso "Sou restaurante parceiro" |
| Cadastro (`cadastro`) | [RegisterScreen.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/RegisterScreen.kt) | Conta local |
| Home (`home`) | [HomeScreen.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/HomeScreen.kt) | Lista, filtro por categoria, origem dos dados (API, cache ou lista do app) |
| Busca (`busca`) | [SearchScreen.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/SearchScreen.kt) | Nome, categoria ou bairro, sem acento |
| Mapa (`mapa`) | [MapaScreen.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/MapaScreen.kt) | `MapView` do osmdroid (ruas da Esri), um `Marker` por restaurante, nomes no zoom 15 ou mais, cartão ao tocar |
| Detalhes (`detalhes/{id}`) | [DetailsScreen.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/DetailsScreen.kt) | Fotos, favoritar, "Como chegar", "Reservar mesa" |
| Reserva (`reservar/{id}`) | [ReservationScreen.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/ReservationScreen.kt) | Dia, horário e mesa na [planta](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/PlantaDoSalao.kt) |
| Favoritos (`favoritos`) | [FavoritesScreen.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/FavoritesScreen.kt) | Restaurantes favoritados |
| Perfil (`perfil`) | [ProfileScreen.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/ProfileScreen.kt) | Dados, foto, "Minhas reservas", Sair |
| Login do restaurante (`dono_login`) | [DonoLoginScreen.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/DonoLoginScreen.kt) | E-mail e senha do dono (`POST /dono/login`) |
| Painel do restaurante (`dono`) | [DonoScreen.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/DonoScreen.kt) | Abas "Reservas" e "Salão e mesas" |

Prints: [Home](../imagens/app_home.jpg), [Busca](../imagens/app_busca.jpg), [Mapa](../imagens/app_mapa.jpg), [Detalhes](../imagens/app_detalhes.jpg), [Planta da reserva](../imagens/app_planta_reserva.jpg), [Painel do restaurante](../imagens/app_painel_restaurante.jpg).

## Dependências

Fonte: [app/build.gradle.kts](../../app/build.gradle.kts) e [libs.versions.toml](../../gradle/libs.versions.toml).

| Lib | Versão | Uso |
|---|---|---|
| Compose BOM + Material 3 (+ ícones estendidos) | 2024.09.00 | UI declarativa |
| `navigation-compose` | 2.8.7 | Rotas e pilha de telas |
| `lifecycle-viewmodel-compose` / `lifecycle-runtime-ktx` | 2.8.7 | ViewModel e `viewModelScope` |
| `activity-compose` | 1.8.0 | `setContent` na `MainActivity` |
| `core-ktx` | 1.17.0 | Extensões Kotlin do Android |
| Firebase BOM (`firebase-auth`, `firebase-firestore`) | 34.10.0 | Login e banco na nuvem |
| `credentials` + `credentials-play-services-auth` | 1.5.0 | Credential Manager |
| `googleid` | 1.1.1 | `GetSignInWithGoogleOption`, token de identidade |
| `osmdroid-android` | 6.1.20 | Motor do mapa (fundo: ruas da Esri) |
| `junit` (teste) | 4.13.2 | Testes unitários |
| `org.json` (teste) | 20240303 | JSON na JVM dos testes |
| Plugin `google-services` | 4.4.4 | Aplicado só se `app/google-services.json` existir |

## Serviços externos

| Serviço | Endereço | Configuração no app |
|---|---|---|
| API do catálogo (FastAPI) | `https://rota-do-sabor-api.onrender.com` | `RestauranteRepository.URL_PADRAO`; `GET /restaurantes` com cache SQLite |
| Serviço de reservas (Node) | `https://rota-do-sabor-reservas-b0yd.onrender.com` | `BuildConfig.SERVIDOR_URL`, vindo de `servidorUrl` no Gradle |
| Chave do app | Cabeçalho `X-API-Key` | `BuildConfig.API_KEY`, lida de `backend-sd/.chave` na compilação (fora do Git) |
| Firebase | Projeto "Rota do Sabor" (plano Spark) | `app/google-services.json` (fora do Git) |

O serviço de reservas (balanceador, 3 réplicas, 409, idempotência) é o trabalho de Sistemas Distribuídos: [relatório da sexta](../sexta/README.md).

## Testes

| Classe | `@Test` | Cobertura |
|---|---|---|
| [AppStateTest.kt](../../app/src/test/java/br/edu/novaroma/rotadosabor/AppStateTest.kt) | 8 | Login, favoritos, perfil, reservas, logout, dados dos restaurantes |
| [BuscaTest.kt](../../app/src/test/java/br/edu/novaroma/rotadosabor/BuscaTest.kt) | 5 | Normalização de acento, maiúsculas e espaços |
| [PersistenciaTest.kt](../../app/src/test/java/br/edu/novaroma/rotadosabor/PersistenciaTest.kt) | 11 | Persistência, junção aparelho + nuvem (perfil mais recente vence), parse da API, coordenadas |
| [SalaoTest.kt](../../app/src/test/java/br/edu/novaroma/rotadosabor/SalaoTest.kt) | 7 | Regras da planta do salão e do painel |
| [SistemasDistribuidosTest.kt](../../app/src/test/java/br/edu/novaroma/rotadosabor/SistemasDistribuidosTest.kt) | 14 | Retry, 409, idempotência, cabeçalhos HTTP |
| **Total** | **45** | `gradlew testDebugUnitTest`; CI no GitHub Actions com lint |

Outros números do projeto: 8 testes na API do catálogo e 48 no serviço de reservas ([sexta](../sexta/README.md)).

| Teste no aparelho | Resultado |
|---|---|
| Galaxy A25, 30/11/2026, 2.3.1 | Mapa da Esri, cartão do pino, nomes no zoom 15, perfil salvo após reabrir |
| Galaxy A25 (Android 16), 30/11/2026, 2.3.0, sem cabo | Lista "atualizada pelo servidor", planta do salão carregada, reserva confirmada |
| Galaxy A25, 29/11/2026, 2.2.0 | Reserva pela planta (201), login do dono, painel, edição de mesas |

## Limitações

- Facebook e Apple em modo demonstração: o Road Map pediu só Google.
- Login por e-mail/senha validado só no aparelho: não usa o provedor e-mail do FirebaseAuth.
- Primeira resposta pode levar cerca de 1 min: o plano grátis do Render hiberna; o app mostra o cache e acorda o serviço na abertura.
- Reserva exige rede: só o servidor decide se a mesa está livre (sem reserva offline).
- Login Google só funciona em APK assinado com chave cadastrada no Firebase (debug e release estão cadastradas; um debug gerado em outro PC tem outra chave).
- Posição do Café Tão no mapa é aproximada: endereço não encontrado no OpenStreetMap.

## Como demonstrar

Roteiro completo, com resultado esperado e plano B sem internet: [ROTEIRO.md](ROTEIRO.md). Resumo:

| Passos | Ação | Prova |
|---|---|---|
| 1 a 3 | Abrir sem sessão, login com Google, Perfil com nome, e-mail e foto | Google Auth, sessão |
| 4 a 6 | Lista do servidor, favoritar, salvar o perfil ("Dados salvos") | API, SQLite, Firestore |
| 7 | Fechar e reabrir: abre na Home com os dados | Sessão e SQLite |
| 8 a 11 | Busca sem acento, mapa (nomes e cartão), "Como chegar", reserva na planta | Mapas e API |
| 12 e 13 | Modo avião + reabrir: lista salva; sem modo avião + "Tentar de novo" | SQLite (cache) e API |
| 14 e 15 | Sair (Voltar não reabre) e entrar de novo: dados voltam da nuvem | Sessão e Firestore |
| 16 e 17 | Opcionais: console do Firebase; painel do restaurante | Firebase; área do restaurante |

## Versões

| Versão | Data | Mudança no app |
|---|---|---|
| 1.0.0 | 28/10/2026 | Base da 1ª unidade: telas, favoritos, reserva simples, perfil |
| 1.1.0 | 23/11/2026 | App lê a API do catálogo no Render; CI no GitHub Actions |
| 1.1.1 | 25/11/2026 | Correção da aba Home depois de "Ver minhas reservas" |
| 2.0.0 | 26/11/2026 | Google Auth, sessão, SQLite, Firestore, mapa, API com cache |
| 2.0.1 | 26/11/2026 | Busca sem acento, ícones no tema claro, estado na rotação |
| 2.1.0 | 27/11/2026 | Serviço de reservas (Sistemas Distribuídos) e retry no catálogo |
| 2.2.0 | 29/11/2026 | Área do restaurante e reserva pela planta do salão |
| 2.3.0 | 30/11/2026 | Reservas na nuvem (Render), `acordarServidor()`, timeout 8 s (sem tag ainda) |
| 2.3.1 | 30/11/2026 | Mapa com ruas da Esri, nomes e cartão; perfil salva com aviso e vale o mais recente (sem tag ainda) |

Histórico completo: [CHANGELOG.md](../../CHANGELOG.md).

## Glossário

| Termo | Definição curta |
|---|---|
| APK (debug / release) | Instalador do app Android; debug é assinado com a chave de teste do PC, release com a chave oficial |
| Jetpack Compose | Forma atual de desenhar telas Android com funções Kotlin (`@Composable`) |
| MVVM | Model-View-ViewModel: a tela só mostra; o ViewModel guarda o estado; os repositórios buscam os dados |
| ViewModel | Classe que guarda o estado da tela e sobrevive a girar o celular |
| StateFlow | Valor observável: quando muda, a tela se redesenha sozinha |
| Coroutines / `Dispatchers.IO` | Código assíncrono do Kotlin; `IO` roda rede e disco fora da thread da tela |
| Repository | Classe que isola uma fonte de dados (banco, API, Google) do resto do app |
| Credential Manager | API do Android que mostra a escolha de conta e devolve a credencial |
| Token de identidade (ID token) | "Crachá" digital assinado pelo Google (formato JWT) que diz quem é a pessoa |
| FirebaseAuth | Serviço do Google que confere o token e mantém a pessoa logada |
| Sessão | Registro de que alguém está logado, guardado entre aberturas do app |
| SharedPreferences | Armazenamento chave-valor simples do Android (aqui, a sessão) |
| SQLite / `SQLiteOpenHelper` | Banco de dados dentro do celular / classe que cria e atualiza esse banco |
| `ALTER TABLE` | Comando SQL que muda uma tabela sem apagar os dados (usado na versão 2 do banco) |
| Firestore | Banco de documentos na nuvem do Firebase |
| Cache | Cópia da última resposta da API, usada quando não há internet |
| API REST / JSON | Servidor que responde pedidos HTTP (`GET`, `POST`...) com dados em texto JSON |
| HTTP 201 / 409 | Reserva criada / conflito (mesa já reservada) |
| Render | Hospedagem gratuita dos dois servidores; dorme sem uso e leva cerca de 1 min para acordar |
| osmdroid / Esri World Street Map | Biblioteca de mapas para Android / mapa de ruas gratuito, sem chave |
| Overlay / Marker | Camada desenhada por cima do mapa / pino de um restaurante |
| Intent | Pedido do Android para abrir outro app (Google Maps, Waze) |
| `imePadding()` / Toast | Espaço reservado para o teclado / aviso curto que some sozinho |
| BuildConfig | Classe gerada pelo Gradle com constantes de compilação |
| SHA-1 / SHA-256 | Impressões digitais do certificado que assina o APK |
| Keystore | Arquivo com a chave de assinatura; o de debug fica em `~/.android/debug.keystore` |

## Referências

- ANDROID DEVELOPERS. *Jetpack Compose*. Disponível em: [https://developer.android.com/compose](https://developer.android.com/compose). Acesso em: 30 nov. 2026.
- ANDROID DEVELOPERS. *Credential Manager*. Disponível em: [https://developer.android.com/identity/sign-in/credential-manager](https://developer.android.com/identity/sign-in/credential-manager). Acesso em: 30 nov. 2026.
- FIREBASE. *Firebase Authentication e Cloud Firestore*. Disponível em: [https://firebase.google.com/docs](https://firebase.google.com/docs). Acesso em: 30 nov. 2026.
- OSMDROID. *osmdroid: OpenStreetMap-Tools for Android*. Disponível em: [https://github.com/osmdroid/osmdroid](https://github.com/osmdroid/osmdroid). Acesso em: 30 nov. 2026.

---

[Relatório](README.md) · [Guia técnico](N2_PROGRAMACAO_DISPOSITIVOS_MOVEIS.md) · [Roteiro da apresentação](ROTEIRO.md) · [Página inicial](../../README.md)
