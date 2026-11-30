package mininet.storage;

import java.util.List;
import java.util.Map;

/** Port fournit_stockage : accès à la base SQLite. */
public interface ServiceStockage {

    /** Exécute une requête qui modifie la base (CREATE, INSERT, UPDATE, DELETE). */
    void executer(String sql, Object... parametres);

    /** Exécute une requête SELECT et renvoie les lignes (nom de colonne → valeur). */
    List<Map<String, Object>> lire(String sql, Object... parametres);
}
