package br.edu.novaroma.rotadosabor.data

import br.edu.novaroma.rotadosabor.model.Reserva
import br.edu.novaroma.rotadosabor.state.DadosSalvos
import br.edu.novaroma.rotadosabor.state.PerfilSalvo
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

// NUVEM (Firebase Firestore) — cópia dos dados da pessoa logada com Google
// ← usado pelo AppViewModel (baixa ao entrar) e por ArmazenamentoCombinado (envia cada mudança)
// Caminho no Firestore: usuarios/{uid} (perfil + favoritos) e usuarios/{uid}/reservas/{id}
class NuvemRepository {

    // uid do FirebaseAuth; null = ninguém logado com Google → nada vai para a nuvem
    var uid: String? = null

    private val db get() = FirebaseFirestore.getInstance()

    // ← AppViewModel logo após o login com Google; null se a pessoa ainda não tem nada na nuvem
    suspend fun carregar(uid: String): DadosSalvos? {
        val usuario = db.collection("usuarios").document(uid)
        val doc = usuario.get().aguardar()
        if (!doc.exists()) return null
        val perfil = PerfilSalvo(
            nome = doc.getString("nome") ?: "",
            email = doc.getString("email") ?: "",
            telefone = doc.getString("telefone") ?: "",
            endereco = doc.getString("endereco") ?: "",
            foto = doc.getString("foto"),
            atualizadoEm = doc.getLong("atualizadoEm") ?: 0
        )
        @Suppress("UNCHECKED_CAST")
        val favoritos = (doc.get("favoritos") as? List<String>) ?: emptyList()
        val reservas = usuario.collection("reservas").get().aguardar().documents.mapNotNull {
            Reserva(
                id = it.getLong("id")?.toInt() ?: return@mapNotNull null,
                restauranteId = it.getString("restauranteId") ?: "",
                restauranteNome = it.getString("restauranteNome") ?: "",
                dia = it.getString("dia") ?: "",
                horario = it.getString("horario") ?: "",
                mesa = it.getString("mesa") ?: "",
                pessoas = it.getLong("pessoas")?.toInt() ?: 0
            )
        }.sortedBy { it.id }
        return DadosSalvos(perfil, favoritos, reservas)
    }

    // ← 1º login com Google: sobe o que já estava no aparelho
    fun enviarTudo(dados: DadosSalvos) {
        dados.perfil?.let { salvarPerfil(it) }
        salvarFavoritos(dados.favoritos)
        dados.reservas.forEach { salvarReserva(it) }
    }

    fun salvarPerfil(perfil: PerfilSalvo) {
        val ref = usuarioAtual() ?: return
        val campos = mapOf(
            "nome" to perfil.nome,
            "email" to perfil.email,
            "telefone" to perfil.telefone,
            "endereco" to perfil.endereco,
            "foto" to perfil.foto,
            "atualizadoEm" to perfil.atualizadoEm
        )
        ref.set(campos, SetOptions.merge())
    }

    fun salvarFavoritos(ids: List<String>) {
        usuarioAtual()?.set(mapOf("favoritos" to ids), SetOptions.merge())
    }

    fun salvarReserva(reserva: Reserva) {
        val ref = usuarioAtual() ?: return
        ref.collection("reservas").document(reserva.id.toString()).set(
            mapOf(
                "id" to reserva.id,
                "restauranteId" to reserva.restauranteId,
                "restauranteNome" to reserva.restauranteNome,
                "dia" to reserva.dia,
                "horario" to reserva.horario,
                "mesa" to reserva.mesa,
                "pessoas" to reserva.pessoas
            )
        )
    }

    fun removerReserva(id: Int) {
        usuarioAtual()?.collection("reservas")?.document(id.toString())?.delete()
    }

    private fun usuarioAtual() = uid?.let { db.collection("usuarios").document(it) }
}
