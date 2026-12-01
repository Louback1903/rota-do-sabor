package br.edu.novaroma.rotadosabor

import br.edu.novaroma.rotadosabor.data.RestauranteRepository
import br.edu.novaroma.rotadosabor.model.Categoria
import br.edu.novaroma.rotadosabor.model.DadosRestaurantes
import br.edu.novaroma.rotadosabor.model.OpcoesReserva
import br.edu.novaroma.rotadosabor.model.Reserva
import br.edu.novaroma.rotadosabor.state.AppState
import br.edu.novaroma.rotadosabor.state.Armazenamento
import br.edu.novaroma.rotadosabor.state.DadosSalvos
import br.edu.novaroma.rotadosabor.state.PerfilSalvo
import br.edu.novaroma.rotadosabor.state.juntar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// TESTES N2 — persistência (AppState ↔ Armazenamento) e conversão da resposta da API
class PersistenciaTest {

    // Armazenamento em memória que imita o SQLite
    private class ArmazenamentoFalso(var dados: DadosSalvos = DadosSalvos()) : Armazenamento {
        override fun carregar() = dados
        override fun salvarPerfil(perfil: PerfilSalvo) { dados = dados.copy(perfil = perfil) }
        override fun salvarFavoritos(ids: List<String>) { dados = dados.copy(favoritos = ids) }
        override fun salvarReserva(reserva: Reserva) {
            dados = dados.copy(reservas = dados.reservas.filter { it.id != reserva.id } + reserva)
        }
        override fun removerReserva(id: Int) { dados = dados.copy(reservas = dados.reservas.filter { it.id != id }) }
        override fun limpar() { dados = DadosSalvos() }
    }

    @Test
    fun dadosSobrevivemAFecharEAbrirOApp() {
        val disco = ArmazenamentoFalso()
        val antes = AppState(disco)
        antes.login("ana@exemplo.com", "Ana Souza")
        antes.salvarPerfil("Ana Souza", "81 99999-0000", "Rua A, 10")
        antes.alternarFavorito("kojima")
        antes.reservar(DadosRestaurantes.lista.first(), "Hoje", "20:00", OpcoesReserva.mesas.first())

        val depois = AppState(disco)
        assertEquals("ana@exemplo.com", depois.emailUsuario)
        assertEquals("81 99999-0000", depois.telefoneUsuario)
        assertEquals(listOf("kojima"), depois.favoritos.toList())
        assertEquals(1, depois.reservas.size)
    }

    @Test
    fun novaReservaContinuaANumeracaoSalva() {
        val disco = ArmazenamentoFalso()
        val primeiro = AppState(disco)
        primeiro.reservar(DadosRestaurantes.lista.first(), "Hoje", "20:00", OpcoesReserva.mesas.first())
        primeiro.reservar(DadosRestaurantes.lista.first(), "Hoje", "21:00", OpcoesReserva.mesas.first())

        val reaberto = AppState(disco)
        val nova = reaberto.reservar(DadosRestaurantes.lista.first(), "Amanhã", "12:00", OpcoesReserva.mesas.first())
        assertEquals(3, nova.id)
    }

    @Test
    fun sairApagaOsDadosDoAparelho() {
        val disco = ArmazenamentoFalso()
        val estado = AppState(disco)
        estado.login("ana@exemplo.com", "Ana")
        estado.alternarFavorito("leite")
        estado.logout()
        assertNull(disco.dados.perfil)
        assertTrue(disco.dados.favoritos.isEmpty())
    }

    @Test
    fun substituirPorDadosDaNuvemTrocaTudo() {
        val disco = ArmazenamentoFalso()
        val estado = AppState(disco)
        estado.alternarFavorito("leite")
        estado.substituirPor(DadosSalvos(PerfilSalvo(nome = "Ana", email = "ana@g.com"), listOf("kojima"), emptyList()))
        assertEquals("Ana", estado.nomeUsuario)
        assertEquals(listOf("kojima"), estado.favoritos.toList())
        assertEquals(listOf("kojima"), disco.dados.favoritos)
    }

