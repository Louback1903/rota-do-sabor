package br.edu.novaroma.rotadosabor.model

import java.text.Normalizer

// BUSCA — regra usada pela aba Busca (screens/SearchScreen.kt)
// Ignora maiúsculas, acentos e espaços nas pontas: "cafe", "CAFÉ " e "Café" acham o mesmo (CM-022)

private val ACENTOS = Regex("\\p{Mn}+")

// "Café Tão " → "cafe tao"
fun normalizarParaBusca(texto: String): String =
    Normalizer.normalize(texto.trim().lowercase(), Normalizer.Form.NFD).replace(ACENTOS, "")

// Termo vazio (ou só espaços) mostra a lista inteira; senão procura no nome, na categoria e no bairro
fun filtrarRestaurantes(restaurantes: List<Restaurante>, termo: String): List<Restaurante> {
    val busca = normalizarParaBusca(termo)
    if (busca.isEmpty()) return restaurantes
    return restaurantes.filter {
        normalizarParaBusca(it.nome).contains(busca) ||
            normalizarParaBusca(it.categoria.rotulo).contains(busca) ||
            normalizarParaBusca(it.bairro).contains(busca)
    }
}
