package br.edu.novaroma.rotadosabor.data

import br.edu.novaroma.rotadosabor.BuildConfig
import br.edu.novaroma.rotadosabor.model.Reserva
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

// Endereço do serviço de reservas (pasta backend-sd/): é o BALANCEADOR (porta 3000), que reparte os pedidos entre as cópias.
// Vem do app/build.gradle.kts (BuildConfig.SERVIDOR_URL). Padrão: http://127.0.0.1:3000 com o comando
// "adb reverse tcp:3000 tcp:3000" (celular no cabo USB ou emulador: a porta 3000 do aparelho vira a do PC).
object ConfigServidor {
    val URL_BASE: String = BuildConfig.SERVIDOR_URL

    // Chave de API enviada em todo pedido (cabeçalho X-API-Key). Vem de backend-sd/.chave na hora da compilação.
    const val CABECALHO_CHAVE = "X-API-Key"
    val API_KEY: String = BuildConfig.API_KEY
}

// Falha de comunicação: sem rede, timeout, servidor caído (5xx), limite de pedidos (429), chave ou login
// recusados (401) ou resposta fora do contrato.
// É o único erro que o retry repete (Aula 1: falha de comunicação; Aula 4: timeout, 500, contrato quebrado)
class FalhaDeRede(mensagem: String, causa: Throwable? = null) : IOException(mensagem, causa)

// Dados enviados no POST /reservas
data class PedidoReserva(
    val restauranteId: String,
    val usuario: String,
    val dataIso: String,
    val dia: String,
    val horario: String,
    val mesa: String,
    val pessoas: Int,
    val mesaId: Int? = null, // mesa escolhida na planta do salão (2.2.0)
    val nome: String = "" // nome de quem reserva → aparece no painel do restaurante
)

// Resposta do servidor ao pedido de reserva
sealed interface RespostaReserva {
    data class Criada(val reserva: Reserva) : RespostaReserva
    data class HorarioOcupado(val mensagem: String) : RespostaReserva // HTTP 409
    data class Invalida(val mensagem: String) : RespostaReserva // HTTP 400
}

// Contrato com o servidor (reservas). Todos os métodos bloqueiam (rodar fora da thread principal)
// e só lançam FalhaDeRede. Os restaurantes ficam no RestauranteRepository (padrão da quinta: API → cache → lista fixa).
interface ReservasApi {
    fun reservasDe(usuario: String): List<Reserva>
    fun criarReserva(pedido: PedidoReserva, chaveIdempotencia: String): RespostaReserva
    fun cancelar(id: Int, usuario: String)
}

