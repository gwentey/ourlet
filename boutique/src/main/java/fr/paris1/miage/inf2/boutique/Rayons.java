package fr.paris1.miage.inf2.boutique;

import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

/**
 * L'accès aux données de ta boutique : les articles et les commandes.
 * Aujourd'hui, tout est rangé dans des listes, en mémoire. Fourni : rien à modifier ici.
 */
@ApplicationScoped
public class Rayons {

    private final List<Variante> articles = new CopyOnWriteArrayList<>();
    private final List<Commande> commandes = new CopyOnWriteArrayList<>();
    private final AtomicLong numero = new AtomicLong();

    /** Le catalogue Ourlet, le même pour toutes les boutiques. */
    public Rayons() {
        ajouter("Hoodie oversize", 59, 100000, "S", "M", "L", "XL");
        ajouter("Sweat col rond", 45, 100000, "S", "M", "L");
        ajouter("T-shirt épais", 25, 100000, "XS", "S", "M", "L");
        ajouter("Jean large", 79, 100000, "38", "40", "42");
        ajouter("Baskets montantes", 110, 100000, "40", "41", "42", "43");
        ajouter("Doudoune courte", 120, 100000, "S", "M", "L");
        ajouter("Casquette", 19, 5, "Unique"); // édition limitée : 5 pièces seulement
        ajouter("Pantalon cargo", 65, 100000, "S", "M", "L");
    }

    private void ajouter(String produit, int prix, int stock, String... tailles) {
        for (String taille : tailles) {
            Variante v = new Variante();
            v.id = articles.size() + 1;
            v.produit = produit; v.marque = "Ourlet"; v.taille = taille; v.prix = prix; v.stock = stock;
            articles.add(v);
        }
    }

    public List<Variante> articles() { return articles; }

    /** L'article qui porte cet identifiant, ou null s'il n'existe pas. */
    public Variante article(long id) {
        for (Variante v : articles) if (v.id == id) return v;
        return null;
    }

    /** Range une nouvelle commande et lui donne son numéro. */
    public Commande ajouter(Commande commande) {
        commande.id = numero.incrementAndGet();
        commandes.add(commande);
        return commande;
    }

    public List<Commande> commandes() { return commandes; }
}
