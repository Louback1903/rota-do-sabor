package br.edu.novaroma.rotadosabor.state

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import br.edu.novaroma.rotadosabor.model.OpcaoMesa
import br.edu.novaroma.rotadosabor.model.Reserva
import br.edu.novaroma.rotadosabor.model.Restaurante

// ESTADO GLOBAL — quem está logado, dados do perfil, favoritos e reservas
// ← criado 1x em AppNavigation → lido/alterado por todas as telas
class AppState {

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
    private var proximoIdReserva = 1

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
            id = proximoIdReserva++,
            restauranteId = restaurante.id,
            restauranteNome = restaurante.nome,
            dia = dia,
            horario = horario,
            mesa = mesa.rotulo,
            pessoas = mesa.lugares
        )
        reservas.add(reserva)
        return reserva
    }

    // ← botão "Cancelar" em "Minhas reservas" (Perfil)
    fun cancelarReserva(id: Int) {
        reservas.removeAll { it.id == id }
    }
}
