package tablut.network;

import java.io.*;
import java.net.*;
import java.util.*;

public class ServeurCentral {
    private static final int PORT = 5000;
    private static Map<String, Partie> parties = Collections.synchronizedMap(new HashMap<>());

    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(PORT);
        System.out.println("Serveur central démarré sur le port " + PORT);

        while (true) {
            Socket clientSocket = serverSocket.accept();
            new Thread(new ClientHandler(clientSocket, parties)).start();
        }
    }
}