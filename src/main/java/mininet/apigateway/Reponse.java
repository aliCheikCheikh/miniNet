package mininet.apigateway;

/** Réponse renvoyée au client : un code HTTP et un corps JSON. */
public record Reponse(int code, String json) {

    public static Reponse ok(Object contenu) {
        return new Reponse(200, Json.ecrire(contenu));
    }

    public static Reponse erreur(int code, String message) {
        return new Reponse(code, Json.ecrire(java.util.Map.of("erreur", message)));
    }
}
