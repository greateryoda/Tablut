package tablut.model;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.json.JSONArray;
import org.json.JSONObject;

import tablut.model.IA.IA;

public class Scores {
    private String joueur;
    //private int idPartie;
    private int score;
    private String date;
    private String adversaire;
    private int coups;
    private String gagnant;

    public Scores(String joueur, /*int idPartie,*/ int score, String adversaire, int coups, String gagnant) {
        this.joueur = joueur;
        //this.idPartie = idPartie;
        this.score = score;
        this.date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
        this.adversaire = adversaire;
        this.coups = coups;
        this.gagnant = gagnant;
    }

    // Getters
    public String getJoueur() {
        return joueur;
    }
    /* 
    public int getIdPartie() {
        return idPartie;
    }
    */
    public int getScore() {
        return score;
    }

    public String getDate() {
        return date;
    }

    public String getAdversaire() {
        return adversaire;
    }

    public int getCoups() {
        return coups;
    }

    public String getGagnant() {
        return gagnant;
    }

    public JSONObject toJSON() {
        JSONObject json = new JSONObject();
        json.put("joueur", joueur);
        //json.put("idPartie", idPartie);
        json.put("score", score);
        json.put("date", date);
        json.put("adversaire", adversaire);
        json.put("coups", coups);
        json.put("gagnant", gagnant);
        return json;
    }

    public static int calculerScore(Joueur gagnant, Joueur humanSide, int nombreCoups, IA ia) {
        boolean humainGagne = (gagnant == humanSide);
        int baseVictoire = humainGagne ? 1000 : 0;
        int bonusRapidite = Math.max(0, 500 - (nombreCoups * 10));
        int bonusDifficulte = 0;
        if (ia != null && humainGagne) {
            String iaType = ia.getClass().getSimpleName();
            if (iaType.equals("IAFacile")) bonusDifficulte = 0;
            else if (iaType.equals("IAMoyen")) bonusDifficulte = 200;
            else if (iaType.equals("IADifficile")) bonusDifficulte = 500;
        }
        return baseVictoire + bonusRapidite + bonusDifficulte;
    }

    public static void sauvegarderScore(Scores score) {
        try {
            File file = new File("res/data/scores/scores.json");
            JSONArray scoresArray;

            if (file.exists()) {
                StringBuilder content = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        content.append(line);
                    }
                }
                scoresArray = new JSONArray(content.toString());
            } else {
                scoresArray = new JSONArray();
            }

            scoresArray.put(score.toJSON());

            try (FileWriter writer = new FileWriter(file)) {
                writer.write(scoresArray.toString(2));
            }
        } catch (IOException e) {
            System.err.println("Erreur lors de la sauvegarde des scores : " + e.getMessage());
        }
    }

    public static JSONArray chargerScores() {
        try {
            File file = new File("res/data/scores/scores.json");
            if (!file.exists()) {
                return new JSONArray();
            }

            StringBuilder content = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    content.append(line);
                }
            }
            return new JSONArray(content.toString());
        } catch (IOException e) {
            System.err.println("Erreur lors du chargement des scores : " + e.getMessage());
            return new JSONArray();
        }
    }
}