package br.edu.novaroma.rotadosabor.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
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
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.io.File

// MAPA — pinos de todos os restaurantes no mapa do Recife (OpenStreetMap, sem chave de API)
// ← aba "Mapa" da barra inferior | toque num pino → Detalhes (rota "detalhes/{id}")
@Composable
fun MapaScreen(
    restaurantes: List<Restaurante>,
    onAbrirDetalhes: (id: String) -> Unit
) {
    val context = LocalContext.current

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
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            isTilesScaledToDpi = true
            controller.setZoom(13.0)
            controller.setCenter(GeoPoint(CENTRO_LAT, CENTRO_LNG))
        }
    }
    val icone = remember { ContextCompat.getDrawable(context, R.drawable.ic_pino_mapa) }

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
                "Toque num pino para abrir o restaurante",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        AndroidView(
            factory = { mapa },
            update = { view ->
                view.overlays.clear()
                restaurantes.filter { it.latitude != 0.0 }.forEach { r ->
                    val pino = Marker(view).apply {
                        position = GeoPoint(r.latitude, r.longitude)
                        title = r.nome
                        snippet = "${r.categoria.rotulo} • ${r.bairro}"
                        icone?.let { icon = it }
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        setOnMarkerClickListener { _, _ ->
                            onAbrirDetalhes(r.id)
                            true
                        }
                    }
                    view.overlays.add(pino)
                }
                view.invalidate()
            },
            // clipToBounds: sem isso o mapa desenha por cima do título e da barra do topo
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clipToBounds()
        )

        // Crédito obrigatório dos dados do mapa
        Text(
            "© colaboradores do OpenStreetMap",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
        )
    }
}

// Centro aproximado do Recife
private const val CENTRO_LAT = -8.085
private const val CENTRO_LNG = -34.90
