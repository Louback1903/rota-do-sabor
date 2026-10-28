package br.edu.novaroma.rotadosabor.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.edu.novaroma.rotadosabor.model.Restaurante

// COMO CHEGAR — painel para escolher o app de navegação
// ← aberto pelo botão "Como chegar" de DetailsScreen | abre Google Maps, Waze ou outro app de mapas
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComoChegar(restaurante: Restaurante, onFechar: () -> Unit) {
    val context = LocalContext.current
    val destino = Uri.encode("${restaurante.nome}, ${restaurante.endereco}")

    ModalBottomSheet(onDismissRequest = onFechar) {
        Column(modifier = Modifier.padding(bottom = 24.dp)) {
            Text(
                "Como chegar",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Text(
                restaurante.nome,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Google Maps (se não tiver o app, abre no navegador)
            OpcaoDeApp(Icons.Default.Map, "Google Maps") {
                val web = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$destino")
                abrir(
                    context,
                    Intent(Intent.ACTION_VIEW, web).setPackage("com.google.android.apps.maps"),
                    Intent(Intent.ACTION_VIEW, web)
                )
                onFechar()
            }
            // Waze (se não tiver o app, abre o site do Waze)
            OpcaoDeApp(Icons.Default.Navigation, "Waze") {
                abrir(
                    context,
                    Intent(Intent.ACTION_VIEW, Uri.parse("waze://?q=$destino&navigate=yes")),
                    Intent(Intent.ACTION_VIEW, Uri.parse("https://waze.com/ul?q=$destino&navigate=yes"))
                )
                onFechar()
            }
            // Outro app de mapas instalado no celular
            OpcaoDeApp(Icons.AutoMirrored.Filled.OpenInNew, "Outro aplicativo") {
                val geo = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$destino"))
                abrir(context, Intent.createChooser(geo, "Abrir com"), null)
                onFechar()
            }
        }
    }
}

// Linha clicável do painel (ícone + nome do app)
@Composable
private fun OpcaoDeApp(icone: ImageVector, nome: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icone, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(16.dp))
        Text(nome, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
    }
}

// Tenta o app; se não existir, tenta a alternativa (sem travar)
private fun abrir(context: Context, principal: Intent, alternativa: Intent?) {
    try {
        context.startActivity(principal)
    } catch (_: ActivityNotFoundException) {
        if (alternativa != null) {
            try {
                context.startActivity(alternativa)
            } catch (_: ActivityNotFoundException) {
            }
        }
    }
}
