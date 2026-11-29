package br.edu.novaroma.rotadosabor.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.edu.novaroma.rotadosabor.model.Mesa

// PLANTA DO SALÃO — desenho das mesas nas posições escolhidas pelo restaurante
// ← ReservationScreen (cliente toca numa mesa livre) e DonoScreen (dono arrasta e toca para editar)
// selecionada = índice da mesa destacada | onArrastar = (índice, dx, dy) em fração da planta
@Composable
fun PlantaDoSalao(
    mesas: List<Mesa>,
    modifier: Modifier = Modifier,
    selecionada: Int? = null,
    visaoDoDono: Boolean = false,
    onToque: ((Int) -> Unit)? = null,
    onArrastar: ((Int, Float, Float) -> Unit)? = null
) {
    val cores = MaterialTheme.colorScheme
    val forma = RoundedCornerShape(16.dp)
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(forma)
            .background(cores.surface)
            .border(1.dp, cores.outline, forma)
    ) {
        val largura = maxWidth
        val altura = maxHeight
        val larguraPx by rememberUpdatedState(constraints.maxWidth.toFloat())
        val alturaPx by rememberUpdatedState(constraints.maxHeight.toFloat())
        val arrastar by rememberUpdatedState(onArrastar)

        // Topo: cozinha/balcão | rodapé: entrada (referências para quem olha a planta)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(altura * 0.1f)
                .background(cores.background),
            contentAlignment = Alignment.Center
        ) {
            Text("Cozinha · Balcão", style = MaterialTheme.typography.labelMedium, color = cores.onSurfaceVariant)
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .width(largura * 0.34f)
                .height(altura * 0.07f)
                .background(cores.background, RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("Entrada", style = MaterialTheme.typography.labelMedium, color = cores.onSurfaceVariant)
        }

        mesas.forEachIndexed { i, mesa ->
            val (w, h, formaMesa) = desenhoDaMesa(mesa.lugares)
            val (fundo, texto, borda) = coresDaMesa(mesa, i == selecionada, visaoDoDono)
            val situacao = when {
                i == selecionada -> "escolhida"
                visaoDoDono && mesa.ocupadaAgora -> "ocupada, libera em ${mesa.esperaMin} minutos"
                !visaoDoDono && mesa.reservada -> "já reservada"
                else -> "livre"
            }
            val podeTocar = onToque != null && (visaoDoDono || !mesa.reservada)
            Box(
                modifier = Modifier
                    .offset(x = largura * mesa.x - w / 2, y = altura * mesa.y - h / 2)
                    .size(w, h)
                    .clip(formaMesa)
                    .background(fundo)
                    .border(if (i == selecionada) 3.dp else 1.dp, borda, formaMesa)
                    .then(
                        if (arrastar != null) Modifier.pointerInput(i) {
                            detectDragGestures { mudanca, d ->
                                mudanca.consume()
                                arrastar?.invoke(i, d.x / larguraPx, d.y / alturaPx)
                            }
                        } else Modifier
                    )
                    .clickable(enabled = podeTocar, role = Role.Button) { onToque?.invoke(i) }
                    .semantics { contentDescription = "${mesa.nome}, ${mesa.lugares} lugares, $situacao" },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(mesa.rotuloCurto, color = texto, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                    val detalhe = when {
                        visaoDoDono && mesa.ocupadaAgora -> "~${mesa.esperaMin}min"
                        !visaoDoDono && mesa.reservada -> "reserv."
                        else -> "${mesa.lugares} lug."
                    }
                    Text(detalhe, color = texto, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

// Legenda das cores, embaixo da planta
@Composable
fun LegendaDaPlanta(visaoDoDono: Boolean) {
    val itens = buildList {
        add(coresDaMesa(Mesa(0, "", 2, 0f, 0f), false, visaoDoDono).first to "Livre")
        if (visaoDoDono) add(coresDaMesa(Mesa(0, "", 2, 0f, 0f, esperaMin = 1), false, true).first to "Ocupada agora")
        else add(coresDaMesa(Mesa(0, "", 2, 0f, 0f, reservada = true), false, false).first to "Reservada")
        add(coresDaMesa(Mesa(0, "", 2, 0f, 0f), true, visaoDoDono).first to if (visaoDoDono) "Editando" else "Sua escolha")
    }
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.padding(top = 8.dp)) {
        itens.forEach { (cor, rotulo) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(14.dp)
                        .background(cor, CircleShape)
                        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                )
                Spacer(Modifier.width(6.dp))
                Text(rotulo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// Tamanho e formato: mesa de 2 é redonda; as maiores ficam retangulares
private fun desenhoDaMesa(lugares: Int): Triple<Dp, Dp, Shape> = when {
    lugares <= 2 -> Triple(48.dp, 48.dp, CircleShape)
    lugares <= 4 -> Triple(56.dp, 56.dp, RoundedCornerShape(10.dp))
    lugares <= 6 -> Triple(72.dp, 54.dp, RoundedCornerShape(10.dp))
    else -> Triple(86.dp, 58.dp, RoundedCornerShape(10.dp))
}

// (fundo, texto, borda) conforme a situação da mesa
@Composable
private fun coresDaMesa(mesa: Mesa, escolhida: Boolean, visaoDoDono: Boolean): Triple<Color, Color, Color> {
    val c = MaterialTheme.colorScheme
    return when {
        escolhida -> Triple(c.secondary, c.onSecondary, c.onBackground)
        visaoDoDono && mesa.ocupadaAgora -> Triple(c.secondaryContainer, c.onSecondaryContainer, c.secondary)
        !visaoDoDono && mesa.reservada -> Triple(c.background, c.onSurfaceVariant, c.outline)
        else -> Triple(c.primaryContainer, c.onPrimaryContainer, c.primary)
    }
}

@Preview(showBackground = true, name = "Planta do salão")
@Composable
fun PlantaDoSalaoPreview() {
    PlantaDoSalao(
        mesas = listOf(
            Mesa(1, "Mesa 1", 2, 0.18f, 0.26f), Mesa(2, "Mesa 2", 2, 0.5f, 0.26f, reservada = true),
            Mesa(3, "Mesa 3", 4, 0.82f, 0.5f), Mesa(4, "Mesa 4", 8, 0.5f, 0.75f)
        ),
        selecionada = 2,
        onToque = {}
    )
}
