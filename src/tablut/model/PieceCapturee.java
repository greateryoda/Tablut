package tablut.model;

public class PieceCapturee {
    private int ligne, colonne;
    private Piece piece;

    public PieceCapturee(int ligne, int colonne, Piece piece) {
        this.ligne = ligne;
        this.colonne = colonne;
        this.piece = piece;
    }

    public int getLigne() { 
        return ligne; 
    }

    public int getColonne() { 
        return colonne; 
    }

    public Piece getPiece() { 
        return piece; 
    }
}