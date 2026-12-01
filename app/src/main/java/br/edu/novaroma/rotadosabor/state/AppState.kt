package br.edu.novaroma.rotadosabor.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import br.edu.novaroma.rotadosabor.model.OpcaoMesa
import br.edu.novaroma.rotadosabor.model.Reserva
import br.edu.novaroma.rotadosabor.model.Restaurante

// ESTADO DA TELA — quem está logado, dados do perfil, favoritos e reservas
// ← criado pelo AppViewModel (viewmodel/AppViewModel.kt) → lido/alterado pelas telas
// Cada mudança é gravada no Armazenamento (SQLite no aparelho e, com login Google, também no Firebase)
class AppState(private val armazenamento: Armazenamento = SemArmazenamento) {

    // Dados do perfil (editados em ProfileScreen)
    var nomeUsuario: String by mutableStateOf("")
        private set
    var emailUsuario: String by mutableStateOf("")
        private set
    var telefoneUsuario: String by mutableStateOf("")
        private set
    var enderecoUsuario: String by mutableStateOf("")
        private set

    // Foto: caminho do arquivo salvo no app ou URL da foto do Google (null = sem foto)
    var fotoUsuario: String? by mutableStateOf(null)
        private set

    // IDs dos favoritos → usados em Home, Busca, Favoritos e Detalhes
    val favoritos = mutableStateListOf<String>()

    // Reservas feitas → criadas em ReservationScreen, listadas em ProfileScreen
    val reservas = mutableStateListOf<Reserva>()
    private var proximoIdReserva = 1

    init {
        aplicar(armazenamento.carregar())
    }

    // ← LoginScreen / RegisterScreen / login social
    fun login(email: String, nome: String = "", foto: String? = null) {
        emailUsuario = email
        if (nome.isNotBlank()) nomeUsuario = nome
        if (fotoUsuario == null && foto != null) fotoUsuario = foto
        gravarPerfil()
    }

    // ← botão "Salvar dados" do Perfil
    fun salvarPerfil(nome: String, telefone: String, endereco: String) {
        nomeUsuario = nome.trim()
        telefoneUsuario = telefone.trim()
        enderecoUsuario = endereco.trim()
        gravarPerfil(editadoPelaPessoa = true)
    }

    // ← "Adicionar/Alterar foto" e "Remover foto" do Perfil
    fun definirFoto(foto: String?) {
        fotoUsuario = foto
        gravarPerfil(editadoPelaPessoa = true)
    }

    // ← botão "Sair" do Perfil: limpa a tela e os dados do aparelho (a nuvem continua guardando)
    fun logout() {
        limparTela()
        armazenamento.limpar()
    }

    // ← AppViewModel, ao baixar os dados da nuvem depois do login com Google
    fun substituirPor(dados: DadosSalvos) {
        limparTela()
        aplicar(dados)
        dados.perfil?.let { armazenamento.salvarPerfil(it) }
        armazenamento.salvarFavoritos(favoritos.toList())
        dados.reservas.forEach { armazenamento.salvarReserva(it) }
    }

    // Foto atual do estado, em formato de gravação → AppViewModel envia para a nuvem
    fun instantaneo() = DadosSalvos(perfilAtual(), favoritos.toList(), reservas.toList())

    fun isFavorito(id: String): Boolean = favoritos.contains(id)

    fun alternarFavorito(id: String) {
        if (favoritos.contains(id)) favoritos.remove(id) else favoritos.add(id)
        armazenamento.salvarFavoritos(favoritos.toList())
    }

    // ← botão "Confirmar reserva" de ReservationScreen
    fun reservar(restaurante: Restaurante, dia: String, horario: String, mesa: OpcaoMesa): Reserva {
        val reserva = Reserva(
            id = proximoIdReserva++,
            restauranteId = restaurante.id,
            restauranteNome = restaurante.nome,
            dia = dia,
            horario = horario,
            mesa = mesa.rotulo,
            pessoas = mesa.lugares
        )
        reservas.add(reserva)
        armazenamento.salvarReserva(reserva)
        return reserva
    }

    // ← AppViewModel quando o SERVIDOR confirma a reserva (sexta): guarda com o id do servidor,
    // no SQLite e, com login Google, no Firestore (igual à quinta)
    fun adicionarReserva(reserva: Reserva) {
        reservas.removeAll { it.id == reserva.id }
        reservas.add(reserva)
        proximoIdReserva = maxOf(proximoIdReserva, reserva.id + 1)
        armazenamento.salvarReserva(reserva)
    }

    // ← AppViewModel com a lista do servidor: "Minhas reservas" fica igual ao servidor (fonte da verdade).
    // Sai o que o servidor não tem (cancelada em outro aparelho ou reserva antiga só do aparelho) e entra o que falta
    fun espelharServidor(doServidor: List<Reserva>) {
        reservas.filter { r -> doServidor.none { it.mesmaQue(r) } }.forEach { cancelarReserva(it.id) }
        doServidor.filter { s -> reservas.none { it.mesmaQue(s) } }.forEach { adicionarReserva(it) }
    }

    // ← botão "Cancelar" em "Minhas reservas" (Perfil)
    fun cancelarReserva(id: Int) {
        reservas.removeAll { it.id == id }
        armazenamento.removerReserva(id)
    }

    private fun aplicar(dados: DadosSalvos) {
        dados.perfil?.let {
            nomeUsuario = it.nome
            emailUsuario = it.email
            telefoneUsuario = it.telefone
            enderecoUsuario = it.endereco
            fotoUsuario = it.foto
            perfilAtualizadoEm = it.atualizadoEm
        }
        favoritos.addAll(dados.favoritos)
        reservas.addAll(dados.reservas)
        proximoIdReserva = (reservas.maxOfOrNull { it.id } ?: 0) + 1
    }

    private fun limparTela() {
        fotoUsuario = null
        emailUsuario = ""
        nomeUsuario = ""
        telefoneUsuario = ""
        enderecoUsuario = ""
        perfilAtualizadoEm = 0
        favoritos.clear()
        reservas.clear()
        proximoIdReserva = 1
    }

    // Quando a pessoa mexeu no perfil pela última vez (← salvarPerfil/definirFoto | → juntar)
    private var perfilAtualizadoEm = 0L

    private fun perfilAtual() =
        PerfilSalvo(nomeUsuario, emailUsuario, telefoneUsuario, enderecoUsuario, fotoUsuario, perfilAtualizadoEm)

    // editadoPelaPessoa: true só em "Salvar dados" e foto (o login não marca o perfil como mais novo)
    private fun gravarPerfil(editadoPelaPessoa: Boolean = false) {
        if (editadoPelaPessoa) perfilAtualizadoEm = System.currentTimeMillis()
        armazenamento.salvarPerfil(perfilAtual())
    }
}
