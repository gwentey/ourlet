package fr.paris1.miage.inf2.boutique;

import java.time.Instant;

/** Une commande confirmée. Fourni : rien à modifier ici. */
public class Commande {
    public long id;          // le numéro de commande, donné par la boutique
    public long variante;    // l'identifiant de l'article commandé
    public String produit;
    public String taille;
    public int prix;
    public String client;
    public String statut = "CONFIRMEE";
    public Instant creeLe = Instant.now();
}
