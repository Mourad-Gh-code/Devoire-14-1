package tP_14

suspend fun verifierDisponibilite(commandeId: Int): Boolean {
    println("${getCurrentTime()} - Commande $commandeId: Vérification des ingrédients...")
    delay(2000)
    val disponible = true
    println("${getCurrentTime()} - Commande $commandeId: Ingrédients ${if (disponible) "DISPONIBLES" else "INDISPONIBLES"}")
    return disponible
}


suspend fun preparerCommande(commandeId: Int): String {
    println("${getCurrentTime()} - Commande $commandeId: Préparation en cours...")
    delay(5000)
    val plat = "Plat $commandeId"
    println("${getCurrentTime()} - Commande $commandeId: Préparation terminée")
    return plat
}

suspend fun livrerRepas(commandeId: Int, plat: String) {
    withContext(Dispatchers.IO) {
        println("${getCurrentTime()} - Commande $commandeId: Livraison du $plat...")
        delay(3000)
        println("${getCurrentTime()} - Commande $commandeId: Livraison terminée")
    }
}

fun getCurrentTime(): String {
    val formatter = DateTimeFormatter.ofPattern("HH:mm:ss")
    return LocalDateTime.now().format(formatter)
}

class SystemeGestionCommandes {

    suspend fun traiterCommande(commandeId: Int) {
        println("${getCurrentTime()} === DÉBUT COMMANDE $commandeId ===")

        if (!verifierDisponibilite(commandeId)) return

        val plat = preparerCommande(commandeId)
        livrerRepas(commandeId, plat)

        println("${getCurrentTime()} === FIN COMMANDE $commandeId ===")
    }

    fun demarrerTraitementParallele() {
        runBlocking {
            println("${getCurrentTime()} *** DÉMARRAGE SYSTÈME ***")

            val commandes = listOf(1, 2)
            val jobs = commandes.map { id ->
                launch { traiterCommande(id) }
            }

            jobs.forEach { it.join() }
            println("${getCurrentTime()} *** SYSTÈME TERMINÉ ***")
        }
    }
}

fun main() {
    val systeme = SystemeGestionCommandes()

    println("=== TRAITEMENT SÉQUENTIEL ===")
    runBlocking {
        systeme.traiterCommande(100)
    }

    println("\n=== TRAITEMENT PARALLÈLE ===")
    systeme.demarrerTraitementParallele()
}