package mininet.connecteurs;

import mininet.asa.ConnecteurSynchrone;
import mininet.notificationservice.Notification;
import mininet.notificationservice.ServiceNotifications;

import java.util.List;

/** Type de connecteur de C14 : notifications (synchrone). */
public class ConnecteurNotifications extends ConnecteurSynchrone<ServiceNotifications>
        implements ServiceNotifications {

    public ConnecteurNotifications(String nom) {
        super(nom, "notifications");
    }

    @Override
    public List<Notification> notifications(String utilisateur) {
        return glue("notifications(" + utilisateur + ")").notifications(utilisateur);
    }
}
