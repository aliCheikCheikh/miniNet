package mininet.usermanager;

/** Port fournit_existe : savoir si un utilisateur existe. */
public interface ServiceExiste {

    boolean existe(String nom);
}
