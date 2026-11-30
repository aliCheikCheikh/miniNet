package mininet.notificationservice;

import java.util.List;

/** Port fournit_notifications : lire ses notifications. */
public interface ServiceNotifications {

    List<Notification> notifications(String utilisateur);
}
