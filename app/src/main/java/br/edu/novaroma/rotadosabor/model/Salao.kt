package br.edu.novaroma.rotadosabor.model

// MESA DO SALÃO — posição na planta (x, y = centro da mesa, de 0 a 1), lugares e situação
// ← vem do servidor (SalaoApi) → desenhada em PlantaDoSalao (cliente escolhe / dono arrasta)
// id null = mesa nova que o dono ainda não salvou
data class Mesa(
    val id: Int?,
    val nome: String,
    val lugares: Int,
    val x: Float,
    val y: Float,
    val reservada: Boolean = false, // já tem reserva no dia/horário escolhido pelo cliente
    val esperaMin: Int = 0 // > 0 = ocupada agora, libera em ~N minutos (o dono informa)
) {
    val ocupadaAgora: Boolean get() = esperaMin > 0

    // Texto dentro do desenho da mesa: "Mesa 3" → "3"
    val rotuloCurto: String get() = nome.removePrefix("Mesa ").take(5)
}

// Uma reserva vista pelo restaurante (painel do dono): quem reservou, mesa, horário e pessoas
data class ReservaDoPainel(
    val id: Int,
    val dia: String,
    val horario: String,
    val mesa: String,
    val mesaId: Int?,
    val pessoas: Int,
    val clienteNome: String,
    val clienteEmail: String
) {
    val cliente: String get() = clienteNome.ifBlank { clienteEmail.ifBlank { "Cliente (conta Google)" } }
}

// Sessão do dono do restaurante (token devolvido pelo POST /dono/login)
data class ContaDono(val token: String, val restauranteId: String, val restauranteNome: String)

// Regras da planta usadas pelas telas (sem Android: testadas em SalaoTest)
object Salao {
    // Área livre para as mesas: o topo é a cozinha/balcão e o rodapé é a entrada
    const val X_MIN = 0.07f
    const val X_MAX = 0.93f
    const val Y_MIN = 0.17f
    const val Y_MAX = 0.86f

    fun dentroDaPlanta(x: Float, y: Float): Pair<Float, Float> =
        x.coerceIn(X_MIN, X_MAX) to y.coerceIn(Y_MIN, Y_MAX)

    // "6 de 8 mesas livres agora" ou, com tudo ocupado, a menor espera
    fun resumoAgora(mesas: List<Mesa>): String {
        if (mesas.isEmpty()) return "Nenhuma mesa cadastrada."
        val livres = mesas.count { !it.ocupadaAgora }
        if (livres > 0) return "$livres de ${mesas.size} mesas livres agora"
        return "Todas as mesas ocupadas agora · espera de ~${mesas.minOf { it.esperaMin }} min"
    }

    // Quem reservou e quantas mesas (do que tem mais mesas para o que tem menos)
    fun mesasPorCliente(reservas: List<ReservaDoPainel>): List<Pair<String, Int>> =
        reservas.groupingBy { it.cliente }.eachCount().toList().sortedWith(compareBy({ -it.second }, { it.first }))

    // Lugar da mesa nova: o primeiro ponto da grade que não fica em cima de outra mesa (sem vaga: centro)
    fun posicaoLivre(mesas: List<Mesa>): Pair<Float, Float> {
        val grade = listOf(0.5f, 0.3f, 0.7f, 0.15f, 0.85f).flatMap { x ->
            listOf(0.38f, 0.62f, 0.26f, 0.5f, 0.75f, 0.85f).map { y -> x to y }
        }
        return grade.firstOrNull { (x, y) ->
            mesas.none { kotlin.math.abs(it.x - x) < 0.2f && kotlin.math.abs(it.y - y) < 0.16f }
        } ?: (0.5f to 0.5f)
    }

    // Nome da próxima mesa criada pelo dono: maior número + 1
    fun proximoNome(mesas: List<Mesa>): String {
        val maior = mesas.mapNotNull { it.nome.removePrefix("Mesa ").toIntOrNull() }.maxOrNull() ?: 0
        return "Mesa ${maior + 1}"
    }
}
