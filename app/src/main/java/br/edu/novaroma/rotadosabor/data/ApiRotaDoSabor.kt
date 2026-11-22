package br.edu.novaroma.rotadosabor.data

import br.edu.novaroma.rotadosabor.model.Reserva
import br.edu.novaroma.rotadosabor.model.Restaurante
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

// Contrato usado pelo Sincronizador (existe para poder trocar por um falso nos testes)
interface RotaApi {
    fun restaurantes(): List<Restaurante>?
    fun listarReservas(email: String): List<Reserva>?
    fun criarReserva(email: String, restauranteId: String, dia: String, horario: String, mesa: String): Reserva?
    fun cancelarReserva(id: Int, email: String): Boolean
}

// CLIENTE DA API — conversa com o servidor (backend/) pela internet
// Qualquer falha (sem internet, servidor dormindo) devolve null/false: o app segue com os dados do aparelho
// ← criada em AppNavigation | chamar sempre fora da thread principal (Dispatchers.IO)
class ApiRotaDoSabor(private val urlBase: String) : RotaApi {

    override fun restaurantes(): List<Restaurante>? =
        chamar("GET", "/restaurantes")?.takeIf { it.first == 200 }
            ?.let { runCatching { ApiJson.restaurantes(it.second) }.getOrNull() }

    override fun listarReservas(email: String): List<Reserva>? =
        chamar("GET", "/reservas?email=${codificar(email)}")?.takeIf { it.first == 200 }
            ?.let { runCatching { ApiJson.reservas(it.second) }.getOrNull() }

    override fun criarReserva(
        email: String, restauranteId: String, dia: String, horario: String, mesa: String
    ): Reserva? =
        chamar("POST", "/reservas", ApiJson.corpoDaReserva(email, restauranteId, dia, horario, mesa))
            ?.takeIf { it.first == 201 }
            ?.let { runCatching { ApiJson.reserva(it.second) }.getOrNull() }

    // 404 = já não existe no servidor, então para o app também está cancelada
    override fun cancelarReserva(id: Int, email: String): Boolean =
        chamar("DELETE", "/reservas/$id?email=${codificar(email)}")?.first in listOf(204, 404)

    private fun codificar(texto: String) = URLEncoder.encode(texto, "UTF-8")

    // Devolve (código HTTP, corpo) ou null se não conseguiu falar com o servidor
    private fun chamar(metodo: String, caminho: String, corpo: String? = null): Pair<Int, String>? =
        runCatching {
            val conexao = URL(urlBase + caminho).openConnection() as HttpURLConnection
            try {
                conexao.requestMethod = metodo
                conexao.connectTimeout = 10_000
                // Servidor gratuito do Render leva até ~1 min para acordar
                conexao.readTimeout = 60_000
                conexao.setRequestProperty("Accept", "application/json")
                if (corpo != null) {
                    conexao.doOutput = true
                    conexao.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    conexao.outputStream.use { it.write(corpo.toByteArray(Charsets.UTF_8)) }
                }
                val codigo = conexao.responseCode
                val fluxo = if (codigo in 200..299) conexao.inputStream else conexao.errorStream
                val texto = fluxo?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                codigo to texto
            } finally {
                conexao.disconnect()
            }
        }.getOrNull()
}
