package mininet.connecteurs;

import mininet.asa.ConnecteurSynchrone;
import mininet.friendmanager.ServiceAmis;

import java.util.List;

/**
 * Type de connecteur de C12 (ApiGateway → FriendManager) et de C21
 * (MessageManager → FriendManager, créer l'amitié quand une demande est acceptée). Synchrone.
 */
public class ConnecteurAmis extends ConnecteurSynchrone<ServiceAmis> implements ServiceAmis {

    public ConnecteurAmis(String nom, String service) {
        super(nom, service);
    }

    @Override
    public void ajouterAmi(String utilisateur, String ami) {
        glue("ajouterAmi(" + utilisateur + ", " + ami + ")").ajouterAmi(utilisateur, ami);
    }

    @Override
    public void supprimerAmi(String utilisateur, String ami) {
        glue("supprimerAmi(" + utilisateur + ", " + ami + ")").supprimerAmi(utilisateur, ami);
    }

    @Override
    public List<String> mesAmis(String utilisateur) {
        return glue("mesAmis(" + utilisateur + ")").mesAmis(utilisateur);
    }
}
