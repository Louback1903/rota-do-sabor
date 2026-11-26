package br.edu.novaroma.rotadosabor.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.edu.novaroma.rotadosabor.auth.Entrada
import br.edu.novaroma.rotadosabor.data.ArmazenamentoCombinado
import br.edu.novaroma.rotadosabor.data.BancoLocal
import br.edu.novaroma.rotadosabor.data.NuvemRepository
import br.edu.novaroma.rotadosabor.data.OrigemDados
import br.edu.novaroma.rotadosabor.data.RestauranteRepository
import br.edu.novaroma.rotadosabor.model.DadosRestaurantes
import br.edu.novaroma.rotadosabor.model.Restaurante
import br.edu.novaroma.rotadosabor.state.AppState
import br.edu.novaroma.rotadosabor.state.juntar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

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

    val appState = AppState(ArmazenamentoCombinado(banco, nuvem))

    private val _restaurantes = MutableStateFlow(EstadoRestaurantes())
    val restaurantes: StateFlow<EstadoRestaurantes> = _restaurantes.asStateFlow()

    init {
        atualizarRestaurantes()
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
