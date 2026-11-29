package br.edu.novaroma.rotadosabor

import br.edu.novaroma.rotadosabor.model.Mesa
import br.edu.novaroma.rotadosabor.model.ReservaDoPainel
import br.edu.novaroma.rotadosabor.model.Salao
import org.junit.Assert.assertEquals
import org.junit.Test

// ÁREA DO RESTAURANTE (2.2.0): regras da planta do salão e do painel do dono
class SalaoTest {

    private fun mesa(nome: String, espera: Int = 0) = Mesa(1, nome, 4, 0.5f, 0.5f, esperaMin = espera)

    private fun reserva(nome: String, email: String = "") =
        ReservaDoPainel(1, "Qui. 10/01", "20:00", "Mesa 1", 1, 2, nome, email)

    @Test
    fun resumo_contaMesasLivresAgora() {
        val mesas = listOf(mesa("Mesa 1"), mesa("Mesa 2", espera = 20), mesa("Mesa 3"))
        assertEquals("2 de 3 mesas livres agora", Salao.resumoAgora(mesas))
    }

    @Test
    fun resumo_tudoOcupado_mostraMenorEspera() {
        val mesas = listOf(mesa("Mesa 1", espera = 45), mesa("Mesa 2", espera = 15))
        assertEquals("Todas as mesas ocupadas agora · espera de ~15 min", Salao.resumoAgora(mesas))
    }

    @Test
    fun mesasPorCliente_contaQuantasMesasCadaUmReservou() {
        val lista = listOf(reserva("Ana"), reserva("Bia"), reserva("Ana"), reserva("", "caio@x.com"))
        assertEquals(listOf("Ana" to 2, "Bia" to 1, "caio@x.com" to 1), Salao.mesasPorCliente(lista))
    }

    @Test
    fun clienteSemNomeNemEmail_apareceComoContaGoogle() {
        assertEquals("Cliente (conta Google)", reserva("").cliente)
    }

    @Test
    fun proximoNome_usaMaiorNumeroMaisUm() {
        assertEquals("Mesa 9", Salao.proximoNome(listOf(mesa("Mesa 8"), mesa("Varanda"), mesa("Mesa 2"))))
        assertEquals("Mesa 1", Salao.proximoNome(emptyList()))
    }

    @Test
    fun arrastarParaFora_mantemMesaDentroDaPlanta() {
        assertEquals(Salao.X_MIN to Salao.Y_MAX, Salao.dentroDaPlanta(-0.3f, 1.4f))
        assertEquals(0.5f to 0.5f, Salao.dentroDaPlanta(0.5f, 0.5f))
    }

    @Test
    fun mesaNova_naoFicaEmCimaDeOutra() {
        val ocupando = listOf(Mesa(1, "Mesa 1", 4, 0.5f, 0.38f), Mesa(2, "Mesa 2", 4, 0.5f, 0.62f))
        val (x, y) = Salao.posicaoLivre(ocupando)
        assert(ocupando.none { kotlin.math.abs(it.x - x) < 0.2f && kotlin.math.abs(it.y - y) < 0.16f })
    }
}
