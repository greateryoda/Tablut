package tablut.network;

import java.io.*;
import java.net.*;
import java.util.*;

public class ClientHandler implements Runnable {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private Map<String, Partie> parties;

    public ClientHandler(Socket socket, Map<String, Partie> parties) {
        this.socket = socket;
        this.parties = parties;
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                String[] parts = inputLine.split(" ");
                if (parts[0].equals("HOST") && parts.length == 4) {
                    String nomPartie = parts[1];
                    String ip = parts[2];
                    String port = parts[3];
                    synchronized (parties) {
                        if (!parties.containsKey(nomPartie)) {
                            Partie nouvellePartie = new Partie(nomPartie, ip + ":" + port);
                            parties.put(nomPartie, nouvellePartie);
                            out.println("OK");
                            System.out.println("Partie hébergée : " + nomPartie + " -> " + ip + ":" + port);
                        } else {
                            out.println("ERROR Nom déjà pris");
                        }
                    }
                } else if (parts[0].equals("JOIN") && parts.length == 2) {
                    String nomPartie = parts[1];
                    synchronized (parties) {
                        Partie partie = parties.get(nomPartie);
                        if (partie != null && partie.etat == 0) {
                            out.println(partie.hostInfo);
                            partie.etat = 1; // Marquer la partie comme pleine
                        } else {
                            out.println("ERROR");
                        }
                    } 
                } else if (parts[0].equals("LIST")) {
                    List<String> partiesDispo = new ArrayList<>();
                    synchronized (parties) {
                        for (Partie partie : parties.values()) {
                            if (partie.etat == 0) {
                                partiesDispo.add(partie.nom);
                            }
                        }
                    }
                    out.println(String.join(",", partiesDispo));
                } else {
                    out.println("ERROR");
                }
            }
        } catch (IOException e) {
            System.out.println("Erreur avec le client : " + e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
