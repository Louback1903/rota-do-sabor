package br.edu.novaroma.rotadosabor.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import br.edu.novaroma.rotadosabor.model.Reserva
import br.edu.novaroma.rotadosabor.state.Armazenamento
import br.edu.novaroma.rotadosabor.state.DadosSalvos
import br.edu.novaroma.rotadosabor.state.PerfilSalvo

// BANCO LOCAL (SQLite) — guarda perfil, favoritos, reservas e a última resposta da API no aparelho
// ← criado pelo AppViewModel | usado por AppState (via ArmazenamentoCombinado) e RestauranteRepository (cache)
// Arquivo do banco: /data/data/br.edu.novaroma.rotadosabor/databases/rotadosabor.db
class BancoLocal(context: Context) :
    SQLiteOpenHelper(context, NOME, null, VERSAO), Armazenamento {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE perfil (id INTEGER PRIMARY KEY CHECK (id = 1), nome TEXT, email TEXT, " +
                "telefone TEXT, endereco TEXT, foto TEXT, atualizado_em INTEGER NOT NULL DEFAULT 0)"
        )
        db.execSQL("CREATE TABLE favoritos (restaurante_id TEXT PRIMARY KEY)")
        db.execSQL(
            "CREATE TABLE reservas (id INTEGER PRIMARY KEY, restaurante_id TEXT NOT NULL, " +
                "restaurante_nome TEXT NOT NULL, dia TEXT NOT NULL, horario TEXT NOT NULL, " +
                "mesa TEXT NOT NULL, pessoas INTEGER NOT NULL)"
        )
        db.execSQL("CREATE TABLE cache_api (chave TEXT PRIMARY KEY, conteudo TEXT NOT NULL, salvo_em INTEGER NOT NULL)")
    }

    // 1 → 2 (2.3.1): só acrescenta a coluna, sem perder os dados | outras versões → recria as tabelas
    override fun onUpgrade(db: SQLiteDatabase, antiga: Int, nova: Int) {
        if (antiga == 1 && nova == 2) {
            db.execSQL("ALTER TABLE perfil ADD COLUMN atualizado_em INTEGER NOT NULL DEFAULT 0")
            return
        }
        listOf("perfil", "favoritos", "reservas", "cache_api").forEach { db.execSQL("DROP TABLE IF EXISTS $it") }
        onCreate(db)
    }

    override fun carregar(): DadosSalvos {
        val db = readableDatabase
        val perfil = db.rawQuery("SELECT nome, email, telefone, endereco, foto, atualizado_em FROM perfil WHERE id = 1", null).use {
            if (it.moveToFirst()) PerfilSalvo(
                nome = it.getString(0) ?: "",
                email = it.getString(1) ?: "",
                telefone = it.getString(2) ?: "",
                endereco = it.getString(3) ?: "",
                foto = it.getString(4),
                atualizadoEm = it.getLong(5)
            ) else null
        }
        val favoritos = db.rawQuery("SELECT restaurante_id FROM favoritos", null).use {
            buildList { while (it.moveToNext()) add(it.getString(0)) }
        }
        val reservas = db.rawQuery(
            "SELECT id, restaurante_id, restaurante_nome, dia, horario, mesa, pessoas FROM reservas ORDER BY id", null
        ).use {
            buildList {
                while (it.moveToNext()) add(
                    Reserva(
                        id = it.getInt(0),
                        restauranteId = it.getString(1),
                        restauranteNome = it.getString(2),
                        dia = it.getString(3),
                        horario = it.getString(4),
                        mesa = it.getString(5),
                        pessoas = it.getInt(6)
                    )
                )
            }
        }
        return DadosSalvos(perfil, favoritos, reservas)
    }

    override fun salvarPerfil(perfil: PerfilSalvo) {
        val valores = ContentValues().apply {
            put("id", 1)
            put("nome", perfil.nome)
            put("email", perfil.email)
            put("telefone", perfil.telefone)
            put("endereco", perfil.endereco)
            put("foto", perfil.foto)
            put("atualizado_em", perfil.atualizadoEm)
        }
        writableDatabase.insertWithOnConflict("perfil", null, valores, SQLiteDatabase.CONFLICT_REPLACE)
    }

    // Regrava a lista inteira numa transação (tudo ou nada)
    override fun salvarFavoritos(ids: List<String>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("favoritos", null, null)
            ids.forEach { db.insert("favoritos", null, ContentValues().apply { put("restaurante_id", it) }) }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    override fun salvarReserva(reserva: Reserva) {
        val valores = ContentValues().apply {
            put("id", reserva.id)
            put("restaurante_id", reserva.restauranteId)
            put("restaurante_nome", reserva.restauranteNome)
            put("dia", reserva.dia)
            put("horario", reserva.horario)
            put("mesa", reserva.mesa)
            put("pessoas", reserva.pessoas)
        }
        writableDatabase.insertWithOnConflict("reservas", null, valores, SQLiteDatabase.CONFLICT_REPLACE)
    }

    override fun removerReserva(id: Int) {
        writableDatabase.delete("reservas", "id = ?", arrayOf(id.toString()))
    }

    // ← "Sair": apaga os dados da pessoa (o cache da API continua)
    override fun limpar() {
        val db = writableDatabase
        listOf("perfil", "favoritos", "reservas").forEach { db.delete(it, null, null) }
    }

    // Cache da API → RestauranteRepository usa quando estiver sem internet
    fun salvarCache(chave: String, conteudo: String) {
        val valores = ContentValues().apply {
            put("chave", chave)
            put("conteudo", conteudo)
            put("salvo_em", System.currentTimeMillis())
        }
        writableDatabase.insertWithOnConflict("cache_api", null, valores, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun lerCache(chave: String): String? =
        readableDatabase.rawQuery("SELECT conteudo FROM cache_api WHERE chave = ?", arrayOf(chave)).use {
            if (it.moveToFirst()) it.getString(0) else null
        }

    private companion object {
        const val NOME = "rotadosabor.db"
        const val VERSAO = 2
    }
}
