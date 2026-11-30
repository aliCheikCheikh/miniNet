package mininet.friendmanager;

import java.util.List;

/**
 * Port fournit_amis : demandes d'ami (envoyer, accepter, refuser), supprimer un ami, voir ses amis.
 * ajouterAmi crée directement l'amitié : il sert à l'acceptation d'une demande d'ami
 * et à C21 (demande de message acceptée). L'ApiGateway ne l'expose pas.
 */
public interface ServiceAmis {

    void demanderAmi(String de, String a);

    List<String> demandesAmis(String utilisateur);

    void accepterAmi(String utilisateur, String de);

    void refuserAmi(String utilisateur, String de);

    void ajouterAmi(String utilisateur, String ami);

    void supprimerAmi(String utilisateur, String ami);

    List<String> mesAmis(String utilisateur);
}
