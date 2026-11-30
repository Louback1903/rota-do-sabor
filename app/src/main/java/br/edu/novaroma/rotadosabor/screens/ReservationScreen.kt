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
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.edu.novaroma.rotadosabor.data.ResultadoReservar
import br.edu.novaroma.rotadosabor.model.DadosRestaurantes
import br.edu.novaroma.rotadosabor.model.Mesa
import br.edu.novaroma.rotadosabor.model.Salao
import br.edu.novaroma.rotadosabor.model.OpcaoDia
import br.edu.novaroma.rotadosabor.model.OpcaoMesa
import br.edu.novaroma.rotadosabor.model.OpcoesReserva
import br.edu.novaroma.rotadosabor.model.Reserva
import br.edu.novaroma.rotadosabor.model.Restaurante
import br.edu.novaroma.rotadosabor.state.AppState
import kotlinx.coroutines.launch

// RESERVA DE MESA — escolhe dia, horário e a mesa na PLANTA DO SALÃO (2.2.0)
// ← vem de DetailsScreen ("Reservar mesa") → servidor confere (AppViewModel.reservar) → AppState.reservas → Perfil
// reservar: SEXTA (Sistemas Distribuídos) — quem decide se a mesa está livre é o servidor (409 = já reservada)
// carregarMesas: planta vinda do servidor (null = sem servidor → mostra a lista antiga de tipos de mesa)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReservationScreen(
    restaurante: Restaurante?,
    appState: AppState,
    onVoltar: () -> Unit,
    onConfirmada: () -> Unit,
    reservar: suspend (OpcaoDia, String, OpcaoMesa) -> ResultadoReservar = { d, h, m ->
        ResultadoReservar.Confirmada(appState.reservar(restaurante!!, d.data, h, m))
    },
    carregarMesas: (suspend (OpcaoDia, String) -> List<Mesa>?)? = null
) {
    val dias = remember { OpcoesReserva.dias() }
    // rememberSaveable: a escolha sobrevive a girar a tela (segunda, CM-025)
    var dia by rememberSaveable { mutableStateOf(dias.first()) }
    var horario by rememberSaveable { mutableStateOf<String?>(null) }
    var mesa by rememberSaveable { mutableStateOf<OpcaoMesa?>(null) }
    var confirmada by remember { mutableStateOf<Reserva?>(null) }
    var enviando by remember { mutableStateOf(false) }
    var erro by remember { mutableStateOf<String?>(null) }
    val escopo = rememberCoroutineScope()

    // Planta do salão: recarrega ao trocar dia/horário (e depois de um 409, para mostrar a mesa já reservada)
    var mesas by remember { mutableStateOf<List<Mesa>?>(null) }
    var carregandoMesas by remember { mutableStateOf(false) }
    var recarregar by remember { mutableStateOf(0) }
    var mesaId by rememberSaveable { mutableStateOf<Int?>(null) }
    var pessoas by rememberSaveable { mutableStateOf(2) }
    LaunchedEffect(dia, horario, recarregar) {
        val h = horario ?: return@LaunchedEffect
        val carregar = carregarMesas ?: return@LaunchedEffect
        carregandoMesas = true
        mesas = carregar(dia, h)
        carregandoMesas = false
        if (mesas?.any { it.id == mesaId && !it.reservada } != true) mesaId = null
    }
    val usaPlanta = carregarMesas != null && !mesas.isNullOrEmpty()
    val mesaDaPlanta = mesas?.find { it.id == mesaId }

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
                        onClick = { dia = opcao; erro = null },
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
                        onClick = { horario = opcao; erro = null },
                        label = { Text(opcao) }
                    )
                }
            }

            // Mesa: planta do salão (com servidor) ou lista de tipos (sem servidor / prévia)
            TituloDaSecao("Mesa")
            when {
                carregarMesas != null && horario == null -> Text(
                    "Escolha o horário para ver as mesas livres na planta do salão.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                carregarMesas != null && carregandoMesas && mesas == null -> Text(
                    "Carregando a planta do salão...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                usaPlanta -> {
                    val lista = mesas.orEmpty()
                    Text(
                        "Situação do salão: ${Salao.resumoAgora(lista)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    PlantaDoSalao(
                        mesas = lista,
                        selecionada = lista.indexOfFirst { it.id == mesaId }.takeIf { it >= 0 },
                        onToque = { i ->
                            mesaId = lista[i].id
                            pessoas = pessoas.coerceIn(1, lista[i].lugares)
                            erro = null
                        }
                    )
                    LegendaDaPlanta(visaoDoDono = false)
                    mesaDaPlanta?.let { m ->
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "${m.nome} · até ${m.lugares} pessoas",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        SeletorDePessoas(pessoas, maximo = m.lugares) { pessoas = it }
                    }
                }
                else -> {
                    if (carregarMesas != null) {
                        Text(
                            "Não foi possível carregar a planta do salão (servidor fora do ar).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        TextButton(onClick = { recarregar++ }) { Text("Tentar de novo") }
                    }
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
                                    .selectable(selected = escolhida, role = Role.RadioButton, onClick = { mesa = opcao; erro = null })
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
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            val escolha: OpcaoMesa? = if (usaPlanta) mesaDaPlanta?.let { OpcaoMesa(it.nome, pessoas, it.id) } else mesa
            val pronta = horario != null && escolha != null
            Button(
                onClick = {
                    enviando = true
                    erro = null
                    escopo.launch {
                        when (val r = reservar(dia, horario!!, escolha!!)) {
                            is ResultadoReservar.Confirmada -> confirmada = r.reserva
                            is ResultadoReservar.HorarioOcupado -> {
                                erro = r.mensagem
                                recarregar++
                            }
                            is ResultadoReservar.Invalida -> erro = r.mensagem
                            ResultadoReservar.SemConexao -> erro =
                                "Sem conexão com o servidor. A reserva não foi feita; tente de novo em instantes."
                        }
                        enviando = false
                    }
                },
                enabled = pronta && !enviando,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(if (enviando) "Reservando..." else "Confirmar reserva")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                erro ?: if (pronta) "A mesa é conferida no servidor na hora de confirmar."
                else "Escolha o horário e a mesa para continuar.",
                style = MaterialTheme.typography.bodyMedium,
                color = if (erro != null) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onSurfaceVariant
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

// Quantas pessoas vão: − 2 pessoas + (de 1 até os lugares da mesa)
@Composable
private fun SeletorDePessoas(valor: Int, maximo: Int, onMudar: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
        OutlinedButton(onClick = { onMudar(valor - 1) }, enabled = valor > 1) { Text("−") }
        Text(
            "$valor ${if (valor == 1) "pessoa" else "pessoas"}",
            modifier = Modifier.padding(horizontal = 16.dp),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        OutlinedButton(onClick = { onMudar(valor + 1) }, enabled = valor < maximo) { Text("+") }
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
