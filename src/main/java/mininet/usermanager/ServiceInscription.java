package mininet.usermanager;

/** Port fournit_inscription : créer un compte. */
public interface ServiceInscription {

    void inscrire(String nom, String motDePasse);
}
