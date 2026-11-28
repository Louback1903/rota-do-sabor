package br.edu.novaroma.rotadosabor

import br.edu.novaroma.rotadosabor.data.FalhaDeRede
import br.edu.novaroma.rotadosabor.data.HttpReservasApi
import br.edu.novaroma.rotadosabor.data.PedidoReserva
import br.edu.novaroma.rotadosabor.data.ReservaRepository
import br.edu.novaroma.rotadosabor.data.ReservasApi
import br.edu.novaroma.rotadosabor.data.RespostaReserva
import br.edu.novaroma.rotadosabor.data.ResultadoReservar
import br.edu.novaroma.rotadosabor.data.comRetry
import br.edu.novaroma.rotadosabor.model.DadosRestaurantes
import br.edu.novaroma.rotadosabor.model.OpcoesReserva
import br.edu.novaroma.rotadosabor.model.Reserva
import br.edu.novaroma.rotadosabor.state.AppState
import com.sun.net.httpserver.HttpServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.InetSocketAddress

// TESTES — conceitos de Sistemas Distribuídos: retry (tolerância a falhas), respostas do servidor (409),
// idempotência e o token do Firebase enviado ao servidor

// Servidor de mentira: falha as primeiras N chamadas e depois responde o que foi combinado
private class ApiFalsa(
    var falhasAntes: Int = 0,
    var respostaReserva: RespostaReserva = RespostaReserva.Criada(reservaPadrao())
) : ReservasApi {
    var chamadas = 0
    val chavesRecebidas = mutableListOf<String>()
    var cancelados = mutableListOf<Int>()

    private fun talvezFalhar() {
        chamadas++
        if (chamadas <= falhasAntes) throw FalhaDeRede("sem rede")
    }

    override fun reservasDe(usuario: String): List<Reserva> {
        talvezFalhar()
        return listOf(reservaPadrao())
    }

    override fun criarReserva(pedido: PedidoReserva, chaveIdempotencia: String): RespostaReserva {
        talvezFalhar()
        chavesRecebidas.add(chaveIdempotencia)
        return respostaReserva
    }

    override fun cancelar(id: Int, usuario: String) {
        talvezFalhar()
        cancelados.add(id)
    }
}

private fun reservaPadrao() = Reserva(7, "bargaco", "Bargaço", "Hoje 10/01", "20:00", "Mesa para 4 pessoas", 4)

class SistemasDistribuidosTest {

    private val esperas = mutableListOf<Long>()
    private fun repositorio(api: ReservasApi) =
        ReservaRepository(api, tentativas = 3, dormir = { esperas.add(it) }, novaChave = { "chave-fixa" })

    private fun reservar(repo: ReservaRepository) = repo.reservar(
        DadosRestaurantes.lista.first(), "ana@exemplo.com", OpcoesReserva.dias().first(), "20:00", OpcoesReserva.mesas[1]
    )

    // ---- Tolerância a falhas: retry com espera crescente ----

    @Test
    fun retry_tentaDeNovoEComEsperaCrescente() {
        var tentativas = 0
        val esperasLocais = mutableListOf<Long>()
        val resultado = comRetry(tentativas = 3, esperaInicialMs = 100, dormir = { esperasLocais.add(it) }) {
            tentativas++
            if (tentativas < 3) throw FalhaDeRede("caiu")
            "ok"
        }
        assertEquals("ok", resultado)
        assertEquals(3, tentativas)
        assertEquals(listOf(100L, 200L), esperasLocais)
    }

    @Test(expected = FalhaDeRede::class)
    fun retry_desisteDepoisDasTentativas() {
        comRetry(tentativas = 3, dormir = {}) { throw FalhaDeRede("sempre cai") }
    }

    @Test
    fun retry_naoRepeteErroQueNaoEDeRede() {
        var tentativas = 0
        try {
            comRetry(tentativas = 3, dormir = {}) {
                tentativas++
                throw IllegalStateException("bug")
            }
        } catch (_: IllegalStateException) {
        }
        assertEquals(1, tentativas)
    }

    // ---- Sem servidor: o app não trava ----

    @Test
    fun reservasDoUsuario_semServidorDevolveNull() {
        assertNull(repositorio(ApiFalsa(falhasAntes = 99)).reservasDe("ana@exemplo.com"))
    }

    // ---- Concorrência / consistência: respostas do servidor ----

    @Test
    fun reservar_confirmadaQuandoServidorCria() {
        val resultado = reservar(repositorio(ApiFalsa()))
        assertEquals(ResultadoReservar.Confirmada(reservaPadrao()), resultado)
    }

    @Test
    fun reservar_conflito409VirouMensagemSemRetry() {
        val api = ApiFalsa(respostaReserva = RespostaReserva.HorarioOcupado("Esse horário já foi reservado."))
        val resultado = reservar(repositorio(api))
        assertEquals(ResultadoReservar.HorarioOcupado("Esse horário já foi reservado."), resultado)
        assertEquals(1, api.chamadas) // 409 não é falha de rede: não se repete
        assertTrue(esperas.isEmpty())
    }

    @Test
    fun reservar_semConexaoNaoCriaReservaLocal() {
        val api = ApiFalsa(falhasAntes = 99)
        assertEquals(ResultadoReservar.SemConexao, reservar(repositorio(api)))
    }

