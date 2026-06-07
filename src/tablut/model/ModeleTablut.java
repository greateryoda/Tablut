package tablut.model;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONObject;

import tablut.model.IA.IA;

public class ModeleTablut {
    static final int TAILLE_PLATEAU = 9;
    private static final int[][] COINS = {{0, 0}, {0, 8}, {8, 0}, {8, 8}};
    private static final int[][] DIRECTIONS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    private Piece[][] plateau;
    Joueur joueurActif;
    private boolean jeuTermine;
    private Joueur gagnant;
    private List<Observateur> observateurs;
    private GestionJeu gestion;
    private boolean isRaichi = false;
    private boolean isTuichi = false;

    public ModeleTablut() {
        plateau = new Piece[TAILLE_PLATEAU][TAILLE_PLATEAU];
        joueurActif = Joueur.BLANC;
        jeuTermine = false;
        gagnant = null;
        observateurs = new ArrayList<>();
        this.gestion = new GestionJeu(this);
        initialiserPlateau();
    }

    public void nouvellePartie() {
        joueurActif = Joueur.BLANC;
        jeuTermine = false;
        gagnant = null;
        gestion.viderHistorique();
        int i = gestion.getIdPartie()+1;
        gestion.setIdPartie(i);
        initialiserPlateau();
        isRaichi = false;
        isTuichi = false;
        notifierObservateurs();
    }

    private void initialiserPlateau() {
        for (int i = 0; i < TAILLE_PLATEAU; i++) {
            for (int j = 0; j < TAILLE_PLATEAU; j++) {
                plateau[i][j] = Piece.VIDE;
            }
        }

        plateau[4][4] = Piece.ROI;

        int[][] positionsBlanches = {
            {2, 4}, {3, 4}, {4, 3}, {4, 5}, {5, 4}, {6, 4}, {4, 2}, {4, 6}
        };
        for (int[] pos : positionsBlanches) {
            plateau[pos[0]][pos[1]] = Piece.BLANCHE;
        }

        int[][] positionsNoires = {
            {0, 3}, {0, 4}, {0, 5}, {1, 4},
            {8, 3}, {8, 4}, {8, 5}, {7, 4},
            {3, 0}, {4, 0}, {5, 0}, {4, 1},
            {3, 8}, {4, 8}, {5, 8}, {4, 7}
        };
        for (int[] pos : positionsNoires) {
            plateau[pos[0]][pos[1]] = Piece.NOIRE;
        }
    }

    public void ajouterObservateur(Observateur o) {
        observateurs.add(o);
    }

    public void notifierObservateurs() {
        for (Observateur o : observateurs) o.update();
    }

    public Piece getPiece(int ligne, int colonne) {
        return plateau[ligne][colonne];
    }

    public Joueur getJoueurActif() {
        return joueurActif;
    }

    public boolean isJeuTermine() {
        return jeuTermine;
    }

    public Joueur getGagnant() {
        return gagnant;
    }

    public boolean estDansPlateau(int ligne, int colonne) {
        return ligne >= 0 && ligne < TAILLE_PLATEAU && colonne >= 0 && colonne < TAILLE_PLATEAU;
    }

    public boolean estCaseCentrale(int ligne, int colonne) {
        return ligne == 4 && colonne == 4;
    }

    public boolean estCaseAngle(int ligne, int colonne) {
        for (int[] coin : COINS) {
            if (ligne == coin[0] && colonne == coin[1]) return true;
        }
        return false;
    }

    public boolean pieceAppartientJoueur(Piece piece) {
        return joueurActif == Joueur.BLANC ? (piece == Piece.BLANCHE || piece == Piece.ROI) : piece == Piece.NOIRE;
    }

