package mininet.asa;

import java.util.function.Consumer;

/**
 * Connecteur d'appel synchrone, avec deux rôles :
 *  - caller : branché sur le port requis du composant qui appelle ;
 *  - called : branché sur le port fourni du composant appelé.
 * S est l'interface du service transporté par le connecteur.
 * L'appelant attend la réponse avant de continuer.
 */
public abstract class ConnecteurSynchrone<S> extends Connecteur {

    private String nomCaller = "?";
    private String nomCalled = "?";
    private S called;

    protected ConnecteurSynchrone(String nom, String service) {
        super(nom, service);
    }

    /** Attachement : port requis d'un composant → rôle caller. */
    @SuppressWarnings("unchecked")
    public void attacherCaller(Composant composant, Consumer<S> portRequis) {
        this.nomCaller = composant.getNom();
        portRequis.accept((S) this);
    }

    /** Attachement : port fourni d'un composant → rôle called. */
    public void attacherCalled(S portFourni) {
        this.called = portFourni;
        this.nomCalled = ((Composant) portFourni).getNom();
    }

    /** Glu : trace l'appel puis le transmet au composant branché sur le rôle called. */
    protected S glue(String operation) {
        if (called == null) {
            throw new IllegalStateException(getNom() + " : le rôle called n'est pas attaché");
        }
        trace(nomCaller + " -> " + nomCalled + " : " + operation);
        return called;
    }
}
