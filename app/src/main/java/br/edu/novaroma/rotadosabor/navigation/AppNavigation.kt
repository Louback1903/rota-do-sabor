package br.edu.novaroma.rotadosabor.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.edu.novaroma.rotadosabor.model.DadosRestaurantes
import br.edu.novaroma.rotadosabor.screens.DetailsScreen
import br.edu.novaroma.rotadosabor.screens.FavoritesScreen
import br.edu.novaroma.rotadosabor.screens.HomeScreen
import br.edu.novaroma.rotadosabor.screens.LoginScreen
import br.edu.novaroma.rotadosabor.screens.ProfileScreen
import br.edu.novaroma.rotadosabor.screens.RegisterScreen
import br.edu.novaroma.rotadosabor.screens.ReservationScreen
import br.edu.novaroma.rotadosabor.screens.SearchScreen
import br.edu.novaroma.rotadosabor.state.AppState

// Rotas que mostram a barra inferior (BottomBar.kt)
private val ROTAS_COM_BARRA_INFERIOR = setOf("home", "busca", "favoritos", "perfil")

// NAVEGAÇÃO — mapa de todas as telas do app
// ← chamada por MainActivity | cria o AppState | liga: login → cadastro/home → busca/detalhes/reservar/favoritos/perfil
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    // Estado único compartilhado por todas as telas (state/AppState.kt)
    val appState = remember { AppState() }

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
                    restaurantes = DadosRestaurantes.lista,
                    appState = appState,
                    onAbrirDetalhes = { id -> navController.navigate("detalhes/$id") }
                )
            }

            // BUSCA → detalhes/{id}
            composable("busca") {
                SearchScreen(
                    restaurantes = DadosRestaurantes.lista,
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
                val restaurante = DadosRestaurantes.lista.find { it.id == id }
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
                val restaurante = DadosRestaurantes.lista.find { it.id == id }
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
                    restaurantes = DadosRestaurantes.lista,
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
