package tablut.controller;

import tablut.view.GameBoardView;
import tablut.model.ModeleTablut;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.Timer;

public class PieceAnimator {
    private final GameBoardView view;
    private final ModeleTablut modele;
    private Timer animationTimer;
    private int fromRow, fromCol;
    private int toRow, toCol;
    private float progress = 0;
    private static final int FRAME_RATE = 60;
    private static final int TIME_PER_CELL = 100;
    private Runnable onAnimationComplete;

    public PieceAnimator(ModeleTablut modele, GameBoardView view) {
        this.modele = modele;
        this.view = view;
    }

    public void animatePiece(int fromRow, int fromCol, int toRow, int toCol, Runnable callback) {
        this.onAnimationComplete = callback;
        this.fromRow = fromRow;
        this.fromCol = fromCol;
        this.toRow = toRow;
        this.toCol = toCol;
        this.progress = 0;

        if (animationTimer != null && animationTimer.isRunning()) {
            animationTimer.stop();
        }

        // Calcul distance (distance de Manhattan ou Euclidienne selon le besoin)
        int deltaRow = toRow - fromRow;
        int deltaCol = toCol - fromCol;
        double distance = Math.sqrt(deltaRow * deltaRow + deltaCol * deltaCol);

        // Durée totale en ms proportionnelle à la distance
        int animationDuration = (int)(distance * TIME_PER_CELL);

        // Calcul du pas de progression à chaque frame
        // progress doit aller de 0 à 1 en animationDuration ms
        // Chaque frame dure environ (1000 / FRAME_RATE) ms
        float progressStep = (float)(1000.0 / FRAME_RATE) / animationDuration;

        animationTimer = new Timer(1000 / FRAME_RATE, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                progress += progressStep;

                if (progress > 1.0f) {
                    progress = 1.0f;
                }

                float currentX = fromCol + (toCol - fromCol) * progress;
                float currentY = fromRow + (toRow - fromRow) * progress;

                view.setAnimatedPiece(fromRow, fromCol, currentX, currentY);
                view.repaint();

                if (progress >= 1.0f) {
                    animationTimer.stop();
                    view.clearAnimatedPiece();
                    modele.deplacerPiece(fromRow, fromCol, toRow, toCol);
                    view.repaint();
                    if (onAnimationComplete != null) {
                        onAnimationComplete.run();
                    }
                }
            }
        });

        animationTimer.start();
    }

    public void stopAnimation() {
        if (animationTimer != null && animationTimer.isRunning()) {
            animationTimer.stop();
            view.clearAnimatedPiece();
        }
    }
}