    @Test
    fun reservar_retryUsaAMesmaChaveDeIdempotencia() {
        var contador = 0
        val api = ApiFalsa(falhasAntes = 2)
        val repo = ReservaRepository(api, 3, dormir = {}, novaChave = { "chave-${++contador}" })
        reservar(repo)
        assertEquals(1, contador) // uma chave por clique
        assertEquals(listOf("chave-1"), api.chavesRecebidas)
    }

    @Test
    fun cancelar_confirmaNoServidorEInformaFalhaSemConexao() {
        val ok = ApiFalsa()
        assertTrue(repositorio(ok).cancelar(7, "ana@exemplo.com"))
        assertEquals(listOf(7), ok.cancelados)
        assertFalse(repositorio(ApiFalsa(falhasAntes = 99)).cancelar(7, "ana@exemplo.com"))
    }

    // ---- Dados da tela de reserva ----

    @Test
    fun dias_temDataIsoAaaaMmDdDiferenteParaCadaDia() {
        val datas = OpcoesReserva.dias().map { it.iso }
        assertTrue(datas.all { Regex("""\d{4}-\d{2}-\d{2}""").matches(it) })
        assertEquals(datas.size, datas.toSet().size)
    }

    // ---- Reserva confirmada pelo servidor entra na lista do app ----

    @Test
    fun appState_guardaReservaComOIdDoServidorESemDuplicarNaSincronizacao() {
        val estado = AppState()
        estado.adicionarReserva(reservaPadrao()) // id 7 veio do servidor
        estado.espelharServidor(listOf(reservaPadrao(), reservaPadrao().copy(id = 9, horario = "21:00")))
        assertEquals(listOf(7, 9), estado.reservas.map { it.id })
        // uma reserva local nova não reaproveita id do servidor
        val local = estado.reservar(DadosRestaurantes.lista.first(), "Seg. 01/01", "12:00", OpcoesReserva.mesas[0])
        assertEquals(10, local.id)
    }

    // Reserva antiga só do aparelho (2.0) com o MESMO número de uma do servidor: não pode sobrar nem se misturar
    @Test
    fun appState_espelhaOServidorTirandoReservaAntigaDeMesmoNumero() {
        val estado = AppState()
        val antiga = estado.reservar(DadosRestaurantes.lista.last(), "Sex. 27/11", "20:00", OpcoesReserva.mesas[0])
        val doServidor = reservaPadrao().copy(id = antiga.id)
        estado.espelharServidor(listOf(doServidor))
        assertEquals(listOf(doServidor), estado.reservas.toList())
        // servidor sem reservas (canceladas em outro aparelho) → lista vazia
        estado.espelharServidor(emptyList())
        assertTrue(estado.reservas.isEmpty())
    }

    // ---- Segurança do Firebase: o token do login Google vai no cabeçalho Authorization ----

    // Servidor HTTP de verdade (do próprio Java) que responde 201 e guarda os cabeçalhos recebidos
    private fun comServidorFalso(bloco: (url: String, cabecalhos: MutableList<Map<String, String?>>) -> Unit) {
        val recebidos = mutableListOf<Map<String, String?>>()
        val servidor = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        servidor.createContext("/reservas") { troca ->
            recebidos.add(
                mapOf(
                    "Authorization" to troca.requestHeaders.getFirst("Authorization"),
                    "X-API-Key" to troca.requestHeaders.getFirst("X-API-Key"),
                    "Idempotency-Key" to troca.requestHeaders.getFirst("Idempotency-Key")
                )
            )
            val corpo = """{"id":5,"restauranteId":"bargaco","restauranteNome":"Bargaço","dia":"Qui. 10/01",
                "horario":"20:00","mesa":"Mesa para 4 pessoas","pessoas":4}""".toByteArray()
            troca.sendResponseHeaders(201, corpo.size.toLong())
            troca.responseBody.use { it.write(corpo) }
        }
        servidor.start()
        try {
            bloco("http://127.0.0.1:${servidor.address.port}", recebidos)
        } finally {
            servidor.stop(0)
        }
    }

    private val pedido = br.edu.novaroma.rotadosabor.data.PedidoReserva(
        "bargaco", "ana@gmail.com", "2030-01-10", "Qui. 10/01", "20:00", "Mesa para 4 pessoas", 4
    )

    @Test
    fun http_comLoginGoogleEnviaOTokenDoFirebaseEAChaveDoApp() = comServidorFalso { url, recebidos ->
        val api = HttpReservasApi(urlBase = url, tokenFirebase = { "token-do-google" })
        val resposta = api.criarReserva(pedido, "chave-1")
        assertTrue(resposta is br.edu.novaroma.rotadosabor.data.RespostaReserva.Criada)
        assertEquals("Bearer token-do-google", recebidos.single()["Authorization"])
        assertEquals("chave-1", recebidos.single()["Idempotency-Key"])
        assertTrue(recebidos.single()["X-API-Key"] != null)
    }

    @Test
    fun http_contaLocalNaoEnviaAuthorization() = comServidorFalso { url, recebidos ->
        HttpReservasApi(urlBase = url).criarReserva(pedido, "chave-2")
        assertNull(recebidos.single()["Authorization"])
    }
}
