package fr.paris1.miage.inf2.boutique;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;

/**
 * Les règles de ta boutique : ce qu'elle vend, et à quelles conditions.
 * Fourni : rien à modifier ici. Tes ressources REST appellent ces méthodes.
 */
@ApplicationScoped
public class BoutiqueService {

    @Inject
    Rayons rayons;

    /** Tous les articles de la boutique. */
    public List<Variante> catalogue() {
        return rayons.articles();
    }

    /** L'article qui porte cet identifiant, ou null s'il n'existe pas. */
    public Variante trouver(long id) {
        return rayons.article(id);
    }

    /**
     * Passe une commande pour ce client.
     * Renvoie la commande confirmée, ou null s'il n'y a plus de stock.
     */
    public synchronized Commande commander(Variante article, String client) {
        if (article.stock <= 0) return null; // plus de stock : pas de commande
        article.stock--;
        Commande commande = new Commande();
        commande.variante = article.id;
        commande.produit = article.produit;
        commande.taille = article.taille;
        commande.prix = article.prix;
        commande.client = client;
        return rayons.ajouter(commande);
    }

    /** Toutes les commandes confirmées depuis le démarrage de la boutique. */
    public List<Commande> commandes() {
        return rayons.commandes();
    }
}
