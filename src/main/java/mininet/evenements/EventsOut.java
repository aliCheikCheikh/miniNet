package mininet.evenements;

/** Port eventsOut : le composant publie des événements. */
public interface EventsOut {

    void publier(Evenement evenement);
}
