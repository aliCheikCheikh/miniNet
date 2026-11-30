package mininet.evenements;

/** Port eventsIn : le composant reçoit les événements auxquels il est abonné. */
public interface EventsIn {

    void recevoir(Evenement evenement);
}
