package tablut.model;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

import tablut.model.IA.IA;

public class GestionJeu {
    private Stack<Coup> historiqueCoups; // Historique des coups joués
    private Stack<Coup> coupsAnnules;    // Historique des coups annulés
    private ModeleTablut modele;       
    private int idPartie;

    // Constructeur
    public GestionJeu(ModeleTablut modele) {
        this.modele = modele;
        this.historiqueCoups = new Stack<>();
        this.coupsAnnules = new Stack<>();
        this.idPartie = determinerProchainIdPartie(); 
    }

    public void ajouterCoup(Coup coup) {
        historiqueCoups.push(coup);
        coupsAnnules.clear();
        verifierRepetition(); // Vérifier les répétitions après chaque coup
        modele.notifierObservateurs();
    }

    // Annuler un seul coup (sans notification)
    public boolean annulerCoupSansNotif() {
        if (historiqueCoups.isEmpty() || modele.isJeuTermine()) return false;

        Coup coup = historiqueCoups.pop();
        modele.setPiece(coup.getFromLigne(), coup.getFromColonne(), coup.getPieceDeplacee());
        modele.setPiece(coup.getToLigne(), coup.getToColonne(), Piece.VIDE);

        for (PieceCapturee pc : coup.getPiecesCapturees()) {
            modele.setPiece(pc.getLigne(), pc.getColonne(), pc.getPiece());
        }

        modele.setJoueurActif(coup.getJoueurActif());
        coupsAnnules.push(coup);
        modele.setJeuTermine(false);
        modele.setGagnant(null);
        modele.verifierVoiesLibres();
        return true;
    }

    // Annuler un seul coup (avec notification)
    public boolean annulerCoup() {
        boolean success = annulerCoupSansNotif();
        if (success) {
            modele.notifierObservateurs();
        }
        return success;
    }

    // Annuler deux coups (pour le mode contre IA)
    public boolean annulerDeuxCoups() {
        if (historiqueCoups.size() < 2 || modele.isJeuTermine()) return false;

        boolean success1 = annulerCoupSansNotif();
        if (!success1) return false;

        boolean success2 = annulerCoupSansNotif();
        if (!success2) return false;

        modele.notifierObservateurs();
        return true;
    }

    // Rejouer un seul coup (sans notification)
    public boolean rejouerCoupSansNotif() {
        if (coupsAnnules.isEmpty() || modele.isJeuTermine()) return false;

        Coup coup = coupsAnnules.pop();
        modele.setPiece(coup.getToLigne(), coup.getToColonne(), coup.getPieceDeplacee());
        modele.setPiece(coup.getFromLigne(), coup.getFromColonne(), Piece.VIDE);

        for (PieceCapturee pc : coup.getPiecesCapturees()) {
            modele.setPiece(pc.getLigne(), pc.getColonne(), Piece.VIDE);
        }

        historiqueCoups.push(coup);
        modele.setJoueurActif(modele.getJoueurActif() == Joueur.BLANC ? Joueur.NOIR : Joueur.BLANC);
        modele.verifierVictoire();
        modele.verifierVoiesLibres();
        return true;
    }

    // Rejouer un seul coup (avec notification)
    public boolean rejouerCoup() {
        boolean success = rejouerCoupSansNotif();
        if (success) {
            modele.notifierObservateurs();
        }
        return success;
    }

    // Rejouer deux coups (pour le mode contre IA)
    public boolean rejouerDeuxCoups() {
        if (coupsAnnules.size() < 2 || modele.isJeuTermine()) return false;

        boolean success1 = rejouerCoupSansNotif();
        if (!success1) return false;

        boolean success2 = rejouerCoupSansNotif();
        if (!success2) return false;

        modele.notifierObservateurs();
        return true;
    }

    // Méthodes pour vérifier si les actions sont possibles
    public boolean peutAnnuler() {
        return !historiqueCoups.isEmpty() && !modele.isJeuTermine();
    }

