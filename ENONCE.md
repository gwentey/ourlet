# Séance 2 : ta première API

Ta boutique est ouverte, mais ses rayons sont vides. Ce matin, tu écris sa porte d'entrée : une API REST.
Tu travailles seul, dans deux fichiers du dossier `boutique/src/main/java/fr/paris1/miage/inf2/boutique/` :

- `ProduitResource.java` : les rayons, tout ce qui arrive sur `/produits`
- `CommandeResource.java` : la caisse, tout ce qui arrive sur `/commandes`

Le reste est fourni et ne se modifie pas : `BoutiqueService` (les règles de la boutique) et `Rayons` (les données, en mémoire).

## Comment tu vérifies

- Tu enregistres ton fichier : ta boutique se recharge toute seule, elle est en ligne aussitôt.
- Dans le terminal, tu tapes `./verifier` : le siège teste ta boutique et te donne ton score sur 8.
- Ta page **Ma boutique** montre ce que vivent tes clients et l'argent que tu gagnes.

## Manche 1 : remplir les rayons (TROU 1, dans `ProduitResource.java`)

1. Branche la classe sur l'URL `/produits`.
2. `GET /produits` renvoie tous les articles. Le service sait les donner : `service.catalogue()`.
3. `GET /produits/{id}` renvoie un seul article. Le service sait le chercher : `service.trouver(id)`.

Réussi quand `./verifier` affiche 2 lignes vertes dans la manche 1, et que tes clients voient tes articles.

## Manche 2 : encaisser (TROU 2, dans `CommandeResource.java`)

1. Branche la classe sur l'URL `/commandes`.
2. `POST /commandes` reçoit `{"variante":2,"client":"Léa"}` dans un objet `DemandeCommande`, passe la commande et répond `201` avec la commande dans le corps.
   - trouver l'article : `service.trouver(demande.variante)`
   - passer la commande : `service.commander(article, demande.client)`
3. `GET /commandes` renvoie toutes les commandes : `service.commandes()`.

Réussi quand `./verifier` affiche 2 lignes vertes dans la manche 2, et que ton argent monte.

## Manche 3 : savoir dire non (TROU 3, dans les deux fichiers)

1. `POST /commandes` sans prénom de client répond `400`.
2. `POST /commandes` pour un article qui n'existe pas répond `404`.
3. `POST /commandes` pour un article épuisé répond `409`. Le service te prévient : `service.commander(...)` renvoie `null` quand il n'y a plus de stock.
4. `GET /produits/999` répond `404` : cet article n'existe pas.

Réussi quand `./verifier` affiche 8 sur 8.

## Aide-mémoire, sur un autre exemple

Une ressource `/marques`, pour voir la forme du code. À toi de transposer.

```java
@Path("/marques")                                  // l'URL de la ressource
public class MarqueResource {

    @GET                                           // le verbe
    public List<Marque> lister() {                 // l'objet renvoyé devient le corps, en JSON, avec le code 200
        return service.marques();
    }

    @GET
    @Path("/{id}")                                 // un morceau variable de l'URL : /marques/7
    public Marque trouver(@PathParam("id") long id) {
        return service.marque(id);
    }

    @POST
    public Response creer(DemandeMarque demande) { // le paramètre sans annotation reçoit le corps JSON
        Marque marque = service.creer(demande.nom);
        return Response.status(201).entity(marque).build();   // un code choisi, et un corps
    }
}
```

Une réponse sans corps, avec seulement un code : `return Response.status(404).build();`
Une réponse 200 avec un corps : `return Response.ok(objet).build();`

## Si ça bloque

- `./verifier` dit « Ta boutique ne répond pas » : tape `./ouvrir`.
- Ton code est juste mais rien ne change : enregistre le fichier, attends 3 secondes, relance `./verifier`.
- Une erreur de compilation : ouvre l'adresse de ta boutique (port 8080) dans le navigateur, l'erreur y est écrite avec le numéro de ligne.
- Vraiment bloqué : dis-le au micro.
