package mininet.asa;

/**
 * Élément de base de l'architecture : un composant.
 * Un composant n'est utilisé qu'à travers ses ports :
 *  - ses services fournis sont les interfaces qu'il implemente ;
 *  - ses services requis sont des attributs, branchés par la configuration.
 */
public abstract class Composant {

    private final String nom;

    protected Composant(String nom) {
        this.nom = nom;
    }

    public String getNom() {
        return nom;
    }

    /** Appelé par la configuration une fois tous les attachements faits. */
    public void demarrer() {
    }
}
