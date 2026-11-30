package mininet.authmanager;

/** Port fournit_auth : connexion et déconnexion. */
public interface ServiceAuth {

    /** Renvoie un jeton de session si les identifiants sont bons. */
    String connexion(String nom, String motDePasse);

    void deconnexion(String jeton);
}
