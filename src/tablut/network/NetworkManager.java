package tablut.network;

import java.io.*;
import java.net.*;
import java.util.*;
import javax.swing.*;

import tablut.model.Joueur;
import tablut.model.ModeleTablut;
import tablut.view.GameBoardView;

public class NetworkManager {
    private Socket socket;
    private ServerSocket serverSocket; // Ajout pour gérer la fermeture
    private BufferedReader in;
    private PrintWriter out;
    private Joueur localPlayer;
    private ModeleTablut modele;
    private GameBoardView vue;
    private String centralServerIP = "localhost";
    private int centralServerPort = 5000;

    public NetworkManager(ModeleTablut modele, GameBoardView vue) {
        this.modele = modele;
        this.vue = vue;
    }

    public void hostGame(String nomPartie, int port) throws IOException {
        serverSocket = new ServerSocket(port);
        System.out.println("Serveur local démarré sur le port " + port);

        String localIP = InetAddress.getLocalHost().getHostAddress();
        registerHostWithCentralServer(nomPartie, localIP, port);

        socket = serverSocket.accept();
        setupStreams();
        localPlayer = Joueur.BLANC;
        modele.setJoueurActif(Joueur.BLANC);
        startReceiverThread();
    }

    public void joinGame(String nomPartie) throws IOException {
        String hostInfo = getHostInfoFromCentralServer(nomPartie);
        if (hostInfo != null && !hostInfo.equals("ERROR")) {
            String[] parts = hostInfo.split(":");
            String hostIP = parts[0];
            int hostPort = Integer.parseInt(parts[1]);
            socket = new Socket(hostIP, hostPort);
            setupStreams();
            localPlayer = Joueur.NOIR;
            modele.setJoueurActif(Joueur.BLANC);
            startReceiverThread();
        } else {
            throw new IOException("Partie invalide ou déjà pleine");
        }
    }

    private void registerHostWithCentralServer(String nomPartie, String ip, int port) throws IOException {
        try (Socket socket = new Socket(centralServerIP, centralServerPort);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            String message = "HOST " + nomPartie + " " + ip + " " + port;
            System.out.println("Envoi au serveur central : " + message);
            out.println(message);
            String response = in.readLine();
            System.out.println("Réponse du serveur central : " + response);
            if (!"OK".equals(response)) {
                throw new IOException("Erreur lors de l'enregistrement de l'hôte : " + response);
            }
        }
    }

    public List<String> getPartiesListFromCentralServer() throws IOException {
        try (Socket socket = new Socket(centralServerIP, centralServerPort);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            out.println("LIST");
            String response = in.readLine();
            if (response != null && !response.isEmpty()) {
                return Arrays.asList(response.split(","));
            } else {
                return Collections.emptyList();
            }
        }
    }

    private String getHostInfoFromCentralServer(String nomPartie) throws IOException {
        try (Socket socket = new Socket(centralServerIP, centralServerPort);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            out.println("JOIN " + nomPartie);
            String response = in.readLine();
            return response;
        }
    }

    private void setupStreams() throws IOException {
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(socket.getOutputStream(), true);
    }

    private void startReceiverThread() {
        new Thread(() -> {
            try {
                while (true) {
                    String message = in.readLine();
                    if (message == null) {
                        SwingUtilities.invokeLater(() -> System.out.println("Déconnecté"));
                        break;
                    }
                    processMessage(message);
                }
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> System.out.println("Erreur réseau : " + e.getMessage()));
            }
        }).start();
    }

    private void processMessage(String message) {
        if (message.startsWith("MOVE")) {
            String[] parts = message.split(" ");
            int fromLigne = Integer.parseInt(parts[1]);
            int fromColonne = Integer.parseInt(parts[2]);
            int toLigne = Integer.parseInt(parts[3]);
            int toColonne = Integer.parseInt(parts[4]);
            SwingUtilities.invokeLater(() -> {
                modele.deplacerPiece(fromLigne, fromColonne, toLigne, toColonne);
                if (vue != null) {
                    vue.update();
                }
            });
        }
    }

    public void sendMove(int fromLigne, int fromColonne, int toLigne, int toColonne) {
        String message = "MOVE " + fromLigne + " " + fromColonne + " " + toLigne + " " + toColonne;
        out.println(message);
    }

    public Joueur getLocalPlayer() {
        return localPlayer;
    }

    // Méthode pour fermer proprement la connexion
    public void close() throws IOException {
        if (socket != null) {
            socket.close();
        }
        if (serverSocket != null) {
            serverSocket.close();
        }
    }
}
