package br.edu.novaroma.rotadosabor.data

// TOLERÂNCIA A FALHAS — tenta de novo quando a comunicação falha (Aulas 1, 3 e 4)
// Espera crescente entre as tentativas (400 ms, 800 ms...) para não "martelar" um servidor com problema.
// Só repete FalhaDeRede; respostas como 409 não são falha de rede e voltam na hora.
fun <T> comRetry(
    tentativas: Int = 3,
    esperaInicialMs: Long = 400,
    dormir: (Long) -> Unit = { Thread.sleep(it) },
    bloco: () -> T
): T {
    require(tentativas >= 1) { "tentativas deve ser pelo menos 1" }
    var espera = esperaInicialMs
    var ultimaFalha: FalhaDeRede? = null
    for (tentativa in 1..tentativas) {
        try {
            return bloco()
        } catch (e: FalhaDeRede) {
            ultimaFalha = e
            if (tentativa < tentativas) {
                dormir(espera)
                espera *= 2
            }
        }
    }
    throw ultimaFalha!!
}
