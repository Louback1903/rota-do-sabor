package br.edu.novaroma.rotadosabor.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.edu.novaroma.rotadosabor.model.Mesa
import br.edu.novaroma.rotadosabor.model.OpcaoDia
import br.edu.novaroma.rotadosabor.model.ReservaDoPainel
import br.edu.novaroma.rotadosabor.model.Salao
import br.edu.novaroma.rotadosabor.viewmodel.EstadoDono

// Ações do painel → DonoViewModel
class AcoesDoDono(
    val atualizar: () -> Unit,
    val escolherDia: (OpcaoDia) -> Unit,
    val cancelarReserva: (Int) -> Unit,
    val moverMesa: (Int, Float, Float) -> Unit,
    val adicionarMesa: () -> Unit,
    val editarMesa: (Int, String, Int) -> Unit,
    val removerMesa: (Int) -> Unit,
    val definirEspera: (Int, Int) -> Unit,
    val salvarPlanta: () -> Unit,
    val sair: () -> Unit
)

// PAINEL DO RESTAURANTE — aba Reservas (quem reservou, quantas mesas, horário) e aba Salão (planta, ocupação, espera)
// ← rota "dono" (depois do DonoLoginScreen) | dados e ações no DonoViewModel
@Composable
fun DonoScreen(estado: EstadoDono, dias: List<OpcaoDia>, acoes: AcoesDoDono) {
    var aba by rememberSaveable { mutableStateOf(0) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Topo: restaurante + atualizar + sair
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Área do restaurante", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                Text(
                    estado.conta?.restauranteNome.orEmpty(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            IconButton(onClick = acoes.atualizar, enabled = !estado.carregando) {
                Icon(Icons.Default.Refresh, contentDescription = "Atualizar", tint = MaterialTheme.colorScheme.onBackground)
            }
            TextButton(onClick = acoes.sair) { Text("Sair") }
        }

        TabRow(selectedTabIndex = aba, containerColor = MaterialTheme.colorScheme.background) {
            Tab(selected = aba == 0, onClick = { aba = 0 }, text = { Text("Reservas") })
            Tab(selected = aba == 1, onClick = { aba = 1 }, text = { Text("Salão e mesas") })
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            estado.aviso?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.height(8.dp))
            }
            if (aba == 0) AbaReservas(estado, dias, acoes) else AbaSalao(estado, acoes)
            Spacer(Modifier.height(24.dp))
        }
    }
}

