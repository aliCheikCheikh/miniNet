package mininet.connecteurs;

import mininet.asa.ConnecteurSynchrone;
import mininet.authmanager.ServiceEstConnecte;

/** Type de connecteur de C4 : « l'utilisateur est connecté ? » (synchrone). */
public class ConnecteurEstConnecte extends ConnecteurSynchrone<ServiceEstConnecte>
        implements ServiceEstConnecte {

    public ConnecteurEstConnecte(String nom) {
        super(nom, "utilisateur connecté");
    }

    @Override
    public String utilisateurConnecte(String jeton) {
        return glue("utilisateurConnecte(jeton)").utilisateurConnecte(jeton);
    }
}
