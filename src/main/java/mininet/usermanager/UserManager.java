package mininet.usermanager;

import mininet.asa.Composant;
import mininet.storage.ServiceStockage;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Composant UserManager : les comptes utilisateurs (table users).
 * Il sait qui existe. Il ne sait pas qui est connecté (c'est AuthManager).
 */
public class UserManager extends Composant
        implements ServiceInscription, ServiceExiste, ServiceVerifIdentifiants {

    private ServiceStockage requiertStockage;

    public UserManager() {
        super("UserManager");
    }

    public void setRequiertStockage(ServiceStockage stockage) {
        this.requiertStockage = stockage;
    }

    @Override
    public void demarrer() {
        requiertStockage.executer(
                "CREATE TABLE IF NOT EXISTS users (nom TEXT PRIMARY KEY, mot_de_passe TEXT NOT NULL)");
    }

    @Override
    public void inscrire(String nom, String motDePasse) {
        if (nom == null || !nom.matches("[A-Za-z0-9_]{2,20}")) {
            throw new IllegalArgumentException("Nom invalide (2 à 20 lettres, chiffres ou _)");
        }
        if (motDePasse == null || motDePasse.length() < 4) {
            throw new IllegalArgumentException("Mot de passe trop court (4 caractères minimum)");
        }
        if (existe(nom)) {
            throw new IllegalArgumentException("Ce nom est déjà pris");
        }
        requiertStockage.executer("INSERT INTO users (nom, mot_de_passe) VALUES (?, ?)",
                nom, hacher(motDePasse));
    }

    @Override
    public boolean existe(String nom) {
        return !requiertStockage.lire("SELECT nom FROM users WHERE nom = ?", nom).isEmpty();
    }

    @Override
    public boolean verifierIdentifiants(String nom, String motDePasse) {
        if (nom == null || motDePasse == null) {
            return false;
        }
        return !requiertStockage.lire("SELECT nom FROM users WHERE nom = ? AND mot_de_passe = ?",
                nom, hacher(motDePasse)).isEmpty();
    }

    /** Le mot de passe n'est jamais stocké en clair. */
    private static String hacher(String motDePasse) {
        try {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(sha.digest(motDePasse.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
