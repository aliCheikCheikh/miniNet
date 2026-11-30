package mininet.postmanager;

import java.util.List;

/** Port fournit_posts : publier un post et consulter son fil. */
public interface ServicePosts {

    void publier(String auteur, String texte);

    /** Le fil : les posts de l'utilisateur et de ses amis, du plus récent au plus ancien. */
    List<Post> fil(String utilisateur);
}
