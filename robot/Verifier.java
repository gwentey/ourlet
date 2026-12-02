import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

/**
 * Le vérificateur du siège : il envoie quelques requêtes à ta boutique et dit, trou par trou, ce qui marche.
 * Lancement : ./verifier
 */
public class Verifier {
    static String boutique = "http://localhost:8080";
    static HttpClient http = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).connectTimeout(Duration.ofSeconds(3)).build();
    static int reussis = 0, total = 0;
    static final String VERT = "\u001B[32m", ROUGE = "\u001B[31m", GRIS = "\u001B[90m", GRAS = "\u001B[1m", FIN = "\u001B[0m";

    record Rep(int code, String corps) {}

    public static void main(String[] a) {
        if (a.length > 0) boutique = a[0].replaceAll("/+$", "");
        if (get("/") == null) {
            System.out.println(ROUGE + "Ta boutique ne répond pas sur " + boutique + "." + FIN + " Lance ./ouvrir, puis recommence.");
            System.exit(1);
        }
        attendreLeRechargement();
        System.out.println();
        System.out.println(GRAS + "Manche 1 : remplir les rayons" + FIN);
        Rep r = get("/produits");
        int n = r == null ? 0 : compter(r.corps(), "\"produit\"");
        verdict("GET /produits répond 200 avec les 25 articles", r != null && r.code() == 200 && n == 25,
            r == null ? "pas de réponse" : r.code() != 200 ? "reçu : " + r.code() : "reçu : " + n + " articles");
        r = get("/produits/1");
        boolean unArticle = r != null && r.code() == 200 && r.corps().contains("Hoodie");
        verdict("GET /produits/1 répond 200 avec le hoodie", unArticle,
            r == null ? "pas de réponse" : r.code() != 200 ? "reçu : " + r.code() : "le corps ne contient pas le hoodie");

        System.out.println();
        System.out.println(GRAS + "Manche 2 : encaisser" + FIN);
        r = post("/commandes", "{\"variante\":2,\"client\":\"Le siege\"}");
        boolean commande = r != null && r.code() == 201 && r.corps().contains("\"id\"") && r.corps().contains("Le siege");
        verdict("POST /commandes répond 201 avec la commande et son numéro", commande,
            r == null ? "pas de réponse" : r.code() != 201 ? "reçu : " + r.code() : r.corps().isBlank() ? "201, mais le corps est vide" : "201, mais le corps ne contient pas la commande");
        r = get("/commandes");
        verdict("GET /commandes répond 200 avec la liste des commandes", r != null && r.code() == 200 && r.corps().trim().startsWith("[") && r.corps().contains("Le siege"),
            r == null ? "pas de réponse" : r.code() != 200 ? "reçu : " + r.code() : "la commande du siège n'est pas dans la liste");

        System.out.println();
        System.out.println(GRAS + "Manche 3 : savoir dire non" + FIN);
        r = get("/produits/999");
        verdict("GET /produits/999 répond 404 : cet article n'existe pas", unArticle && r != null && r.code() == 404,
            !unArticle ? "termine d'abord la manche 1" : r == null ? "pas de réponse" : "reçu : " + r.code());
        r = post("/commandes", "{\"variante\":999,\"client\":\"Le siege\"}");
        verdict("Commander l'article 999 répond 404", commande && r != null && r.code() == 404,
            !commande ? "termine d'abord la manche 2" : r == null ? "pas de réponse" : "reçu : " + r.code());
        r = post("/commandes", "{\"variante\":2}");
        verdict("Commander sans prénom répond 400", commande && r != null && r.code() == 400,
            !commande ? "termine d'abord la manche 2" : r == null ? "pas de réponse" : "reçu : " + r.code());
        // la casquette (article 22) n'existe qu'en 5 pièces : à force d'en commander, la boutique doit refuser
        int code = 0;
        if (commande) for (int i = 0; i < 8; i++) { r = post("/commandes", "{\"variante\":22,\"client\":\"Le siege\"}"); code = r == null ? 0 : r.code(); if (code != 201) break; }
        verdict("Commander une casquette épuisée répond 409", commande && code == 409,
            !commande ? "termine d'abord la manche 2" : code == 0 ? "pas de réponse" : code == 201 ? "8 casquettes vendues, alors qu'il n'y en a que 5" : "reçu : " + code);

        System.out.println();
        System.out.println(GRAS + "Ton score : " + reussis + " sur " + total + FIN + (reussis == total ? "  Bravo, ta boutique est prête." : ""));
        System.out.println();
    }

    static void verdict(String quoi, boolean ok, String detail) {
        total++; if (ok) reussis++;
        System.out.println("  " + (ok ? VERT + "✔ " : ROUGE + "✘ ") + FIN + quoi + (ok ? "" : GRIS + "  (" + detail + ")" + FIN));
    }
    static int compter(String s, String motif) { int n = 0, i = 0; while ((i = s.indexOf(motif, i)) >= 0) { n++; i += motif.length(); } return n; }
    static Rep get(String chemin) { return envoyer(HttpRequest.newBuilder(URI.create(boutique + chemin)).timeout(Duration.ofSeconds(5)).header("Accept", "application/json").build()); }
    static Rep post(String chemin, String corps) {
        return envoyer(HttpRequest.newBuilder(URI.create(boutique + chemin)).timeout(Duration.ofSeconds(5)).header("Content-Type", "application/json").header("Accept", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(corps)).build());
    }
    static Rep envoyer(HttpRequest req) {
        try { HttpResponse<String> r = http.send(req, HttpResponse.BodyHandlers.ofString()); return new Rep(r.statusCode(), r.body() == null ? "" : r.body()); }
        catch (Exception e) { return null; }
    }

    /** Juste après un enregistrement, la boutique recharge ton code : pendant quelques secondes, elle répond 500 ou 503. On attend qu'elle soit stable. */
    static void attendreLeRechargement() {
        long dernier;
        try (var fichiers = Files.walk(Path.of("boutique/src/main/java"))) {
            dernier = fichiers.filter(p -> p.toString().endsWith(".java")).mapToLong(p -> p.toFile().lastModified()).max().orElse(0);
        } catch (Exception e) { return; }
        if (System.currentTimeMillis() - dernier > 10_000) return; // aucun enregistrement récent
        System.out.println(GRIS + "Ta boutique recharge ton code, un instant…" + FIN);
        long debut = System.currentTimeMillis(), stableDepuis = 0;
        while (System.currentTimeMillis() - debut < 15_000) {
            Rep r = get("/produits");
            long t = System.currentTimeMillis();
            if (r == null || r.code() >= 500) stableDepuis = 0; else if (stableDepuis == 0) stableDepuis = t;
            if (stableDepuis > 0 && t - stableDepuis >= 2_500) return;
            try { Thread.sleep(400); } catch (InterruptedException e) { return; }
        }
    }
}
