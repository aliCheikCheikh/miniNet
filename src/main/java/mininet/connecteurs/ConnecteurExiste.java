package mininet.connecteurs;

import mininet.asa.ConnecteurSynchrone;
import mininet.usermanager.ServiceExiste;

/** Type de connecteur de C2 et C3 : « l'utilisateur existe ? » (synchrone). */
public class ConnecteurExiste extends ConnecteurSynchrone<ServiceExiste> implements ServiceExiste {

    public ConnecteurExiste(String nom) {
        super(nom, "utilisateur existe");
    }

    @Override
    public boolean existe(String nom) {
        return glue("existe(" + nom + ")").existe(nom);
    }
}
