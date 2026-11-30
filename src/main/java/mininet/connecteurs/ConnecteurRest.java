package mininet.connecteurs;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import mininet.apigateway.Reponse;
import mininet.apigateway.Requete;
import mininet.apigateway.ServiceApi;
import mininet.asa.Composant;
import mininet.asa.Connecteur;
import mininet.webclient.WebClient;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Connecteur C8 : REST, synchrone (requête HTTP, réponse JSON).
 * Rôle caller : WebClient (la page dans le navigateur).
 * Rôle called : port receiveRequest de MiniNetServer.
 * La glu est un petit serveur HTTP : il transforme chaque requête HTTP en objet Requete,
 * la transmet au rôle called, puis renvoie la Reponse au navigateur.
 */
public class ConnecteurRest extends Connecteur {

    private WebClient caller;
    private ServiceApi called;
    private String nomCalled = "?";
    private HttpServer serveurHttp;

    public ConnecteurRest(String nom) {
        super(nom, "REST (HTTP/JSON)");
    }

    /** Attachement : WebClient.requiert_api → C8.caller */
    public void attacherCaller(WebClient webClient) {
        this.caller = webClient;
    }

    /** Attachement : MiniNetServer.receiveRequest → C8.called */
    public void attacherCalled(ServiceApi receiveRequest) {
        this.called = receiveRequest;
        this.nomCalled = ((Composant) receiveRequest).getNom();
    }

    public void demarrer(int port) throws IOException {
        serveurHttp = HttpServer.create(new InetSocketAddress(port), 0);
        serveurHttp.createContext("/", this::envoyerPage);
        serveurHttp.createContext("/api/", this::transmettre);
        serveurHttp.start();
    }

    public void arreter() {
        if (serveurHttp != null) {
            serveurHttp.stop(0);
        }
    }

    /** Le navigateur demande la page du WebClient. */
    private void envoyerPage(HttpExchange echange) throws IOException {
        if (!echange.getRequestURI().getPath().equals("/")) {
            repondre(echange, 404, "text/plain; charset=utf-8", "Page introuvable".getBytes(StandardCharsets.UTF_8));
            return;
        }
        repondre(echange, 200, "text/html; charset=utf-8", caller.page());
    }

    /** Glu : requête HTTP du WebClient → Requete → rôle called → réponse JSON. */
    private void transmettre(HttpExchange echange) throws IOException {
        Map<String, String> parametres = new HashMap<>();
        lireParametres(echange.getRequestURI().getRawQuery(), parametres);
        lireParametres(new String(echange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8), parametres);
        Requete requete = new Requete(echange.getRequestMethod(), echange.getRequestURI().getPath(),
                parametres, echange.getRequestHeaders().getFirst("X-Jeton"));

        trace(caller.getNom() + " -> " + nomCalled + " : " + requete.methode() + " " + requete.chemin());
        Reponse reponse = called.traiter(requete);

        repondre(echange, reponse.code(), "application/json; charset=utf-8",
                reponse.json().getBytes(StandardCharsets.UTF_8));
    }

    private static void lireParametres(String texte, Map<String, String> parametres) {
        if (texte == null || texte.isEmpty()) {
            return;
        }
        for (String paire : texte.split("&")) {
            int egal = paire.indexOf('=');
            if (egal > 0) {
                parametres.put(URLDecoder.decode(paire.substring(0, egal), StandardCharsets.UTF_8),
                        URLDecoder.decode(paire.substring(egal + 1), StandardCharsets.UTF_8));
            }
        }
    }

    private static void repondre(HttpExchange echange, int code, String type, byte[] corps) throws IOException {
        echange.getResponseHeaders().set("Content-Type", type);
        echange.sendResponseHeaders(code, corps.length);
        try (OutputStream out = echange.getResponseBody()) {
            out.write(corps);
        }
    }
}
