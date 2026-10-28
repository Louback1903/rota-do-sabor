package br.edu.novaroma.rotadosabor.model

import android.content.Context

// FOTOS — acha as imagens de um restaurante em res/drawable pelo nome
// Capa: <id>_capa.jpg | Galeria: <id>_1.jpg, <id>_2.jpg... | sem foto → tela usa a cor da categoria
// ← usada por CartaoDeRestaurante (capa) e DetailsScreen (capa + galeria)
object Fotos {

    fun capa(context: Context, restaurante: Restaurante): Int? =
        recurso(context, "${restaurante.id}_capa")

    fun galeria(context: Context, restaurante: Restaurante): List<Int> =
        (1..MAX_GALERIA).mapNotNull { recurso(context, "${restaurante.id}_$it") }

    // Crédito mostrado no fim de DetailsScreen (a foto do Leite exige citar a autora)
    fun credito(restaurante: Restaurante): String =
        if (restaurante.id == "leite") {
            "Fachada: Lais Castro / Wikimedia Commons (CC BY-SA 4.0). Demais fotos de listagens públicas, só como ilustração acadêmica."
        } else {
            "Fotos de divulgação e de listagens públicas, usadas só como ilustração acadêmica."
        }

    private const val MAX_GALERIA = 6

    // Procura o drawable pelo nome; null se não existir
    private fun recurso(context: Context, nome: String): Int? {
        @Suppress("DiscouragedApi")
        val id = context.resources.getIdentifier(nome, "drawable", context.packageName)
        return id.takeIf { it != 0 }
    }
}
