package br.edu.novaroma.rotadosabor.data

import android.content.Context

// Como a pessoa entrou → decide como a sessão é conferida ao abrir o app
enum class Provedor { EMAIL, GOOGLE, GOOGLE_DEMO, FACEBOOK_DEMO, APPLE_DEMO }

// CONTROLE DE SESSÃO — lembra se há alguém logado entre uma abertura e outra do app
// ← usado pelo AuthViewModel | gravado em SharedPreferences (arquivo "sessao" no aparelho)
class SessaoRepository(context: Context) {

    private val prefs = context.getSharedPreferences("sessao", Context.MODE_PRIVATE)

    val provedor: Provedor?
        get() = prefs.getString(CHAVE_PROVEDOR, null)?.let { runCatching { Provedor.valueOf(it) }.getOrNull() }

    val ativa: Boolean
        get() = provedor != null

    // ← login/cadastro deu certo
    fun abrir(provedor: Provedor) {
        prefs.edit()
            .putString(CHAVE_PROVEDOR, provedor.name)
            .putLong(CHAVE_INICIO, System.currentTimeMillis())
            .apply()
    }

    // ← "Sair" ou sessão do Google expirada
    fun encerrar() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val CHAVE_PROVEDOR = "provedor"
        const val CHAVE_INICIO = "inicio"
    }
}
