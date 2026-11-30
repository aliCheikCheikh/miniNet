package mininet.usermanager;

/** Port fournit_verifIdentifiants : vérifier un nom et un mot de passe. */
public interface ServiceVerifIdentifiants {

    boolean verifierIdentifiants(String nom, String motDePasse);
}
