package br.edu.novaroma.rotadosabor.auth

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.edu.novaroma.rotadosabor.data.Provedor
import br.edu.novaroma.rotadosabor.data.SessaoRepository
import br.edu.novaroma.rotadosabor.screens.ProvedorSocial
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Estado da tela de login (carregando / mensagem de erro / modo do Google)
data class AuthUiState(
    val carregando: Boolean = false,
    val erro: String? = null,
    val googleReal: Boolean = false
)

// Quem entrou → AppNavigation repassa ao AppViewModel
data class Entrada(
    val email: String,
    val nome: String = "",
    val fotoUrl: String? = null,
    val uidGoogle: String? = null
)

// AUTH VIEWMODEL — atualiza o "estado da tela" de login e controla a sessão
// ← usado por AppNavigation e LoginScreen | fala com AuthRepository (Google/Firebase) e SessaoRepository (sessão)
class AuthViewModel(app: Application) : AndroidViewModel(app) {

    private val auth = AuthRepository(app)
    private val sessao = SessaoRepository(app)

    private val _ui = MutableStateFlow(AuthUiState(googleReal = auth.configurado))
    val ui: StateFlow<AuthUiState> = _ui.asStateFlow()

    // Sessão ainda válida ao abrir o app? (Google exige o login vivo no Firebase)
    val sessaoAtiva: Boolean = when (sessao.provedor) {
        null -> false
        Provedor.GOOGLE -> auth.usuarioAtual() != null
        else -> true
    }.also { valida -> if (!valida) sessao.encerrar() }

    // uid do Google da sessão salva → AppViewModel volta a sincronizar com a nuvem
    val uidSessaoGoogle: String? = if (sessaoAtiva) auth.usuarioAtual()?.uid else null

    // ← botão "Entrar" (e-mail e senha, validação local)
    fun entrarComEmail(email: String): Entrada {
        sessao.abrir(Provedor.EMAIL)
        return Entrada(email = email.trim())
    }

    // ← "Criar conta"
    fun cadastrar(nome: String, email: String): Entrada {
        sessao.abrir(Provedor.EMAIL)
        return Entrada(email = email.trim(), nome = nome)
    }

    // ← botões sociais; Google é real quando o Firebase está configurado, os outros são demonstração
    fun entrarSocial(provedor: ProvedorSocial, activityContext: Context, aoEntrar: (Entrada) -> Unit) {
        if (provedor == ProvedorSocial.GOOGLE && auth.configurado) {
            entrarComGoogle(activityContext, aoEntrar)
            return
        }
        val modo = when (provedor) {
            ProvedorSocial.GOOGLE -> Provedor.GOOGLE_DEMO
            ProvedorSocial.FACEBOOK -> Provedor.FACEBOOK_DEMO
            ProvedorSocial.APPLE -> Provedor.APPLE_DEMO
        }
        sessao.abrir(modo)
        aoEntrar(Entrada(email = "conta@${provedor.rotulo.lowercase()}.exemplo", nome = "Conta ${provedor.rotulo}"))
    }

    private fun entrarComGoogle(activityContext: Context, aoEntrar: (Entrada) -> Unit) {
        _ui.update { it.copy(carregando = true, erro = null) }
        viewModelScope.launch {
            when (val r = auth.entrarComGoogle(activityContext)) {
                is ResultadoLogin.Sucesso -> {
                    sessao.abrir(Provedor.GOOGLE)
                    _ui.update { it.copy(carregando = false) }
                    aoEntrar(Entrada(r.usuario.email, r.usuario.nome, r.usuario.fotoUrl, r.usuario.uid))
                }
                ResultadoLogin.Cancelado -> _ui.update { it.copy(carregando = false) }
                ResultadoLogin.NaoConfigurado -> _ui.update {
                    it.copy(carregando = false, erro = "Firebase não configurado neste app.")
                }
                is ResultadoLogin.Erro -> _ui.update { it.copy(carregando = false, erro = r.mensagem) }
            }
        }
    }

    fun limparErro() = _ui.update { it.copy(erro = null) }

    // ← "Sair" do Perfil
    fun sair() {
        sessao.encerrar()
        viewModelScope.launch { auth.sair() }
    }
}