    public boolean peutRejouer() {
        return !coupsAnnules.isEmpty() && !modele.isJeuTermine();
    }

    public boolean peutAnnulerDeuxCoups() {
        return historiqueCoups.size() >= 2 && !modele.isJeuTermine();
    }

    public boolean peutRejouerDeuxCoups() {
        return coupsAnnules.size() >= 2 && !modele.isJeuTermine();
    }

    // Getters pour les positions du dernier coup
    public int[] getDernierCoupDepart() {
        if (historiqueCoups.isEmpty()) {
            return null;
        }
        Coup dernierCoup = historiqueCoups.peek();
        return new int[]{dernierCoup.getFromLigne(), dernierCoup.getFromColonne()};
    }

    public int[] getDernierCoupArrivee() {
        if (historiqueCoups.isEmpty()) {
            return null;
        }
        Coup dernierCoup = historiqueCoups.peek();
        return new int[]{dernierCoup.getToLigne(), dernierCoup.getToColonne()};
    }

    // Vider l'historique pour une nouvelle partie
    public void viderHistorique() {
        historiqueCoups.clear();
        coupsAnnules.clear();
    }

    // Getter pour la taille de l'historique (pour calculer le score)
    public int getTailleHistorique() {
        return historiqueCoups.size();
    }

    // Méthode pour sauvegarder la partie dans un fichier JSON
    public void sauvegarderPartie(String idJoueurBlanc, String idJoueurNoir) {
        JSONObject partie = new JSONObject();

        partie.put("idPartie", idPartie);
        partie.put("idJoueurBlanc", idJoueurBlanc);
        partie.put("idJoueurNoir", idJoueurNoir);
        // Ajouter l'heure de la partie
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String heurePartie = LocalDateTime.now().format(formatter);
        partie.put("heurePartie", heurePartie);

        partie.put("joueurActif", modele.getJoueurActif().toString());
        partie.put("jeuTermine", modele.isJeuTermine());
        partie.put("gagnant", modele.getGagnant() != null ? modele.getGagnant().toString() : null);

        // Ajouter le plateau
        JSONArray plateauArray = new JSONArray();
        for (int i = 0; i < 9; i++) {
            JSONArray ligne = new JSONArray();
            for (int j = 0; j < 9; j++) {
                ligne.put(modele.getPiece(i, j) != null ? modele.getPiece(i, j).toString() : "VIDE");
            }
            plateauArray.put(ligne);
        }
        partie.put("plateau", plateauArray);

        // Ajouter l'historique des coups
        JSONArray historiqueArray = new JSONArray();
        for (Coup coup : historiqueCoups) {
            JSONObject coupJson = new JSONObject();
            coupJson.put("fromLigne", coup.getFromLigne());
            coupJson.put("fromColonne", coup.getFromColonne());
            coupJson.put("toLigne", coup.getToLigne());
            coupJson.put("toColonne", coup.getToColonne());
            coupJson.put("pieceDeplacee", coup.getPieceDeplacee().toString());
            coupJson.put("joueurActif", coup.getJoueurActif().toString());
            JSONArray piecesCaptureesArray = new JSONArray();
            for (PieceCapturee pc : coup.getPiecesCapturees()) {
                JSONObject pcJson = new JSONObject();
                pcJson.put("ligne", pc.getLigne());
                pcJson.put("colonne", pc.getColonne());
                pcJson.put("piece", pc.getPiece().toString());
                piecesCaptureesArray.put(pcJson);
            }
            coupJson.put("piecesCapturees", piecesCaptureesArray);
            historiqueArray.put(coupJson);
        }
        partie.put("historiqueCoups", historiqueArray);

        // Ajouter les coups annulés
        JSONArray coupsAnnulesArray = new JSONArray();
        for (Coup coup : coupsAnnules) {
            JSONObject coupJson = new JSONObject();
            coupJson.put("fromLigne", coup.getFromLigne());
            coupJson.put("fromColonne", coup.getFromColonne());
            coupJson.put("toLigne", coup.getToLigne());
            coupJson.put("toColonne", coup.getToColonne());
            coupJson.put("pieceDeplacee", coup.getPieceDeplacee().toString());
            coupJson.put("joueurActif", coup.getJoueurActif().toString());
            JSONArray piecesCaptureesArray = new JSONArray();
            for (PieceCapturee pc : coup.getPiecesCapturees()) {
                JSONObject pcJson = new JSONObject();
                pcJson.put("ligne", pc.getLigne());
                pcJson.put("colonne", pc.getColonne());
                pcJson.put("piece", pc.getPiece().toString());
                piecesCaptureesArray.put(pcJson);
            }
            coupJson.put("piecesCapturees", piecesCaptureesArray);
            coupsAnnulesArray.put(coupJson);
        }
        partie.put("coupsAnnules", coupsAnnulesArray);

        // Écrire dans un fichier JSON
        try {
            File dataDir = new File("res/data");
            if (!dataDir.exists()) {
                dataDir.mkdir();
            }
            File file = new File(dataDir, "partie_" + idPartie + ".json");
            try (FileWriter writer = new FileWriter(file)) {
                writer.write(partie.toString(4));
                System.out.println("Partie sauvegardée avec succès : " + file.getAbsolutePath());
            }
        } catch (IOException e) {
            System.err.println("Erreur lors de la sauvegarde de la partie : " + e.getMessage());
        }
    }