    public boolean deplacerPiece(int fromLigne, int fromColonne, int toLigne, int toColonne) {
        if (jeuTermine || !estDansPlateau(fromLigne, fromColonne) || !estDansPlateau(toLigne, toColonne)) return false;

        Piece piece = plateau[fromLigne][fromColonne];
        if (!pieceAppartientJoueur(piece) || plateau[toLigne][toColonne] != Piece.VIDE ||
            (fromLigne != toLigne && fromColonne != toColonne) || !cheminLibre(fromLigne, fromColonne, toLigne, toColonne) ||
            (estCaseCentrale(toLigne, toColonne) && piece != Piece.ROI) ||
            (estCaseAngle(toLigne, toColonne) && piece == Piece.NOIRE)) return false;

        Coup coup = new Coup(fromLigne, fromColonne, toLigne, toColonne, piece, joueurActif);
        plateau[toLigne][toColonne] = piece;
        plateau[fromLigne][fromColonne] = Piece.VIDE;

        List<PieceCapturee> piecesCapturees = new ArrayList<>();
        verifierCapturesAvecStockage(toLigne, toColonne, piecesCapturees);
        coup.getPiecesCapturees().addAll(piecesCapturees);

        gestion.ajouterCoup(coup);
        verifierVictoire();
        joueurActif = (joueurActif == Joueur.BLANC) ? Joueur.NOIR : Joueur.BLANC;
        /*
        //vérifierBlocages
        if (joueurActif == Joueur.NOIR) {
            boolean blocage = true;
            for (int i = 0; i < TAILLE_PLATEAU; i++) {
                for (int j = 0; j < TAILLE_PLATEAU; j++) {
                    if (plateau[i][j] == Piece.NOIRE) {
                        List<Object[]> casesPossibles = getCasesPossibles(i, j);
                        if (!casesPossibles.isEmpty()) {
                            blocage = false;
                            break;
                        }
                    }
                }
                if (!blocage) break;
            }
            if (blocage) {
                jeuTermine = true;
                gagnant = Joueur.BLANC;
            }
        }else if (joueurActif == Joueur.BLANC) {
            boolean blocage = true;
            for (int i = 0; i < TAILLE_PLATEAU; i++) {
                for (int j = 0; j < TAILLE_PLATEAU; j++) {
                    if (plateau[i][j] == Piece.BLANCHE || plateau[i][j] == Piece.ROI) {
                        List<Object[]> casesPossibles = getCasesPossibles(i, j);
                        if (!casesPossibles.isEmpty()) {
                            blocage = false;
                            break;
                        }
                    }
                }
                if (!blocage) break;
            }
            if (blocage) {
                jeuTermine = true;
                gagnant = Joueur.NOIR;
            }
        }
        */
        verifierVoiesLibres();
        notifierObservateurs();

        return true;
    }

    public boolean cheminLibre(int fromLigne, int fromColonne, int toLigne, int toColonne) {
        if (fromLigne != toLigne && fromColonne != toColonne) return false;

        int stepLigne = fromLigne == toLigne ? 0 : (toLigne > fromLigne ? 1 : -1);
        int stepColonne = fromColonne == toColonne ? 0 : (toColonne > fromColonne ? 1 : -1);
        int distance = Math.max(Math.abs(toLigne - fromLigne), Math.abs(toColonne - fromColonne));

        for (int i = 1; i < distance; i++) {
            int ligne = fromLigne + i * stepLigne;
            int colonne = fromColonne + i * stepColonne;
            if (plateau[ligne][colonne] != Piece.VIDE) return false;
        }
        return true;
    }

