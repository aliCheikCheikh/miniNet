package mininet.connecteurs;

import mininet.asa.ConnecteurSynchrone;
import mininet.authmanager.ServiceAuth;

/** Type de connecteur de C9 : authentification (synchrone). */
public class ConnecteurAuth extends ConnecteurSynchrone<ServiceAuth> implements ServiceAuth {

    public ConnecteurAuth(String nom) {
        super(nom, "authentification");
    }

    @Override
    public String connexion(String nom, String motDePasse) {
        return glue("connexion(" + nom + ")").connexion(nom, motDePasse);
    }

    @Override
    public void deconnexion(String jeton) {
        glue("deconnexion(jeton)").deconnexion(jeton);
    }
}