    private int determinerProchainIdPartie() {
        File dataDir = new File("res/data");
        if (!dataDir.exists()) {
            dataDir.mkdir();
            return 1;
        }

        File[] files = dataDir.listFiles((dir, name) -> name.endsWith(".json"));
        if (files == null || files.length == 0) {
            return 1;
        }

        int maxId = 0;
        for (File file : files) {
            String fileName = file.getName();
            try {
                String idStr = fileName.split("_")[1].replace(".json", "");
                int id = Integer.parseInt(idStr);
                maxId = Math.max(maxId, id);
            } catch (Exception e) {
                // Ignore les fichiers mal formés
            }
        }
        return maxId + 1;
    }

    // Nouvelle méthode pour lister les parties sauvegardées
    public List<PartieResume> listerParties() {
        List<PartieResume> parties = new ArrayList<>();
        File dataDir = new File("res/data");
        if (!dataDir.exists()) {
            return parties; // Retourne une liste vide si le dossier n'existe pas
        }

        File[] files = dataDir.listFiles((dir, name) -> name.endsWith(".json"));
        if (files == null || files.length == 0) {
            return parties;
        }

        for (File file : files) {
            try (FileReader reader = new FileReader(file)) {
                JSONObject json = new JSONObject(new JSONTokener(reader));
                int idPartie = json.getInt("idPartie");
                String idJoueurBlanc = json.getString("idJoueurBlanc");
                String idJoueurNoir = json.getString("idJoueurNoir");
                String heurePartie = json.getString("heurePartie");
                boolean jeuTermine = json.getBoolean("jeuTermine");
                String gagnant = json.isNull("gagnant") ? null : json.getString("gagnant");

                PartieResume resume = new PartieResume(idPartie, idJoueurBlanc, idJoueurNoir, heurePartie, jeuTermine, gagnant, file.getAbsolutePath());
                parties.add(resume);
            } catch (IOException e) {
                System.err.println("Erreur lors de la lecture du fichier " + file.getName() + " : " + e.getMessage());
            }
        }
        return parties;
    }

