package br.edu.novaroma.rotadosabor.screens

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Point
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import br.edu.novaroma.rotadosabor.R
import br.edu.novaroma.rotadosabor.model.Restaurante
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.util.MapTileIndex
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Overlay
import java.io.File

// MAPA — pinos de todos os restaurantes no mapa do Recife (osmdroid + mapa de ruas da Esri, sem chave de API)
// ← aba "Mapa" da barra inferior | toque num pino → cartão com o nome → "Ver restaurante" → Detalhes ("detalhes/{id}")
@Composable
fun MapaScreen(
    restaurantes: List<Restaurante>,
    onAbrirDetalhes: (id: String) -> Unit
) {
    val context = LocalContext.current
    var selecionado by remember { mutableStateOf<Restaurante?>(null) }

    // Configuração do osmdroid: identifica o app e guarda os pedaços do mapa no cache do app
    remember {
        Configuration.getInstance().apply {
            userAgentValue = context.packageName
            osmdroidBasePath = File(context.cacheDir, "osmdroid")
            osmdroidTileCache = File(osmdroidBasePath, "tiles")
        }
    }

    val mapa = remember {
        MapView(context).apply {
            setTileSource(RUAS_ESRI)
            setMultiTouchControls(true)
            isTilesScaledToDpi = true
            controller.setZoom(13.0)
            controller.setCenter(GeoPoint(CENTRO_LAT, CENTRO_LNG))
        }
    }
    val icone = remember { ContextCompat.getDrawable(context, R.drawable.ic_pino_mapa) }
    val densidade = context.resources.displayMetrics.density

    // Liga/desliga o mapa junto com a tela
    DisposableEffect(mapa) {
        mapa.onResume()
        onDispose {
            mapa.onPause()
            mapa.onDetach()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
            Text(
                "Mapa",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                "Toque num pino para ver o restaurante. Aproxime para ver os nomes.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            AndroidView(
                factory = { mapa },
                update = { view ->
                    view.overlays.clear()
                    val comLocal = restaurantes.filter { it.latitude != 0.0 }
                    comLocal.forEach { r ->
                        val pino = Marker(view).apply {
                            position = GeoPoint(r.latitude, r.longitude)
                            title = r.nome
                            icone?.let { icon = it }
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                            setOnMarkerClickListener { m, mv ->
                                selecionado = r
                                mv.controller.animateTo(m.position)
                                true
                            }
                        }
                        view.overlays.add(pino)
                    }
                    // Nomes por cima dos pinos (só com zoom de rua, para não embolar)
                    view.overlays.add(RotulosDosPinos(comLocal, densidade))
                    view.invalidate()
                },
                // clipToBounds: sem isso o mapa desenha por cima do título e da barra do topo
                modifier = Modifier
                    .fillMaxSize()
                    .clipToBounds()
            )

            // Cartão do pino tocado → Detalhes
            selecionado?.let { r ->
                Card(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(12.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            r.nome,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            "${r.categoria.rotulo} • ${r.bairro}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = { selecionado = null }) { Text("Fechar") }
                            Button(onClick = { onAbrirDetalhes(r.id) }) { Text("Ver restaurante") }
                        }
                    }
                }
            }
        }

        // Crédito obrigatório do mapa
        Text(
            "Mapa © Esri, HERE, Garmin, © colaboradores do OpenStreetMap",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
        )
    }
}

// Desenha o nome de cada restaurante logo abaixo do pino, numa etiqueta branca (← MapaScreen)
private class RotulosDosPinos(
    private val restaurantes: List<Restaurante>,
    private val densidade: Float
) : Overlay() {
    private val texto = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF2B1D14.toInt()
        textSize = 12f * densidade
        typeface = Typeface.DEFAULT_BOLD
    }
    private val fundo = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xF2FFFFFF.toInt() }
    private val borda = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x33000000
        style = Paint.Style.STROKE
        strokeWidth = densidade
    }
    private val ponto = Point()
    private val caixa = RectF()

    override fun draw(canvas: Canvas, mapView: MapView, shadow: Boolean) {
        if (shadow || mapView.zoomLevelDouble < ZOOM_NOMES) return
        val folga = 6f * densidade
        val raio = 8f * densidade
        restaurantes.forEach { r ->
            mapView.projection.toPixels(GeoPoint(r.latitude, r.longitude), ponto)
            val largura = texto.measureText(r.nome)
            val topo = ponto.y + 4f * densidade
            caixa.set(
                ponto.x - largura / 2 - folga,
                topo,
                ponto.x + largura / 2 + folga,
                topo + texto.textSize + folga * 1.4f
            )
            canvas.drawRoundRect(caixa, raio, raio, fundo)
            canvas.drawRoundRect(caixa, raio, raio, borda)
            canvas.drawText(r.nome, ponto.x - largura / 2, caixa.bottom - folga * 0.9f, texto)
        }
    }
}

// Mapa de ruas da Esri (World Street Map, gratuito, sem chave). A Esri pede a ordem zoom/linha/coluna (z/y/x)
private val RUAS_ESRI = object : OnlineTileSourceBase(
    "EsriWorldStreetMap", 0, 19, 256, "",
    arrayOf("https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/"),
    "Tiles © Esri"
) {
    override fun getTileURLString(pMapTileIndex: Long): String =
        baseUrl + MapTileIndex.getZoom(pMapTileIndex) + "/" +
            MapTileIndex.getY(pMapTileIndex) + "/" + MapTileIndex.getX(pMapTileIndex)
}

// A partir deste zoom os nomes aparecem (antes disso os pinos ficam muito juntos)
private const val ZOOM_NOMES = 15.0

// Centro aproximado do Recife
private const val CENTRO_LAT = -8.085
private const val CENTRO_LNG = -34.90
