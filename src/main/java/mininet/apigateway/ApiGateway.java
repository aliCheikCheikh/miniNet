package mininet.apigateway;

import mininet.asa.Composant;
import mininet.authmanager.ServiceAuth;
import mininet.authmanager.ServiceEstConnecte;
import mininet.friendmanager.ServiceAmis;
import mininet.messagemanager.ServiceMessages;
import mininet.notificationservice.ServiceNotifications;
import mininet.postmanager.ServicePosts;
import mininet.usermanager.ServiceInscription;

import java.util.Map;

/**
 * Composant ApiGateway : point d'entrée du serveur (port fournit_api).
 * Pour chaque requête : il vérifie que l'utilisateur est connecté (C4),
 * sauf pour l'inscription et la connexion, puis il appelle le bon composant (C9 à C14).
 * Il ne contient aucune règle métier.
 */
public class ApiGateway extends Composant implements ServiceApi {

    private ServiceEstConnecte requiertEstConnecte;
    private ServiceAuth requiertAuth;
    private ServiceInscription requiertInscription;
    private ServicePosts requiertPosts;
    private ServiceAmis requiertAmis;
    private ServiceMessages requiertMessages;
    private ServiceNotifications requiertNotifications;

    public ApiGateway() {
        super("ApiGateway");
    }

    public void setRequiertEstConnecte(ServiceEstConnecte estConnecte) {
        this.requiertEstConnecte = estConnecte;
    }

    public void setRequiertAuth(ServiceAuth auth) {
        this.requiertAuth = auth;
    }

    public void setRequiertInscription(ServiceInscription inscription) {
        this.requiertInscription = inscription;
    }

    public void setRequiertPosts(ServicePosts posts) {
        this.requiertPosts = posts;
    }

    public void setRequiertAmis(ServiceAmis amis) {
        this.requiertAmis = amis;
    }

    public void setRequiertMessages(ServiceMessages messages) {
        this.requiertMessages = messages;
    }

    public void setRequiertNotifications(ServiceNotifications notifications) {
        this.requiertNotifications = notifications;
    }

    @Override
    public Reponse traiter(Requete r) {
        String route = r.methode() + " " + r.chemin();
        try {
            // Requêtes possibles sans être connecté
            switch (route) {
                case "POST /api/inscription" -> {
                    requiertInscription.inscrire(r.parametre("nom"), r.parametre("motDePasse"));
                    return Reponse.ok(Map.of("ok", true));
                }
                case "POST /api/connexion" -> {
                    String jeton = requiertAuth.connexion(r.parametre("nom"), r.parametre("motDePasse"));
                    return Reponse.ok(Map.of("jeton", jeton, "nom", r.parametre("nom")));
                }
                default -> {
                }
            }

            // Toutes les autres requêtes : vérification de la connexion (C4)
            String moi = requiertEstConnecte.utilisateurConnecte(r.jeton());
            if (moi == null) {
                return Reponse.erreur(401, "Vous n'êtes pas connecté");
            }

            return switch (route) {
                case "GET /api/moi" -> Reponse.ok(Map.of("nom", moi));
                case "POST /api/deconnexion" -> {
                    requiertAuth.deconnexion(r.jeton());
                    yield Reponse.ok(Map.of("ok", true));
                }
                case "GET /api/fil" -> Reponse.ok(requiertPosts.fil(moi));
                case "POST /api/posts" -> {
                    requiertPosts.publier(moi, r.parametre("texte"));
                    yield Reponse.ok(Map.of("ok", true));
                }
                case "GET /api/amis" -> Reponse.ok(requiertAmis.mesAmis(moi));
                case "POST /api/amis" -> {
                    requiertAmis.demanderAmi(moi, r.parametre("ami"));
                    yield Reponse.ok(Map.of("ok", true));
                }
                case "GET /api/amis/demandes" -> Reponse.ok(requiertAmis.demandesAmis(moi));
                case "POST /api/amis/accepter" -> {
                    requiertAmis.accepterAmi(moi, r.parametre("de"));
                    yield Reponse.ok(Map.of("ok", true));
                }
                case "POST /api/amis/refuser" -> {
                    requiertAmis.refuserAmi(moi, r.parametre("de"));
                    yield Reponse.ok(Map.of("ok", true));
                }
                case "DELETE /api/amis" -> {
                    requiertAmis.supprimerAmi(moi, r.parametre("ami"));
                    yield Reponse.ok(Map.of("ok", true));
                }
                case "POST /api/messages" -> {
                    String statut = requiertMessages.envoyer(moi, r.parametre("a"), r.parametre("texte"));
                    yield Reponse.ok(Map.of("statut", statut));
                }
                case "GET /api/messages" -> Reponse.ok(requiertMessages.conversation(moi, r.parametre("avec")));
                case "GET /api/messages/nonlus" -> Reponse.ok(requiertMessages.nonLus(moi));
                case "GET /api/demandes" -> Reponse.ok(requiertMessages.demandesRecues(moi));
                case "POST /api/demandes/accepter" -> {
                    requiertMessages.accepterDemande(moi, r.parametre("de"));
                    yield Reponse.ok(Map.of("ok", true));
                }
                case "GET /api/notifications" -> Reponse.ok(requiertNotifications.notifications(moi));
                default -> Reponse.erreur(404, "Requête inconnue : " + route);
            };
        } catch (IllegalArgumentException e) {
            return Reponse.erreur(400, e.getMessage());
        } catch (RuntimeException e) {
            System.err.println("Erreur interne : " + e);
            return Reponse.erreur(500, "Erreur interne du serveur");
        }
    }
}
