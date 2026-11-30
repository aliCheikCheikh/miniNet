package mininet.friendmanager;

import java.util.List;

/** Port fournit_listeAmis : la liste des amis d'un utilisateur. */
public interface ServiceListeAmis {

    List<String> listeAmis(String utilisateur);
}
