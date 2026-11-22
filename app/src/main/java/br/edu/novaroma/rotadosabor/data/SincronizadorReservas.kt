package br.edu.novaroma.rotadosabor.data

import br.edu.novaroma.rotadosabor.model.Reserva
import br.edu.novaroma.rotadosabor.state.AppState
import br.edu.novaroma.rotadosabor.state.ReservasRemotas
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// SINCRONIZADOR — manda reservas criadas/canceladas para o servidor, em segundo plano e em ordem
// A tela nunca espera a internet: a reserva aparece na hora (id provisório negativo) e,
// quando o servidor responde, troca pelo id verdadeiro. Sem internet, a reserva fica só no aparelho.
// ← criado em AppNavigation | chamado por AppState.reservar / cancelarReserva
class SincronizadorReservas(
    private val api: RotaApi,
    private val appState: AppState,
    escopo: CoroutineScope,
    private val principal: CoroutineDispatcher = Dispatchers.Main,
    segundoPlano: CoroutineDispatcher = Dispatchers.IO
) : ReservasRemotas {

    // Uma fila só: criar → cancelar da mesma reserva nunca se atropelam
    private val fila = Channel<suspend () -> Unit>(Channel.UNLIMITED)

    // id provisório (local) → id do servidor
    private val idsDoServidor = ConcurrentHashMap<Int, Int>()

    init {
        escopo.launch(segundoPlano) {
            for (tarefa in fila) runCatching { tarefa() }
        }
    }

    override fun reservaCriada(local: Reserva, email: String) {
        fila.trySend {
            val doServidor = api.criarReserva(email, local.restauranteId, local.dia, local.horario, local.mesa)
            if (doServidor != null) {
                idsDoServidor[local.id] = doServidor.id
                withContext(principal) { appState.trocarIdDaReserva(local.id, doServidor) }
            }
        }
    }

    override fun reservaCancelada(id: Int, email: String) {
        fila.trySend {
            val idDoServidor = if (id > 0) id else idsDoServidor[id]
            if (idDoServidor != null) api.cancelarReserva(idDoServidor, email)
        }
    }

    // Busca as reservas que a pessoa já tinha no servidor (ao entrar no app)
    fun carregar(email: String) {
        fila.trySend {
            val doServidor = api.listarReservas(email)
            // Se a pessoa saiu (ou trocou de conta) enquanto a resposta vinha, ignora
            if (doServidor != null) withContext(principal) {
                if (appState.emailUsuario == email) appState.mesclarReservas(doServidor)
            }
        }
    }
}
