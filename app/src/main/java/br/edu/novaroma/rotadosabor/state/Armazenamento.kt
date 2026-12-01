package br.edu.novaroma.rotadosabor.state

import br.edu.novaroma.rotadosabor.model.Reserva

// ARMAZENAMENTO — contrato de onde o AppState guarda os dados
// ← usado por AppState | implementações: BancoLocal (SQLite), ArmazenamentoCombinado (SQLite + Firebase), SemArmazenamento (testes)
interface Armazenamento {
    fun carregar(): DadosSalvos
    fun salvarPerfil(perfil: PerfilSalvo)
    fun salvarFavoritos(ids: List<String>)
    fun salvarReserva(reserva: Reserva)
    fun removerReserva(id: Int)
    fun limpar()
}

// Dados do perfil como ficam gravados (foto = caminho do arquivo ou URL do Google)
data class PerfilSalvo(
    val nome: String = "",
    val email: String = "",
    val telefone: String = "",
    val endereco: String = "",
    val foto: String? = null,
    val atualizadoEm: Long = 0 // ms; quem tiver o maior vence na junção com a nuvem
)

// Tudo o que é lido ao abrir o app
data class DadosSalvos(
    val perfil: PerfilSalvo? = null,
    val favoritos: List<String> = emptyList(),
    val reservas: List<Reserva> = emptyList()
)

// Junta aparelho + nuvem sem perder nada → AppViewModel ao conectar na nuvem
// Perfil: vale o editado mais recente (atualizadoEm); sem data, o preenchido na nuvem (foto: a do aparelho) | Favoritos: união
// Reservas: as da nuvem + as do aparelho que não existirem lá (ids repetidos ganham id novo)
fun juntar(aparelho: DadosSalvos, nuvem: DadosSalvos): DadosSalvos {
    val a = aparelho.perfil
    val n = nuvem.perfil
    val perfil = when {
        n == null -> a
        a == null -> n
        // Editado pela pessoa num dos lados → o mais recente vale inteiro (apagar um campo também vale)
        a.atualizadoEm != n.atualizadoEm -> {
            val novo = if (a.atualizadoEm > n.atualizadoEm) a else n
            novo.copy(email = novo.email.ifBlank { a.email }, foto = a.foto ?: n.foto)
        }
        // Sem data (dados antigos): o que estiver preenchido na nuvem vale
        else -> PerfilSalvo(
            nome = n.nome.ifBlank { a.nome },
            email = n.email.ifBlank { a.email },
            telefone = n.telefone.ifBlank { a.telefone },
            endereco = n.endereco.ifBlank { a.endereco },
            foto = a.foto ?: n.foto
        )
    }
    val favoritos = (aparelho.favoritos + nuvem.favoritos).distinct()

    val reservas = nuvem.reservas.toMutableList()
    var maiorId = reservas.maxOfOrNull { it.id } ?: 0
    aparelho.reservas.forEach { r ->
        val repetida = reservas.any {
            it.restauranteId == r.restauranteId && it.dia == r.dia && it.horario == r.horario && it.mesa == r.mesa
        }
        if (!repetida) {
            val id = if (reservas.any { it.id == r.id }) ++maiorId else r.id
            reservas.add(r.copy(id = id))
            maiorId = maxOf(maiorId, id)
        }
    }
    return DadosSalvos(perfil, favoritos, reservas.sortedBy { it.id })
}

// Não grava nada → previews e testes
object SemArmazenamento : Armazenamento {
    override fun carregar() = DadosSalvos()
    override fun salvarPerfil(perfil: PerfilSalvo) {}
    override fun salvarFavoritos(ids: List<String>) {}
    override fun salvarReserva(reserva: Reserva) {}
    override fun removerReserva(id: Int) {}
    override fun limpar() {}
}
