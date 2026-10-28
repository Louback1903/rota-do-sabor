package br.edu.novaroma.rotadosabor.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import br.edu.novaroma.rotadosabor.R

// Provedores do login social (ordem da linha na tela) → lidos por LoginScreen e AppNavigation
enum class ProvedorSocial(val rotulo: String, @param:DrawableRes val icone: Int) {
    FACEBOOK("Facebook", R.drawable.ic_login_facebook),
    APPLE("Apple", R.drawable.ic_login_apple),
    GOOGLE("Google", R.drawable.ic_login_google)
}

// BOTÃO SOCIAL — quadrado branco só com o ícone (Facebook, Apple ou Google)
// ← 3 lado a lado em LoginScreen | toque → AppNavigation.onLoginSocial (login simulado)
@Composable
fun BotaoLoginSocial(
    provedor: ProvedorSocial,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.White)
    ) {
        // Descrição lida pelo leitor de tela (o botão não tem texto)
        Image(
            painter = painterResource(provedor.icone),
            contentDescription = "Continuar com ${provedor.rotulo}",
            modifier = Modifier.size(26.dp)
        )
    }
}