    public void enregistrerScore(String joueur, IA ia, Joueur humanSide, String idJoueurBlanc, String idJoueurNoir) {
        if (!modele.isJeuTermine() || modele.getGagnant() == null) return;

        boolean joueurEstHumain = joueur.equals(idJoueurBlanc) || joueur.equals(idJoueurNoir);
        if (!joueurEstHumain || (ia != null && modele.getGagnant() != humanSide)) return;

        int score = Scores.calculerScore(modele.getGagnant(), humanSide, getTailleHistorique(), ia);
        String adversaire = (ia != null) ? ia.getClass().getSimpleName() : (humanSide == Joueur.BLANC ? idJoueurNoir : idJoueurBlanc);
        String nomGagnant = (modele.getGagnant() == Joueur.BLANC) ? idJoueurBlanc : idJoueurNoir;

        if (ia != null) {
            String iaType = (ia != null) ? ia.getClass().getSimpleName() : "";
            if (iaType.equals("IAFacile") || iaType.equals("IAMoyen") || iaType.equals("IADifficile")) {
                if (modele.getGagnant() != humanSide) return;
            }
        }
        Scores scoreEntry = new Scores(joueur, score, adversaire, getTailleHistorique(), nomGagnant);
        Scores.sauvegarderScore(scoreEntry);
    }

    // Nouvelle méthode pour récupérer les résumés des parties
    public List<PartieResume> getPartiesResume() {
        List<PartieResume> resumes = new ArrayList<>();
        File dataDir = new File("res/data");
        if (!dataDir.exists()) {
            System.err.println("Dossier data non trouvé");
            return resumes;
        }

        File[] files = dataDir.listFiles((dir, name) -> name.endsWith(".json"));
        if (files == null || files.length == 0) {
            System.err.println("Aucun fichier de partie trouvé");
            return resumes;
        }

        for (File file : files) {
            try {
                String content = new String(Files.readAllBytes(file.toPath()));
                JSONObject json = new JSONObject(content);

                int idPartie = json.getInt("idPartie");
                String idJoueurBlanc = json.getString("idJoueurBlanc");
                String idJoueurNoir = json.getString("idJoueurNoir");
                String heurePartie = json.getString("heurePartie");
                boolean jeuTermine = json.getBoolean("jeuTermine");
                String gagnant = json.isNull("gagnant") ? null : json.getString("gagnant");

                PartieResume resume = new PartieResume(idPartie, idJoueurBlanc, idJoueurNoir, heurePartie, jeuTermine, gagnant, file.getAbsolutePath());
                resumes.add(resume);
            } catch (Exception e) {
                System.err.println("Erreur lors de la lecture du fichier " + file.getName() + " : " + e.getMessage());
            }
        }
        return resumes;
    }

    public void chargerDepuisJson(JSONObject json) {
        // Charger le plateau
        JSONArray plateauArray = json.getJSONArray("plateau");
        for (int i = 0; i < modele.TAILLE_PLATEAU; i++) {
            JSONArray ligne = plateauArray.getJSONArray(i);
            for (int j = 0; j < modele.TAILLE_PLATEAU; j++) {
                String pieceStr = ligne.getString(j);
                modele.setPiece(i, j, pieceStr.equals("VIDE") ? Piece.VIDE : Piece.valueOf(pieceStr));
            }
        }

        // Charger le joueur actif
        modele.setJoueurActif(Joueur.valueOf(json.getString("joueurActif")));

        // Charger l'état de la partie
        modele.setJeuTermine(json.getBoolean("jeuTermine")) ;
        modele.setGagnant (json.isNull("gagnant") ? null : Joueur.valueOf(json.getString("gagnant"))) ;

        // Charger l'historique des coups
        getHistoriqueCoups().clear();
        JSONArray historiqueArray = json.getJSONArray("historiqueCoups");
        for (int i = 0; i < historiqueArray.length(); i++) {
            JSONObject coupJson = historiqueArray.getJSONObject(i);
            Coup coup = new Coup(
                coupJson.getInt("fromLigne"),
                coupJson.getInt("fromColonne"),
                coupJson.getInt("toLigne"),
                coupJson.getInt("toColonne"),
                Piece.valueOf(coupJson.getString("pieceDeplacee")),
                Joueur.valueOf(coupJson.getString("joueurActif"))
            );
            JSONArray piecesCaptureesArray = coupJson.getJSONArray("piecesCapturees");
            for (int j = 0; j < piecesCaptureesArray.length(); j++) {
                JSONObject pcJson = piecesCaptureesArray.getJSONObject(j);
                coup.getPiecesCapturees().add(new PieceCapturee(
                    pcJson.getInt("ligne"),
                    pcJson.getInt("colonne"),
                    Piece.valueOf(pcJson.getString("piece"))
                ));
            }
            getHistoriqueCoups().push(coup);
        }

        // Charger les coups annulés
        getCoupsAnnules().clear();
        JSONArray coupsAnnulesArray = json.getJSONArray("coupsAnnules");
        for (int i = 0; i < coupsAnnulesArray.length(); i++) {
            JSONObject coupJson = coupsAnnulesArray.getJSONObject(i);
            Coup coup = new Coup(
                coupJson.getInt("fromLigne"),
                coupJson.getInt("fromColonne"),
                coupJson.getInt("toLigne"),
                coupJson.getInt("toColonne"),
                Piece.valueOf(coupJson.getString("pieceDeplacee")),
                Joueur.valueOf(coupJson.getString("joueurActif"))
            );
            JSONArray piecesCaptureesArray = coupJson.getJSONArray("piecesCapturees");
            for (int j = 0; j < piecesCaptureesArray.length(); j++) {
                JSONObject pcJson = piecesCaptureesArray.getJSONObject(j);
                coup.getPiecesCapturees().add(new PieceCapturee(
                    pcJson.getInt("ligne"),
                    pcJson.getInt("colonne"),
                    Piece.valueOf(pcJson.getString("piece"))
                ));
            }
            getCoupsAnnules().push(coup);
        }

        // Mettre à jour l'ID de la partie
        setIdPartie(json.getInt("idPartie"));

        // Notifier les observateurs
        modele.notifierObservateurs();
    }
    

