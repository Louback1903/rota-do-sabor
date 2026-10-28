package br.edu.novaroma.rotadosabor.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.edu.novaroma.rotadosabor.model.Categoria
import kotlinx.coroutines.launch

// FILTRO DE CATEGORIAS — chips que rolam para os lados
// ← usado em HomeScreen | escolher um chip filtra a lista | setas e "Deslize" mostram que rola
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FiltroDeCategorias(
    selecionada: Categoria?,
    onSelecionar: (Categoria?) -> Unit
) {
    val estado = rememberLazyListState()
    val escopo = rememberCoroutineScope()
    val corDeSelecao = FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primary,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
    )

    Column {
        // Título + dica (a dica some depois que a pessoa rola)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Categorias",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!estado.canScrollBackward) {
                Text(
                    "Deslize para ver mais ›",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        Box {
            LazyRow(
                state = estado,
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selecionada == null,
                        onClick = { onSelecionar(null) },
                        label = { Text("Todos", style = MaterialTheme.typography.labelLarge) },
                        colors = corDeSelecao,
                        modifier = Modifier.height(44.dp)
                    )
                }
                items(Categoria.entries) { categoria ->
                    FilterChip(
                        selected = selecionada == categoria,
                        // Tocar na categoria já escolhida desmarca o filtro
                        onClick = { onSelecionar(if (selecionada == categoria) null else categoria) },
                        label = { Text(categoria.rotulo, style = MaterialTheme.typography.labelLarge) },
                        leadingIcon = {
                            Icon(categoria.icone, contentDescription = null, modifier = Modifier.size(20.dp))
                        },
                        colors = corDeSelecao,
                        modifier = Modifier.height(44.dp)
                    )
                }
            }

            // Setas nas pontas: só aparecem quando há mais chips daquele lado
            if (estado.canScrollBackward) {
                SetaDeRolagem(paraEsquerda = true) { escopo.launch { estado.animateScrollBy(-400f) } }
            }
            if (estado.canScrollForward) {
                SetaDeRolagem(paraEsquerda = false) { escopo.launch { estado.animateScrollBy(400f) } }
            }
        }
    }
}

// Seta com degradê que "apaga" os chips na ponta; toque rola a fileira
@Composable
private fun BoxScope.SetaDeRolagem(paraEsquerda: Boolean, onClick: () -> Unit) {
    val fundo = MaterialTheme.colorScheme.background
    Box(
        modifier = Modifier
            .align(if (paraEsquerda) Alignment.CenterStart else Alignment.CenterEnd)
            .width(64.dp)
            .height(44.dp)
            .background(
                Brush.horizontalGradient(
                    if (paraEsquerda) listOf(fundo, Color.Transparent) else listOf(Color.Transparent, fundo)
                )
            ),
        contentAlignment = if (paraEsquerda) Alignment.CenterStart else Alignment.CenterEnd
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .padding(horizontal = 4.dp)
                .size(40.dp)
                .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape)
        ) {
            Icon(
                if (paraEsquerda) Icons.AutoMirrored.Filled.KeyboardArrowLeft
                else Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = if (paraEsquerda) "Ver categorias anteriores" else "Ver mais categorias",
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}
