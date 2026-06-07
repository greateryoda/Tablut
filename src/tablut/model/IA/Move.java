package tablut.model.IA;

import java.util.Objects;

public class Move {


    public final int ligneDepart;
    public final int colonneDepart;

    public final int ligneArrivee;
    public final int colonneArrivee;

  
    public Move(int ligneDepart, int colonneDepart, int ligneArrivee, int colonneArrivee) {
        this.ligneDepart = ligneDepart;
        this.colonneDepart = colonneDepart;
        this.ligneArrivee = ligneArrivee;
        this.colonneArrivee = colonneArrivee;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Move)) return false;
        Move autre = (Move) obj;
        return ligneDepart == autre.ligneDepart && colonneDepart == autre.colonneDepart &&
               ligneArrivee == autre.ligneArrivee && colonneArrivee == autre.colonneArrivee;
    }

    @Override
    public int hashCode() {
        return Objects.hash(ligneDepart, colonneDepart, ligneArrivee, colonneArrivee);
    }

    @Override
    public String toString() {
        return String.format("(%d,%d) -> (%d,%d)", ligneDepart, colonneDepart, ligneArrivee, colonneArrivee);
    }
}
