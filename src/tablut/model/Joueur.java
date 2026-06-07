package tablut.model;

public enum Joueur {
    BLANC, 
    NOIR;

    public Joueur opposite() {
        return this == BLANC ? NOIR : BLANC;
    }
    
}
