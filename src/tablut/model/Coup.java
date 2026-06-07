package tablut.model;

import java.util.ArrayList;
import java.util.List;

public class Coup {
    private int fromLigne, fromColonne, toLigne, toColonne;
    private Piece pieceDeplacee;
    private List<PieceCapturee> piecesCapturees;
    private Joueur joueurActif;

    public Coup(int fromLigne, int fromColonne, int toLigne, int toColonne, Piece pieceDeplacee, Joueur joueurActif) {
        this.fromLigne = fromLigne;
        this.fromColonne = fromColonne;
        this.toLigne = toLigne;
        this.toColonne = toColonne;
        this.pieceDeplacee = pieceDeplacee;
        this.joueurActif = joueurActif;
        this.piecesCapturees = new ArrayList<>();
    }

    // Getters
    public int getFromLigne() { 
        return fromLigne; 
    }

    public int getFromColonne() { 
        return fromColonne; 
    }

    public int getToLigne() { 
        return toLigne; 
    }

    public int getToColonne() { 
        return toColonne; 
    }

    public Piece getPieceDeplacee() { 
        return pieceDeplacee; 
    }

    public Joueur getJoueurActif() { 
        return joueurActif; 
    }

    public List<PieceCapturee> getPiecesCapturees() { 
        return piecesCapturees; 
    }
}
