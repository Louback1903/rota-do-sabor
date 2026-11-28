package br.edu.novaroma.rotadosabor.data

import android.content.Context
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

// FIREBASE — utilidades usadas por AuthRepository e NuvemRepository

// O Firebase só existe se o google-services.json estiver em app/ (ver app/build.gradle.kts)
fun firebaseConfigurado(context: Context): Boolean = FirebaseApp.getApps(context).isNotEmpty()

// Espera uma tarefa do Firebase terminar sem travar a tela (coroutine)
suspend fun <T> Task<T>.aguardar(): T = suspendCancellableCoroutine { continuacao ->
    addOnSuccessListener { continuacao.resume(it) }
    addOnFailureListener { continuacao.resumeWithException(it) }
}

// SEGURANÇA DO FIREBASE (Sistemas Distribuídos) — "crachá" da pessoa logada com Google, enviado ao nosso servidor.
// O FirebaseAuth renova o token sozinho quando vence (1 hora). null = sem login Google (conta local).
// Bloqueia: chamar só fora da thread principal (HttpReservasApi roda em Dispatchers.IO).
fun tokenDoFirebase(context: Context): String? {
    if (!firebaseConfigurado(context)) return null
    val usuario = FirebaseAuth.getInstance().currentUser ?: return null
    return runCatching { Tasks.await(usuario.getIdToken(false), 10, TimeUnit.SECONDS).token }.getOrNull()
}
