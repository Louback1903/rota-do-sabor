package br.edu.novaroma.rotadosabor.data

import android.content.Context
import br.edu.novaroma.rotadosabor.model.ContaDono
import br.edu.novaroma.rotadosabor.model.Mesa
import br.edu.novaroma.rotadosabor.model.ReservaDoPainel
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.URLEncoder

// Sessão do dono vencida ou encerrada (401 nas rotas /dono) → volta para o login do restaurante
class SessaoDoDonoExpirada : IOException("Sessão do restaurante expirada")

// Painel do dono: reservas do dia + mesas do salão
data class PainelDono(val restauranteNome: String, val reservas: List<ReservaDoPainel>, val mesas: List<Mesa>)

// ÁREA DO RESTAURANTE — planta do salão (cliente) e painel do dono, no mesmo serviço de reservas (backend-sd/src/salao.js)
// Métodos bloqueantes (rodar em Dispatchers.IO). Falha de rede → FalhaDeRede.
class SalaoApi(private val urlBase: String = ConfigServidor.URL_BASE, private val timeoutMs: Int = 4000) {

    // GET /restaurantes/:id/mesas — planta com as mesas já reservadas no dia/horário
    fun mesas(restauranteId: String, dataIso: String, horario: String): List<Mesa> {
        val q = "?data=${codificar(dataIso)}&horario=${codificar(horario)}"
        val (status, corpo) = chamar("GET", "/restaurantes/${codificar(restauranteId)}/mesas$q")
        if (status != 200) throw FalhaDeRede("GET mesas respondeu $status")
        return lerJson { JSONObject(corpo).getJSONArray("mesas").paraMesas() }
    }

    // POST /dono/login — null = e-mail ou senha errados
    fun entrar(email: String, senha: String): ContaDono? {
        val json = JSONObject().put("email", email.trim()).put("senha", senha)
        val (status, corpo) = chamar("POST", "/dono/login", json.toString())
        if (status == 401) return null
        if (status != 200) throw FalhaDeRede("POST /dono/login respondeu $status")
        return lerJson {
            val o = JSONObject(corpo)
            ContaDono(o.getString("token"), o.getString("restauranteId"), o.getString("restauranteNome"))
        }
    }

    // GET /dono/painel?data= — reservas do dia e mesas
    fun painel(token: String, dataIso: String): PainelDono {
        val corpo = doDono(token, "GET", "/dono/painel?data=${codificar(dataIso)}", esperado = 200)
        return lerJson {
            val o = JSONObject(corpo)
            val reservas = o.getJSONArray("reservas")
            PainelDono(
                restauranteNome = o.getString("restauranteNome"),
                reservas = (0 until reservas.length()).map { i ->
                    val r = reservas.getJSONObject(i)
                    ReservaDoPainel(
                        id = r.getInt("id"),
                        dia = r.getString("dia"),
                        horario = r.getString("horario"),
                        mesa = r.getString("mesa"),
                        mesaId = if (r.isNull("mesaId")) null else r.getInt("mesaId"),
                        pessoas = r.getInt("pessoas"),
                        clienteNome = r.optString("clienteNome"),
                        clienteEmail = r.optString("clienteEmail")
                    )
                },
                mesas = o.getJSONArray("mesas").paraMesas()
            )
        }
    }

    // PUT /dono/mesas — salva a planta inteira
    fun salvarPlanta(token: String, mesas: List<Mesa>): List<Mesa> {
        val lista = JSONArray()
        mesas.forEach { m ->
            lista.put(
                JSONObject().put("id", m.id ?: JSONObject.NULL).put("nome", m.nome).put("lugares", m.lugares)
                    .put("x", m.x.toDouble()).put("y", m.y.toDouble())
            )
        }
        val corpo = doDono(token, "PUT", "/dono/mesas", JSONObject().put("mesas", lista).toString(), 200)
        return lerJson { JSONObject(corpo).getJSONArray("mesas").paraMesas() }
    }

    // PATCH /dono/mesas/:id — 0 = livre; N = ocupada, libera em ~N min
    fun definirEspera(token: String, mesaId: Int, minutos: Int) {
        doDono(token, "PATCH", "/dono/mesas/$mesaId", JSONObject().put("esperaMin", minutos).toString(), 200)
    }

    // DELETE /dono/reservas/:id — o restaurante cancela a reserva
    fun cancelarReserva(token: String, id: Int) {
        doDono(token, "DELETE", "/dono/reservas/$id", esperado = 204)
    }

    // POST /dono/sair — encerra a sessão no servidor (sem conexão: só apaga do aparelho)
    fun sair(token: String) {
        runCatching { chamar("POST", "/dono/sair", "{}", mapOf(CABECALHO to token)) }
    }

    private fun doDono(token: String, metodo: String, caminho: String, corpo: String? = null, esperado: Int): String {
        val (status, texto) = chamar(metodo, caminho, corpo, mapOf(CABECALHO to token))
        if (status == 401) throw SessaoDoDonoExpirada()
        if (status != esperado) {
            val msg = runCatching { JSONObject(texto).optString("erro") }.getOrNull()
            throw FalhaDeRede(msg?.ifBlank { null } ?: "$metodo $caminho respondeu $status")
        }
        return texto
    }

    private fun chamar(metodo: String, caminho: String, corpo: String? = null, cabecalhos: Map<String, String> = emptyMap()) =
        chamarServidor(urlBase, metodo, caminho, corpo, cabecalhos, timeoutMs)

    private fun <T> lerJson(bloco: () -> T): T = try {
        bloco()
    } catch (e: Exception) {
        throw FalhaDeRede("Resposta do servidor fora do formato esperado", e)
    }

    private fun JSONArray.paraMesas(): List<Mesa> = (0 until length()).map { i ->
        val m = getJSONObject(i)
        Mesa(
            id = m.getInt("id"),
            nome = m.getString("nome"),
            lugares = m.getInt("lugares"),
            x = m.getDouble("x").toFloat(),
            y = m.getDouble("y").toFloat(),
            reservada = m.optBoolean("reservada"),
            esperaMin = m.optInt("esperaMin")
        )
    }

    private fun codificar(t: String) = URLEncoder.encode(t, "UTF-8")

    private companion object {
        const val CABECALHO = "X-Dono-Token"
    }
}

// Sessão do dono guardada no aparelho (SharedPreferences "sessao_dono"), separada da sessão do cliente
class SessaoDonoRepository(context: Context) {
    private val prefs = context.getSharedPreferences("sessao_dono", Context.MODE_PRIVATE)

    val conta: ContaDono?
        get() {
            val token = prefs.getString("token", null) ?: return null
            return ContaDono(token, prefs.getString("restauranteId", "") ?: "", prefs.getString("restauranteNome", "") ?: "")
        }

    fun abrir(conta: ContaDono) {
        prefs.edit().putString("token", conta.token).putString("restauranteId", conta.restauranteId)
            .putString("restauranteNome", conta.restauranteNome).apply()
    }

    fun encerrar() = prefs.edit().clear().apply()
}
