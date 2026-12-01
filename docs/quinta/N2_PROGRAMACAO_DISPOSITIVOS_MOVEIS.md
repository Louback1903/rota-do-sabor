# Guia técnico do app: Rota do Sabor (N2)

[Relatório](README.md) · [Guia técnico](N2_PROGRAMACAO_DISPOSITIVOS_MOVEIS.md) · [Roteiro da apresentação](ROTEIRO.md) · [Página inicial](../../README.md)

**Objetivo:** mostrar, no nível do código, como cada requisito da N2 foi feito no app Android, e como compilar e configurar o projeto.

Em linguagem simples: este guia é o "mapa do código". Para cada pedido do professor (login Google, sessão, APIs, SQLite, Firebase, mapas) ele diz qual arquivo e qual função fazem o trabalho e qual teste confere. Termos técnicos estão no [glossário do relatório](README.md).

## Resumo

| Campo | Valor |
|---|---|
| Versão | 2.3.1 (`versionCode` 9), 30/11/2026 |
| Pacote / `applicationId` | `br.edu.novaroma.rotadosabor` |
| Linguagem | Kotlin 2.2.10, bytecode Java 11 |
| UI | Jetpack Compose (BOM 2024.09.00) + Material 3 |
| SDK | `minSdk` 24, `targetSdk` 36, `compileSdk` 36 (`minorApiLevel` 1) |
| Build | AGP 9.1.0, Gradle Kotlin DSL, version catalog |
| Telas | 11 rotas |
| Permissões | Declaradas no app: `INTERNET`, `ACCESS_NETWORK_STATE`; as bibliotecas acrescentam no manifesto final `USE_BIOMETRIC`/`USE_FINGERPRINT` (Credential Manager) e `READ_GSERVICES` (Firebase); nenhuma de localização |
| Testes | 45 `@Test` em 5 classes (`app/src/test`) |
| Raiz do código | `app/src/main/java/br/edu/novaroma/rotadosabor/` |
| Repositório | [github.com/Louback1903/rota-do-sabor](https://github.com/Louback1903/rota-do-sabor) |
| Relatório da cadeira | [README.md](README.md) (pedido x entrega, telas, dependências, glossário) |
| Roteiro da apresentação | [ROTEIRO.md](ROTEIRO.md) (demonstração de 03/12/2026 e plano B) |

Caminhos sem prefixo abaixo são relativos à raiz do código.

## 1. Google Auth

Fluxo do quadro: View ⇄ ViewModel ⇄ AuthRepository → Credential Manager → token de identidade → FirebaseAuth → libera foto, nome e e-mail.

```text
[View]        LoginScreen: ícone do Google ("Continuar com Google")
                 | onLoginSocial(ProvedorSocial.GOOGLE)
                 v                      ^ StateFlow<AuthUiState> (carregando, erro)
[ViewModel]   AuthViewModel.entrarSocial() -> entrarComGoogle()   [viewModelScope.launch]
                 |                      ^ ResultadoLogin
                 v                      |
[Repository]  AuthRepository.entrarComGoogle(activityContext)
                 1. CredentialManager.getCredential(GetSignInWithGoogleOption(webClientId))
                 2. GoogleIdTokenCredential.createFrom(credencial.data).idToken   (token)
                 3. FirebaseAuth.signInWithCredential(GoogleAuthProvider.getCredential(token, null))
                 4. ResultadoLogin.Sucesso(UsuarioAutenticado(uid, nome, email, fotoUrl))
[ViewModel]   SessaoRepository.abrir(Provedor.GOOGLE)  +  callback entrar(Entrada)
[Navegação]   AppNavigation: entrar -> AppViewModel.aoEntrar() -> navigate("home") { popUpTo(0) }
[Nuvem]       AppViewModel.conectarNuvem(uid) -> Firestore usuarios/{uid}
```

| Item | Implementação |
|---|---|
| Arquivos | [auth/AuthRepository.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/auth/AuthRepository.kt), [auth/AuthViewModel.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/auth/AuthViewModel.kt) |
| `webClientId` | Recurso `default_web_client_id`, gerado pelo plugin `google-services` |
| Espera da `Task` | Extensão `Task<T>.aguardar()` com `suspendCancellableCoroutine` ([data/Firebase.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/Firebase.kt)) |
| Estado da tela | `StateFlow<AuthUiState>` (`carregando`, `erro`, `googleReal`) |
| Logout | `FirebaseAuth.signOut()` + `CredentialManager.clearCredentialState()` |
| Sem `google-services.json` | `firebaseConfigurado()` = false: botão Google entra em modo demonstração |
| Pré-requisito | SHA-1 do certificado que assina o APK cadastrado no Firebase (seção 10) |

| `ResultadoLogin` | Origem |
|---|---|
| `Sucesso(UsuarioAutenticado)` | FirebaseAuth devolveu `user` (uid, `displayName`, e-mail, `photoUrl`) |
| `Cancelado` | `GetCredentialCancellationException` |
| `Erro` | `NoCredentialException`, `GetCredentialException` ou outra exceção |
| `NaoConfigurado` | Firebase ausente no build |

O ID token do Firebase também é enviado ao serviço de reservas:

```kotlin
fun tokenDoFirebase(context: Context): String?   // getIdToken(false), timeout 10 s
HttpReservasApi(tokenFirebase = { tokenDoFirebase(app) })  // Authorization: Bearer <token>
```

## 2. Sessão do usuário

A sessão do cliente e a do dono são independentes, cada uma em um arquivo de SharedPreferences.

| Sessão | Classe | Armazenamento | Chaves |
|---|---|---|---|
| Cliente | [data/SessaoRepository.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/SessaoRepository.kt) | SharedPreferences `sessao` | `provedor` (`EMAIL`, `GOOGLE`, `*_DEMO`), `inicio` |
| Dono | `SessaoDonoRepository` em [data/SalaoApi.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/SalaoApi.kt) | SharedPreferences `sessao_dono` | `token`, `restauranteId`, `restauranteNome` |
| Google | SDK do Firebase | Interno do FirebaseAuth | `FirebaseAuth.currentUser` |

Validação na abertura (`AuthViewModel`):

```kotlin
val sessaoAtiva = when (sessao.provedor) {
    null -> false
    Provedor.GOOGLE -> auth.usuarioAtual() != null   // exige login vivo no Firebase
    else -> true
}.also { valida -> if (!valida) sessao.encerrar() }
```

| Regra | Onde |
|---|---|
| Rota inicial: `dono` se `donoVm.logado`, `home` se `sessaoAtiva`, senão `login` | `AppNavigation` |
| Sessão Google reaberta: `appVm.retomarNuvem(uid)` e `sincronizarReservas()` | `LaunchedEffect(Unit)` em `AppNavigation` |
| Entrar e sair limpam a pilha: `navigate(...) { popUpTo(0) }` | `AppNavigation` |
| Sair apaga dados locais (SQLite), mantém a nuvem | `ArmazenamentoCombinado.limpar()` |
| Sessão do dono vencida (401) volta a `dono_login` | `DonoViewModel.comServidor()` |

## 3. Consumo de APIs

Cliente HTTP próprio com `HttpURLConnection` e `org.json`, sem Retrofit; toda chamada roda em `Dispatchers.IO`.

### 3.1 API do catálogo (FastAPI)

| Item | Valor |
|---|---|
| Classe | [data/RestauranteRepository.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/RestauranteRepository.kt) |
| Endpoint | `GET https://rota-do-sabor-api.onrender.com/restaurantes` |
| Timeouts | conexão 15 s, leitura 45 s |
| Retry | 3 tentativas, espera 2 s e 4 s |
| Fallback | API → cache SQLite (`cache_api`) → lista fixa `DadosRestaurantes` |
| Resultado | `ResultadoRestaurantes(lista, origem)`, `OrigemDados` = `API`, `CACHE`, `LOCAL` |
| Parse | `converter(json, locais)`: mantém ordem e coordenadas locais; descarta categoria desconhecida |

| `OrigemDados` | Texto na Home |
|---|---|
| `API` | "Lista atualizada pelo servidor" |
| `CACHE` | "Sem conexão: mostrando a última lista salva" |
| `LOCAL` | "Sem conexão: mostrando a lista do app" |

Com origem diferente de `API`, a Home exibe o botão "Tentar de novo" (`AppViewModel.atualizarRestaurantes()`).

### 3.2 Serviço de reservas (Render)

| Item | Valor |
|---|---|
| Classes | [data/ReservasApi.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/ReservasApi.kt), [data/SalaoApi.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/SalaoApi.kt), [data/ReservaRepository.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/ReservaRepository.kt) |
| URL base | `BuildConfig.SERVIDOR_URL` = `https://rota-do-sabor-reservas-b0yd.onrender.com` (padrão) |
| Timeout | 8 s em `HttpReservasApi` e `SalaoApi` |
| Wake-up | `acordarServidor()`: `GET /saude`, timeout 90 s, chamado no `init` do `AppViewModel` |
| Retry | `comRetry()` em [data/Resiliencia.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/Resiliencia.kt): 3 tentativas, 400 ms e 800 ms, só para `FalhaDeRede` |

| Método e rota | Uso | Chamador |
|---|---|---|
| `GET /saude` | Acordar o serviço | `AppViewModel.init` |
| `GET /restaurantes/{id}/mesas?data=&horario=` | Planta com mesas reservadas | Cliente |
| `POST /reservas` | Criar reserva | Cliente |
| `GET /reservas?usuario=` | Reservas da conta | Cliente |
| `DELETE /reservas/{id}?usuario=` | Cancelar reserva | Cliente |
| `POST /dono/login` | Login do restaurante | Dono |
| `GET /dono/painel?data=` | Reservas do dia e mesas | Dono |
| `PUT /dono/mesas` | Salvar planta inteira | Dono |
| `PATCH /dono/mesas/{id}` | Marcar mesa ocupada (`esperaMin`) | Dono |
| `DELETE /dono/reservas/{id}` | Restaurante cancela reserva | Dono |
| `POST /dono/sair` | Encerrar sessão do dono | Dono |

| Cabeçalho | Valor | Quando |
|---|---|---|
| `X-API-Key` | `BuildConfig.API_KEY` | Toda chamada (`chamarServidor`) |
| `Authorization: Bearer` | ID token do Firebase | Cliente logado com Google |
| `Idempotency-Key` | UUID gerado uma vez por clique | `POST /reservas`, reaproveitado no retry |
| `X-Dono-Token` | Token de `POST /dono/login` | Rotas `/dono/*` |

| Resposta HTTP | Tradução no app |
|---|---|
| 200 / 201 em `POST /reservas` | `ResultadoReservar.Confirmada` |
| 409 | `HorarioOcupado` (sem retry) |
| 400 | `Invalida` |
| 401 em reservas | `FalhaDeRede` (chave ou token recusados) |
| 401 em `/dono/*` | `SessaoDoDonoExpirada` |
| 429, 5xx, timeout, `IOException` | `FalhaDeRede`, com retry; ao final `SemConexao` |

## 4. Persistência local (SQLite)

`BancoLocal` estende `SQLiteOpenHelper` e implementa o contrato `Armazenamento` ([state/Armazenamento.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/state/Armazenamento.kt)).

| Tabela | Colunas | Uso |
|---|---|---|
| `perfil` | `id` (= 1), `nome`, `email`, `telefone`, `endereco`, `foto`, `atualizado_em` | Perfil do usuário (linha única); `atualizado_em` = hora da última edição pela pessoa (ms) |
| `favoritos` | `restaurante_id` (PK) | IDs favoritados |
| `reservas` | `id`, `restaurante_id`, `restaurante_nome`, `dia`, `horario`, `mesa`, `pessoas` | Cópia local das reservas |
| `cache_api` | `chave` (PK), `conteudo`, `salvo_em` | Último JSON do catálogo |

| Item | Valor |
|---|---|
| Arquivo | `rotadosabor.db`, versão 2 (2.3.1) |
| Migração | `onUpgrade` 1 → 2: `ALTER TABLE perfil ADD COLUMN atualizado_em INTEGER NOT NULL DEFAULT 0` (mantém os dados); outras versões recriam as tabelas |
| Gravação | `insertWithOnConflict(..., CONFLICT_REPLACE)`; favoritos em transação |
| Quem marca `atualizado_em` | `AppState.salvarPerfil()` ("Salvar dados") e `definirFoto()`; o login não marca |
| Sair | `limpar()` apaga `perfil`, `favoritos`, `reservas`; mantém `cache_api` |
| Ciclo de vida | Criado no `AppViewModel`, fechado em `onCleared()` |

## 5. Persistência em nuvem (Firestore)

`ArmazenamentoCombinado` grava sempre no SQLite e, com `uid` do Google definido, também no Firestore.

| Caminho | Conteúdo | Escrita |
|---|---|---|
| `usuarios/{uid}` | `nome`, `email`, `telefone`, `endereco`, `foto`, `atualizadoEm`, `favoritos` | `set(..., SetOptions.merge())` |
| `usuarios/{uid}/reservas/{id}` | Campos da `Reserva` | `set()` / `delete()` |

| Evento | Comportamento (`AppViewModel.conectarNuvem`) |
|---|---|
| 1º login Google, sem documento | `enviarTudo()` sobe os dados do aparelho |
| Login com documento existente | `juntar(aparelho, nuvem)` em [state/Armazenamento.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/state/Armazenamento.kt): perfil editado mais recente (`atualizadoEm`) vence inteiro; sem data, vale o campo preenchido na nuvem; foto do aparelho tem prioridade; favoritos por união; reservas sem duplicar |
| Depois da junção | `sincronizarReservas()`: o servidor de reservas tem a palavra final |
| Regras | [firebase/firestore.rules](../../firebase/firestore.rules): cada usuário só lê e grava `usuarios/{seu uid}`, com campos validados (inclui `atualizadoEm` inteiro) |

## 6. Mapas

Mapa com osmdroid e fundo de ruas da Esri (sem chave de API) embutido no Compose via `AndroidView`.

| Item | Implementação ([screens/MapaScreen.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/MapaScreen.kt)) |
|---|---|
| Tiles | `RUAS_ESRI`: `OnlineTileSourceBase` para Esri World Street Map (URL na ordem `z/y/x`, zoom 0 a 19), cache em `cacheDir/osmdroid/tiles`; trocado na 2.3.1 porque o CARTO passou a exigir chave |
| `userAgentValue` | `context.packageName` (identifica o app no servidor de tiles) |
| Câmera inicial | zoom 13, centro `(-8.085, -34.90)` |
| Pinos | `Marker` por restaurante com `latitude != 0.0` (ícone `ic_pino_mapa`); toque centraliza (`animateTo`) e abre um `Card` com nome, "categoria • bairro", "Fechar" e "Ver restaurante" → `detalhes/{id}` |
| Nomes | `Overlay` próprio (`RotulosDosPinos`) desenha uma etiqueta branca com o nome abaixo do pino quando `zoomLevelDouble >= 15` (`ZOOM_NOMES`) |
| Ciclo de vida | `DisposableEffect`: `onResume()` / `onPause()` + `onDetach()` |
| Crédito | Texto "Mapa © Esri, HERE, Garmin, © colaboradores do OpenStreetMap" |

"Como chegar" ([screens/ComoChegar.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/ComoChegar.kt)) é um `ModalBottomSheet` com três Intents:

| Opção | Intent principal | Fallback |
|---|---|---|
| Google Maps | `https://www.google.com/maps/dir/?api=1&destination=...` com `setPackage("com.google.android.apps.maps")` | Mesma URL no navegador |
| Waze | `waze://?q=...&navigate=yes` | `https://waze.com/ul?q=...` |
| Outro app | `geo:0,0?q=...` em `Intent.createChooser` | - |

## 7. Área do restaurante parceiro (2.2.0)

Login próprio do dono, sessão por token e painel em duas abas, tudo no mesmo serviço de reservas.

```text
LoginScreen "Sou restaurante parceiro" -> dono_login (DonoLoginScreen)
   DonoViewModel.entrar(email, senha) -> SalaoApi.entrar()  POST /dono/login
   SessaoDonoRepository.abrir(ContaDono(token, restauranteId, restauranteNome))
-> dono (DonoScreen)  TabRow: [Reservas] [Salão e mesas]
```

| Aba | Funções | Chamadas |
|---|---|---|
| Reservas | Escolha do dia, lista de reservas, "Quem reservou" (`Salao.mesasPorCliente`), cancelar com diálogo | `painel()`, `cancelarReserva()` |
| Salão e mesas | `PlantaDoSalao` com arrasto (`detectDragGestures`), adicionar mesa (máx. 40), editar nome e lugares (1 a 20), remover, salvar | `salvarPlanta()` |
| Salão e mesas | Situação agora: Livre ou Ocupada 15/30/45/60 min (só mesa já salva) | `definirEspera()` |

| Item | Implementação |
|---|---|
| Estado | `StateFlow<EstadoDono>` em [viewmodel/DonoViewModel.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/viewmodel/DonoViewModel.kt) |
| Edição da planta | Local até "Salvar planta" (`plantaAlterada = true`); "Atualizar" não descarta mudanças |
| Limites da planta | `Salao.dentroDaPlanta()`: x em 0,07 a 0,93, y em 0,17 a 0,86 |
| Posição de mesa nova | `Salao.posicaoLivre()`: primeiro ponto da grade sem sobreposição |
| Senha do dono | `remember` (não `rememberSaveable`): não é salva na rotação |
| Planta no cliente | `ReservationScreen` reutiliza `PlantaDoSalao`; mesa com `reservada = true` não aceita toque. Sem servidor, mostra a lista de tipos de mesa |
| Conta de teste | [docs/RESTAURANTE_TESTE.md](../RESTAURANTE_TESTE.md) |

## 8. Navegação

`NavHost` em [navigation/AppNavigation.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/navigation/AppNavigation.kt) com três ViewModels obtidos por `viewModel()`.

| Rota | Tela | Barra inferior |
|---|---|---|
| `login`, `cadastro` | Login, Cadastro | Não |
| `home`, `busca`, `mapa`, `favoritos`, `perfil` | Abas principais | Sim ([BottomBar.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/navigation/BottomBar.kt)) |
| `detalhes/{id}`, `reservar/{id}` | Detalhes, Reserva (`NavType.StringType`) | Não |
| `dono_login`, `dono` | Área do restaurante | Não |

## 9. Concorrência e estado

| Mecanismo | Uso |
|---|---|
| `MutableStateFlow` / `StateFlow` | `AppViewModel.restaurantes`, `AuthViewModel.ui`, `DonoViewModel.estado` |
| `collectAsState()` | Leitura dos flows no `AppNavigation` |
| `mutableStateOf` / `mutableStateListOf` | `AppState` (perfil, favoritos, reservas) |
| `viewModelScope.launch` | Todas as operações assíncronas dos ViewModels |
| `withContext(Dispatchers.IO)` | Rede e SQLite fora da main thread |
| `rememberSaveable` | Campos digitados e escolhas sobrevivem à rotação (senhas excluídas) |

## 10. Build e configuração

| `BuildConfig` | Origem | Padrão |
|---|---|---|
| `SERVIDOR_URL` | Propriedade Gradle `servidorUrl` | `https://rota-do-sabor-reservas-b0yd.onrender.com` |
| `API_KEY` | Arquivo `backend-sd/.chave` (fora do Git) | Vazia: o servidor responde 401 |

| Arquivo fora do Git | Efeito se ausente |
|---|---|
| `app/google-services.json` | Plugin `google-services` não é aplicado; Google em modo demonstração |
| `backend-sd/.chave` | `API_KEY` vazia |
| `keystore.properties` | APK de release sem assinatura |

| Tarefa | Comando |
|---|---|
| Testes, lint e APK de debug | `gradlew testDebugUnitTest lintDebug assembleDebug` |
| Instalar no aparelho | `gradlew installDebug` |
| Usar servidor local (demonstração no PC) | `gradlew installDebug -PservidorUrl=http://127.0.0.1:3000` + `adb reverse tcp:3000 tcp:3000` |
| Subir o serviço local | `npm run cluster` em `backend-sd/` |
| Impressões digitais | `gradlew signingReport` |

| Firebase | Configuração |
|---|---|
| Projeto | "Rota do Sabor", plano Spark |
| App Android | `br.edu.novaroma.rotadosabor` |
| Authentication | Provedor Google ativo |
| Firestore | Região `southamerica-east1` |
| SHA-1 (debug) | `22:63:91:C5:7E:1B:44:48:B9:DB:11:39:02:1D:68:9A:73:3E:25:07` |
| SHA-256 (debug) | `8D:58:FE:EF:84:44:E0:C5:97:9D:E3:CA:3B:54:27:3D:F8:CD:CC:70:A9:55:0A:20:63:0C:C7:64:8A:F9:A9:BA` |
| SHA-1 (release) | `B8:2B:41:C3:0D:2A:44:F6:C3:5B:D0:6B:26:60:DF:F8:EE:AD:51:59` |
| SHA-256 (release) | `7D:6F:7F:A8:C5:CD:F5:4F:26:06:13:5F:A7:E6:30:F3:6F:42:A4:6B:DF:43:32:A1:0D:51:DE:E4:86:B2:23:D9` |
| Confirmação do cadastro | As 4 impressões (debug e release) estão no Firebase (conferido no console do Firebase em 01/12/2026); as de release batem com o APK de release (`apksigner`). O `app/google-services.json` local é de antes do cadastro da release e lista só o debug; o login não depende disso (usa o client ID web) |
| APK distribuído | O APK distribuído é o 2.3.1 de debug porque os testadores já têm o debug instalado: trocar para o de release exige desinstalar (assinaturas diferentes) |

Como obter as impressões digitais (os dois métodos do quadro dão o mesmo valor):

| Método | Passos |
|---|---|
| 1. Gradle | `gradlew signingReport` no terminal (ou painel Gradle → `signingReport`); copiar SHA1 e SHA-256 da variante `debug` |
| 2. Keystore Explorer | Abrir `~/.android/debug.keystore` (Windows: `C:\Users\<usuário>\.android\debug.keystore`), senha padrão `android`, alias `androiddebugkey` |
| Cadastro | Console do Firebase → Configurações do projeto → app Android → "Adicionar impressão digital"; depois baixar de novo o `google-services.json` para `app/` |
| Conferência | `apksigner verify --print-certs RotaDoSabor-2.3.1.apk` mostra o certificado "Android Debug" com o SHA-1 acima (01/12/2026) |

Atenção: o `debug.keystore` é de cada PC. APK de debug gerado em outro computador tem outro SHA-1, e o login Google falha até essa impressão ser cadastrada. Assinatura de release: [DEPLOY.md](../segunda/DEPLOY.md).

## 11. Testes por requisito

Execução local em 30/11/2026: 45 testes, 0 falhas (`testDebugUnitTest`).

| Requisito | Testes |
|---|---|
| Google Auth | `http_comLoginGoogleEnviaOTokenDoFirebaseEAChaveDoApp`, `http_contaLocalNaoEnviaAuthorization`, `loginComGoogleUsaAFotoDaContaSoSeNaoHouverFoto` |
| Sessão | `login_guardaEmailENome`, `logout_limpaTudo`, `sairApagaOsDadosDoAparelho` |
| APIs (catálogo) | `converterApiMantemOrdemECoordenadasLocais`, `converterIgnoraCategoriaDesconhecidaERespostaInvalida` |
| APIs (reservas) | `retry_*` (3), `reservar_*` (4), `reservasDoUsuario_semServidorDevolveNull`, `cancelar_confirmaNoServidorEInformaFalhaSemConexao`, `appState_*` (2) |
| SQLite (via `Armazenamento`) | `dadosSobrevivemAFecharEAbrirOApp`, `novaReservaContinuaANumeracaoSalva` |
| Firestore (junção) | `juntarAparelhoENuvemNaoPerdeNada`, `juntarNaoDuplicaReservaIgual`, `substituirPorDadosDaNuvemTrocaTudo`, `juntarUsaOPerfilMaisRecente` |
| Mapas | `todosOsRestaurantesTemCoordenadasNoRecife` |
| Área do restaurante | 7 testes em `SalaoTest` (resumo, mesas por cliente, nome, limites, posição livre) |

Os testes de persistência usam um `Armazenamento` em memória, e os de HTTP usam `com.sun.net.httpserver.HttpServer` local. `SQLiteOpenHelper`, Credential Manager e osmdroid foram verificados no Galaxy A25 (Android 16), não em teste unitário.

---

[Relatório](README.md) · [Guia técnico](N2_PROGRAMACAO_DISPOSITIVOS_MOVEIS.md) · [Roteiro da apresentação](ROTEIRO.md) · [Página inicial](../../README.md)
