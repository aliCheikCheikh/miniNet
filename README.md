# MiniNet

Prototype du projet ASA (Architecture et styles architecturaux), Master ALMA 2026/2027.
MiniNet est un petit réseau social construit en composants et connecteurs.

Équipe : Ali Cheikh, Alexis Nteneau Simo et Rahaf Abdulla (démo).
Le code suit la description ACME de l'architecture (`docs/MiniNet.acme`).

## Lancer le projet

Prérequis : Java 21 et Maven.

```sh
./lancer.sh          # macOS / Linux
lancer.bat           # Windows
```

Puis ouvrir http://localhost:8080 dans le navigateur. La base SQLite est créée dans `mininet.db`.
Pour la démo, ouvrir deux navigateurs (ou une fenêtre privée) et se connecter avec deux comptes.

Pendant l'exécution, la console affiche chaque passage dans un connecteur, par exemple :

```
[C13] ApiGateway -> MessageManager : envoyer(sara -> ali)
[C3] MessageManager -> UserManager : existe(ali)
[C20] MessageManager -> FriendManager : sontAmis(sara, ali)
[C6] publisherMessage (MessageManager) publie Evenement[type=MessageRequestSent, ...]
```

## Organisation du code

| Paquetage | Contenu |
| --- | --- |
| `mininet.asa` | Classes de base : `Composant`, `Connecteur`, `ConnecteurSynchrone` (rôles caller / called, glu) |
| `mininet` | `MiniNet` (configuration de haut niveau), `MiniNetServer` (composite, binding), `ServerDetail` (configuration interne : attachements) |
| `mininet.webclient` | Composant WebClient (la page `src/main/resources/web/index.html`) |
| `mininet.apigateway` | Composant ApiGateway |
| `mininet.authmanager`, `usermanager`, `postmanager`, `friendmanager`, `messagemanager`, `notificationservice`, `storage` | Un paquetage par composant : la classe du composant et les interfaces de ses services fournis |
| `mininet.connecteurs` | Les types de connecteurs (C1 à C21) |
| `mininet.evenements` | L'événement et les ports `EventsOut` / `EventsIn` |

## De l'architecture au code

| Dans l'ACME | Dans le code |
| --- | --- |
| `Component PostManager` | classe `postmanager.PostManager` (hérite de `Composant`) |
| `Port fournit_posts` | interface `ServicePosts`, implémentée par le composant |
| `Port requiert_listeAmis` | attribut `requiertListeAmis` de type `ServiceListeAmis` |
| `Connector C1` | objet `c1` de type `ConnecteurListeAmis` dans `ServerDetail` |
| `Roles { caller, called }` | méthodes `attacherCaller` / `attacherCalled` de `ConnecteurSynchrone` |
| `Attachments` | les appels `attacherCaller` / `attacherCalled` dans `ServerDetail`, dans le même ordre que l'ACME |
| `Connector C6` (bus) | `BusEvenements` : rôles publisher et subscriber, distribution asynchrone |
| `Representation` + `Bindings` | `MiniNetServer` contient `ServerDetail` ; `receiveRequest` est lié à `ApiGateway` |
| `Connector C8` (REST) | `ConnecteurRest` : serveur HTTP, requêtes vers `/api/...`, réponses JSON |

Un même type de connecteur peut avoir plusieurs instances : `ConnecteurListeAmis` sert pour C1 et C7,
`ConnecteurExiste` pour C2 et C3, `ConnecteurAmis` pour C12 et C21, `ConnecteurStockage` pour C15 à C19.

## Requêtes REST (connecteur C8)

| Requête | Rôle |
| --- | --- |
| `POST /api/inscription` (nom, motDePasse) | créer un compte |
| `POST /api/connexion` (nom, motDePasse) | se connecter, renvoie un jeton |
| `POST /api/deconnexion` | se déconnecter |
| `GET /api/fil` | posts de l'utilisateur et de ses amis |
| `POST /api/posts` (texte) | publier (texte, lien ou adresse d'une image, affichés par la page) |
| `GET /api/amis`, `DELETE /api/amis` (ami) | voir ses amis, supprimer un ami |
| `POST /api/amis` (ami) | envoyer une demande d'ami |
| `GET /api/amis/demandes`, `POST /api/amis/accepter` (de), `POST /api/amis/refuser` (de) | demandes d'ami reçues, les accepter ou les refuser |
| `POST /api/messages` (a, texte) | envoyer un message (ou une demande si non amis) |
| `GET /api/messages` (avec) | conversation |
| `GET /api/demandes`, `POST /api/demandes/accepter` (de) | demandes de message |
| `GET /api/notifications` | notifications |

Toutes les requêtes sauf inscription et connexion envoient le jeton dans l'en-tête `X-Jeton`.
L'ApiGateway le vérifie auprès d'AuthManager (C4) avant de transmettre la requête.
