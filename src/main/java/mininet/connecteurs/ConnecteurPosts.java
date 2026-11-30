package mininet.connecteurs;

import mininet.asa.ConnecteurSynchrone;
import mininet.postmanager.Post;
import mininet.postmanager.ServicePosts;

import java.util.List;

/** Type de connecteur de C11 : publications (synchrone). */
public class ConnecteurPosts extends ConnecteurSynchrone<ServicePosts> implements ServicePosts {

    public ConnecteurPosts(String nom) {
        super(nom, "publications");
    }

    @Override
    public void publier(String auteur, String texte) {
        glue("publier(" + auteur + ")").publier(auteur, texte);
    }

    @Override
    public List<Post> fil(String utilisateur) {
        return glue("fil(" + utilisateur + ")").fil(utilisateur);
    }
}
