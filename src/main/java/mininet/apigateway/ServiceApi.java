package mininet.apigateway;

/** Port fournit_api : traiter une requête du client web. */
public interface ServiceApi {

    Reponse traiter(Requete requete);
}
