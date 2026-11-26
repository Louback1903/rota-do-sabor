package br.edu.novaroma.rotadosabor

import br.edu.novaroma.rotadosabor.model.DadosRestaurantes
import br.edu.novaroma.rotadosabor.model.filtrarRestaurantes
import br.edu.novaroma.rotadosabor.model.normalizarParaBusca
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// Busca sem diferença de acento, maiúscula e espaço nas pontas (CM-022)
class BuscaTest {

    private val lista = DadosRestaurantes.lista

    private fun ids(termo: String) = filtrarRestaurantes(lista, termo).map { it.id }.toSet()

    @Test
    fun normaliza_acentos_maiusculas_e_espacos() {
        assertEquals("cafe tao", normalizarParaBusca("  Café Tão "))
        assertEquals("acai", normalizarParaBusca("AÇAÍ"))
    }

    @Test
    fun busca_sem_acento_acha_categoria_com_acento() {
        assertEquals(setOf("cafetao", "tokyoscafe"), ids("cafe"))
        assertEquals(ids("Café"), ids("CAFE"))
    }

    @Test
    fun espaco_no_fim_nao_atrapalha() {
        assertEquals(setOf("kojima"), ids("kojima "))
        assertEquals(ids("Boa Viagem"), ids("  boa viagem  "))
    }

    @Test
    fun termo_vazio_mostra_tudo_e_termo_sem_resultado_mostra_nada() {
        assertEquals(lista.size, filtrarRestaurantes(lista, "   ").size)
        assertTrue(filtrarRestaurantes(lista, "xyzabc").isEmpty())
    }

    @Test
    fun busca_por_bairro_sem_acento() {
        // "Santo Antônio" (Restaurante Leite) escrito sem acento
        assertTrue("leite" in ids("santo antonio"))
    }
}
