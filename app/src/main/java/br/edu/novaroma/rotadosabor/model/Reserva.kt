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
) {
    // Mesma reserva = mesmo número E mesmo lugar/dia/horário (uma reserva antiga do aparelho pode ter o mesmo número)
    fun mesmaQue(outra: Reserva): Boolean =
        id == outra.id && restauranteId == outra.restauranteId && dia == outra.dia && horario == outra.horario
}

// Mesa que a pessoa escolhe na reserva: um tipo da lista fixa OU uma mesa da planta do salão (mesaId)
// lugares = quantas pessoas vão (enviado como "pessoas")
data class OpcaoMesa(val rotulo: String, val lugares: Int, val mesaId: Int? = null) : java.io.Serializable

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

    // Hoje + próximos 5 dias: rótulo do chip ("Hoje 25/11") e data fixa gravada na reserva ("Qua. 25/11")
    // A data fixa evita a reserva continuar dizendo "Amanhã" nos dias seguintes
    fun dias(): List<OpcaoDia> {
        val local = Locale.forLanguageTag("pt-BR")
        val curta = SimpleDateFormat("dd/MM", local)
        val comSemana = SimpleDateFormat("EEE dd/MM", local)
        val iso = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return (0..5).map { i ->
            val data = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, i) }.time
            val fixa = comSemana.format(data).replaceFirstChar { it.uppercase() }
            val rotulo = when (i) {
                0 -> "Hoje ${curta.format(data)}"
                1 -> "Amanhã ${curta.format(data)}"
                else -> fixa
            }
            OpcaoDia(rotulo, fixa, iso.format(data))
        }
    }
}

// Um dia na tela de reserva: o que aparece no chip, o que é gravado e a data enviada ao servidor (AAAA-MM-DD)
// Serializable → a escolha sobrevive a girar a tela (rememberSaveable)
data class OpcaoDia(val rotulo: String, val data: String, val iso: String = "") : java.io.Serializable
