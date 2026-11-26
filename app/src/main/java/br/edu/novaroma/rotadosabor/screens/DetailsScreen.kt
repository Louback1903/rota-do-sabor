package br.edu.novaroma.rotadosabor.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EventSeat
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.edu.novaroma.rotadosabor.model.DadosRestaurantes
import br.edu.novaroma.rotadosabor.model.Fotos
import br.edu.novaroma.rotadosabor.model.Restaurante
import br.edu.novaroma.rotadosabor.state.AppState

// DETALHES — perfil de um restaurante
// ← vem de Home/Busca/Favoritos (rota "detalhes/{id}") | "Reservar mesa" → ReservationScreen | "Como chegar" → ComoChegar.kt
@Composable
fun DetailsScreen(
    restaurante: Restaurante?,
    appState: AppState,
    onVoltar: () -> Unit,
    onReservar: () -> Unit
) {
    val context = LocalContext.current
    var mostrarComoChegar by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        // Barra de topo → volta para a tela anterior
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onVoltar) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
            }
            Text(
                "Detalhes",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (restaurante == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "Estabelecimento não encontrado.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            return@Column
        }

        // Capa → foto de Fotos.kt, ou cor da categoria se não houver foto
        val capa = remember(restaurante.id) { Fotos.capa(context, restaurante) }
        val galeria = remember(restaurante.id) { Fotos.galeria(context, restaurante) }
        val formaDaCapa = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
        if (capa != null) {
            Image(
                painter = painterResource(capa),
                contentDescription = "Foto de ${restaurante.nome}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(formaDaCapa)
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(restaurante.categoria.corFundo, shape = formaDaCapa),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    restaurante.categoria.icone,
                    contentDescription = null,
                    modifier = Modifier.size(72.dp),
                    tint = restaurante.categoria.corIcone
                )
            }
        }

        Column(modifier = Modifier.padding(24.dp)) {
            Text(
                restaurante.nome,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            // Endereço → mesmo texto usado no botão "Ver no mapa"
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    restaurante.endereco,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Text(
                    restaurante.descricao,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(16.dp)
                )
            }

            // Galeria → fotos extras em res/drawable (<id>_1, <id>_2...)
            if (galeria.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    "Fotos",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    itemsIndexed(galeria) { indice, foto ->
                        Image(
                            painter = painterResource(foto),
                            contentDescription = "Foto ${indice + 1} de ${restaurante.nome}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(width = 200.dp, height = 140.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                    }
                }
            }

            // Reservar → abre ReservationScreen (rota "reservar/{id}")
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onReservar,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.EventSeat, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Reservar mesa")
            }

            // Como chegar → ComoChegar.kt (escolhe Google Maps, Waze ou outro)
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = { mostrarComoChegar = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Map, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Como chegar")
            }
            if (mostrarComoChegar) {
                ComoChegar(restaurante = restaurante, onFechar = { mostrarComoChegar = false })
            }

            // Favorito → AppState.favoritos (aparece na aba Favoritos)
            Spacer(modifier = Modifier.height(12.dp))
            val favorito = appState.isFavorito(restaurante.id)
            OutlinedButton(
                onClick = { appState.alternarFavorito(restaurante.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    if (favorito) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (favorito) "Remover dos favoritos" else "Adicionar aos favoritos")
            }

            // Crédito das fotos (Fotos.credito)
            if (capa != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    Fotos.credito(restaurante),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Tela Detalhes")
@Composable
fun DetailsScreenPreview() {
    DetailsScreen(
        restaurante = DadosRestaurantes.lista.first(),
        appState = AppState(),
        onVoltar = {},
        onReservar = {}
    )
}
