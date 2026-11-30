package mininet.messagemanager;

/** statut : normal, demande (envoyé à un non-ami) ou acceptee (demande acceptée). */
public record Message(long id, String de, String a, String texte, String statut, String date) {
}