    public Stack<Coup> getHistoriqueCoups() {
        return historiqueCoups;
    }

    public Stack<Coup> getCoupsAnnules() {
        return coupsAnnules;
    }

    public int getIdPartie() {
        return idPartie;
    }
    
    public int setIdPartie(int idPartie) {
        this.idPartie = idPartie;
        return idPartie;
    }

    // Ajouter cette méthode pour vérifier les répétitions
    private void verifierRepetition() {
        // On a besoin d'au moins 12 coups pour avoir 3 répétitions d'une séquence de 4 coups
        if (historiqueCoups.size() < 12) return;

        // Parcourir les coups pour trouver des séquences de 4 coups
        for (int start = 0; start <= historiqueCoups.size() - 12; start++) {
            // Prendre la séquence de 4 coups à partir de l'index start
            List<Coup> sequence = new ArrayList<>(historiqueCoups.subList(start, start + 4));

            // Compter combien de fois cette séquence se répète
            int repetitions = 1; // La séquence elle-même compte comme 1
            for (int i = start + 4; i <= historiqueCoups.size() - 4; i += 4) {
                List<Coup> nextSequence = new ArrayList<>(historiqueCoups.subList(i, i + 4));
                if (sequencesEgales(sequence, nextSequence)) {
                    repetitions++;
                }
            }

            // Si la séquence s'est répétée 3 fois, déclarer une partie nulle
            if (repetitions >= 3) {
                modele.setJeuTermine(true);
                modele.setGagnant(null); // Partie nulle, pas de gagnant
                modele.notifierObservateurs();
                break;
            }
        }
    }

    // Méthode pour comparer deux séquences de coups
    private boolean sequencesEgales(List<Coup> seq1, List<Coup> seq2) {
        if (seq1.size() != seq2.size()) return false;
        for (int i = 0; i < seq1.size(); i++) {
            Coup coup1 = seq1.get(i);
            Coup coup2 = seq2.get(i);
            if (coup1.getFromLigne() != coup2.getFromLigne() ||
                coup1.getFromColonne() != coup2.getFromColonne() ||
                coup1.getToLigne() != coup2.getToLigne() ||
                coup1.getToColonne() != coup2.getToColonne()) {
                return false;
            }
        }
        return true;
    }

}
