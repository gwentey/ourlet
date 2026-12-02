package fr.paris1.miage.inf2.boutique;

/**
 * Ce que le client envoie pour commander : le corps JSON de POST /commandes.
 * Exemple : {"variante":2,"client":"Léa"}
 * Fourni : rien à modifier ici.
 */
public class DemandeCommande {
    public long variante;   // l'identifiant de l'article voulu
    public String client;   // le prénom du client
}
