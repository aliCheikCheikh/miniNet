package mininet.notificationservice;

import mininet.asa.Composant;
import mininet.evenements.Evenement;
import mininet.evenements.EventsIn;
import mininet.friendmanager.ServiceListeAmis;
import mininet.storage.ServiceStockage;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Composant NotificationService : abonné au bus C6 (port eventsIn).
 * Il transforme chaque événement en notifications et les enregistre (table notifications).
 * Aucun composant métier ne l'appelle directement.
 */
public class NotificationService extends Composant implements ServiceNotifications, EventsIn {

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private ServiceListeAmis requiertListeAmis;
    private ServiceStockage requiertStockage;

    public NotificationService() {
        super("NotificationService");
    }

    public void setRequiertListeAmis(ServiceListeAmis listeAmis) {
        this.requiertListeAmis = listeAmis;
    }

    public void setRequiertStockage(ServiceStockage stockage) {
        this.requiertStockage = stockage;
    }

    @Override
    public void demarrer() {
        requiertStockage.executer("CREATE TABLE IF NOT EXISTS notifications ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, destinataire TEXT NOT NULL, texte TEXT NOT NULL, date TEXT NOT NULL)");
    }

    @Override
    public void recevoir(Evenement e) {
        switch (e.type()) {
            // L'événement ne dit pas qui prévenir : on demande les amis de l'auteur (C7).
            case Evenement.POST_PUBLISHED -> {
                for (String ami : requiertListeAmis.listeAmis(e.auteur())) {
                    enregistrer(ami, e.auteur() + " a publié un post");
                }
            }
            // Pour les autres événements, le destinataire est écrit dans l'événement.
            case Evenement.FRIEND_REQUEST_SENT ->
                    enregistrer(e.destinataire(), e.auteur() + " vous a envoyé une demande d'ami");
            case Evenement.FRIEND_ADDED -> enregistrer(e.destinataire(), e.auteur() + " est maintenant votre ami");
            case Evenement.MESSAGE_SENT -> enregistrer(e.destinataire(), e.auteur() + " vous a envoyé un message");
            case Evenement.MESSAGE_REQUEST_SENT ->
                    enregistrer(e.destinataire(), e.auteur() + " vous a envoyé une demande de message");
            default -> {
            }
        }
    }

    @Override
    public List<Notification> notifications(String utilisateur) {
        List<Notification> resultat = new ArrayList<>();
        for (Map<String, Object> l : requiertStockage.lire(
                "SELECT * FROM notifications WHERE destinataire = ? ORDER BY id DESC LIMIT 50", utilisateur)) {
            resultat.add(new Notification(((Number) l.get("id")).longValue(), (String) l.get("destinataire"),
                    (String) l.get("texte"), (String) l.get("date")));
        }
        return resultat;
    }

    private void enregistrer(String destinataire, String texte) {
        requiertStockage.executer("INSERT INTO notifications (destinataire, texte, date) VALUES (?, ?, ?)",
                destinataire, texte, LocalDateTime.now().format(FORMAT_DATE));
    }
}
