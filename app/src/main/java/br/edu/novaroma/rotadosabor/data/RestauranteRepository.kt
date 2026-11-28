package br.edu.novaroma.rotadosabor.data

import br.edu.novaroma.rotadosabor.model.Categoria
import br.edu.novaroma.rotadosabor.model.DadosRestaurantes
import br.edu.novaroma.rotadosabor.model.Restaurante
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

// De onde veio a lista mostrada na tela
enum class OrigemDados { API, CACHE, LOCAL }

data class ResultadoRestaurantes(val lista: List<Restaurante>, val origem: OrigemDados)

// RESTAURANTES (API REST) — busca a lista no servidor; sem internet usa o cache do SQLite e, por último, a lista fixa
// ← usado pelo AppViewModel | servidor: GET {baseUrl}/restaurantes — API do catálogo (segunda), publicada no Render
// Tolerância a falhas (sexta): até 3 tentativas com espera crescente; sem resposta → cache SQLite → lista fixa
class RestauranteRepository(
    private val banco: BancoLocal?,
    private val baseUrl: String = URL_PADRAO
) {

    suspend fun buscar(): ResultadoRestaurantes = withContext(Dispatchers.IO) {
        val daApi = tentarApi()
        if (daApi != null) {
            banco?.salvarCache(CHAVE_CACHE, daApi)
            converter(daApi, DadosRestaurantes.lista)?.let { return@withContext ResultadoRestaurantes(it, OrigemDados.API) }
        }
        banco?.lerCache(CHAVE_CACHE)?.let { cache ->
            converter(cache, DadosRestaurantes.lista)?.let { return@withContext ResultadoRestaurantes(it, OrigemDados.CACHE) }
        }
        ResultadoRestaurantes(DadosRestaurantes.lista, OrigemDados.LOCAL)
    }

    // 3 tentativas com espera crescente (2 s, 4 s): o Render gratuito "dorme" e demora para acordar
    private suspend fun tentarApi(): String? {
        var espera = 2_000L
        repeat(TENTATIVAS) { tentativa ->
            try {
                return requisitar("$baseUrl/restaurantes")
            } catch (_: Exception) {
                if (tentativa < TENTATIVAS - 1) {
                    delay(espera)
                    espera *= 2
                }
            }
        }
        return null
    }

    private fun requisitar(endereco: String): String {
        val conexao = URL(endereco).openConnection() as HttpURLConnection
        try {
            conexao.connectTimeout = 15_000
            conexao.readTimeout = 45_000
            conexao.setRequestProperty("Accept", "application/json")
            val codigo = conexao.responseCode
            if (codigo != HttpURLConnection.HTTP_OK) error("HTTP $codigo")
            return conexao.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conexao.disconnect()
        }
    }

    companion object {
        const val URL_PADRAO = "https://rota-do-sabor-api.onrender.com"
        private const val CHAVE_CACHE = "restaurantes"
        private const val TENTATIVAS = 3

        // JSON da API → lista do app; mantém a ordem e as coordenadas da lista local (a API não tem coordenadas)
        // null = JSON inválido ou vazio
        fun converter(json: String, locais: List<Restaurante>): List<Restaurante>? = try {
            val array = JSONArray(json)
            val porId = locais.associateBy { it.id }
            val lista = (0 until array.length()).mapNotNull { i ->
                val o = array.getJSONObject(i)
                val categoria = runCatching { Categoria.valueOf(o.getString("categoria")) }.getOrNull()
                    ?: return@mapNotNull null
                val id = o.getString("id")
                val local = porId[id]
                Restaurante(
                    id = id,
                    nome = o.getString("nome"),
                    categoria = categoria,
                    bairro = o.optString("bairro"),
                    endereco = o.optString("endereco"),
                    descricao = o.optString("descricao"),
                    latitude = local?.latitude ?: 0.0,
                    longitude = local?.longitude ?: 0.0
                )
            }
            val ordem = locais.map { it.id }
            lista.sortedBy { ordem.indexOf(it.id).let { p -> if (p < 0) Int.MAX_VALUE else p } }
                .takeIf { it.isNotEmpty() }
        } catch (_: Exception) {
            null
        }
    }
}
