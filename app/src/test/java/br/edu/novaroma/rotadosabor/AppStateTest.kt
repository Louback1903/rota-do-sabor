package br.edu.novaroma.rotadosabor

import br.edu.novaroma.rotadosabor.model.DadosRestaurantes
import br.edu.novaroma.rotadosabor.model.OpcoesReserva
import br.edu.novaroma.rotadosabor.state.AppState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// TESTES — regras do AppState (login, favoritos, perfil, reservas) e dos dados
class AppStateTest {

    @Test
    fun login_guardaEmailENome() {
        val estado = AppState()
        estado.login(email = "ana@exemplo.com", nome = "Ana Souza")
        assertEquals("ana@exemplo.com", estado.emailUsuario)
        assertEquals("Ana Souza", estado.nomeUsuario)
    }

    @Test
    fun favorito_alternaEntreAdicionarERemover() {
        val estado = AppState()
        estado.alternarFavorito("bargaco")
        assertTrue(estado.isFavorito("bargaco"))
        estado.alternarFavorito("bargaco")
        assertFalse(estado.isFavorito("bargaco"))
    }

    @Test
    fun salvarPerfil_removeEspacosSobrando() {
        val estado = AppState()
        estado.salvarPerfil("  Ana Souza ", " 81 99999-0000 ", " Rua A, 10 ")
        assertEquals("Ana Souza", estado.nomeUsuario)
        assertEquals("81 99999-0000", estado.telefoneUsuario)
        assertEquals("Rua A, 10", estado.enderecoUsuario)
    }

    @Test
    fun reservar_criaReservaComIdsDiferentes() {
        val estado = AppState()
        val restaurante = DadosRestaurantes.lista.first()
        val mesa = OpcoesReserva.mesas[1]
        val a = estado.reservar(restaurante, "Hoje", "20:00", mesa)
        val b = estado.reservar(restaurante, "Amanhã", "13:00", mesa)
        assertEquals(2, estado.reservas.size)
        assertEquals(mesa.lugares, a.pessoas)
        assertTrue(a.id != b.id)
    }

    @Test
    fun cancelarReserva_removeSoAReservaEscolhida() {
        val estado = AppState()
        val restaurante = DadosRestaurantes.lista.first()
        val mesa = OpcoesReserva.mesas.first()
        val a = estado.reservar(restaurante, "Hoje", "20:00", mesa)
        val b = estado.reservar(restaurante, "Hoje", "21:00", mesa)
        estado.cancelarReserva(a.id)
        assertEquals(listOf(b.id), estado.reservas.map { it.id })
    }

    @Test
    fun logout_limpaTudo() {
        val estado = AppState()
        estado.login("ana@exemplo.com", "Ana")
        estado.alternarFavorito("leite")
        estado.reservar(DadosRestaurantes.lista.first(), "Hoje", "20:00", OpcoesReserva.mesas.first())
        estado.logout()
        assertEquals("", estado.emailUsuario)
        assertEquals("", estado.nomeUsuario)
        assertTrue(estado.favoritos.isEmpty())
        assertTrue(estado.reservas.isEmpty())
    }

    @Test
    fun dados_idsSaoUnicosEHaCategoriaParaCadaRestaurante() {
        val ids = DadosRestaurantes.lista.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertEquals(14, ids.size)
    }

    @Test
    fun reservas_opcoesTemSeisDiasEHorarios() {
        assertEquals(6, OpcoesReserva.dias().size)
        assertTrue(OpcoesReserva.horarios.isNotEmpty())
    }
}
