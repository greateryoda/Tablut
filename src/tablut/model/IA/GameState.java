package tablut.model.IA;

import java.util.ArrayList;
import java.util.List;

import tablut.model.*;

public class GameState {

    private final Piece[][] plateau;
    private final Joueur joueurAuTrait;
    //private final ModeleTablut modele ;

    private GameState(Piece[][] copie, Joueur trait) {
        this.plateau = copie;
        this.joueurAuTrait = trait;
        //this.modele = null; // Pas de modèle associé dans ce constructeur
    }

    public GameState(tablut.model.ModeleTablut modele) {
        this.plateau = modele.getPlateauCopy();
        this.joueurAuTrait = modele.getJoueurActif();
        //this.modele = modele;
    }

    private static boolean estDansPlateau(int l, int c) {
        return l >= 0 && l < 9 && c >= 0 && c < 9;
    }

    private static boolean estCaseCentrale(int l, int c) {
        return l == 4 && c == 4;
    }

    private static boolean estCaseAngle(int l, int c) {
        return (l == 0 || l == 8) && (c == 0 || c == 8);
    }

    private static boolean pieceAppartient(Piece p, Joueur j) {
        return j == Joueur.BLANC ? (p == Piece.BLANCHE || p == Piece.ROI) : p == Piece.NOIRE;
    }

    private static boolean estAdjacentCaseAngle(int l, int c) {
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

    private static boolean roiCapture(Piece[][] b, int l, int c) {
        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        int noirsAdjacents = 0;

        // Compter les pièces noires adjacentes
        for (int[] d : dirs) {
            int l2 = l + d[0];
            int c2 = c + d[1];
            if (estDansPlateau(l2, c2) && b[l2][c2] == Piece.NOIRE) {
                noirsAdjacents++;
            }
        }

        boolean adjacentCaseCentrale = false;
        for (int[] d : dirs) {
            int l2 = l + d[0];
            int c2 = c + d[1];
            if (estDansPlateau(l2, c2) && estCaseCentrale(l2, c2)) {
                adjacentCaseCentrale = true;
                break;
            }
        }

        boolean contreMur = (!estDansPlateau(l + 1, c) || !estDansPlateau(l - 1, c) ||
                            !estDansPlateau(l, c + 1) || !estDansPlateau(l, c - 1));
        boolean adjacentCoin = estAdjacentCaseAngle(l, c); 

        // Vérifier les conditions de capture
        if (noirsAdjacents == 4) {
            return true;
        } else if (adjacentCaseCentrale && noirsAdjacents == 3 && !estCaseCentrale(l, c)) {
            return true;
        } else if (contreMur && !adjacentCoin && noirsAdjacents >= 3) {
            return true;
        } else if (adjacentCoin && contreMur && noirsAdjacents == 2) {
            return true;
        }

        return false;
    }
    public List<Move> getCoupsLegaux(Joueur joueur) {
        List<Move> coups = new ArrayList<>();

        for (int l = 0; l < 9; l++) {
            for (int c = 0; c < 9; c++) {
                Piece p = plateau[l][c];
                if (!pieceAppartient(p, joueur)) continue;

                int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
                for (int[] d : dirs) {
                    int dl = d[0], dc = d[1];
                    int l2 = l + dl, c2 = c + dc;
                    while (estDansPlateau(l2, c2) && plateau[l2][c2] == Piece.VIDE) {
                        if (estCaseCentrale(l2, c2) && p != Piece.ROI) break;
                        if (estCaseAngle(l2, c2) && p == Piece.NOIRE) break;
                        coups.add(new Move(l, c, l2, c2));
                        l2 += dl;
                        c2 += dc;
                    }
                }
            }
        }

        if (joueur == Joueur.NOIR) {
            // System.out.println("Coups noirs possibles : " + coups);
        }

        return coups;
    }

    public GameState appliquer(Move coup) {
        Piece[][] copie = new Piece[9][9];
        for (int l = 0; l < 9; l++) {
            System.arraycopy(plateau[l], 0, copie[l], 0, 9);
        }

        Piece piece = copie[coup.ligneDepart][coup.colonneDepart];
        copie[coup.ligneDepart][coup.colonneDepart] = Piece.VIDE;
        copie[coup.ligneArrivee][coup.colonneArrivee] = piece;

        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int[] d : dirs) {
            int lAdj = coup.ligneArrivee + d[0];
            int cAdj = coup.colonneArrivee + d[1];
            int lOpp = lAdj + d[0];
            int cOpp = cAdj + d[1];

            if (!estDansPlateau(lAdj, cAdj) || !estDansPlateau(lOpp, cOpp)) continue;
            Piece adj = copie[lAdj][cAdj];
            Piece opp = copie[lOpp][cOpp];

            if (adj == Piece.VIDE || adj == Piece.ROI) continue;
            if (pieceAppartient(adj, joueurAuTrait.opposite()) &&
                (opp == piece || (opp == Piece.ROI && piece == Piece.BLANCHE))) {
                copie[lAdj][cAdj] = Piece.VIDE;
            }
        }

        int roiL = -1, roiC = -1;
        rechercheRoi:
        for (int l = 0; l < 9; l++) {
            for (int c = 0; c < 9; c++) {
                if (copie[l][c] == Piece.ROI) {
                    roiL = l;
                    roiC = c;
                    break rechercheRoi;
                }
            }
        }
        if (roiL != -1 && roiCapture(copie, roiL, roiC)) {
            copie[roiL][roiC] = Piece.VIDE;
        }

        Joueur prochain = (joueurAuTrait == Joueur.BLANC ? Joueur.NOIR : Joueur.BLANC);
        return new GameState(copie, prochain);
    }

