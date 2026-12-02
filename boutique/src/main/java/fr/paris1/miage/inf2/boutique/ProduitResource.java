package fr.paris1.miage.inf2.boutique;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;
import java.util.List;

/**
 * La porte d'entrée de tes rayons : toutes les requêtes sur /produits arrivent ici.
 * C'est TON fichier. Les trous se complètent pendant la séance 2 : l'énoncé est dans ENONCE.md.
 */
// TROU 1 : branche cette classe sur l'URL /produits.
public class ProduitResource {

    @Inject
    BoutiqueService service; // fourni : le framework te donne le service de ta boutique

    // TROU 1 (manche 1) : GET /produits renvoie tous les articles.
    //   Le service sait déjà les donner : service.catalogue()


    // TROU 1, suite : GET /produits/{id} renvoie un seul article.
    //   Le service sait déjà le chercher : service.trouver(id)


    // TROU 3 (manche 3) : si l'article n'existe pas, GET /produits/{id} doit répondre 404.
}
