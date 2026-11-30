package mininet.connecteurs;

import mininet.asa.ConnecteurSynchrone;
import mininet.friendmanager.ServiceSontAmis;

/** Type de connecteur de C20 : « sont-ils amis ? » (synchrone). */
public class ConnecteurSontAmis extends ConnecteurSynchrone<ServiceSontAmis> implements ServiceSontAmis {

    public ConnecteurSontAmis(String nom) {
        super(nom, "sont amis");
    }

    @Override
    public boolean sontAmis(String a, String b) {
        return glue("sontAmis(" + a + ", " + b + ")").sontAmis(a, b);
    }
}
