package mininet.connecteurs;

import mininet.asa.Composant;
import mininet.asa.Connecteur;
import mininet.evenements.Evenement;
import mininet.evenements.EventsIn;
import mininet.evenements.EventsOut;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * Connecteur C6 : bus d'événements, publish/subscribe asynchrone.
 * Rôles : publisherPost, publisherFriend, publisherMessage (émetteurs) et subscriber (abonné).
 * Le bus transmet chaque événement aux abonnés dans un autre fil d'exécution :
 * l'émetteur n'attend pas. Le bus ne stocke rien.
 */
public class BusEvenements extends Connecteur {

    private final List<EventsIn> subscribers = new CopyOnWriteArrayList<>();
    private final ExecutorService distribution = Executors.newSingleThreadExecutor();

    public BusEvenements(String nom) {
        super(nom, "publish/subscribe asynchrone");
    }

    /** Attachement : port eventsOut d'un composant → rôle publisher du bus. */
    public void attacherPublisher(String role, Composant composant, Consumer<EventsOut> portEventsOut) {
        EventsOut publisher = evenement -> {
            trace(role + " (" + composant.getNom() + ") publie " + evenement);
            distribution.submit(() -> distribuer(evenement));
        };
        portEventsOut.accept(publisher);
    }

    /** Attachement : port eventsIn d'un composant → rôle subscriber du bus. */
    public void attacherSubscriber(EventsIn portEventsIn) {
        subscribers.add(portEventsIn);
    }

    private void distribuer(Evenement evenement) {
        for (EventsIn subscriber : subscribers) {
            trace("subscriber (" + ((Composant) subscriber).getNom() + ") reçoit " + evenement.type());
            try {
                subscriber.recevoir(evenement);
            } catch (RuntimeException e) {
                System.err.println("[" + getNom() + "] erreur chez l'abonné : " + e.getMessage());
            }
        }
    }

    public void arreter() {
        distribution.shutdown();
    }
}
