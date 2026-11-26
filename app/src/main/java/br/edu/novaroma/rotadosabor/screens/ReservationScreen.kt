package br.edu.novaroma.rotadosabor.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.edu.novaroma.rotadosabor.model.DadosRestaurantes
import br.edu.novaroma.rotadosabor.model.OpcaoMesa
import br.edu.novaroma.rotadosabor.model.OpcoesReserva
import br.edu.novaroma.rotadosabor.model.Reserva
import br.edu.novaroma.rotadosabor.model.Restaurante
import br.edu.novaroma.rotadosabor.state.AppState

// RESERVA DE MESA — escolhe dia, horário e mesa
// ← vem de DetailsScreen ("Reservar mesa") → salva em AppState.reservas → vai para Perfil
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReservationScreen(
    restaurante: Restaurante?,
    appState: AppState,
    onVoltar: () -> Unit,
    onConfirmada: () -> Unit
) {
    val dias = remember { OpcoesReserva.dias() }
    var dia by rememberSaveable { mutableStateOf(dias.first()) }
    var horario by rememberSaveable { mutableStateOf<String?>(null) }
    var mesa by rememberSaveable { mutableStateOf<OpcaoMesa?>(null) }
    var confirmada by remember { mutableStateOf<Reserva?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        // Barra de topo → volta para Detalhes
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
                "Reservar mesa",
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

        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
            Text(
                restaurante.nome,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                "${restaurante.categoria.rotulo} • ${restaurante.bairro}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Dia
            TituloDaSecao("Dia")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(dias) { opcao ->
                    FilterChip(
                        selected = dia == opcao,
                        onClick = { dia = opcao },
                        label = { Text(opcao.rotulo) }
                    )
                }
            }

            // Horário
            TituloDaSecao("Horário")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(OpcoesReserva.horarios) { opcao ->
                    FilterChip(
                        selected = horario == opcao,
                        onClick = { horario = opcao },
                        label = { Text(opcao) }
                    )
                }
            }

            // Mesa (quantidade de pessoas)
            TituloDaSecao("Mesa")
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OpcoesReserva.mesas.forEach { opcao ->
                    val escolhida = mesa == opcao
                    val forma = RoundedCornerShape(14.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface, forma)
                            .border(
                                width = if (escolhida) 2.dp else 1.dp,
                                color = if (escolhida) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outline,
                                shape = forma
                            )
                            .selectable(selected = escolhida, role = Role.RadioButton, onClick = { mesa = opcao })
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = escolhida, onClick = null, modifier = Modifier.padding(8.dp))
                        Text(
                            opcao.rotulo,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            val pronta = horario != null && mesa != null
            Button(
                onClick = {
                    confirmada = appState.reservar(restaurante, dia.data, horario!!, mesa!!)
                },
                enabled = pronta,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Confirmar reserva")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                if (pronta) "Reserva de demonstração: ainda não avisa o restaurante."
                else "Escolha o horário e a mesa para continuar.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Confirmação → "Ver minhas reservas" abre o Perfil
    confirmada?.let { reserva ->
        AlertDialog(
            onDismissRequest = onConfirmada,
            title = { Text("Reserva confirmada") },
            text = {
                Text("${reserva.restauranteNome}\n${reserva.dia} às ${reserva.horario}\n${reserva.mesa}")
            },
            confirmButton = {
                TextButton(onClick = onConfirmada) { Text("Ver minhas reservas") }
            }
        )
    }
}

// Título de cada bloco da tela
@Composable
private fun TituloDaSecao(texto: String) {
    Spacer(modifier = Modifier.height(20.dp))
    Text(
        texto,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onBackground
    )
    Spacer(modifier = Modifier.height(8.dp))
}

@Preview(showBackground = true, name = "Tela Reserva")
@Composable
fun ReservationScreenPreview() {
    ReservationScreen(
        restaurante = DadosRestaurantes.lista.first(),
        appState = AppState(),
        onVoltar = {},
        onConfirmada = {}
    )
}
