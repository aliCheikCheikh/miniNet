package mininet.webclient;

import mininet.asa.Composant;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

/**
 * Composant WebClient : la page web affichée dans le navigateur (src/main/resources/web/index.html).
 * Son port requiert_api est attaché au rôle caller du connecteur C8 :
 * c'est le JavaScript de la page qui envoie les requêtes HTTP au serveur.
 */
public class WebClient extends Composant {

    public WebClient() {
        super("WebClient");
    }

    /** Contenu de la page HTML envoyée au navigateur. */
    public byte[] page() {
        try (InputStream in = WebClient.class.getResourceAsStream("/web/index.html")) {
            if (in == null) {
                throw new IllegalStateException("index.html introuvable");
            }
            return in.readAllBytes();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
