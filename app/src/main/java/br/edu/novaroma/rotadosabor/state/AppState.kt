package br.edu.novaroma.rotadosabor.state

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import br.edu.novaroma.rotadosabor.model.DadosRestaurantes
import br.edu.novaroma.rotadosabor.model.OpcaoMesa
import br.edu.novaroma.rotadosabor.model.Reserva
import br.edu.novaroma.rotadosabor.model.Restaurante

// Quem recebe aviso quando uma reserva é criada/cancelada (data/SincronizadorReservas.kt → servidor)
interface ReservasRemotas {
    fun reservaCriada(local: Reserva, email: String)
    fun reservaCancelada(id: Int, email: String)
}

// ESTADO GLOBAL — quem está logado, dados do perfil, favoritos e reservas
// ← criado 1x em AppNavigation → lido/alterado por todas as telas
class AppState {

    // Lista mostrada nas telas: começa com os dados do aparelho e é trocada pela do servidor quando ela chega
    var restaurantes: List<Restaurante> by mutableStateOf(DadosRestaurantes.lista)
        private set

    // null = sem servidor (testes): tudo fica só no aparelho
    var remotas: ReservasRemotas? = null

    // Dados do perfil (editados em ProfileScreen)
    var nomeUsuario: String by mutableStateOf("")
        private set
    var emailUsuario: String by mutableStateOf("")
        private set
    var telefoneUsuario: String by mutableStateOf("")
        private set
    var enderecoUsuario: String by mutableStateOf("")
        private set

    // Foto escolhida na galeria (null = sem foto) → ProfileScreen
    var fotoUsuario: Uri? by mutableStateOf(null)
        private set

    // IDs dos favoritos → usados em Home, Busca, Favoritos e Detalhes
    val favoritos = mutableStateListOf<String>()

    // Reservas feitas → criadas em ReservationScreen, listadas em ProfileScreen
    val reservas = mutableStateListOf<Reserva>()

    // Reserva nova nasce com id provisório NEGATIVO; o servidor troca pelo id verdadeiro (positivo)
    private var proximoIdReserva = -1

    // ← LoginScreen / RegisterScreen / login social
    fun login(email: String, nome: String = "") {
        emailUsuario = email
        if (nome.isNotBlank()) nomeUsuario = nome
    }

    // ← botão "Salvar dados" do Perfil
    fun salvarPerfil(nome: String, telefone: String, endereco: String) {
        nomeUsuario = nome.trim()
        telefoneUsuario = telefone.trim()
        enderecoUsuario = endereco.trim()
    }

    // ← "Adicionar/Alterar foto" e "Remover foto" do Perfil
    fun definirFoto(uri: Uri?) {
        fotoUsuario = uri
    }

    // ← botão "Sair" do Perfil: limpa tudo
    fun logout() {
        fotoUsuario = null
        emailUsuario = ""
        nomeUsuario = ""
        telefoneUsuario = ""
        enderecoUsuario = ""
        favoritos.clear()
        reservas.clear()
    }

    fun isFavorito(id: String): Boolean = favoritos.contains(id)

    fun alternarFavorito(id: String) {
        if (favoritos.contains(id)) favoritos.remove(id) else favoritos.add(id)
    }

    // ← botão "Confirmar reserva" de ReservationScreen
    fun reservar(restaurante: Restaurante, dia: String, horario: String, mesa: OpcaoMesa): Reserva {
        val reserva = Reserva(
            id = proximoIdReserva--,
            restauranteId = restaurante.id,
            restauranteNome = restaurante.nome,
            dia = dia,
            horario = horario,
            mesa = mesa.rotulo,
            pessoas = mesa.lugares
        )
        reservas.add(reserva)
        remotas?.reservaCriada(reserva, emailUsuario)
        return reserva
    }

    // ← botão "Cancelar" em "Minhas reservas" (Perfil)
    fun cancelarReserva(id: Int) {
        reservas.removeAll { it.id == id }
        remotas?.reservaCancelada(id, emailUsuario)
    }

    // ← servidor confirmou a reserva: troca o id provisório pelo verdadeiro (se ela ainda existir)
    fun trocarIdDaReserva(idProvisorio: Int, doServidor: Reserva) {
        val posicao = reservas.indexOfFirst { it.id == idProvisorio }
        if (posicao >= 0) reservas[posicao] = doServidor
    }

    // ← servidor mandou as reservas que a pessoa já tinha: junta com as que estão só no aparelho
    fun mesclarReservas(doServidor: List<Reserva>) {
        val soNoAparelho = reservas.filter { local -> doServidor.none { it.id == local.id } }
        reservas.clear()
        reservas.addAll(doServidor)
        reservas.addAll(soNoAparelho)
    }

    // ← servidor mandou a lista de restaurantes: mantém a ordem que o app já mostrava
    fun atualizarRestaurantes(doServidor: List<Restaurante>) {
        if (doServidor.isEmpty()) return
        val ordem = DadosRestaurantes.lista.map { it.id }
        restaurantes = doServidor.sortedBy { r -> ordem.indexOf(r.id).takeIf { it >= 0 } ?: Int.MAX_VALUE }
    }
}
