package mininet.apigateway;

import java.util.Map;

/** Requête HTTP reçue par le serveur (méthode, chemin, paramètres, jeton de session). */
public record Requete(String methode, String chemin, Map<String, String> parametres, String jeton) {

    /** Renvoie le paramètre demandé, ou une erreur 400 s'il manque. */
    public String parametre(String nom) {
        String valeur = parametres.get(nom);
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException("Paramètre manquant : " + nom);
        }
        return valeur;
    }
}
