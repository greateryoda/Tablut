package tablut.network;

public class Partie {
    String nom;
    String hostInfo; // "IP:port"
    int etat; // 0 = en attente, 1 = pleine

    Partie(String nom, String hostInfo) {
        this.nom = nom;
        this.hostInfo = hostInfo;
        this.etat = 0; // Par défaut, la partie est en attente
    }
}