// ---------- Aba Reservas ----------
@Composable
private fun AbaReservas(estado: EstadoDono, dias: List<OpcaoDia>, acoes: AcoesDoDono) {
    var cancelando by remember { mutableStateOf<ReservaDoPainel?>(null) }

    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(dias) { d ->
            FilterChip(selected = estado.dia == d, onClick = { acoes.escolherDia(d) }, label = { Text(d.rotulo) })
        }
    }
    Spacer(Modifier.height(12.dp))

    val reservas = estado.reservas
    val pessoas = reservas.sumOf { it.pessoas }
    CartaoDoPainel {
        Text(
            if (estado.carregando) "Carregando..." else "${reservas.size} ${if (reservas.size == 1) "mesa reservada" else "mesas reservadas"} · $pessoas pessoas",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        val porCliente = Salao.mesasPorCliente(reservas)
        if (porCliente.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text("Quem reservou", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
            porCliente.forEach { (cliente, mesas) ->
                Text(
                    "$cliente — $mesas ${if (mesas == 1) "mesa" else "mesas"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }

    if (reservas.isEmpty() && !estado.carregando) {
        Spacer(Modifier.height(16.dp))
        Text("Nenhuma reserva para este dia.", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }

    // Reservas agrupadas por horário
    reservas.groupBy { it.horario }.toSortedMap().forEach { (horario, doHorario) ->
        Spacer(Modifier.height(16.dp))
        Text(horario, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        doHorario.forEach { r ->
            Spacer(Modifier.height(8.dp))
            CartaoDoPainel {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(r.cliente, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                        if (r.clienteNome.isNotBlank() && r.clienteEmail.isNotBlank()) {
                            Text(r.clienteEmail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            "${r.mesa} · ${r.pessoas} ${if (r.pessoas == 1) "pessoa" else "pessoas"}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(onClick = { cancelando = r }) { Text("Cancelar", color = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }

    cancelando?.let { r ->
        AlertDialog(
            onDismissRequest = { cancelando = null },
            title = { Text("Cancelar reserva?") },
            text = { Text("${r.cliente}\n${r.dia} às ${r.horario} · ${r.mesa}\nA mesa fica livre para outra pessoa.") },
            confirmButton = {
                TextButton(onClick = { acoes.cancelarReserva(r.id); cancelando = null }) {
                    Text("Cancelar reserva", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { cancelando = null }) { Text("Voltar") } }
        )
    }
}

// ---------- Aba Salão e mesas ----------
@Composable
private fun AbaSalao(estado: EstadoDono, acoes: AcoesDoDono) {
    var editando by remember { mutableStateOf<Int?>(null) }
    val mesas = estado.mesas

    Text(
        Salao.resumoAgora(mesas),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onBackground
    )
    Text(
        "Arraste as mesas para mudar o lugar. Toque numa mesa para editar ou marcar como ocupada.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(10.dp))
    PlantaDoSalao(
        mesas = mesas,
        selecionada = editando,
        visaoDoDono = true,
        onToque = { editando = it },
        onArrastar = acoes.moverMesa
    )
    LegendaDaPlanta(visaoDoDono = true)
    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedButton(onClick = acoes.adicionarMesa, enabled = mesas.size < 40) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(4.dp))
            Text("Mesa")
        }
        Button(onClick = acoes.salvarPlanta, enabled = estado.plantaAlterada && !estado.salvando) {
            Text(if (estado.salvando) "Salvando..." else "Salvar planta")
        }
    }
    if (estado.plantaAlterada) {
        Text("Há mudanças na planta ainda não salvas.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
    }

    // Lista das mesas ocupadas agora (tempo de espera)
    val ocupadas = mesas.filter { it.ocupadaAgora }
    if (ocupadas.isNotEmpty()) {
        Spacer(Modifier.height(16.dp))
        Text("Ocupadas agora", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
        ocupadas.forEach {
            Text("${it.nome} — libera em ~${it.esperaMin} min", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground)
        }
    }

    editando?.let { i -> mesas.getOrNull(i)?.let { mesa -> DialogoDaMesa(i, mesa, acoes) { editando = null } } }
}

// Editar a mesa tocada: nome, lugares, situação agora (livre/ocupada + espera) ou remover
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DialogoDaMesa(i: Int, mesa: Mesa, acoes: AcoesDoDono, fechar: () -> Unit) {
    var nome by remember(i) { mutableStateOf(mesa.nome) }
    var lugares by remember(i) { mutableStateOf(mesa.lugares) }
    AlertDialog(
        onDismissRequest = fechar,
        title = { Text(mesa.nome) },
        text = {
            Column {
                OutlinedTextField(value = nome, onValueChange = { nome = it.take(30) }, label = { Text("Nome") }, singleLine = true)
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Lugares", modifier = Modifier.weight(1f))
                    OutlinedButton(onClick = { lugares-- }, enabled = lugares > 1) { Text("−") }
                    Text("$lugares", modifier = Modifier.padding(horizontal = 12.dp), fontWeight = FontWeight.Bold)
                    OutlinedButton(onClick = { lugares++ }, enabled = lugares < 20) { Text("+") }
                }
                Spacer(Modifier.height(14.dp))
                Text("Situação agora", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                if (mesa.id == null) {
                    Text("Salve a planta para marcar esta mesa como ocupada.", style = MaterialTheme.typography.bodySmall)
                } else {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = !mesa.ocupadaAgora, onClick = { acoes.definirEspera(i, 0) }, label = { Text("Livre") })
                        listOf(15, 30, 45, 60).forEach { min ->
                            FilterChip(
                                selected = mesa.ocupadaAgora && mesa.esperaMin == min,
                                onClick = { acoes.definirEspera(i, min) },
                                label = { Text("Ocupada · $min min") }
                            )
                        }
                    }
                    if (mesa.ocupadaAgora) {
                        Text("Libera em ~${mesa.esperaMin} min", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (nome != mesa.nome || lugares != mesa.lugares) acoes.editarMesa(i, nome, lugares)
                fechar()
            }) { Text("OK") }
        },
        dismissButton = {
            TextButton(onClick = { acoes.removerMesa(i); fechar() }) {
                Text("Remover mesa", color = MaterialTheme.colorScheme.error)
            }
        }
    )
}

@Composable
private fun CartaoDoPainel(conteudo: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) { conteudo() }
    }
}
