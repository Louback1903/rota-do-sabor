package br.edu.novaroma.rotadosabor.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URL
import br.edu.novaroma.rotadosabor.state.AppState

// FOTO DE PERFIL — círculo + botões "Adicionar/Alterar foto" e "Remover foto"
// ← usada no topo de ProfileScreen | abre a galeria do celular | a foto é copiada para dentro do app
//   (continua lá depois de fechar) e o caminho vai para AppState.fotoUsuario → SQLite
// Também mostra a foto da conta Google (URL https)
@Composable
fun FotoDePerfil(appState: AppState) {
    val context = LocalContext.current
    val escopo = rememberCoroutineScope()
    val foto = appState.fotoUsuario

    // Seletor de fotos do Android (não precisa de permissão)
    val escolherFoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) escopo.launch {
            val copia = withContext(Dispatchers.IO) { copiarParaOApp(context, uri) }
            if (copia != null) appState.definirFoto(copia)
        }
    }
    val abrirGaleria = {
        escolherFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    // Carrega a imagem fora da tela principal (evita travar)
    val imagem: ImageBitmap? by produceState<ImageBitmap?>(initialValue = null, foto) {
        value = if (foto == null) null else withContext(Dispatchers.IO) { carregar(context, foto) }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(104.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer)
                .clickable(onClickLabel = "Escolher foto de perfil", onClick = abrirGaleria),
            contentAlignment = Alignment.Center
        ) {
            val atual = imagem
            if (atual != null) {
                Image(
                    bitmap = atual,
                    contentDescription = "Foto de perfil",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(104.dp)
                )
            } else {
                Icon(
                    Icons.Default.Person,
                    contentDescription = "Sem foto de perfil",
                    modifier = Modifier.size(60.dp),
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = abrirGaleria) {
                Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (foto == null) "Adicionar foto" else "Alterar foto")
            }
            if (foto != null) {
                TextButton(onClick = { appState.definirFoto(null) }) {
                    Text("Remover", color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
    }
}

// Copia a foto da galeria para a pasta interna do app e apaga a cópia anterior; devolve o caminho
private fun copiarParaOApp(context: Context, origem: Uri): String? = try {
    val pasta = File(context.filesDir, "perfil").apply { mkdirs() }
    pasta.listFiles()?.forEach { it.delete() }
    val destino = File(pasta, "foto_${System.currentTimeMillis()}.jpg")
    context.contentResolver.openInputStream(origem)?.use { entrada ->
        destino.outputStream().use { saida -> entrada.copyTo(saida) }
    }
    Uri.fromFile(destino).toString()
} catch (_: Exception) {
    null
}

// Foto da conta Google (https) → baixa; senão é o arquivo copiado para o app
private fun carregar(context: Context, foto: String): ImageBitmap? =
    if (foto.startsWith("http")) baixar(foto) else carregarArquivo(context, Uri.parse(foto))

private fun baixar(url: String): ImageBitmap? = try {
    URL(url).openStream().use { BitmapFactory.decodeStream(it) }?.asImageBitmap()
} catch (_: Exception) {
    null
}

// Lê a foto escolhida, reduz (máx. ~1024 px) e corrige a rotação do celular
private fun carregarArquivo(context: Context, uri: Uri): ImageBitmap? = try {
    val resolver = context.contentResolver
    val medidas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, medidas) }
    var amostra = 1
    while (medidas.outWidth / amostra > 1024 || medidas.outHeight / amostra > 1024) amostra *= 2

    val opcoes = BitmapFactory.Options().apply { inSampleSize = amostra }
    val original = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opcoes) }

    val orientacao = resolver.openInputStream(uri)?.use {
        ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
    } ?: ExifInterface.ORIENTATION_NORMAL
    val graus = when (orientacao) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
        else -> 0f
    }
    if (original == null) {
        null
    } else if (graus == 0f) {
        original.asImageBitmap()
    } else {
        val matriz = Matrix().apply { postRotate(graus) }
        Bitmap.createBitmap(original, 0, 0, original.width, original.height, matriz, true).asImageBitmap()
    }
} catch (_: Exception) {
    null
}
