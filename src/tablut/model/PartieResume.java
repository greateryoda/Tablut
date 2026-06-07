package tablut.model;

public class PartieResume {
    private int idPartie;
    private String idJoueurBlanc;
    private String idJoueurNoir;
    private String heurePartie;
    private boolean jeuTermine;
    private String gagnant;
    private String cheminFichier; 

    public PartieResume(int idPartie, String idJoueurBlanc, String idJoueurNoir, String heurePartie, boolean jeuTermine, String gagnant, String cheminFichier) {
        this.idPartie = idPartie;
        this.idJoueurBlanc = idJoueurBlanc;
        this.idJoueurNoir = idJoueurNoir;
        this.heurePartie = heurePartie;
        this.jeuTermine = jeuTermine;
        this.gagnant = gagnant;
        this.cheminFichier = cheminFichier;
    }

    public int getIdPartie() { return idPartie; }
    public String getIdJoueurBlanc() { return idJoueurBlanc; }
    public String getIdJoueurNoir() { return idJoueurNoir; }
    public String getHeurePartie() { return heurePartie; }
    public boolean isJeuTermine() { return jeuTermine; }
    public String getGagnant() { return gagnant; }
    public String getCheminFichier() { return cheminFichier; }

    @Override
    public String toString() {
        String etat = jeuTermine ? (gagnant != null ? "Terminée (Gagnant: " + gagnant + ")" : "Terminée") : "En cours";
        return "Partie " + idPartie + " - Blanc: " + idJoueurBlanc + ", Noir: " + idJoueurNoir + " - " + heurePartie + " - " + etat;
    }
}