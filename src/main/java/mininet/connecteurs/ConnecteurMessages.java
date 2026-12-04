package mininet.connecteurs;

import mininet.asa.ConnecteurSynchrone;
import mininet.messagemanager.Message;
import mininet.messagemanager.ServiceMessages;
import java.util.Map;

import java.util.List;

/** Type de connecteur de C13 : messages (synchrone). */
public class ConnecteurMessages extends ConnecteurSynchrone<ServiceMessages> implements ServiceMessages {

    public ConnecteurMessages(String nom) {
        super(nom, "messages");
    }

    @Override
    public String envoyer(String de, String a, String texte) {
        return glue("envoyer(" + de + " -> " + a + ")").envoyer(de, a, texte);
    }

    @Override
    public List<Message> conversation(String utilisateur, String autre) {
        return glue("conversation(" + utilisateur + ", " + autre + ")").conversation(utilisateur, autre);
    }

    @Override
    public Map<String, Integer> nonLus(String utilisateur) {
        return glue("nonLus(" + utilisateur + ")").nonLus(utilisateur);
    }

    @Override
    public List<Message> demandesRecues(String utilisateur) {
        return glue("demandesRecues(" + utilisateur + ")").demandesRecues(utilisateur);
    }

    @Override
    public void accepterDemande(String utilisateur, String de) {
        glue("accepterDemande(" + utilisateur + ", " + de + ")").accepterDemande(utilisateur, de);
    }
}
