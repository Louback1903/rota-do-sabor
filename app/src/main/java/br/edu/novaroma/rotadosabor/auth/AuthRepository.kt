package br.edu.novaroma.rotadosabor.auth

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import br.edu.novaroma.rotadosabor.data.aguardar
import br.edu.novaroma.rotadosabor.data.firebaseConfigurado
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider

// Dados da conta que o FirebaseAuth libera depois do login (quadro: "URL da foto, nome de usuário, e-mail")
data class UsuarioAutenticado(
    val uid: String,
    val nome: String,
    val email: String,
    val fotoUrl: String?
)

// Resultado do login com Google → AuthViewModel transforma em estado da tela
sealed interface ResultadoLogin {
    data class Sucesso(val usuario: UsuarioAutenticado) : ResultadoLogin
    data object Cancelado : ResultadoLogin
    data object NaoConfigurado : ResultadoLogin
    data class Erro(val mensagem: String) : ResultadoLogin
}

// AUTH REPOSITORY — fala com o Credential Manager (método de login) e com o FirebaseAuth
// ← usado só pelo AuthViewModel | fluxo: Credential Manager → token de identidade do Google → FirebaseAuth
class AuthRepository(private val appContext: Context) {

    val configurado: Boolean get() = firebaseConfigurado(appContext)

    // Conta Google já logada no Firebase (sessão salva pelo próprio Firebase)
    fun usuarioAtual(): UsuarioAutenticado? {
        if (!configurado) return null
        return FirebaseAuth.getInstance().currentUser?.let {
            UsuarioAutenticado(it.uid, it.displayName ?: "", it.email ?: "", it.photoUrl?.toString())
        }
    }

    // activityContext: o Credential Manager precisa da tela atual para abrir a janela de contas Google
    suspend fun entrarComGoogle(activityContext: Context): ResultadoLogin {
        if (!configurado) return ResultadoLogin.NaoConfigurado
        val webClientId = idClienteWeb() ?: return ResultadoLogin.Erro(
            "Login com Google não está ativo no Firebase. Ative o Google em Authentication e baixe o google-services.json de novo."
        )
        return try {
            // 1) Credential Manager: definir o método de login (conta Google)
            val pedido = GetCredentialRequest.Builder()
                .addCredentialOption(GetSignInWithGoogleOption.Builder(webClientId).build())
                .build()
            val resposta = CredentialManager.create(activityContext).getCredential(activityContext, pedido)

            // 2) Token de identidade do Google
            val credencial = resposta.credential
            if (credencial !is CustomCredential ||
                credencial.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) return ResultadoLogin.Erro("Tipo de conta não suportado.")
            val token = GoogleIdTokenCredential.createFrom(credencial.data).idToken

            // 3) FirebaseAuth: confere a conta e libera os dados (uid, nome, e-mail, foto)
            val resultado = FirebaseAuth.getInstance()
                .signInWithCredential(GoogleAuthProvider.getCredential(token, null))
                .aguardar()
            val user = resultado.user ?: return ResultadoLogin.Erro("O Firebase não retornou a conta.")
            ResultadoLogin.Sucesso(
                UsuarioAutenticado(user.uid, user.displayName ?: "", user.email ?: "", user.photoUrl?.toString())
            )
        } catch (_: GetCredentialCancellationException) {
            ResultadoLogin.Cancelado
        } catch (_: NoCredentialException) {
            ResultadoLogin.Erro("Nenhuma conta Google no aparelho. Adicione uma conta nas configurações do celular.")
        } catch (e: GetCredentialException) {
            ResultadoLogin.Erro("Não foi possível entrar com o Google (${e.type}).")
        } catch (e: Exception) {
            ResultadoLogin.Erro("Falha no login com Google: ${e.message ?: e.javaClass.simpleName}")
        }
    }

    // ← "Sair": encerra no Firebase e esquece a conta escolhida no Credential Manager
    suspend fun sair() {
        if (!configurado) return
        FirebaseAuth.getInstance().signOut()
        runCatching { CredentialManager.create(appContext).clearCredentialState(ClearCredentialStateRequest()) }
    }

    // ID do cliente Web gerado pelo plugin google-services a partir do google-services.json
    private fun idClienteWeb(): String? {
        val id = appContext.resources.getIdentifier("default_web_client_id", "string", appContext.packageName)
        return if (id == 0) null else appContext.getString(id)
    }
}
