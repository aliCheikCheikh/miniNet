package mininet.messagemanager;

import java.util.List;

/** Port fournit_messages : envoyer, lire, accepter une demande de message. */
public interface ServiceMessages {

    /** Renvoie le statut du message : « normal » entre amis, « demande » sinon. */
    String envoyer(String de, String a, String texte);

    /** Les messages échangés entre deux utilisateurs (sans les demandes non acceptées reçues). */
    List<Message> conversation(String utilisateur, String autre);

    /** Les demandes de message reçues et pas encore acceptées. */
    List<Message> demandesRecues(String utilisateur);

    /** Accepter les demandes envoyées par « de » : la conversation s'ouvre et les deux deviennent amis. */
    void accepterDemande(String utilisateur, String de);
}
