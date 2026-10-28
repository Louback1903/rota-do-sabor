package br.edu.novaroma.rotadosabor.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// RESERVA — dados de uma reserva de mesa
// ← criada em ReservationScreen → guardada em AppState.reservas → listada em ProfileScreen
data class Reserva(
    val id: Int,
    val restauranteId: String,
    val restauranteNome: String,
    val dia: String,
    val horario: String,
    val mesa: String,
    val pessoas: Int
)

// Tipo de mesa/espaço que a pessoa escolhe na reserva
data class OpcaoMesa(val rotulo: String, val lugares: Int)

// Opções fixas da reserva (futuro: cada restaurante terá as suas)
object OpcoesReserva {
    val mesas = listOf(
        OpcaoMesa("Mesa para 2 pessoas", 2),
        OpcaoMesa("Mesa para 4 pessoas", 4),
        OpcaoMesa("Mesa para 6 pessoas", 6),
        OpcaoMesa("Mesa para 8 pessoas", 8),
        OpcaoMesa("Espaço reservado (até 12)", 12)
    )

    val horarios = listOf("12:00", "13:00", "19:00", "20:00", "21:00")

    // Hoje + próximos 5 dias, já com a data escrita
    fun dias(): List<String> {
        val local = Locale.forLanguageTag("pt-BR")
        val curta = SimpleDateFormat("dd/MM", local)
        val comSemana = SimpleDateFormat("EEE dd/MM", local)
        return (0..5).map { i ->
            val data = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, i) }.time
            when (i) {
                0 -> "Hoje ${curta.format(data)}"
                1 -> "Amanhã ${curta.format(data)}"
                else -> comSemana.format(data).replaceFirstChar { it.uppercase() }
            }
        }
    }
}
