package mininet.friendmanager;

/** Port fournit_sontAmis : savoir si deux utilisateurs sont amis. */
public interface ServiceSontAmis {

    boolean sontAmis(String a, String b);
}
