package mininet.connecteurs;

import mininet.asa.ConnecteurSynchrone;
import mininet.storage.ServiceStockage;

import java.util.List;
import java.util.Map;

/** Type de connecteur des C15 à C19 : un composant métier accède à sa table via Storage (synchrone SQL). */
public class ConnecteurStockage extends ConnecteurSynchrone<ServiceStockage> implements ServiceStockage {

    public ConnecteurStockage(String nom, String table) {
        super(nom, "table " + table);
    }

    @Override
    public void executer(String sql, Object... parametres) {
        glue(sql).executer(sql, parametres);
    }

    @Override
    public List<Map<String, Object>> lire(String sql, Object... parametres) {
        return glue(sql).lire(sql, parametres);
    }
}
