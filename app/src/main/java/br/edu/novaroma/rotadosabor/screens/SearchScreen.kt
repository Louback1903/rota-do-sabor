package br.edu.novaroma.rotadosabor.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import br.edu.novaroma.rotadosabor.model.DadosRestaurantes
import br.edu.novaroma.rotadosabor.model.Restaurante
import br.edu.novaroma.rotadosabor.state.AppState

// BUSCA — filtra por nome, categoria ou bairro enquanto digita
// ← aba "Busca" | toque num card → Detalhes
@Composable
fun SearchScreen(
    restaurantes: List<Restaurante>,
    appState: AppState,
    onAbrirDetalhes: (id: String) -> Unit
) {
    var termo by remember { mutableStateOf("") }

    val resultado = if (termo.isBlank()) {
        restaurantes
    } else {
        restaurantes.filter {
            it.nome.contains(termo, ignoreCase = true) ||
                it.categoria.rotulo.contains(termo, ignoreCase = true) ||
                it.bairro.contains(termo, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp)
    ) {
        Text(
            "Buscar",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = termo,
            onValueChange = { termo = it },
            label = { Text("Nome, categoria ou bairro") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (resultado.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "Nenhum resultado para \"$termo\".",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(resultado, key = { it.id }) { restaurante ->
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
}

@Preview(showBackground = true, name = "Tela Busca")
@Composable
fun SearchScreenPreview() {
    SearchScreen(
        restaurantes = DadosRestaurantes.lista,
        appState = AppState(),
        onAbrirDetalhes = {}
    )
}
