package mininet.authmanager;

import mininet.asa.Composant;
import mininet.usermanager.ServiceVerifIdentifiants;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Composant AuthManager : les sessions (qui est connecté).
 * Il n'a pas de table : pour vérifier un mot de passe, il demande à UserManager (C5).
 */
public class AuthManager extends Composant implements ServiceAuth, ServiceEstConnecte {

    private ServiceVerifIdentifiants requiertVerifIdentifiants;

    /** jeton de session → nom de l'utilisateur */
    private final Map<String, String> sessions = new ConcurrentHashMap<>();

    public AuthManager() {
        super("AuthManager");
    }

    public void setRequiertVerifIdentifiants(ServiceVerifIdentifiants verif) {
        this.requiertVerifIdentifiants = verif;
    }

    @Override
    public String connexion(String nom, String motDePasse) {
        if (!requiertVerifIdentifiants.verifierIdentifiants(nom, motDePasse)) {
            throw new IllegalArgumentException("Nom ou mot de passe incorrect");
        }
        String jeton = UUID.randomUUID().toString();
        sessions.put(jeton, nom);
        return jeton;
    }

    @Override
    public void deconnexion(String jeton) {
        if (jeton != null) {
            sessions.remove(jeton);
        }
    }

    @Override
    public String utilisateurConnecte(String jeton) {
        return jeton == null ? null : sessions.get(jeton);
    }
}
