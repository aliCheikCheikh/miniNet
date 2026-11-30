package mininet.friendmanager;

import mininet.asa.Composant;
import mininet.evenements.Evenement;
import mininet.evenements.EventsOut;
import mininet.storage.ServiceStockage;
import mininet.usermanager.ServiceExiste;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Composant FriendManager : les amitiés (table friendships).
 * Une amitié est réciproque : elle est stockée une seule fois, avec (a, b) dans l'ordre alphabétique.
 */
public class FriendManager extends Composant implements ServiceAmis, ServiceListeAmis, ServiceSontAmis {

    private ServiceExiste requiertExiste;
    private ServiceStockage requiertStockage;
    private EventsOut eventsOut;

    public FriendManager() {
        super("FriendManager");
    }

    public void setRequiertExiste(ServiceExiste existe) {
        this.requiertExiste = existe;
    }

    public void setRequiertStockage(ServiceStockage stockage) {
        this.requiertStockage = stockage;
    }

    public void setEventsOut(EventsOut eventsOut) {
        this.eventsOut = eventsOut;
    }

    @Override
    public void demarrer() {
        requiertStockage.executer(
                "CREATE TABLE IF NOT EXISTS friendships (a TEXT NOT NULL, b TEXT NOT NULL, PRIMARY KEY (a, b))");
    }

    @Override
    public void ajouterAmi(String utilisateur, String ami) {
        if (utilisateur.equals(ami)) {
            throw new IllegalArgumentException("On ne peut pas s'ajouter soi-même");
        }
        if (!requiertExiste.existe(ami)) {
            throw new IllegalArgumentException("L'utilisateur " + ami + " n'existe pas");
        }
        if (sontAmis(utilisateur, ami)) {
            throw new IllegalArgumentException("Vous êtes déjà amis avec " + ami);
        }
        requiertStockage.executer("INSERT INTO friendships (a, b) VALUES (?, ?)",
                premier(utilisateur, ami), second(utilisateur, ami));
        eventsOut.publier(new Evenement(Evenement.FRIEND_ADDED, utilisateur, ami));
    }

    @Override
    public void supprimerAmi(String utilisateur, String ami) {
        requiertStockage.executer("DELETE FROM friendships WHERE a = ? AND b = ?",
                premier(utilisateur, ami), second(utilisateur, ami));
    }

    @Override
    public List<String> mesAmis(String utilisateur) {
        return listeAmis(utilisateur);
    }

    @Override
    public List<String> listeAmis(String utilisateur) {
        List<String> amis = new ArrayList<>();
        for (Map<String, Object> ligne : requiertStockage.lire(
                "SELECT b AS ami FROM friendships WHERE a = ? UNION SELECT a AS ami FROM friendships WHERE b = ? ORDER BY ami",
                utilisateur, utilisateur)) {
            amis.add((String) ligne.get("ami"));
        }
        return amis;
    }

    @Override
    public boolean sontAmis(String x, String y) {
        return !requiertStockage.lire("SELECT a FROM friendships WHERE a = ? AND b = ?",
                premier(x, y), second(x, y)).isEmpty();
    }

    private static String premier(String x, String y) {
        return x.compareTo(y) < 0 ? x : y;
    }

    private static String second(String x, String y) {
        return x.compareTo(y) < 0 ? y : x;
    }
}
