package tablut.model.IA;

import tablut.model.ModeleTablut;
import tablut.model.Joueur;

public class IADifficile implements IA {
    
    private ModeleTablut modele;
    private Joueur joueurIA;
    private MinimaxAI iaMinMax;
        private Move dernierCoup; // Ajout pour stocker le dernier coup

    public IADifficile(ModeleTablut modele, Joueur joueurIA) {
        this.modele = modele;
        this.joueurIA = joueurIA;
        this.iaMinMax = new MinimaxAI(joueurIA,4);
        this.dernierCoup = null; // Initialisation
    }

    @Override
    public Move suggererCoup(){
        if (modele.isJeuTermine() || modele.getJoueurActif() != joueurIA) {
            return null;  
        }

        Move meilleurCoup = iaMinMax.choisirCoup(modele);

        return meilleurCoup;
    }

    @Override
    public void jouerCoup() {
        Move meilleurCoup = suggererCoup();

        boolean coupReussi = modele.deplacerPiece(
            meilleurCoup.ligneDepart, 
            meilleurCoup.colonneDepart, 
            meilleurCoup.ligneArrivee, 
            meilleurCoup.colonneArrivee
        );

        if (coupReussi) {
            dernierCoup = meilleurCoup; // Stocker le dernier coup
        }

    }

    @Override
    public Move getDernierCoup() {
        return dernierCoup; // Retourner le dernier coup
    }

    public void setDernierCoup(Move coup) {
        this.dernierCoup = coup;
    }

}
