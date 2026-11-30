package mininet.friendmanager;

import java.util.List;

/** Port fournit_amis : ajouter, supprimer un ami, voir ses amis. */
public interface ServiceAmis {

    void ajouterAmi(String utilisateur, String ami);

    void supprimerAmi(String utilisateur, String ami);

    List<String> mesAmis(String utilisateur);
}
