package br.edu.novaroma.rotadosabor.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.edu.novaroma.rotadosabor.data.FalhaDeRede
import br.edu.novaroma.rotadosabor.data.SalaoApi
import br.edu.novaroma.rotadosabor.data.SessaoDoDonoExpirada
import br.edu.novaroma.rotadosabor.data.SessaoDonoRepository
import br.edu.novaroma.rotadosabor.model.ContaDono
import br.edu.novaroma.rotadosabor.model.Mesa
import br.edu.novaroma.rotadosabor.model.OpcaoDia
import br.edu.novaroma.rotadosabor.model.OpcoesReserva
import br.edu.novaroma.rotadosabor.model.ReservaDoPainel
import br.edu.novaroma.rotadosabor.model.Salao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Tudo o que o painel do restaurante mostra
data class EstadoDono(
    val conta: ContaDono? = null,
    val entrando: Boolean = false,
    val erroLogin: String? = null,
    val dia: OpcaoDia? = null,
    val carregando: Boolean = false,
    val aviso: String? = null,
    val reservas: List<ReservaDoPainel> = emptyList(),
    val mesas: List<Mesa> = emptyList(),
    val plantaAlterada: Boolean = false,
    val salvando: Boolean = false
)

// DONO VIEWMODEL — área do restaurante (2.2.0): login do dono, reservas do dia e planta do salão
// ← criado em AppNavigation | fala com SalaoApi (servidor de reservas) e SessaoDonoRepository (sessão no aparelho)
class DonoViewModel(app: Application) : AndroidViewModel(app) {

    private val api = SalaoApi()
    private val sessao = SessaoDonoRepository(app)
    val dias: List<OpcaoDia> = OpcoesReserva.dias()

    private val _estado = MutableStateFlow(EstadoDono(conta = sessao.conta, dia = dias.first()))
    val estado: StateFlow<EstadoDono> = _estado.asStateFlow()

    val logado: Boolean get() = _estado.value.conta != null

    // ← "Entrar" do login do restaurante
    fun entrar(email: String, senha: String, aoEntrar: () -> Unit) {
        _estado.update { it.copy(entrando = true, erroLogin = null) }
        viewModelScope.launch {
            val resultado = withContext(Dispatchers.IO) { runCatching { api.entrar(email, senha) } }
            val conta = resultado.getOrNull()
            when {
                resultado.isFailure -> _estado.update {
                    it.copy(entrando = false, erroLogin = "Sem conexão com o servidor de reservas. Ligue o servidor e tente de novo.")
                }
                conta == null -> _estado.update { it.copy(entrando = false, erroLogin = "E-mail ou senha do restaurante incorretos.") }
                else -> {
                    sessao.abrir(conta)
                    _estado.update { EstadoDono(conta = conta, dia = dias.first()) }
                    aoEntrar()
                    carregar()
                }
            }
        }
    }

    // ← abrir o painel, trocar o dia e "Atualizar": reservas do dia + mesas
    fun carregar() {
        val conta = _estado.value.conta ?: return
        val dia = _estado.value.dia ?: dias.first()
        _estado.update { it.copy(carregando = true, aviso = null) }
        comServidor({ api.painel(conta.token, dia.iso) }) { painel ->
            _estado.update {
                it.copy(
                    carregando = false,
                    reservas = painel.reservas,
                    // Mudanças na planta ainda não salvas não são apagadas pelo "Atualizar"
                    mesas = if (it.plantaAlterada) it.mesas else painel.mesas,
                    conta = conta.copy(restauranteNome = painel.restauranteNome)
                )
            }
        }
    }

    fun escolherDia(dia: OpcaoDia) {
        _estado.update { it.copy(dia = dia) }
        carregar()
    }

    // ---- planta do salão (só no aparelho até "Salvar planta") ----
    fun moverMesa(i: Int, dx: Float, dy: Float) = editarLista { lista ->
        val m = lista[i]
        val (x, y) = Salao.dentroDaPlanta(m.x + dx, m.y + dy)
        lista[i] = m.copy(x = x, y = y)
    }

    fun adicionarMesa() = editarLista { lista ->
        val (x, y) = Salao.posicaoLivre(lista)
        lista.add(Mesa(null, Salao.proximoNome(lista), 4, x, y))
    }

    fun editarMesa(i: Int, nome: String, lugares: Int) = editarLista { lista ->
        lista[i] = lista[i].copy(nome = nome.trim().ifBlank { lista[i].nome }.take(30), lugares = lugares.coerceIn(1, 20))
    }

    fun removerMesa(i: Int) = editarLista { lista -> lista.removeAt(i) }

    private fun editarLista(mudar: (MutableList<Mesa>) -> Unit) {
        _estado.update { e -> e.copy(mesas = e.mesas.toMutableList().also(mudar), plantaAlterada = true) }
    }

    // ← "Salvar planta"
    fun salvarPlanta() {
        val conta = _estado.value.conta ?: return
        val mesas = _estado.value.mesas
        _estado.update { it.copy(salvando = true, aviso = null) }
        comServidor({ api.salvarPlanta(conta.token, mesas) }) { salvas ->
            _estado.update { it.copy(salvando = false, mesas = salvas, plantaAlterada = false, aviso = "Planta salva.") }
        }
    }

    // ← "Livre" / "Ocupada: 15, 30, 45, 60 min" (vale na hora, sem precisar salvar a planta)
    fun definirEspera(i: Int, minutos: Int) {
        val conta = _estado.value.conta ?: return
        val id = _estado.value.mesas.getOrNull(i)?.id ?: return
        comServidor({ api.definirEspera(conta.token, id, minutos) }) {
            _estado.update { e ->
                e.copy(mesas = e.mesas.map { if (it.id == id) it.copy(esperaMin = minutos) else it })
            }
        }
    }

    // ← "Cancelar" numa reserva do painel
    fun cancelarReserva(id: Int) {
        val conta = _estado.value.conta ?: return
        comServidor({ api.cancelarReserva(conta.token, id) }) {
            _estado.update { e -> e.copy(reservas = e.reservas.filterNot { it.id == id }, aviso = "Reserva cancelada.") }
        }
    }

    fun limparAviso() = _estado.update { it.copy(aviso = null) }

    // ← "Sair" do painel
    fun sair() {
        val token = _estado.value.conta?.token
        sessao.encerrar()
        _estado.value = EstadoDono(dia = dias.first())
        if (token != null) viewModelScope.launch(Dispatchers.IO) { api.sair(token) }
    }

    // Chamada ao servidor fora da thread principal. Sessão vencida → sai (a navegação volta ao login do restaurante)
    private fun <T> comServidor(chamada: () -> T, aoTerminar: (T) -> Unit) {
        viewModelScope.launch {
            val r = withContext(Dispatchers.IO) { runCatching(chamada) }
            r.onSuccess(aoTerminar).onFailure { e ->
                when (e) {
                    is SessaoDoDonoExpirada -> {
                        sessao.encerrar()
                        _estado.value = EstadoDono(dia = dias.first(), erroLogin = "Sessão expirada. Entre de novo.")
                    }
                    is FalhaDeRede -> _estado.update {
                        it.copy(carregando = false, salvando = false, aviso = e.message ?: "Sem conexão com o servidor.")
                    }
                    else -> throw e
                }
            }
        }
    }
}
