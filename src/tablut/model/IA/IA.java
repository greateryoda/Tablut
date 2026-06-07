package tablut.model.IA;

public interface IA {
	Move suggererCoup();
    void jouerCoup();
    Move getDernierCoup();
    void setDernierCoup(Move coup);
}
