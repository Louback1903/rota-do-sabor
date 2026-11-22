package br.edu.novaroma.rotadosabor.data

import br.edu.novaroma.rotadosabor.model.Categoria
import br.edu.novaroma.rotadosabor.model.Reserva
import br.edu.novaroma.rotadosabor.model.Restaurante
import org.json.JSONArray
import org.json.JSONObject

// JSON DA API — converte as respostas de backend/ (FastAPI) em objetos do app
// ← usado por ApiRotaDoSabor
object ApiJson {

    // Restaurante com categoria desconhecida é ignorado (o app não saberia desenhar o ícone)
    fun restaurantes(json: String): List<Restaurante> {
        val lista = JSONArray(json)
        return (0 until lista.length()).mapNotNull { i ->
            val o = lista.getJSONObject(i)
            val categoria = Categoria.entries.firstOrNull { it.name == o.getString("categoria") }
                ?: return@mapNotNull null
            Restaurante(
                id = o.getString("id"),
                nome = o.getString("nome"),
                categoria = categoria,
                bairro = o.getString("bairro"),
                endereco = o.getString("endereco"),
                descricao = o.getString("descricao")
            )
        }
    }

    fun reserva(json: String): Reserva = reserva(JSONObject(json))

    fun reservas(json: String): List<Reserva> {
        val lista = JSONArray(json)
        return (0 until lista.length()).map { reserva(lista.getJSONObject(it)) }
    }

    private fun reserva(o: JSONObject) = Reserva(
        id = o.getInt("id"),
        restauranteId = o.getString("restauranteId"),
        restauranteNome = o.getString("restauranteNome"),
        dia = o.getString("dia"),
        horario = o.getString("horario"),
        mesa = o.getString("mesa"),
        pessoas = o.getInt("pessoas")
    )

    fun corpoDaReserva(email: String, restauranteId: String, dia: String, horario: String, mesa: String): String =
        JSONObject()
            .put("email", email)
            .put("restauranteId", restauranteId)
            .put("dia", dia)
            .put("horario", horario)
            .put("mesa", mesa)
            .toString()
}
