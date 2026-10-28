package br.edu.novaroma.rotadosabor.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.edu.novaroma.rotadosabor.model.Categoria
import br.edu.novaroma.rotadosabor.model.DadosRestaurantes
import br.edu.novaroma.rotadosabor.model.Restaurante
import br.edu.novaroma.rotadosabor.state.AppState

// HOME — lista de restaurantes com filtro por categoria
// ← aba "Home" (1ª tela após o login) | toque num card → Detalhes
@Composable
fun HomeScreen(
    restaurantes: List<Restaurante>,
    appState: AppState,
    onAbrirDetalhes: (id: String) -> Unit
) {
    // Filtro escolhido (null = todos)
    var categoriaSelecionada by remember { mutableStateOf<Categoria?>(null) }

    val listaFiltrada = if (categoriaSelecionada == null) {
        restaurantes
    } else {
        restaurantes.filter { it.categoria == categoriaSelecionada }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Cabeçalho: logo + nome + frase
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LogoRotaDoSabor(largura = 44.dp, descricao = null)
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    "Rota do Sabor",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    "Onde comer bem em Recife hoje?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Chips de categoria → FiltroDeCategorias.kt
        FiltroDeCategorias(
            selecionada = categoriaSelecionada,
            onSelecionar = { categoriaSelecionada = it }
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(listaFiltrada, key = { it.id }) { restaurante ->
                CartaoDeRestaurante(
                    restaurante = restaurante,
                    favorito = appState.isFavorito(restaurante.id),
                    onClique = { onAbrirDetalhes(restaurante.id) },
                    onFavoritar = { appState.alternarFavorito(restaurante.id) }
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Tela Home")
@Composable
fun HomeScreenPreview() {
    HomeScreen(
        restaurantes = DadosRestaurantes.lista,
        appState = AppState(),
        onAbrirDetalhes = {}
    )
}
