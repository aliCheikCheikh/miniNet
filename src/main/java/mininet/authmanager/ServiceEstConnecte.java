package mininet.authmanager;

/** Port fournit_estConnecte : savoir qui est connecté derrière un jeton. */
public interface ServiceEstConnecte {

    /** Renvoie le nom de l'utilisateur connecté, ou null si le jeton n'est pas valide. */
    String utilisateurConnecte(String jeton);
}