    private boolean estAdjacentCaseAngle(int l, int c) {
        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}}; // Directions adjacentes
        for (int[] d : dirs) {
            int l2 = l + d[0];
            int c2 = c + d[1];
            if (estDansPlateau(l2, c2) && estCaseAngle(l2, c2)) {
                return true;
            }
        }
        return false;
    }

    private boolean verifierCapturesGenerique(Piece[][] plateauRef, int ligne, int colonne, List<PieceCapturee> piecesCapturees, boolean modifierPlateau) {
        boolean captureOccuree = false;

        for (int[] dir : DIRECTIONS) {
            int l = ligne + dir[0];
            int c = colonne + dir[1];
            if (estDansPlateau(l, c) && estPieceAdverse(l, c)) {
                Piece pieceAdjacente = plateauRef[l][c];
                if (pieceAdjacente == Piece.ROI) continue;

                int lOppose = l + dir[0];
                int cOppose = c + dir[1];
                if (estDansPlateau(lOppose, cOppose)) {
                    Piece pieceOppose = plateauRef[lOppose][cOppose];
                    if (pieceOppose != Piece.VIDE && pieceOppose != Piece.ROI && pieceOppose == plateauRef[ligne][colonne]) {
                        if (modifierPlateau) {
                            piecesCapturees.add(new PieceCapturee(l, c, pieceAdjacente));
                            plateauRef[l][c] = Piece.VIDE;
                        }
                        captureOccuree = true;
                    }
                }
            }
        }

        int roiLigne = -1, roiColonne = -1;
        for (int i = 0; i < TAILLE_PLATEAU; i++) {
            for (int j = 0; j < TAILLE_PLATEAU; j++) {
                if (plateauRef[i][j] == Piece.ROI) {
                    roiLigne = i;
                    roiColonne = j;
                    break;
                }
            }
            if (roiLigne != -1) break;
        }

        if (roiLigne == -1) return captureOccuree;

        int cotesEntoures = 0;
        boolean adjacentCaseCentrale = false;
        boolean surCaseCentrale = estCaseCentrale(roiLigne, roiColonne);
        boolean contreMur = (roiLigne == 0 || roiLigne == 8 || roiColonne == 0 || roiColonne == 8);
        boolean adjacentCoin = estAdjacentCaseAngle(roiLigne, roiColonne);

        for (int[] dir : DIRECTIONS) {
            int l = roiLigne + dir[0];
            int c = roiColonne + dir[1];
            if (estDansPlateau(l, c)) {
                Piece pieceAdjacente = plateauRef[l][c];
                if (pieceAdjacente == Piece.NOIRE) {
                    cotesEntoures++;
                } else if (estCaseCentrale(l, c)) {
                    adjacentCaseCentrale = true;
                }
            }
        }
        
        boolean conditionCaptureRoi = (cotesEntoures == 4) ||
                                    (adjacentCaseCentrale && cotesEntoures >= 3 && !surCaseCentrale) ||
                                    (contreMur && !adjacentCoin && cotesEntoures == 3) ||
                                    (adjacentCoin && contreMur && cotesEntoures == 2); // Nouvelle règle : 2 noirs + mur + adjacent à case d'angle

        if (conditionCaptureRoi) {
            if (modifierPlateau) {
                System.out.println("Roi capturé !");
                piecesCapturees.add(new PieceCapturee(roiLigne, roiColonne, Piece.ROI));
                plateauRef[roiLigne][roiColonne] = Piece.VIDE;
                jeuTermine = true;
                gagnant = Joueur.NOIR;
            }
            captureOccuree = true;
        }

        return captureOccuree;
    }

    private void verifierCapturesAvecStockage(int ligne, int colonne, List<PieceCapturee> piecesCapturees) {
        verifierCapturesGenerique(plateau, ligne, colonne, piecesCapturees, true);
    }

    private boolean estPieceAdverse(int ligne, int colonne) {
        Piece piece = plateau[ligne][colonne];
        return joueurActif == Joueur.BLANC ? piece == Piece.NOIRE : (piece == Piece.BLANCHE || piece == Piece.ROI);
    }

    public void verifierVictoire() {
        for (int[] coin : COINS) {
            if (plateau[coin[0]][coin[1]] == Piece.ROI) {
                jeuTermine = true;
                gagnant = Joueur.BLANC;
                break;
            }
        }
        // cas un des cotés n a plus de pions
        if(!jeuTermine){
            int nbNoirs=0;
            for (int i = 0; i < TAILLE_PLATEAU; i++) {
                for (int j = 0; j < TAILLE_PLATEAU; j++) {
                    if (plateau[i][j] == Piece.NOIRE) {
                        nbNoirs++;
                    }
                }
            }
            if (nbNoirs == 0) {
                jeuTermine = true;
                gagnant = Joueur.BLANC;
            }
        }
    }

    public void verifierVoiesLibres() {
        isRaichi = false;
        isTuichi = false;

        int roiLigne = -1, roiColonne = -1;
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (getPiece(i, j) == Piece.ROI) {
                    roiLigne = i;
                    roiColonne = j;
                    break;
                }
            }
            if (roiLigne != -1) break;
        }

        if (roiLigne == -1) {
            System.out.println("Roi introuvable");
            return;
        }

        System.out.println("Position du roi : (" + roiLigne + ", " + roiColonne + ")");

        int voiesLibres = 0;

        // Haut
        boolean voieHautLibre = true;
        for (int i = roiLigne - 1; i >= 0; i--) {
            Piece piece = getPiece(i, roiColonne);
            System.out.println("Haut (" + i + ", " + roiColonne + ") : " + piece);
            if (piece != Piece.VIDE) {
                voieHautLibre = false;
                break;
            }
        }
        if (voieHautLibre && (roiColonne == 0 || roiColonne == 8) && roiLigne > 0) {
            // Vérifier que le chemin mène à un coin
            if ((roiColonne == 0 && getPiece(0, 0) == Piece.VIDE) || (roiColonne == 8 && getPiece(0, 8) == Piece.VIDE)) {
                voiesLibres++;
                System.out.println("Voie libre vers le haut");
            }
        }

        // Bas
        boolean voieBasLibre = true;
        for (int i = roiLigne + 1; i < 9; i++) {
            Piece piece = getPiece(i, roiColonne);
            System.out.println("Bas (" + i + ", " + roiColonne + ") : " + piece);
            if (piece != Piece.VIDE) {
                voieBasLibre = false;
                break;
            }
        }
        if (voieBasLibre && (roiColonne == 0 || roiColonne == 8) && roiLigne < 8) {
            if ((roiColonne == 0 && getPiece(8, 0) == Piece.VIDE) || (roiColonne == 8 && getPiece(8, 8) == Piece.VIDE)) {
                voiesLibres++;
                System.out.println("Voie libre vers le bas");
            }
        }

        // Gauche
        boolean voieGaucheLibre = true;
        for (int j = roiColonne - 1; j >= 0; j--) {
            Piece piece = getPiece(roiLigne, j);
            System.out.println("Gauche (" + roiLigne + ", " + j + ") : " + piece);
            if (piece != Piece.VIDE) {
                voieGaucheLibre = false;
                break;
            }
        }
        if (voieGaucheLibre && (roiLigne == 0 || roiLigne == 8) && roiColonne > 0) {
            if ((roiLigne == 0 && getPiece(0, 0) == Piece.VIDE) || (roiLigne == 8 && getPiece(8, 0) == Piece.VIDE)) {
                voiesLibres++;
                System.out.println("Voie libre vers la gauche");
            }
        }

        // Droite
        boolean voieDroiteLibre = true;
        for (int j = roiColonne + 1; j < 9; j++) {
            Piece piece = getPiece(roiLigne, j);
            System.out.println("Droite (" + roiLigne + ", " + j + ") : " + piece);
            if (piece != Piece.VIDE) {
                voieDroiteLibre = false;
                break;
            }
        }
        if (voieDroiteLibre && (roiLigne == 0 || roiLigne == 8) && roiColonne < 8) {
            if ((roiLigne == 0 && getPiece(0, 8) == Piece.VIDE) || (roiLigne == 8 && getPiece(8, 8) == Piece.VIDE)) {
                voiesLibres++;
                System.out.println("Voie libre vers la droite");
            }
        }

        // Déterminer Raichi ou Tuichi
        System.out.println("Nombre de voies libres : " + voiesLibres);
        if (voiesLibres == 1) {
            isTuichi = false;
            isRaichi = true;
        } else if (voiesLibres >= 2) {
            isRaichi = false;
            isTuichi = true;
        }
    }

    public boolean annulerCoup() {
        return gestion.annulerCoup();
    }

    public boolean annulerDeuxCoups() {
        return gestion.annulerDeuxCoups();
    }

    public boolean rejouerCoup() {
        return gestion.rejouerCoup();
    }

    public boolean rejouerDeuxCoups() {
        return gestion.rejouerDeuxCoups();
    }

    public boolean peutAnnuler() {
        return gestion.peutAnnuler();
    }

    public boolean peutRejouer() {
        return gestion.peutRejouer();
    }

    public boolean peutAnnulerDeuxCoups() {
        return gestion.peutAnnulerDeuxCoups();
    }

    public boolean peutRejouerDeuxCoups() {
        return gestion.peutRejouerDeuxCoups();
    }

    public int[] getDernierCoupDepart() {
        return gestion.getDernierCoupDepart();
    }

    public int[] getDernierCoupArrivee() {
        return gestion.getDernierCoupArrivee();
    }

    public boolean isRaichi() {
        return isRaichi;
    }

    public boolean isTuichi() {
        return isTuichi;
    }

    public void setPiece(int ligne, int colonne, Piece piece) {
        if (estDansPlateau(ligne, colonne)) {
            plateau[ligne][colonne] = piece;
        }
    }

    public void setJoueurActif(Joueur joueur) {
        this.joueurActif = joueur;
    }

    public void setJeuTermine(boolean termine) {
        this.jeuTermine = termine;
    }

    public void setGagnant(Joueur gagnant) {
        this.gagnant = gagnant;
    }

    public boolean simulerCapture(int fromLigne, int fromColonne, int toLigne, int toColonne) {
        Piece[][] plateauTemp = new Piece[TAILLE_PLATEAU][TAILLE_PLATEAU];
        for (int i = 0; i < TAILLE_PLATEAU; i++) {
            for (int j = 0; j < TAILLE_PLATEAU; j++) {
                plateauTemp[i][j] = plateau[i][j];
            }
        }

        plateauTemp[toLigne][toColonne] = plateauTemp[fromLigne][fromColonne];
        plateauTemp[fromLigne][fromColonne] = Piece.VIDE;

        return verifierCapturesGenerique(plateauTemp, toLigne, toColonne, new ArrayList<>(), false);
    }

    public List<Object[]> getCasesPossibles(int ligne, int colonne) {
        List<Object[]> casesPossibles = new ArrayList<>();
        Piece pieceSelectionnee = getPiece(ligne, colonne);

        for (int[] dir : DIRECTIONS) {
            int stepLigne = dir[0];
            int stepColonne = dir[1];
            int l = ligne + stepLigne;
            int c = colonne + stepColonne;

            while (estDansPlateau(l, c) && getPiece(l, c) == Piece.VIDE) {
                boolean isCoin = estCaseAngle(l, c);
                boolean isCentrale = estCaseCentrale(l, c);

                if (!(pieceSelectionnee == Piece.NOIRE && isCoin) &&
                    !((pieceSelectionnee == Piece.BLANCHE || pieceSelectionnee == Piece.NOIRE) && isCentrale)) {
                    boolean capturePossible = simulerCapture(ligne, colonne, l, c);
                    casesPossibles.add(new Object[]{l, c, capturePossible});
                }

                l += stepLigne;
                c += stepColonne;
            }
        }
        return casesPossibles;
    }

    public void sauvegarderPartie(String idJoueurBlanc, String idJoueurNoir) {
        gestion.sauvegarderPartie(idJoueurBlanc, idJoueurNoir);
    }

    public void enregistrerScore(String joueur, IA ia, Joueur humanSide, String idJoueurBlanc, String idJoueurNoir) {
        gestion.enregistrerScore(joueur, ia, humanSide, idJoueurBlanc, idJoueurNoir);
    }

    public Piece[][] getPlateauCopy() {
        Piece[][] copie = new Piece[TAILLE_PLATEAU][TAILLE_PLATEAU];
        for (int l = 0; l < TAILLE_PLATEAU; l++) {
            System.arraycopy(plateau[l], 0, copie[l], 0, TAILLE_PLATEAU);
        }
        return copie;
    }

    public void chargerDepuisJson(JSONObject json) {
        gestion.chargerDepuisJson(json);
    }
    
    public GestionJeu getGestion() {
        return gestion;
    }
}
