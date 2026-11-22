package br.edu.novaroma.rotadosabor

import br.edu.novaroma.rotadosabor.data.ApiJson
import br.edu.novaroma.rotadosabor.data.RotaApi
import br.edu.novaroma.rotadosabor.data.SincronizadorReservas
import br.edu.novaroma.rotadosabor.model.Categoria
import br.edu.novaroma.rotadosabor.model.DadosRestaurantes
import br.edu.novaroma.rotadosabor.model.OpcoesReserva
import br.edu.novaroma.rotadosabor.model.Reserva
import br.edu.novaroma.rotadosabor.model.Restaurante
import br.edu.novaroma.rotadosabor.state.AppState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// TESTES — ligação do app com a API (JSON, mistura de listas e sincronização de reservas)
class ApiTest {

    @Test
    fun json_leRestaurantesEIgnoraCategoriaDesconhecida() {
        val json = """[
            {"id":"a","nome":"A","categoria":"PIZZA","bairro":"B","endereco":"E","descricao":"D"},
            {"id":"b","nome":"B","categoria":"INVENTADA","bairro":"B","endereco":"E","descricao":"D"}
        ]"""
        val lista = ApiJson.restaurantes(json)
        assertEquals(listOf("a"), lista.map { it.id })
        assertEquals(Categoria.PIZZA, lista.first().categoria)
    }

    @Test
    fun json_leReservaDoServidor() {
        val r = ApiJson.reserva(
            """{"id":7,"restauranteId":"leite","restauranteNome":"Restaurante Leite",
                "dia":"Hoje 28/11","horario":"20:00","mesa":"Mesa para 4 pessoas","pessoas":4}"""
        )
        assertEquals(7, r.id)
        assertEquals(4, r.pessoas)
    }

    @Test
    fun restaurantesDoServidor_mantemAOrdemDoApp() {
        val estado = AppState()
        val embaralhada = DadosRestaurantes.lista.reversed()
        estado.atualizarRestaurantes(embaralhada)
        assertEquals(DadosRestaurantes.lista.map { it.id }, estado.restaurantes.map { it.id })
    }

    @Test
    fun restaurantesDoServidor_listaVaziaNaoApagaOsDoAparelho() {
        val estado = AppState()
        estado.atualizarRestaurantes(emptyList())
        assertEquals(14, estado.restaurantes.size)
    }

    @Test
    fun mesclarReservas_juntaServidorEAparelho() {
        val estado = AppState()
        val local = estado.reservar(DadosRestaurantes.lista.first(), "Hoje", "20:00", OpcoesReserva.mesas.first())
        val doServidor = Reserva(5, "leite", "Restaurante Leite", "Hoje", "19:00", "Mesa para 2 pessoas", 2)
        estado.mesclarReservas(listOf(doServidor))
        assertEquals(setOf(5, local.id), estado.reservas.map { it.id }.toSet())
    }

    // API de mentira: guarda o que o app mandou
    private class ApiFalsa(var servidorOnline: Boolean = true) : RotaApi {
        val criadas = mutableListOf<String>()
        val canceladas = mutableListOf<Int>()
        private var proximoId = 100

        override fun restaurantes(): List<Restaurante>? = null
        override fun listarReservas(email: String): List<Reserva>? = null
        override fun criarReserva(email: String, restauranteId: String, dia: String, horario: String, mesa: String): Reserva? {
            if (!servidorOnline) return null
            criadas += "$email|$restauranteId"
            return Reserva(proximoId++, restauranteId, "Nome", dia, horario, mesa, 2)
        }
        override fun cancelarReserva(id: Int, email: String): Boolean {
            canceladas += id
            return true
        }
    }

    private fun comSincronizador(api: RotaApi, bloco: (AppState) -> Unit) = runBlocking {
        val estado = AppState().also { it.login("ana@exemplo.com") }
        val tarefa = Job()
        val escopo = CoroutineScope(tarefa + Dispatchers.Default)
        // Dispatchers.Main não existe no teste: usa o mesmo despachante nos dois
        estado.remotas = SincronizadorReservas(api, estado, escopo, Dispatchers.Unconfined, Dispatchers.Default)
        bloco(estado)
        Thread.sleep(300)
        tarefa.cancelAndJoin()
    }

    @Test
    fun reservar_enviaAoServidorETrocaOIdProvisorio() {
        val api = ApiFalsa()
        var ids = emptyList<Int>()
        comSincronizador(api) { estado ->
            estado.reservar(DadosRestaurantes.lista.first(), "Hoje", "20:00", OpcoesReserva.mesas.first())
            Thread.sleep(300)
            ids = estado.reservas.map { it.id }
        }
        assertEquals(1, api.criadas.size)
        assertEquals(listOf(100), ids)
    }

    @Test
    fun cancelarLogoDepoisDeReservar_cancelaNoServidorTambem() {
        val api = ApiFalsa()
        comSincronizador(api) { estado ->
            val r = estado.reservar(DadosRestaurantes.lista.first(), "Hoje", "20:00", OpcoesReserva.mesas.first())
            estado.cancelarReserva(r.id)
        }
        assertEquals(listOf(100), api.canceladas)
        assertTrue(api.criadas.isNotEmpty())
    }

    @Test
    fun semInternet_reservaFicaNoAparelho() {
        val api = ApiFalsa(servidorOnline = false)
        var quantidade = 0
        comSincronizador(api) { estado ->
            estado.reservar(DadosRestaurantes.lista.first(), "Hoje", "20:00", OpcoesReserva.mesas.first())
            Thread.sleep(300)
            quantidade = estado.reservas.size
        }
        assertEquals(1, quantidade)
        assertTrue(api.canceladas.isEmpty())
    }
}
