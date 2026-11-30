package mininet;

import mininet.connecteurs.ConnecteurRest;
import mininet.webclient.WebClient;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Configuration de plus haut niveau (System MiniNet dans l'ACME) :
 * WebClient —C8 (REST)— MiniNetServer.
 * Point d'entrée du programme.
 */
public class MiniNet {

    public static void main(String[] args) throws Exception {
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;

        // Composants
        WebClient webClient = new WebClient();
        MiniNetServer miniNetServer = new MiniNetServer("mininet.db");

        // Connecteur
        ConnecteurRest c8 = new ConnecteurRest("C8");

        // Attachements
        c8.attacherCaller(webClient);
        c8.attacherCalled(miniNetServer);

        c8.demarrer(port);
        System.out.println("MiniNet démarré : ouvrez http://localhost:" + port + " dans le navigateur");

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            c8.arreter();
            miniNetServer.arreter();
        }));
    }
}