    public boolean estTerminal() {
        boolean roiPresent = false;
        int roiL = -1, roiC = -1;

        for (int l = 0; l < 9; l++) {
            for (int c = 0; c < 9; c++) {
                if (plateau[l][c] == Piece.ROI) {
                    roiPresent = true;
                    roiL = l;
                    roiC = c;
                    break;
                }
            }
        }
        if (!roiPresent) return true;

        int nbNoirs=0;
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (plateau[i][j] == Piece.NOIRE) {
                    nbNoirs++;
                }
            }
        }
        if (nbNoirs == 0) {
            return true;
        }
        /* 
        //vérifierBlocages
        Joueur joueurActif = modele.getJoueurActif();
        if (joueurActif == Joueur.NOIR) {
            boolean blocage = true;
            for (int i = 0; i < 9; i++) {
                for (int j = 0; j < 9; j++) {
                    if (plateau[i][j] == Piece.NOIRE) {
                        List<Object[]> casesPossibles = modele.getCasesPossibles(i, j);
                        if (!casesPossibles.isEmpty()) {
                            blocage = false;
                            break;
                        }
                    }
                }
                if (!blocage) break;
            }
            if (blocage) {
                return true;
            }
        }else if (joueurActif == Joueur.BLANC) {
            boolean blocage = true;
            for (int i = 0; i < 9; i++) {
                for (int j = 0; j < 9; j++) {
                    if (plateau[i][j] == Piece.BLANCHE || plateau[i][j] == Piece.ROI) {
                        List<Object[]> casesPossibles = modele.getCasesPossibles(i, j);
                        if (!casesPossibles.isEmpty()) {
                            blocage = false;
                            break;
                        }
                    }
                }
                if (!blocage) break;
            }
            if (blocage) {
                return true;
            }
        }
        */
        return estCaseAngle(roiL, roiC);
    }

    public int evaluer() {
        int roiL = -1, roiC = -1;
        for (int l = 0; l < 9; l++) {
            for (int c = 0; c < 9; c++) {
                Piece p = plateau[l][c];
                if (p == Piece.ROI) {
                    roiL = l;
                    roiC = c;
                }
            }
        }

        if (estTerminal()) {
            if (roiL == -1) {
                return +25000; 
            } else {
                return -25000; 
            }
        }

        int noirs = 0, blancs = 0, distance = 0;
        int blocage = 0;

        int[][] coins = {{0, 0}, {0, 8}, {8, 0}, {8, 8}};
        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        for (int l = 0; l < 9; l++) {
            for (int c = 0; c < 9; c++) {
                Piece p = plateau[l][c];
                if (p == Piece.NOIRE) noirs++;
                if (p == Piece.BLANCHE) blancs++;
            }
        }

        if (roiL != -1) {
            distance = 20;
            for (int[] coin : coins) {
                distance = Math.min(distance, Math.abs(roiL - coin[0]) + Math.abs(roiC - coin[1]));
            }
            for (int[] d : dirs) {
                int l2 = roiL + d[0];
                int c2 = roiC + d[1];
                if (estDansPlateau(l2, c2) && plateau[l2][c2] == Piece.NOIRE) {
                    blocage++;
                }
            }
        }

        float coeffNoirsBlancs = 8.5f;
        float coeffDistance = 100.2f;
        float coeffBlocage = 15.3f;
        return (int) ((noirs - blancs) * coeffNoirsBlancs - (coeffDistance / distance) + blocage * coeffBlocage);
    }

    public Joueur getJoueurAuTrait() {
        return joueurAuTrait;
    }

    public Piece[][] getPlateau() {
        return plateau;
    }
}
