package mininet.evenements;

/**
 * Événement publié sur le bus C6.
 * type : PostPublished, FriendRequestSent, FriendAdded, MessageSent ou MessageRequestSent.
 * destinataire : la personne concernée, ou null pour PostPublished
 * (dans ce cas ce sont les amis de l'auteur qui sont concernés).
 */
public record Evenement(String type, String auteur, String destinataire) {

    public static final String POST_PUBLISHED = "PostPublished";
    public static final String FRIEND_REQUEST_SENT = "FriendRequestSent";
    public static final String FRIEND_ADDED = "FriendAdded";
    public static final String MESSAGE_SENT = "MessageSent";
    public static final String MESSAGE_REQUEST_SENT = "MessageRequestSent";
}
