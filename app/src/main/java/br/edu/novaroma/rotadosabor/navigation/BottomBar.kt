package br.edu.novaroma.rotadosabor.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState

// Uma aba da barra: rota de destino + texto + ícone
private data class ItemDeNavegacao(
    val rota: String,
    val rotulo: String,
    val icone: ImageVector
)

// As 5 abas → rotas definidas em AppNavigation
private val itensDaBarra = listOf(
    ItemDeNavegacao("home", "Home", Icons.Default.Home),
    ItemDeNavegacao("busca", "Busca", Icons.Default.Search),
    ItemDeNavegacao("mapa", "Mapa", Icons.Default.Map),
    ItemDeNavegacao("favoritos", "Favoritos", Icons.Default.Favorite),
    ItemDeNavegacao("perfil", "Perfil", Icons.Default.Person)
)

// BARRA INFERIOR — troca entre Home, Busca, Mapa, Favoritos e Perfil
// ← desenhada por AppNavigation (some em Login, Cadastro, Detalhes e Reservar)
@Composable
fun BarraDeNavegacaoInferior(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destinoAtual = backStackEntry?.destination

    NavigationBar {
        itensDaBarra.forEach { item ->
            val selecionado = destinoAtual?.hierarchy?.any { it.route == item.rota } == true
            NavigationBarItem(
                selected = selecionado,
                onClick = {
                    if (!selecionado && item.rota == "home") {
                        // Home volta direto à lista de restaurantes, sem restaurar estado salvo:
                        // antes, depois de "Ver minhas reservas" a aba Home reabria o Perfil (CM-013)
                        if (!navController.popBackStack("home", inclusive = false)) {
                            navController.navigate("home") { launchSingleTop = true }
                        }
                    } else if (!selecionado) {
                        navController.navigate(item.rota) {
                            // Volta até "home" em vez de empilhar abas
                            popUpTo("home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                // Sem descrição no ícone: o texto da aba já é lido
                icon = { Icon(item.icone, contentDescription = null) },
                label = { Text(item.rotulo) }
            )
        }
    }
}
