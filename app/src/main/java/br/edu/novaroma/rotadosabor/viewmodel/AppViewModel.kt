package br.edu.novaroma.rotadosabor.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.edu.novaroma.rotadosabor.auth.Entrada
import br.edu.novaroma.rotadosabor.data.ArmazenamentoCombinado
import br.edu.novaroma.rotadosabor.data.BancoLocal
import br.edu.novaroma.rotadosabor.data.HttpReservasApi
import br.edu.novaroma.rotadosabor.data.NuvemRepository
import br.edu.novaroma.rotadosabor.data.OrigemDados
import br.edu.novaroma.rotadosabor.data.ReservaRepository
import br.edu.novaroma.rotadosabor.data.RestauranteRepository
import br.edu.novaroma.rotadosabor.data.SalaoApi
import br.edu.novaroma.rotadosabor.data.FalhaDeRede
import br.edu.novaroma.rotadosabor.model.Mesa
import br.edu.novaroma.rotadosabor.data.ResultadoReservar
import br.edu.novaroma.rotadosabor.data.tokenDoFirebase
import br.edu.novaroma.rotadosabor.data.acordarServidor
import br.edu.novaroma.rotadosabor.model.OpcaoDia
import br.edu.novaroma.rotadosabor.model.OpcaoMesa
import br.edu.novaroma.rotadosabor.model.DadosRestaurantes
import br.edu.novaroma.rotadosabor.model.Restaurante
import br.edu.novaroma.rotadosabor.state.AppState
import br.edu.novaroma.rotadosabor.state.juntar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Lista de restaurantes mostrada nas telas + de onde ela veio
data class EstadoRestaurantes(
    val lista: List<Restaurante> = DadosRestaurantes.lista,
    val origem: OrigemDados = OrigemDados.LOCAL,
    val carregando: Boolean = true
)

// APP VIEWMODEL — dono dos dados das telas (sobrevive a girar a tela)
// ← criado em AppNavigation | junta: AppState (perfil/favoritos/reservas), SQLite, Firestore e a API de restaurantes
class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val banco = BancoLocal(app)
    private val nuvem = NuvemRepository()
    private val restaurantesRepo = RestauranteRepository(banco)

    // SEXTA (Sistemas Distribuídos): reservas conferidas no servidor (balanceador + 3 cópias).
    // Com login Google, cada pedido leva o token do Firebase, que o servidor confere.
    private val reservasRepo = ReservaRepository(HttpReservasApi(tokenFirebase = { tokenDoFirebase(app) }))

    private val salao = SalaoApi()

    val appState = AppState(ArmazenamentoCombinado(banco, nuvem))

    private val _restaurantes = MutableStateFlow(EstadoRestaurantes())
    val restaurantes: StateFlow<EstadoRestaurantes> = _restaurantes.asStateFlow()

    init {
        atualizarRestaurantes()
        viewModelScope.launch(Dispatchers.IO) { acordarServidor() }
    }

    // ← abertura do app e botão "Tentar de novo" da Home
    fun atualizarRestaurantes() {
        _restaurantes.value = _restaurantes.value.copy(carregando = true)
        viewModelScope.launch {
            val r = restaurantesRepo.buscar()
            _restaurantes.value = EstadoRestaurantes(r.lista, r.origem, carregando = false)
        }
    }

    fun restaurante(id: String): Restaurante? = _restaurantes.value.lista.find { it.id == id }

    // ← AppNavigation depois de um login/cadastro
    fun aoEntrar(entrada: Entrada) {
        appState.login(entrada.email, entrada.nome, entrada.fotoUrl)
        entrada.uidGoogle?.let { conectarNuvem(it) }
        sincronizarReservas()
    }

    // ← "Confirmar reserva": o servidor decide (201 confirmada, 409 ocupada); sem servidor NÃO reserva
    suspend fun reservar(restaurante: Restaurante, dia: OpcaoDia, horario: String, mesa: OpcaoMesa): ResultadoReservar {
        val usuario = appState.emailUsuario
        val resultado = withContext(Dispatchers.IO) { reservasRepo.reservar(restaurante, usuario, dia, horario, mesa, appState.nomeUsuario) }
        if (resultado is ResultadoReservar.Confirmada) appState.adicionarReserva(resultado.reserva)
        return resultado
    }

    // ← tela de reserva: planta do salão com as mesas já reservadas no dia/horário (null = sem servidor)
    suspend fun mesasDoSalao(restauranteId: String, dia: OpcaoDia, horario: String): List<Mesa>? =
        withContext(Dispatchers.IO) {
            try {
                salao.mesas(restauranteId, dia.iso, horario)
            } catch (e: FalhaDeRede) {
                null
            }
        }

    // ← "Cancelar" no Perfil: libera a mesa no servidor; false = sem conexão (a reserva continua)
    suspend fun cancelarReserva(id: Int): Boolean {
        val usuario = appState.emailUsuario
        val reserva = appState.reservas.find { it.id == id } ?: return true
        val ok = withContext(Dispatchers.IO) {
            // Confere antes no servidor: reserva antiga só do aparelho sai só daqui (não apaga outra de mesmo número)
            val doServidor = reservasRepo.reservasDe(usuario) ?: return@withContext false
            if (doServidor.none { it.mesmaQue(reserva) }) true else reservasRepo.cancelar(id, usuario)
        }
        if (ok) appState.cancelarReserva(id)
        return ok
    }

    // ← ao entrar e ao abrir o app logado: traz do servidor as reservas da conta (sem servidor, mantém as do aparelho)
    fun sincronizarReservas() {
        val usuario = appState.emailUsuario
        if (usuario.isBlank()) return
        viewModelScope.launch {
            val lista = withContext(Dispatchers.IO) { reservasRepo.reservasDe(usuario) }
            if (lista != null && appState.emailUsuario == usuario) appState.espelharServidor(lista)
        }
    }

    // ← sessão do Google reaberta ao iniciar o app → sincroniza de novo
    fun retomarNuvem(uid: String) {
        if (nuvem.uid == null) conectarNuvem(uid)
    }

    // Login com Google / abertura do app: junta aparelho + nuvem (state/Armazenamento.kt → juntar)
    // e grava o resultado nos dois lados. Sem internet, fica só o aparelho e tenta na próxima vez.
    private fun conectarNuvem(uid: String) {
        nuvem.uid = uid
        viewModelScope.launch {
            val daNuvem = runCatching { nuvem.carregar(uid) }
            daNuvem.onSuccess { dados ->
                val aparelho = appState.instantaneo()
                if (dados == null) nuvem.enviarTudo(aparelho)
                else appState.substituirPor(juntar(aparelho, dados))
            }
            sincronizarReservas() // depois da junção com a nuvem: o servidor tem a palavra final sobre as reservas
        }
    }

    // ← "Sair" do Perfil
    fun aoSair() {
        nuvem.uid = null
        appState.logout()
    }

    val sincronizandoNuvem: Boolean get() = nuvem.uid != null

    override fun onCleared() {
        banco.close()
    }
}
