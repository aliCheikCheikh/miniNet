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
 * Composant FriendManager : les demandes d'ami (table friend_requests) et les amitiés (table friendships).
 * Comme sur Facebook, l'un envoie une demande et l'autre l'accepte (ou la refuse).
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
        requiertStockage.executer(
                "CREATE TABLE IF NOT EXISTS friend_requests (de TEXT NOT NULL, a TEXT NOT NULL, PRIMARY KEY (de, a))");
    }

    @Override
    public void demanderAmi(String de, String a) {
        verifierAutreUtilisateur(de, a);
        if (sontAmis(de, a)) {
            throw new IllegalArgumentException("Vous êtes déjà amis avec " + a);
        }
        if (demandeExiste(a, de)) {
            // L'autre nous a déjà envoyé une demande : on l'accepte directement.
            accepterAmi(de, a);
            return;
        }
        if (demandeExiste(de, a)) {
            throw new IllegalArgumentException("Demande déjà envoyée à " + a);
        }
        requiertStockage.executer("INSERT INTO friend_requests (de, a) VALUES (?, ?)", de, a);
        eventsOut.publier(new Evenement(Evenement.FRIEND_REQUEST_SENT, de, a));
    }

    @Override
    public List<String> demandesAmis(String utilisateur) {
        List<String> auteurs = new ArrayList<>();
        for (Map<String, Object> ligne : requiertStockage.lire(
                "SELECT de FROM friend_requests WHERE a = ? ORDER BY de", utilisateur)) {
            auteurs.add((String) ligne.get("de"));
        }
        return auteurs;
    }

    @Override
    public void accepterAmi(String utilisateur, String de) {
        if (!demandeExiste(de, utilisateur)) {
            throw new IllegalArgumentException("Aucune demande d'ami de " + de);
        }
        ajouterAmi(utilisateur, de);
    }

    @Override
    public void refuserAmi(String utilisateur, String de) {
        if (!demandeExiste(de, utilisateur)) {
            throw new IllegalArgumentException("Aucune demande d'ami de " + de);
        }
        supprimerDemandes(utilisateur, de);
    }

    @Override
    public void ajouterAmi(String utilisateur, String ami) {
        verifierAutreUtilisateur(utilisateur, ami);
        if (sontAmis(utilisateur, ami)) {
            throw new IllegalArgumentException("Vous êtes déjà amis avec " + ami);
        }
        requiertStockage.executer("INSERT INTO friendships (a, b) VALUES (?, ?)",
                premier(utilisateur, ami), second(utilisateur, ami));
        // Les demandes d'ami entre eux n'ont plus de raison d'être.
        supprimerDemandes(utilisateur, ami);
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

    private void verifierAutreUtilisateur(String utilisateur, String autre) {
        if (utilisateur.equals(autre)) {
            throw new IllegalArgumentException("On ne peut pas s'ajouter soi-même");
        }
        if (!requiertExiste.existe(autre)) {
            throw new IllegalArgumentException("L'utilisateur " + autre + " n'existe pas");
        }
    }

    private boolean demandeExiste(String de, String a) {
        return !requiertStockage.lire("SELECT de FROM friend_requests WHERE de = ? AND a = ?", de, a).isEmpty();
    }

    private void supprimerDemandes(String x, String y) {
        requiertStockage.executer("DELETE FROM friend_requests WHERE (de = ? AND a = ?) OR (de = ? AND a = ?)", x, y, y, x);
    }

    private static String premier(String x, String y) {
        return x.compareTo(y) < 0 ? x : y;
    }

    private static String second(String x, String y) {
        return x.compareTo(y) < 0 ? y : x;
    }
}
