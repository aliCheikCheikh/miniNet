package mininet.messagemanager;

import mininet.asa.Composant;
import mininet.evenements.Evenement;
import mininet.evenements.EventsOut;
import mininet.friendmanager.ServiceAmis;
import mininet.friendmanager.ServiceSontAmis;
import mininet.storage.ServiceStockage;
import mininet.usermanager.ServiceExiste;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

/**
 * Composant MessageManager : les messages privés (table messages).
 * Entre amis, le message est « normal ». Vers un non-ami, c'est une « demande ».
 * Accepter une demande rend les deux utilisateurs amis (C21 vers FriendManager).
 */
public class MessageManager extends Composant implements ServiceMessages {

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private ServiceSontAmis requiertSontAmis;
    private ServiceAmis requiertAjoutAmi;
    private ServiceExiste requiertExiste;
    private ServiceStockage requiertStockage;
    private EventsOut eventsOut;

    public MessageManager() {
        super("MessageManager");
    }

    public void setRequiertSontAmis(ServiceSontAmis sontAmis) {
        this.requiertSontAmis = sontAmis;
    }

    public void setRequiertAjoutAmi(ServiceAmis ajoutAmi) {
        this.requiertAjoutAmi = ajoutAmi;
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
        requiertStockage.executer("CREATE TABLE IF NOT EXISTS messages ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, de TEXT NOT NULL, a TEXT NOT NULL, "
                + "texte TEXT NOT NULL, statut TEXT NOT NULL, date TEXT NOT NULL)");

        boolean colonneLu = requiertStockage.lire("PRAGMA table_info(messages)").stream()
                .anyMatch(colonne -> "lu".equals(colonne.get("name")));
        if (!colonneLu) {
            requiertStockage.executer("ALTER TABLE messages ADD COLUMN lu INTEGER NOT NULL DEFAULT 0");
            requiertStockage.executer("UPDATE messages SET lu = 1");
        }
    }

    @Override
    public String envoyer(String de, String a, String texte) {
        if (texte == null || texte.isBlank()) {
            throw new IllegalArgumentException("Le message est vide");
        }
        if (de.equals(a)) {
            throw new IllegalArgumentException("On ne peut pas s'écrire à soi-même");
        }
        if (!requiertExiste.existe(a)) {
            throw new IllegalArgumentException("L'utilisateur " + a + " n'existe pas");
        }
        boolean amis = requiertSontAmis.sontAmis(de, a);
        String statut = amis ? "normal" : "demande";
        requiertStockage.executer("INSERT INTO messages (de, a, texte, statut, date) VALUES (?, ?, ?, ?, ?)",
                de, a, texte.trim(), statut, LocalDateTime.now().format(FORMAT_DATE));
        String type = amis ? Evenement.MESSAGE_SENT : Evenement.MESSAGE_REQUEST_SENT;
        eventsOut.publier(new Evenement(type, de, a));
        return statut;
    }

    @Override
    public List<Message> conversation(String utilisateur, String autre) {
        requiertStockage.executer("UPDATE messages SET lu = 1 WHERE de = ? AND a = ? AND statut <> 'demande' AND lu = 0",
                autre, utilisateur);
        return lireMessages("SELECT * FROM messages WHERE (de = ? AND a = ?) "
                + "OR (de = ? AND a = ? AND statut <> 'demande') ORDER BY id", utilisateur, autre, autre, utilisateur);
    }

    @Override
    public Map<String, Integer> nonLus(String utilisateur) {
        Map<String, Integer> parAuteur = new LinkedHashMap<>();
        for (Map<String, Object> l : requiertStockage.lire("SELECT de, COUNT(*) AS n FROM messages "
                + "WHERE a = ? AND statut <> 'demande' AND lu = 0 GROUP BY de ORDER BY MAX(id) DESC", utilisateur)) {
            parAuteur.put((String) l.get("de"), ((Number) l.get("n")).intValue());
        }
        return parAuteur;
    }

    @Override
    public List<Message> demandesRecues(String utilisateur) {
        return lireMessages("SELECT * FROM messages WHERE a = ? AND statut = 'demande' ORDER BY id", utilisateur);
    }

    @Override
    public void accepterDemande(String utilisateur, String de) {
        if (lireMessages("SELECT * FROM messages WHERE de = ? AND a = ? AND statut = 'demande'", de, utilisateur).isEmpty()) {
            throw new IllegalArgumentException("Aucune demande de message de " + de);
        }
        requiertStockage.executer("UPDATE messages SET statut = 'acceptee' WHERE de = ? AND a = ? AND statut = 'demande'",
                de, utilisateur);
        if (!requiertSontAmis.sontAmis(utilisateur, de)) {
            requiertAjoutAmi.ajouterAmi(utilisateur, de);
        }
    }

    private List<Message> lireMessages(String sql, Object... parametres) {
        List<Message> messages = new ArrayList<>();
        for (Map<String, Object> l : requiertStockage.lire(sql, parametres)) {
            messages.add(new Message(((Number) l.get("id")).longValue(), (String) l.get("de"), (String) l.get("a"),
                    (String) l.get("texte"), (String) l.get("statut"), (String) l.get("date")));
        }
        return messages;
    }
}
