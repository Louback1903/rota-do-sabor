package br.edu.novaroma.rotadosabor.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import android.widget.Toast
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.edu.novaroma.rotadosabor.state.AppState
import kotlinx.coroutines.launch

// PERFIL — dados da pessoa, minhas reservas e sair
// ← aba "Perfil" da barra inferior | lê/grava em AppState (→ SQLite e, com Google, Firebase) | "Sair" → Login
@Composable
fun ProfileScreen(
    appState: AppState,
    onSair: () -> Unit,
    sincronizandoNuvem: Boolean = false,
    // SEXTA: cancelar libera a mesa no servidor; false = sem conexão (a reserva continua valendo)
    cancelar: suspend (Int) -> Boolean = { appState.cancelarReserva(it); true }
) {
    val escopo = rememberCoroutineScope()
    var avisoCancelar by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val foco = LocalFocusManager.current
    // key: se os dados chegarem da nuvem depois de abrir a tela, os campos se atualizam
    var nome by remember(appState.nomeUsuario) { mutableStateOf(appState.nomeUsuario) }
    var telefone by remember(appState.telefoneUsuario) { mutableStateOf(appState.telefoneUsuario) }
    var endereco by remember(appState.enderecoUsuario) { mutableStateOf(appState.enderecoUsuario) }
    var salvo by remember { mutableStateOf(false) }
    val alterado = nome.trim() != appState.nomeUsuario ||
        telefone.trim() != appState.telefoneUsuario ||
        endereco.trim() != appState.enderecoUsuario

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding() // com o teclado aberto a tela rola até o botão "Salvar dados"
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Foto → FotoDePerfil.kt
        FotoDePerfil(appState)
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            appState.nomeUsuario.ifBlank { "Meu perfil" },
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        // Onde os dados ficam guardados (persistência)
        Text(
            if (sincronizandoNuvem) "Conta Google · dados salvos no aparelho e na nuvem"
            else "Dados salvos neste aparelho",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Dados pessoais → "Salvar" grava em AppState.salvarPerfil()
        Spacer(modifier = Modifier.height(20.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Meus dados",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                OutlinedTextField(
                    value = nome,
                    onValueChange = { nome = it; salvo = false },
                    label = { Text("Nome e sobrenome") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                // E-mail vem do login e não muda aqui
                OutlinedTextField(
                    value = appState.emailUsuario,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("E-mail") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = telefone,
                    onValueChange = { telefone = it; salvo = false },
                    label = { Text("Telefone") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = endereco,
                    onValueChange = { endereco = it; salvo = false },
                    label = { Text("Endereço") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        appState.salvarPerfil(nome, telefone, endereco)
                        salvo = true
                        foco.clearFocus() // fecha o teclado
                        Toast.makeText(context, "Dados salvos", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(if (salvo && !alterado) "Dados salvos ✓" else "Salvar dados")
                }
                if (salvo && !alterado) {
                    Text(
                        "Dados salvos no aparelho" + if (sincronizandoNuvem) " e na nuvem." else ".",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Reservas → criadas em ReservationScreen
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            "Minhas reservas",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        avisoCancelar?.let {
            Text(
                it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
        if (appState.reservas.isEmpty()) {
            Text(
                "Você ainda não tem reservas. Abra um restaurante e toque em \"Reservar mesa\".",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                appState.reservas.forEach { reserva ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    reserva.restauranteNome,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    "${reserva.dia} às ${reserva.horario}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    reserva.mesa,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(onClick = {
                                avisoCancelar = null
                                escopo.launch {
                                    if (!cancelar(reserva.id)) {
                                        avisoCancelar = "Sem conexão com o servidor: a reserva não foi cancelada. Tente de novo."
                                    }
                                }
                            }) {
                                Text("Cancelar", color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }
                }
            }
        }

        // Sair → AppNavigation limpa a pilha e volta ao Login
        Spacer(modifier = Modifier.height(28.dp))
        Button(
            onClick = onSair,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
        ) {
            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Sair")
        }
    }
}

@Preview(showBackground = true, name = "Tela Perfil")
@Composable
fun ProfileScreenPreview() {
    ProfileScreen(appState = AppState(), onSair = {})
}
