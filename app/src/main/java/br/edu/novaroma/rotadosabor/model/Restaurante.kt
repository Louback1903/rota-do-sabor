package br.edu.novaroma.rotadosabor.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalDining
import androidx.compose.material.icons.filled.LocalPizza
import androidx.compose.material.icons.filled.RamenDining
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

// CATEGORIA — tipo do lugar: texto, ícone e cor
// → filtro da Home | selo do CartaoDeRestaurante | capa sem foto em DetailsScreen
enum class Categoria(
    val rotulo: String,
    val icone: ImageVector,
    val corFundo: Color,
    val corIcone: Color
) {
    FRUTOS_DO_MAR("Frutos do Mar", Icons.Default.Restaurant, Color(0xFFB2DFDB), Color(0xFF00251A)),
    NORDESTINA("Nordestina", Icons.Default.LocalDining, Color(0xFFFFCCBC), Color(0xFF3E1500)),
    DOCERIA("Doceria", Icons.Default.Cake, Color(0xFFF8BBD0), Color(0xFF3A0020)),
    BAR("Bar", Icons.Default.LocalBar, Color(0xFFD1C4E9), Color(0xFF1F0046)),
    PIZZA("Pizza", Icons.Default.LocalPizza, Color(0xFFFFCDD2), Color(0xFF410002)),
    HAMBURGUER("Hambúrguer", Icons.Default.Fastfood, Color(0xFFFFE0B2), Color(0xFF3E2400)),
    JAPONESA("Japonesa", Icons.Default.RamenDining, Color(0xFFC5CAE9), Color(0xFF10123D)),
    CAFE("Café", Icons.Default.LocalCafe, Color(0xFFD7CCC8), Color(0xFF3E2723))
}

// RESTAURANTE — dados de um estabelecimento
// ← lista em DadosRestaurantes.kt ou vinda da API | id vira rota "detalhes/{id}" e "reservar/{id}", favorito e nome das fotos
// latitude/longitude → pinos da aba Mapa (0.0 = sem posição)
data class Restaurante(
    val id: String,
    val nome: String,
    val categoria: Categoria,
    val bairro: String,
    val endereco: String,
    val descricao: String,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0
)
