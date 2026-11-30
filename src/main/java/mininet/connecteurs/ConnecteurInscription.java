package mininet.connecteurs;

import mininet.asa.ConnecteurSynchrone;
import mininet.usermanager.ServiceInscription;

/** Type de connecteur de C10 : inscription (synchrone). */
public class ConnecteurInscription extends ConnecteurSynchrone<ServiceInscription>
        implements ServiceInscription {

    public ConnecteurInscription(String nom) {
        super(nom, "inscription");
    }

    @Override
    public void inscrire(String nom, String motDePasse) {
        glue("inscrire(" + nom + ")").inscrire(nom, motDePasse);
    }
}
