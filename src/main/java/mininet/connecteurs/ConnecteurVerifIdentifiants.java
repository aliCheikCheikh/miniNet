package mininet.connecteurs;

import mininet.asa.ConnecteurSynchrone;
import mininet.usermanager.ServiceVerifIdentifiants;

/** Type de connecteur de C5 : vérification des identifiants (synchrone). */
public class ConnecteurVerifIdentifiants extends ConnecteurSynchrone<ServiceVerifIdentifiants>
        implements ServiceVerifIdentifiants {

    public ConnecteurVerifIdentifiants(String nom) {
        super(nom, "vérification identifiants");
    }

    @Override
    public boolean verifierIdentifiants(String nom, String motDePasse) {
        return glue("verifierIdentifiants(" + nom + ", ****)").verifierIdentifiants(nom, motDePasse);
    }
}
