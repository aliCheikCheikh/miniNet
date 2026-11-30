package mininet;

import mininet.apigateway.Reponse;
import mininet.apigateway.Requete;
import mininet.apigateway.ServiceApi;
import mininet.asa.Composant;

/**
 * Composant composite MiniNetServer.
 * Vu de l'extérieur, il n'a qu'un port : receiveRequest.
 * Sa représentation interne est la configuration ServerDetail.
 * Binding : receiveRequest → ApiGateway.fournit_api
 */
public class MiniNetServer extends Composant implements ServiceApi {

    private final ServerDetail representation;
    private final ServiceApi binding;

    public MiniNetServer(String fichierBase) {
        super("MiniNetServer");
        this.representation = new ServerDetail(fichierBase);
        this.binding = representation.getApiGateway();
    }

    /** Port receiveRequest : la requête est transmise telle quelle au port interne lié. */
    @Override
    public Reponse traiter(Requete requete) {
        return binding.traiter(requete);
    }

    public void arreter() {
        representation.arreter();
    }
}
