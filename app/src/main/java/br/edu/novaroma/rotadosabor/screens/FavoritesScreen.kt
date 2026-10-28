package br.edu.novaroma.rotadosabor.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.edu.novaroma.rotadosabor.model.DadosRestaurantes
import br.edu.novaroma.rotadosabor.model.Restaurante
import br.edu.novaroma.rotadosabor.state.AppState

// FAVORITOS — só os restaurantes marcados com coração (AppState.favoritos)
// ← aba "Favoritos" | toque num card → Detalhes
@Composable
fun FavoritesScreen(
    restaurantes: List<Restaurante>,
    appState: AppState,
    onAbrirDetalhes: (id: String) -> Unit
) {
    val favoritos = restaurantes.filter { appState.isFavorito(it.id) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp)
    ) {
        Text(
            "Favoritos",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (favoritos.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.FavoriteBorder,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Você ainda não tem favoritos.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(favoritos, key = { it.id }) { restaurante ->
                    CartaoDeRestaurante(
                        restaurante = restaurante,
                        favorito = true,
                        onClique = { onAbrirDetalhes(restaurante.id) },
                        onFavoritar = { appState.alternarFavorito(restaurante.id) }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Tela Favoritos")
@Composable
fun FavoritesScreenPreview() {
    FavoritesScreen(
        restaurantes = DadosRestaurantes.lista,
        appState = AppState(),
        onAbrirDetalhes = {}
    )
}
