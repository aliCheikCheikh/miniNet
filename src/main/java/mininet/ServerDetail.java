package mininet;

import mininet.apigateway.ApiGateway;
import mininet.authmanager.AuthManager;
import mininet.connecteurs.BusEvenements;
import mininet.connecteurs.ConnecteurAmis;
import mininet.connecteurs.ConnecteurAuth;
import mininet.connecteurs.ConnecteurEstConnecte;
import mininet.connecteurs.ConnecteurExiste;
import mininet.connecteurs.ConnecteurInscription;
import mininet.connecteurs.ConnecteurListeAmis;
import mininet.connecteurs.ConnecteurMessages;
import mininet.connecteurs.ConnecteurNotifications;
import mininet.connecteurs.ConnecteurPosts;
import mininet.connecteurs.ConnecteurSontAmis;
import mininet.connecteurs.ConnecteurStockage;
import mininet.connecteurs.ConnecteurVerifIdentifiants;
import mininet.friendmanager.FriendManager;
import mininet.messagemanager.MessageManager;
import mininet.notificationservice.NotificationService;
import mininet.postmanager.PostManager;
import mininet.storage.Storage;
import mininet.usermanager.UserManager;

import java.util.List;

/**
 * Configuration ServerDetail : l'intérieur du composant composite MiniNetServer.
 * Cette classe suit le fichier MiniNet.acme dans le même ordre :
 * composants, connecteurs, puis attachements (port d'un composant → rôle d'un connecteur).
 */
public class ServerDetail {

    // Composants
    private final ApiGateway apiGateway = new ApiGateway();
    private final AuthManager authManager = new AuthManager();
    private final UserManager userManager = new UserManager();
    private final PostManager postManager = new PostManager();
    private final FriendManager friendManager = new FriendManager();
    private final MessageManager messageManager = new MessageManager();
    private final NotificationService notificationService = new NotificationService();
    private final Storage storage;

    // Connecteurs entre composants métier
    private final ConnecteurListeAmis c1 = new ConnecteurListeAmis("C1");
    private final ConnecteurExiste c2 = new ConnecteurExiste("C2");
    private final ConnecteurExiste c3 = new ConnecteurExiste("C3");
    private final ConnecteurVerifIdentifiants c5 = new ConnecteurVerifIdentifiants("C5");
    private final BusEvenements c6 = new BusEvenements("C6");
    private final ConnecteurListeAmis c7 = new ConnecteurListeAmis("C7");
    private final ConnecteurSontAmis c20 = new ConnecteurSontAmis("C20");
    private final ConnecteurAmis c21 = new ConnecteurAmis("C21", "créer une amitié");

    // Connecteurs ApiGateway → composants métier
    private final ConnecteurEstConnecte c4 = new ConnecteurEstConnecte("C4");
    private final ConnecteurAuth c9 = new ConnecteurAuth("C9");
    private final ConnecteurInscription c10 = new ConnecteurInscription("C10");
    private final ConnecteurPosts c11 = new ConnecteurPosts("C11");
    private final ConnecteurAmis c12 = new ConnecteurAmis("C12", "amis");
    private final ConnecteurMessages c13 = new ConnecteurMessages("C13");
    private final ConnecteurNotifications c14 = new ConnecteurNotifications("C14");

    // Connecteurs composants → Storage
    private final ConnecteurStockage c15 = new ConnecteurStockage("C15", "users");
    private final ConnecteurStockage c16 = new ConnecteurStockage("C16", "posts");
    private final ConnecteurStockage c17 = new ConnecteurStockage("C17", "friendships, friend_requests");
    private final ConnecteurStockage c18 = new ConnecteurStockage("C18", "messages");
    private final ConnecteurStockage c19 = new ConnecteurStockage("C19", "notifications");

    public ServerDetail(String fichierBase) {
        storage = new Storage(fichierBase);

        // Attachements
        c1.attacherCaller(postManager, postManager::setRequiertListeAmis);
        c1.attacherCalled(friendManager);
        c2.attacherCaller(friendManager, friendManager::setRequiertExiste);
        c2.attacherCalled(userManager);
        c3.attacherCaller(messageManager, messageManager::setRequiertExiste);
        c3.attacherCalled(userManager);
        c5.attacherCaller(authManager, authManager::setRequiertVerifIdentifiants);
        c5.attacherCalled(userManager);

        c6.attacherPublisher("publisherPost", postManager, postManager::setEventsOut);
        c6.attacherPublisher("publisherFriend", friendManager, friendManager::setEventsOut);
        c6.attacherPublisher("publisherMessage", messageManager, messageManager::setEventsOut);
        c6.attacherSubscriber(notificationService);

        c7.attacherCaller(notificationService, notificationService::setRequiertListeAmis);
        c7.attacherCalled(friendManager);
        c20.attacherCaller(messageManager, messageManager::setRequiertSontAmis);
        c20.attacherCalled(friendManager);
        c21.attacherCaller(messageManager, messageManager::setRequiertAjoutAmi);
        c21.attacherCalled(friendManager);

        c4.attacherCaller(apiGateway, apiGateway::setRequiertEstConnecte);
        c4.attacherCalled(authManager);
        c9.attacherCaller(apiGateway, apiGateway::setRequiertAuth);
        c9.attacherCalled(authManager);
        c10.attacherCaller(apiGateway, apiGateway::setRequiertInscription);
        c10.attacherCalled(userManager);
        c11.attacherCaller(apiGateway, apiGateway::setRequiertPosts);
        c11.attacherCalled(postManager);
        c12.attacherCaller(apiGateway, apiGateway::setRequiertAmis);
        c12.attacherCalled(friendManager);
        c13.attacherCaller(apiGateway, apiGateway::setRequiertMessages);
        c13.attacherCalled(messageManager);
        c14.attacherCaller(apiGateway, apiGateway::setRequiertNotifications);
        c14.attacherCalled(notificationService);

        c15.attacherCaller(userManager, userManager::setRequiertStockage);
        c15.attacherCalled(storage);
        c16.attacherCaller(postManager, postManager::setRequiertStockage);
        c16.attacherCalled(storage);
        c17.attacherCaller(friendManager, friendManager::setRequiertStockage);
        c17.attacherCalled(storage);
        c18.attacherCaller(messageManager, messageManager::setRequiertStockage);
        c18.attacherCalled(storage);
        c19.attacherCaller(notificationService, notificationService::setRequiertStockage);
        c19.attacherCalled(storage);

        // Tout est branché : chaque composant peut créer sa table.
        for (var composant : List.of(storage, userManager, authManager, postManager, friendManager,
                messageManager, notificationService, apiGateway)) {
            composant.demarrer();
        }
    }

    /** Le composant interne visé par le binding receiveRequest → ApiGateway.fournit_api */
    public ApiGateway getApiGateway() {
        return apiGateway;
    }

    public void arreter() {
        c6.arreter();
    }
}