    @Test
    fun loginComGoogleUsaAFotoDaContaSoSeNaoHouverFoto() {
        val estado = AppState(ArmazenamentoFalso())
        estado.login("ana@g.com", "Ana", foto = "https://foto/1")
        assertEquals("https://foto/1", estado.fotoUsuario)
        estado.definirFoto("file:///minha.jpg")
        estado.login("ana@g.com", "Ana", foto = "https://foto/2")
        assertEquals("file:///minha.jpg", estado.fotoUsuario)
    }

    @Test
    fun juntarAparelhoENuvemNaoPerdeNada() {
        val r1 = Reserva(1, "bargaco", "Bargaço", "Sex. 27/11", "21:00", "Mesa para 6 pessoas", 6)
        val r2 = Reserva(1, "kojima", "Kojima", "Sáb. 28/11", "20:00", "Mesa para 2 pessoas", 2)
        val aparelho = DadosSalvos(PerfilSalvo("Google Nome", "a@g.com", "", "", "https://foto"), listOf("leite"), listOf(r1))
        val nuvem = DadosSalvos(PerfilSalvo("Meu Nome", "a@g.com", "8199", "", null), listOf("kojima"), listOf(r2))

        val juntos = juntar(aparelho, nuvem)

        assertEquals("Meu Nome", juntos.perfil!!.nome)
        assertEquals("8199", juntos.perfil!!.telefone)
        assertEquals("https://foto", juntos.perfil!!.foto)
        assertEquals(setOf("leite", "kojima"), juntos.favoritos.toSet())
        assertEquals(2, juntos.reservas.size)
        assertEquals(2, juntos.reservas.map { it.id }.toSet().size)
    }

    @Test
    fun juntarUsaOPerfilMaisRecente() {
        val aparelho = DadosSalvos(PerfilSalvo("Ana", "a@g.com", "81 99999-0000", "Rua Nova, 1", null, atualizadoEm = 200))
        val nuvem = DadosSalvos(PerfilSalvo("Ana", "a@g.com", "81 98888-1111", "", null, atualizadoEm = 100))

        val juntos = juntar(aparelho, nuvem).perfil!!

        assertEquals("81 99999-0000", juntos.telefone) // aparelho é mais novo → vence
        assertEquals("Rua Nova, 1", juntos.endereco)
        assertEquals(200, juntos.atualizadoEm)
        // nuvem mais nova → vence inteira (endereço apagado lá continua apagado)
        val inverso = juntar(aparelho.copy(perfil = aparelho.perfil!!.copy(atualizadoEm = 50)), nuvem).perfil!!
        assertEquals("81 98888-1111", inverso.telefone)
        assertEquals("", inverso.endereco)
    }

    @Test
    fun juntarNaoDuplicaReservaIgual() {
        val r = Reserva(3, "bargaco", "Bargaço", "Sex. 27/11", "21:00", "Mesa para 6 pessoas", 6)
        val juntos = juntar(DadosSalvos(reservas = listOf(r)), DadosSalvos(reservas = listOf(r)))
        assertEquals(1, juntos.reservas.size)
    }

    @Test
    fun converterApiMantemOrdemECoordenadasLocais() {
        val json = """[
            {"id":"kojima","nome":"Kojima","categoria":"JAPONESA","bairro":"Pina","endereco":"Rua Ondina, 141","descricao":"x"},
            {"id":"bargaco","nome":"Bargaço","categoria":"FRUTOS_DO_MAR","bairro":"Recife Antigo","endereco":"Cais","descricao":"y"}
        ]"""
        val lista = RestauranteRepository.converter(json, DadosRestaurantes.lista)!!
        assertEquals(listOf("bargaco", "kojima"), lista.map { it.id })
        assertEquals(Categoria.JAPONESA, lista[1].categoria)
        assertTrue(lista.all { it.latitude != 0.0 })
    }

    @Test
    fun converterIgnoraCategoriaDesconhecidaERespostaInvalida() {
        val json = """[{"id":"novo","nome":"Novo","categoria":"VEGANA","bairro":"","endereco":"","descricao":""}]"""
        assertNull(RestauranteRepository.converter(json, DadosRestaurantes.lista))
        assertNull(RestauranteRepository.converter("<html>erro</html>", DadosRestaurantes.lista))
    }

    @Test
    fun todosOsRestaurantesTemCoordenadasNoRecife() {
        DadosRestaurantes.lista.forEach {
            assertTrue(it.id, it.latitude in -8.2..-7.9 && it.longitude in -35.0..-34.8)
        }
    }
}
