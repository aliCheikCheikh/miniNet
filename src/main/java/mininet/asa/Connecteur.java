package mininet.asa;

/**
 * Élément de base de l'architecture : un connecteur explicite.
 * Il a un nom (C1, C2, ...), un service, des rôles, et une glu
 * (le code qui fait passer l'interaction d'un rôle à l'autre).
 */
public abstract class Connecteur {

    private final String nom;
    private final String service;

    protected Connecteur(String nom, String service) {
        this.nom = nom;
        this.service = service;
    }

    public String getNom() {
        return nom;
    }

    public String getService() {
        return service;
    }

    /** Affiche chaque interaction dans la console : on voit les connecteurs travailler pendant la démo. */
    protected void trace(String message) {
        System.out.println("[" + nom + "] " + message);
    }
}
