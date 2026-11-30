package mininet.postmanager;

import mininet.asa.Composant;
import mininet.evenements.Evenement;
import mininet.evenements.EventsOut;
import mininet.friendmanager.ServiceListeAmis;
import mininet.storage.ServiceStockage;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Composant PostManager : les posts (table posts) et le fil d'actualité.
 * Pour le fil, il demande la liste des amis à FriendManager (C1).
 */
public class PostManager extends Composant implements ServicePosts {

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private ServiceListeAmis requiertListeAmis;
    private ServiceStockage requiertStockage;
    private EventsOut eventsOut;

    public PostManager() {
        super("PostManager");
    }

    public void setRequiertListeAmis(ServiceListeAmis listeAmis) {
        this.requiertListeAmis = listeAmis;
    }

    public void setRequiertStockage(ServiceStockage stockage) {
        this.requiertStockage = stockage;
    }

    public void setEventsOut(EventsOut eventsOut) {
        this.eventsOut = eventsOut;
    }

    @Override
    public void demarrer() {
        requiertStockage.executer("CREATE TABLE IF NOT EXISTS posts ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, auteur TEXT NOT NULL, texte TEXT NOT NULL, date TEXT NOT NULL)");
    }

    @Override
    public void publier(String auteur, String texte) {
        if (texte == null || texte.isBlank()) {
            throw new IllegalArgumentException("Le post est vide");
        }
        if (texte.length() > 500) {
            throw new IllegalArgumentException("Le post dépasse 500 caractères");
        }
        requiertStockage.executer("INSERT INTO posts (auteur, texte, date) VALUES (?, ?, ?)",
                auteur, texte.trim(), LocalDateTime.now().format(FORMAT_DATE));
        eventsOut.publier(new Evenement(Evenement.POST_PUBLISHED, auteur, null));
    }

    @Override
    public List<Post> fil(String utilisateur) {
        List<String> auteurs = new ArrayList<>(requiertListeAmis.listeAmis(utilisateur));
        auteurs.add(utilisateur);
        String marques = String.join(", ", Collections.nCopies(auteurs.size(), "?"));
        List<Post> posts = new ArrayList<>();
        for (Map<String, Object> ligne : requiertStockage.lire(
                "SELECT id, auteur, texte, date FROM posts WHERE auteur IN (" + marques + ") ORDER BY id DESC LIMIT 100",
                auteurs.toArray())) {
            posts.add(new Post(((Number) ligne.get("id")).longValue(), (String) ligne.get("auteur"),
                    (String) ligne.get("texte"), (String) ligne.get("date")));
        }
        return posts;
    }
}
