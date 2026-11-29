package br.edu.novaroma.rotadosabor.data

import br.edu.novaroma.rotadosabor.model.OpcaoDia
import br.edu.novaroma.rotadosabor.model.OpcaoMesa
import br.edu.novaroma.rotadosabor.model.Reserva
import br.edu.novaroma.rotadosabor.model.Restaurante
import java.util.UUID

// Resultado de "Confirmar reserva" já traduzido para o que a tela precisa mostrar
sealed interface ResultadoReservar {
    data class Confirmada(val reserva: Reserva) : ResultadoReservar
    data class HorarioOcupado(val mensagem: String) : ResultadoReservar
    data class Invalida(val mensagem: String) : ResultadoReservar
    data object SemConexao : ResultadoReservar
}

// RESERVAS NO SERVIDOR — o servidor (balanceador + cópias) decide se a mesa está livre
// ← usado pelo AppViewModel | junta cliente-servidor (ReservasApi), retry (Resiliencia) e idempotência
// Métodos bloqueantes: chame fora da thread principal (o AppViewModel usa Dispatchers.IO).
class ReservaRepository(
    private val api: ReservasApi = HttpReservasApi(),
    private val tentativas: Int = 3,
    private val dormir: (Long) -> Unit = { Thread.sleep(it) },
    private val novaChave: () -> String = { UUID.randomUUID().toString() }
) {

    // null = servidor indisponível (o app mantém o que já tem na tela)
    fun reservasDe(usuario: String): List<Reserva>? = try {
        comRetry(tentativas, dormir = dormir) { api.reservasDe(usuario) }
    } catch (e: FalhaDeRede) {
        null
    }

    // A chave é criada UMA vez por clique e reaproveitada nas novas tentativas:
    // se a resposta se perder no caminho, o servidor reconhece o pedido repetido e não duplica.
    // Sem conexão a reserva NÃO é feita: só o servidor sabe se a mesa está livre (consistência > disponibilidade).
    fun reservar(
        restaurante: Restaurante,
        usuario: String,
        dia: OpcaoDia,
        horario: String,
        mesa: OpcaoMesa,
        nome: String = ""
    ): ResultadoReservar {
        val pedido = PedidoReserva(
            restauranteId = restaurante.id,
            usuario = usuario,
            dataIso = dia.iso,
            dia = dia.data,
            horario = horario,
            mesa = mesa.rotulo,
            pessoas = mesa.lugares,
            mesaId = mesa.mesaId,
            nome = nome
        )
        val chave = novaChave()
        return try {
            when (val resposta = comRetry(tentativas, dormir = dormir) { api.criarReserva(pedido, chave) }) {
                is RespostaReserva.Criada -> ResultadoReservar.Confirmada(resposta.reserva)
                is RespostaReserva.HorarioOcupado -> ResultadoReservar.HorarioOcupado(resposta.mensagem)
                is RespostaReserva.Invalida -> ResultadoReservar.Invalida(resposta.mensagem)
            }
        } catch (e: FalhaDeRede) {
            ResultadoReservar.SemConexao
        }
    }

    // false = não foi possível cancelar agora (sem conexão); a reserva continua valendo
    fun cancelar(id: Int, usuario: String): Boolean = try {
        comRetry(tentativas, dormir = dormir) { api.cancelar(id, usuario) }
        true
    } catch (e: FalhaDeRede) {
        false
    }
}
