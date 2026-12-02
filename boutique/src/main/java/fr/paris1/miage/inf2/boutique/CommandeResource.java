package fr.paris1.miage.inf2.boutique;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;
import java.util.List;

/**
 * La caisse de ta boutique : toutes les requêtes sur /commandes arrivent ici.
 * C'est TON fichier. Les trous se complètent pendant la séance 2 : l'énoncé est dans ENONCE.md.
 */
// TROU 2 : branche cette classe sur l'URL /commandes.
public class CommandeResource {

    @Inject
    BoutiqueService service; // fourni : le framework te donne le service de ta boutique

    // TROU 2 (manche 2) : POST /commandes confirme une commande.
    //   La méthode reçoit le corps de la requête dans un objet DemandeCommande.
    //   Le service sait trouver l'article et passer la commande :
    //     service.trouver(demande.variante)  puis  service.commander(article, demande.client)
    //   Elle répond 201, avec la commande dans le corps.


    // TROU 2, suite : GET /commandes renvoie toutes les commandes : service.commandes()


    // TROU 3 (manche 3) : POST /commandes sait dire non.
    //   pas de prénom de client          -> 400
    //   l'article n'existe pas           -> 404
    //   plus de stock (commande == null) -> 409
}