// Cliente HTTP puro (HttpURLConnection + JSON), sem bibliotecas externas
// tokenFirebase: devolve o ID token do login Google (null = conta local de e-mail/senha). Vai no cabeçalho
// "Authorization: Bearer ..." e o servidor confere a assinatura do Google (SEGURANÇA DO FIREBASE).
class HttpReservasApi(
    private val urlBase: String = ConfigServidor.URL_BASE,
    private val timeoutMs: Int = 8000, // nuvem: margem para a rede móvel
    private val tokenFirebase: () -> String? = { null }
) : ReservasApi {

    override fun reservasDe(usuario: String): List<Reserva> {
        val (status, corpo) = chamar("GET", "/reservas?usuario=${codificar(usuario)}")
        if (status != 200) throw FalhaDeRede("GET /reservas respondeu $status")
        return lerJson { JSONArray(corpo).mapObjetos { it.paraReserva() } }
    }

    override fun criarReserva(pedido: PedidoReserva, chaveIdempotencia: String): RespostaReserva {
        val json = JSONObject()
            .put("restauranteId", pedido.restauranteId)
            .put("usuario", pedido.usuario)
            .put("data", pedido.dataIso)
            .put("dia", pedido.dia)
            .put("horario", pedido.horario)
            .put("mesa", pedido.mesa)
            .put("pessoas", pedido.pessoas)
            .put("nome", pedido.nome)
        pedido.mesaId?.let { json.put("mesaId", it) }
        val (status, corpo) = chamar("POST", "/reservas", json.toString(), chaveIdempotencia)
        return when (status) {
            200, 201 -> RespostaReserva.Criada(lerJson { JSONObject(corpo).paraReserva() })
            409 -> RespostaReserva.HorarioOcupado(mensagemDeErro(corpo, "Horário indisponível."))
            400 -> RespostaReserva.Invalida(mensagemDeErro(corpo, "Dados da reserva inválidos."))
            else -> throw FalhaDeRede("POST /reservas respondeu $status")
        }
    }

    override fun cancelar(id: Int, usuario: String) {
        val (status, _) = chamar("DELETE", "/reservas/$id?usuario=${codificar(usuario)}")
        // 404 = já não existe no servidor: o objetivo (não ter a reserva) foi atingido
        if (status != 204 && status != 404) throw FalhaDeRede("DELETE /reservas respondeu $status")
    }

    // Uma chamada HTTP com chave, token do Google e chave de idempotência. 401 também vira FalhaDeRede.
    private fun chamar(
        metodo: String,
        caminho: String,
        corpo: String? = null,
        chaveIdempotencia: String? = null
    ): Pair<Int, String> {
        val cabecalhos = buildMap {
            tokenFirebase()?.let { put("Authorization", "Bearer $it") }
            if (chaveIdempotencia != null) put("Idempotency-Key", chaveIdempotencia)
        }
        val resposta = chamarServidor(urlBase, metodo, caminho, corpo, cabecalhos, timeoutMs)
        if (resposta.first == 401) throw FalhaDeRede("Chave de API ou login recusados pelo servidor (401)")
        return resposta
    }

    // JSON fora do formato esperado = contrato quebrado (Aula 4)
    private fun <T> lerJson(bloco: () -> T): T = try {
        bloco()
    } catch (e: Exception) {
        throw FalhaDeRede("Resposta do servidor fora do formato esperado", e)
    }

    private fun mensagemDeErro(corpo: String, padrao: String): String =
        runCatching { JSONObject(corpo).optString("erro", padrao) }.getOrDefault(padrao)

    private fun codificar(texto: String) = URLEncoder.encode(texto, "UTF-8")

    private fun <T> JSONArray.mapObjetos(f: (JSONObject) -> T): List<T> =
        (0 until length()).map { f(getJSONObject(it)) }

    private fun JSONObject.paraReserva() = Reserva(
        id = getInt("id"),
        restauranteId = getString("restauranteId"),
        restauranteNome = getString("restauranteNome"),
        dia = getString("dia"),
        horario = getString("horario"),
        mesa = getString("mesa"),
        pessoas = getInt("pessoas")
    )
}

// Uma chamada HTTP ao serviço de reservas (usada também pela área do restaurante, SalaoApi.kt).
// ← AppViewModel na abertura do app: "acorda" o serviço na nuvem (plano grátis dorme sem uso e leva ~1 min
// para voltar), assim ele já está de pé quando a pessoa chega na reserva. Falha aqui é ignorada.
fun acordarServidor(urlBase: String = ConfigServidor.URL_BASE) {
    runCatching { chamarServidor(urlBase, "GET", "/saude", timeoutMs = 90_000) }
}

// Sempre manda a chave de API. Erro de rede, timeout, 429 e 5xx viram FalhaDeRede; os outros status voltam para quem chamou.
internal fun chamarServidor(
    urlBase: String,
    metodo: String,
    caminho: String,
    corpo: String? = null,
    cabecalhos: Map<String, String> = emptyMap(),
    timeoutMs: Int = 3000
): Pair<Int, String> {
    val conexao = try {
        URL(urlBase + caminho).openConnection() as HttpURLConnection
    } catch (e: IOException) {
        throw FalhaDeRede("Endereço do servidor inválido", e)
    }
    try {
        conexao.requestMethod = metodo
        conexao.connectTimeout = timeoutMs
        conexao.readTimeout = timeoutMs
        conexao.setRequestProperty("Accept", "application/json")
        conexao.setRequestProperty(ConfigServidor.CABECALHO_CHAVE, ConfigServidor.API_KEY)
        cabecalhos.forEach { (nome, valor) -> conexao.setRequestProperty(nome, valor) }
        if (corpo != null) {
            conexao.doOutput = true
            conexao.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            conexao.outputStream.use { it.write(corpo.toByteArray(Charsets.UTF_8)) }
        }
        val status = conexao.responseCode
        if (status == 429 || status >= 500) throw FalhaDeRede("Servidor respondeu $status")
        val stream = if (status >= 400) conexao.errorStream else conexao.inputStream
        val texto = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
        return status to texto
    } catch (e: FalhaDeRede) {
        throw e
    } catch (e: IOException) {
        throw FalhaDeRede("Sem conexão com o servidor", e)
    } finally {
        conexao.disconnect()
    }
}
