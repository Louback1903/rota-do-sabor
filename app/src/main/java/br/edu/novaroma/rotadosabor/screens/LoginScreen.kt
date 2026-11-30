package br.edu.novaroma.rotadosabor.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

// LOGIN — 1ª tela do app (e-mail: validação local | Google: real via Firebase | Facebook/Apple: demonstração)
// ← rota "login" | estado (carregando/erro) vem do AuthViewModel | Entrar ou botões sociais → Home | "Cadastre-se" → Cadastro
@Composable
fun LoginScreen(
    onLoginSucesso: (email: String) -> Unit,
    onIrParaCadastro: () -> Unit,
    onLoginSocial: (ProvedorSocial) -> Unit,
    carregando: Boolean = false,
    erro: String? = null,
    onSouRestaurante: () -> Unit = {}
) {
    var email by rememberSaveable { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }

    val emailValido = email.contains("@") && email.length > 3
    val senhaValida = senha.length >= 4
    val podeEntrar = emailValido && senhaValida

    // Tela rolável (fonte grande / celular pequeno), centralizada quando sobra espaço
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .heightIn(min = maxHeight)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        LogoRotaDoSabor(largura = 100.dp, descricao = null)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Rota do Sabor",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            "Os melhores sabores de Recife num só lugar",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("E-mail") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = senha,
                    onValueChange = { senha = it },
                    label = { Text("Senha") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = { onLoginSucesso(email) },
                    enabled = podeEntrar,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Entrar")
                }
                if (!podeEntrar && (email.isNotEmpty() || senha.isNotEmpty())) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Informe um e-mail válido e uma senha com 4 ou mais caracteres.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        // Login social → BotaoLoginSocial.kt (3 botões lado a lado)
        Spacer(modifier = Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            HorizontalDivider(modifier = Modifier.weight(1f))
            Text(
                "Ou continue com",
                modifier = Modifier.padding(horizontal = 12.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            HorizontalDivider(modifier = Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProvedorSocial.entries.forEach { provedor ->
                BotaoLoginSocial(
                    provedor = provedor,
                    modifier = Modifier.weight(1f),
                    onClick = { if (!carregando) onLoginSocial(provedor) }
                )
            }
        }

        // Login com Google em andamento / erro → AuthViewModel.ui
        if (carregando) {
            Spacer(modifier = Modifier.height(16.dp))
            CircularProgressIndicator()
            Text(
                "Entrando com o Google...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (erro != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                erro,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        TextButton(onClick = onIrParaCadastro) {
            Text(
                "Não tem conta? Cadastre-se",
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.SemiBold
            )
        }
        // Área do restaurante (2.2.0) → DonoLoginScreen
        TextButton(onClick = onSouRestaurante) {
            Text("Sou restaurante parceiro", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    }
}

@Preview(showBackground = true, name = "Tela Login")
@Composable
fun LoginScreenPreview() {
    LoginScreen(onLoginSucesso = {}, onIrParaCadastro = {}, onLoginSocial = {})
}
