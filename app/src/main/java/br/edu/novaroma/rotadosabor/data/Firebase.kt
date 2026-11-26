package br.edu.novaroma.rotadosabor.data

import android.content.Context
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseApp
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
