package br.edu.novaroma.rotadosabor.data

import br.edu.novaroma.rotadosabor.model.Reserva
import br.edu.novaroma.rotadosabor.state.Armazenamento
import br.edu.novaroma.rotadosabor.state.PerfilSalvo

// ARMAZENAMENTO COMBINADO — grava SEMPRE no SQLite (local) e, com login Google, também no Firestore (nuvem)
// ← criado pelo AppViewModel e entregue ao AppState
class ArmazenamentoCombinado(
    private val local: BancoLocal,
    private val nuvem: NuvemRepository
) : Armazenamento {

    override fun carregar() = local.carregar()

    override fun salvarPerfil(perfil: PerfilSalvo) {
        local.salvarPerfil(perfil)
        nuvem.salvarPerfil(perfil)
    }

    override fun salvarFavoritos(ids: List<String>) {
        local.salvarFavoritos(ids)
        nuvem.salvarFavoritos(ids)
    }

    override fun salvarReserva(reserva: Reserva) {
        local.salvarReserva(reserva)
        nuvem.salvarReserva(reserva)
    }

    override fun removerReserva(id: Int) {
        local.removerReserva(id)
        nuvem.removerReserva(id)
    }

    // "Sair" só apaga o aparelho; na nuvem os dados ficam para o próximo login
    override fun limpar() = local.limpar()
}
