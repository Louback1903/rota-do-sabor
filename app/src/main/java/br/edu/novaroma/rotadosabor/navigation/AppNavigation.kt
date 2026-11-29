package br.edu.novaroma.rotadosabor.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.edu.novaroma.rotadosabor.auth.AuthViewModel
import br.edu.novaroma.rotadosabor.auth.Entrada
import br.edu.novaroma.rotadosabor.screens.AcoesDoDono
import br.edu.novaroma.rotadosabor.screens.DetailsScreen
import br.edu.novaroma.rotadosabor.screens.DonoLoginScreen
import br.edu.novaroma.rotadosabor.screens.DonoScreen
import br.edu.novaroma.rotadosabor.screens.FavoritesScreen
import br.edu.novaroma.rotadosabor.screens.HomeScreen
import br.edu.novaroma.rotadosabor.screens.LoginScreen
import br.edu.novaroma.rotadosabor.screens.MapaScreen
import br.edu.novaroma.rotadosabor.screens.ProfileScreen
import br.edu.novaroma.rotadosabor.screens.RegisterScreen
import br.edu.novaroma.rotadosabor.screens.ReservationScreen
import br.edu.novaroma.rotadosabor.screens.SearchScreen
import br.edu.novaroma.rotadosabor.viewmodel.AppViewModel
import br.edu.novaroma.rotadosabor.viewmodel.DonoViewModel

// Rotas que mostram a barra inferior (BottomBar.kt)
private val ROTAS_COM_BARRA_INFERIOR = setOf("home", "busca", "mapa", "favoritos", "perfil")

