package mininet.connecteurs;

import mininet.asa.ConnecteurSynchrone;
import mininet.friendmanager.ServiceListeAmis;

import java.util.List;

/** Type de connecteur de C1 et C7 : liste des amis (synchrone). */
public class ConnecteurListeAmis extends ConnecteurSynchrone<ServiceListeAmis> implements ServiceListeAmis {

    public ConnecteurListeAmis(String nom) {
        super(nom, "liste des amis");
    }

    @Override
    public List<String> listeAmis(String utilisateur) {
        return glue("listeAmis(" + utilisateur + ")").listeAmis(utilisateur);
    }
}
