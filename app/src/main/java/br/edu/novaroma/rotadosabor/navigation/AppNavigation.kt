package br.edu.novaroma.rotadosabor.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.edu.novaroma.rotadosabor.BuildConfig
import br.edu.novaroma.rotadosabor.data.ApiRotaDoSabor
import br.edu.novaroma.rotadosabor.data.SincronizadorReservas
import br.edu.novaroma.rotadosabor.screens.DetailsScreen
import br.edu.novaroma.rotadosabor.screens.FavoritesScreen
import br.edu.novaroma.rotadosabor.screens.HomeScreen
import br.edu.novaroma.rotadosabor.screens.LoginScreen
import br.edu.novaroma.rotadosabor.screens.ProfileScreen
import br.edu.novaroma.rotadosabor.screens.RegisterScreen
import br.edu.novaroma.rotadosabor.screens.ReservationScreen
import br.edu.novaroma.rotadosabor.screens.SearchScreen
import br.edu.novaroma.rotadosabor.state.AppState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Rotas que mostram a barra inferior (BottomBar.kt)
private val ROTAS_COM_BARRA_INFERIOR = setOf("home", "busca", "favoritos", "perfil")

// NAVEGAÇÃO — mapa de todas as telas do app
// ← chamada por MainActivity | cria o AppState | liga: login → cadastro/home → busca/detalhes/reservar/favoritos/perfil
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    // Estado único compartilhado por todas as telas (state/AppState.kt)
    val appState = remember { AppState() }

    // Servidor (backend/): lista de restaurantes e reservas. Sem internet, o app segue com os dados do aparelho.
    val escopo = rememberCoroutineScope()
    val api = remember { ApiRotaDoSabor(BuildConfig.API_URL) }
    val sincronizador = remember {
        SincronizadorReservas(api, appState, escopo).also { appState.remotas = it }
    }
    LaunchedEffect(Unit) {
        val doServidor = withContext(Dispatchers.IO) { api.restaurantes() }
        if (doServidor != null) appState.atualizarRestaurantes(doServidor)
    }
    // Ao entrar numa conta, traz as reservas dela que estão no servidor
    LaunchedEffect(appState.emailUsuario) {
        if (appState.emailUsuario.isNotBlank()) sincronizador.carregar(appState.emailUsuario)
    }

    // Rota atual → decide se a barra inferior aparece
    val backStackEntry by navController.currentBackStackEntryAsState()
    val rotaAtual = backStackEntry?.destination?.route
    val mostrarBarraInferior = rotaAtual in ROTAS_COM_BARRA_INFERIOR

    Scaffold(
        bottomBar = {
            if (mostrarBarraInferior) {
                BarraDeNavegacaoInferior(navController)
            }
        }
    ) { paddingDoScaffold ->
        NavHost(
            navController = navController,
            startDestination = "login",
            modifier = Modifier.padding(paddingDoScaffold)
        ) {
            // LOGIN → home | cadastro
            composable("login") {
                LoginScreen(
                    onLoginSucesso = { email ->
                        appState.login(email = email)
                        // Tira o login da pilha: voltar não retorna a ele
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onIrParaCadastro = { navController.navigate("cadastro") },
                    onLoginSocial = { provedor ->
                        // Simulado: conta de exemplo do provedor
                        appState.login(
                            email = "conta@${provedor.rotulo.lowercase()}.exemplo",
                            nome = "Conta ${provedor.rotulo}"
                        )
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                )
            }

            // CADASTRO → home (já entra logado) | volta ao login
            composable("cadastro") {
                RegisterScreen(
                    onCadastroSucesso = { nome, email ->
                        appState.login(email = email, nome = nome)
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onVoltarParaLogin = { navController.popBackStack() }
                )
            }

            // HOME → detalhes/{id}
            composable("home") {
                HomeScreen(
                    restaurantes = appState.restaurantes,
                    appState = appState,
                    onAbrirDetalhes = { id -> navController.navigate("detalhes/$id") }
                )
            }

            // BUSCA → detalhes/{id}
            composable("busca") {
                SearchScreen(
                    restaurantes = appState.restaurantes,
                    appState = appState,
                    onAbrirDetalhes = { id -> navController.navigate("detalhes/$id") }
                )
            }

            // DETALHES (sem barra inferior) → reservar/{id} | volta
            composable(
                route = "detalhes/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { entrada ->
                val id = entrada.arguments?.getString("id") ?: ""
                val restaurante = appState.restaurantes.find { it.id == id }
                DetailsScreen(
                    restaurante = restaurante,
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
                val restaurante = appState.restaurantes.find { it.id == id }
                ReservationScreen(
                    restaurante = restaurante,
                    appState = appState,
                    onVoltar = { navController.popBackStack() },
                    onConfirmada = {
                        navController.navigate("perfil") {
                            popUpTo("home")
                            launchSingleTop = true
                        }
                    }
                )
            }

            // FAVORITOS → detalhes/{id}
            composable("favoritos") {
                FavoritesScreen(
                    restaurantes = appState.restaurantes,
                    appState = appState,
                    onAbrirDetalhes = { id -> navController.navigate("detalhes/$id") }
                )
            }

            // PERFIL → login (ao sair)
            composable("perfil") {
                ProfileScreen(
                    appState = appState,
                    onSair = {
                        appState.logout()
                        // popUpTo(0) esvazia a pilha toda
                        navController.navigate("login") {
                            popUpTo(0)
                        }
                    }
                )
            }
        }
    }
}