// NAVEGAÇÃO — mapa de todas as telas do app
// ← chamada por MainActivity | usa AuthViewModel (login/sessão) e AppViewModel (dados)
// liga: login → cadastro/home → busca/mapa/detalhes/reservar/favoritos/perfil
//       login → "Sou restaurante" → dono_login → dono (painel do restaurante, DonoViewModel)
@Composable
fun AppNavigation(
    authVm: AuthViewModel = viewModel(),
    appVm: AppViewModel = viewModel(),
    donoVm: DonoViewModel = viewModel()
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val appState = appVm.appState
    val estado by appVm.restaurantes.collectAsState()
    val authUi by authVm.ui.collectAsState()
    val dono by donoVm.estado.collectAsState()

    // Sessão salva → abre direto na Home (cliente) ou no painel (restaurante); sem sessão → Login
    val inicio = when {
        donoVm.logado -> "dono"
        authVm.sessaoAtiva -> "home"
        else -> "login"
    }
    LaunchedEffect(Unit) {
        if (donoVm.logado) donoVm.carregar()
        authVm.uidSessaoGoogle?.let { appVm.retomarNuvem(it) }
        if (authVm.sessaoAtiva) appVm.sincronizarReservas() // SEXTA: reservas da conta no servidor
    }

    // Rota atual → decide se a barra inferior aparece
    val backStackEntry by navController.currentBackStackEntryAsState()
    val rotaAtual = backStackEntry?.destination?.route
    val mostrarBarraInferior = rotaAtual in ROTAS_COM_BARRA_INFERIOR

    // Sessão do restaurante venceu no meio do uso → volta para o login do restaurante
    LaunchedEffect(dono.conta, rotaAtual) {
        if (dono.conta == null && rotaAtual == "dono") navController.navigate("dono_login") { popUpTo(0) }
    }

    // Depois de entrar: grava a pessoa (AppViewModel) e tira login/cadastro da pilha
    val entrar: (Entrada) -> Unit = { entrada ->
        appVm.aoEntrar(entrada)
        navController.navigate("home") { popUpTo(0) }
    }
    val abrirDetalhes: (String) -> Unit = { id -> navController.navigate("detalhes/$id") }

    Scaffold(
        bottomBar = {
            if (mostrarBarraInferior) {
                BarraDeNavegacaoInferior(navController)
            }
        }
    ) { paddingDoScaffold ->
        NavHost(
            navController = navController,
            startDestination = inicio,
            modifier = Modifier.padding(paddingDoScaffold)
        ) {
            // LOGIN → home | cadastro
            composable("login") {
                LoginScreen(
                    carregando = authUi.carregando,
                    erro = authUi.erro,
                    onLoginSucesso = { email -> entrar(authVm.entrarComEmail(email)) },
                    onIrParaCadastro = {
                        authVm.limparErro()
                        navController.navigate("cadastro")
                    },
                    onLoginSocial = { provedor -> authVm.entrarSocial(provedor, context, entrar) },
                    onSouRestaurante = { navController.navigate("dono_login") }
                )
            }

            // LOGIN DO RESTAURANTE → painel | volta ao login de clientes
            composable("dono_login") {
                DonoLoginScreen(
                    entrando = dono.entrando,
                    erro = dono.erroLogin,
                    onEntrar = { email, senha ->
                        donoVm.entrar(email, senha) { navController.navigate("dono") { popUpTo(0) } }
                    },
                    onVoltar = {
                        if (!navController.popBackStack()) navController.navigate("login") { popUpTo(0) }
                    }
                )
            }

            // PAINEL DO RESTAURANTE (reservas + salão) → login (ao sair)
            composable("dono") {
                DonoScreen(
                    estado = dono,
                    dias = donoVm.dias,
                    acoes = AcoesDoDono(
                        atualizar = donoVm::carregar,
                        escolherDia = donoVm::escolherDia,
                        cancelarReserva = donoVm::cancelarReserva,
                        moverMesa = donoVm::moverMesa,
                        adicionarMesa = donoVm::adicionarMesa,
                        editarMesa = donoVm::editarMesa,
                        removerMesa = donoVm::removerMesa,
                        definirEspera = donoVm::definirEspera,
                        salvarPlanta = donoVm::salvarPlanta,
                        sair = {
                            donoVm.sair()
                            navController.navigate("login") { popUpTo(0) }
                        }
                    )
                )
            }

            // CADASTRO → home (já entra logado) | volta ao login
            composable("cadastro") {
                RegisterScreen(
                    onCadastroSucesso = { nome, email -> entrar(authVm.cadastrar(nome, email)) },
                    onVoltarParaLogin = { navController.popBackStack() }
                )
            }

            // HOME → detalhes/{id}
            composable("home") {
                HomeScreen(
                    restaurantes = estado.lista,
                    appState = appState,
                    origem = estado.origem,
                    carregando = estado.carregando,
                    onTentarDeNovo = appVm::atualizarRestaurantes,
                    onAbrirDetalhes = abrirDetalhes
                )
            }

            // BUSCA → detalhes/{id}
            composable("busca") {
                SearchScreen(
                    restaurantes = estado.lista,
                    appState = appState,
                    onAbrirDetalhes = abrirDetalhes
                )
            }

            // MAPA → detalhes/{id}
            composable("mapa") {
                MapaScreen(restaurantes = estado.lista, onAbrirDetalhes = abrirDetalhes)
            }

            // DETALHES (sem barra inferior) → reservar/{id} | volta
            composable(
                route = "detalhes/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { entrada ->
                val id = entrada.arguments?.getString("id") ?: ""
                DetailsScreen(
                    restaurante = appVm.restaurante(id),
                    appState = appState,
                    onVoltar = { navController.popBackStack() },
                    onReservar = { navController.navigate("reservar/$id") }
                )
            }

            // RESERVAR (sem barra inferior) → perfil (ao confirmar) | volta
            composable(
                route = "reservar/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { entrada ->
                val id = entrada.arguments?.getString("id") ?: ""
                ReservationScreen(
                    restaurante = appVm.restaurante(id),
                    appState = appState,
                    onVoltar = { navController.popBackStack() },
                    onConfirmada = {
                        navController.navigate("perfil") {
                            popUpTo("home")
                            launchSingleTop = true
                        }
                    },
                    reservar = { dia, horario, mesa -> appVm.reservar(appVm.restaurante(id)!!, dia, horario, mesa) },
                    carregarMesas = { dia, horario -> appVm.mesasDoSalao(id, dia, horario) }
                )
            }

            // FAVORITOS → detalhes/{id}
            composable("favoritos") {
                FavoritesScreen(
                    restaurantes = estado.lista,
                    appState = appState,
                    onAbrirDetalhes = abrirDetalhes
                )
            }

            // PERFIL → login (ao sair)
            composable("perfil") {
                ProfileScreen(
                    appState = appState,
                    sincronizandoNuvem = appVm.sincronizandoNuvem,
                    onSair = { sair(authVm, appVm, navController) },
                    cancelar = appVm::cancelarReserva
                )
            }
        }
    }
}

// Sair: encerra a sessão (Google/Firebase), apaga os dados do aparelho e esvazia a pilha de telas
private fun sair(authVm: AuthViewModel, appVm: AppViewModel, navController: NavHostController) {
    authVm.sair()
    appVm.aoSair()
    navController.navigate("login") { popUpTo(0) }
}
