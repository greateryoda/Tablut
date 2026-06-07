package tablut.model.IA;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import tablut.model.Joueur;
import tablut.model.ModeleTablut;

public class MinimaxAI {

    private static final int INF = 30000;

    private final Joueur joueurIA;
    private final int profondeurMax;

    private static class Eval {
        final int value;
        final int depth;

        Eval(int value, int depth) {
            this.value = value;
            this.depth = depth;
        }
    }

    public MinimaxAI(Joueur joueurIA, int profondeurMax) {
        this.joueurIA = joueurIA;
        this.profondeurMax = Math.max(1, profondeurMax);
    }
    
    public Move choisirCoup(ModeleTablut modele) {
        if (modele.getJoueurActif() != joueurIA) return null;

        GameState etatInitial = new GameState(modele);
        List<Move> coups = etatInitial.getCoupsLegaux(joueurIA);
        List<Move> meilleurs_coups = new ArrayList<>();

        if (coups.isEmpty()) return null;

        int meilleurScore = (joueurIA == Joueur.NOIR) ? -INF : INF;
        int meilleureProfondeur = 0;
        Move meilleurCoup = null;

        meilleurs_coups.clear();

        for (Move coup : coups) {
            Eval res = (joueurIA == Joueur.NOIR)
                    ? minValue(etatInitial.appliquer(coup), profondeurMax - 1, -INF, INF)
                    : maxValue(etatInitial.appliquer(coup), profondeurMax - 1, -INF, INF);

            if ((joueurIA == Joueur.NOIR && res.value > meilleurScore) ||
                (joueurIA == Joueur.BLANC && res.value < meilleurScore)) {
                    meilleurScore = res.value;
                    meilleureProfondeur = res.depth;
                    meilleurs_coups.clear();
                    meilleurs_coups.add(coup); 
            }

            else if(res.value == meilleurScore){
                if (res.depth < meilleureProfondeur) {
                    meilleureProfondeur = res.depth;
                    meilleurs_coups.clear();
                    meilleurs_coups.add(coup);
                } else if (res.depth == meilleureProfondeur) {
                    meilleurs_coups.add(coup);
                }
            }
        }
        

        Random random = new Random();
        int nombre_alea = random.nextInt(meilleurs_coups.size());

        

        meilleurCoup = meilleurs_coups.get(nombre_alea);

        System.out.println("coup choisi " + meilleurCoup +
                           " score " + meilleurScore +
                           " profondeur " + meilleureProfondeur +
                           " nombre alea " + nombre_alea + 
                           " length " + meilleurs_coups.size());


        return meilleurCoup;
    }

    private Eval maxValue(GameState etat, int profondeur, int alpha, int beta) {
        if (profondeur == 0 || etat.estTerminal()) {
            return new Eval(etat.evaluer(), profondeurMax - profondeur);
        }

        int v = -INF;
        int bestDepth = 0;
        List<Move> coups = etat.getCoupsLegaux(Joueur.NOIR);
        if (coups.isEmpty()){
            return new Eval(etat.evaluer(), profondeurMax - profondeur);
        } 

        for (Move coup : coups) {
            Eval res = minValue(etat.appliquer(coup), profondeur - 1, alpha, beta);
            if (res.value > v) {
                v = res.value;
                bestDepth = res.depth;
            }
            if (v >= beta){
                return new Eval(v, bestDepth);
            } 
            alpha = Math.max(alpha, v);
        }
        return new Eval(v, bestDepth);
    }

    private Eval minValue(GameState etat, int profondeur, int alpha, int beta) {
        if (profondeur == 0 || etat.estTerminal()) {
            return new Eval(etat.evaluer(), profondeurMax - profondeur);
        }

        int v = INF;
        int bestDepth = 0;
        List<Move> coups = etat.getCoupsLegaux(Joueur.BLANC);
        if (coups.isEmpty()){
            return new Eval(etat.evaluer(), profondeurMax - profondeur);
        } 

        for (Move coup : coups) {
            Eval res = maxValue(etat.appliquer(coup), profondeur - 1, alpha, beta);
            if (res.value < v) {
                v = res.value;
                bestDepth = res.depth;
            }
            if (v <= alpha){
                return new Eval(v, bestDepth);
            } 
            beta = Math.min(beta, v);
        }
        return new Eval(v, bestDepth);
    }
}
