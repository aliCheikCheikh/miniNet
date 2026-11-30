package mininet.storage;

import mininet.asa.Composant;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Composant Storage : le seul composant qui ouvre une connexion à la base SQLite.
 * Les autres composants passent par les connecteurs C15 à C19.
 */
public class Storage extends Composant implements ServiceStockage {

    private final Connection connexion;

    public Storage(String fichierBase) {
        super("Storage");
        try {
            this.connexion = DriverManager.getConnection("jdbc:sqlite:" + fichierBase);
        } catch (SQLException e) {
            throw new IllegalStateException("Impossible d'ouvrir la base " + fichierBase, e);
        }
    }

    @Override
    public synchronized void executer(String sql, Object... parametres) {
        try (PreparedStatement requete = preparer(sql, parametres)) {
            requete.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL : " + e.getMessage(), e);
        }
    }

    @Override
    public synchronized List<Map<String, Object>> lire(String sql, Object... parametres) {
        try (PreparedStatement requete = preparer(sql, parametres);
             ResultSet resultat = requete.executeQuery()) {
            ResultSetMetaData colonnes = resultat.getMetaData();
            List<Map<String, Object>> lignes = new ArrayList<>();
            while (resultat.next()) {
                Map<String, Object> ligne = new LinkedHashMap<>();
                for (int i = 1; i <= colonnes.getColumnCount(); i++) {
                    ligne.put(colonnes.getColumnLabel(i), resultat.getObject(i));
                }
                lignes.add(ligne);
            }
            return lignes;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL : " + e.getMessage(), e);
        }
    }

    private PreparedStatement preparer(String sql, Object... parametres) throws SQLException {
        PreparedStatement requete = connexion.prepareStatement(sql);
        for (int i = 0; i < parametres.length; i++) {
            requete.setObject(i + 1, parametres[i]);
        }
        return requete;
    }
}
