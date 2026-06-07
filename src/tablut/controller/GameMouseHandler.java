package tablut.controller;

import tablut.view.GameBoardView;
import tablut.model.Joueur;
import tablut.model.ModeleTablut;
import tablut.model.Piece;
import tablut.network.NetworkManager;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.ArrayList;

public class GameMouseHandler extends MouseAdapter {
    private final ModeleTablut modele;
    private final GameBoardView view;
    private final GameBoardController controller;
    private boolean isDragging;
    private int draggedRow, draggedCol;
    private final NetworkManager networkManager;
    private int selectedRow = -1;
    private int selectedCol = -1;
    private final PieceAnimator animator;

    public GameMouseHandler(ModeleTablut modele, GameBoardView view, GameBoardController controller) {
        this.modele = modele;
        this.view = view;
        this.controller = controller;
        this.networkManager = controller.getNetworkManager(); // Récupère NetworkManager depuis le contrôleur
        this.isDragging = false;
        this.animator = new PieceAnimator(modele, view);
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        if (modele.isJeuTermine() || selectedRow != -1 || !canPlayerInteract()) {
            return;
        }

        // Vérifier si c'est le tour du joueur local
        if (networkManager != null && modele.getJoueurActif() != networkManager.getLocalPlayer()) {
            view.setCasesPossibles(new ArrayList<>());
            return;
        }

        if (isDragging) return;

        int ligne = (e.getY() - view.getOffsetY()) / view.getTileSize();
        int colonne = (e.getX() - view.getOffsetX()) / view.getTileSize();

        if (ligne < 0 || ligne >= 9 || colonne < 0 || colonne >= 9) {
            view.setCasesPossibles(new ArrayList<>());
            return;
        }

        Piece piece = modele.getPiece(ligne, colonne);
        if (piece != Piece.VIDE && modele.pieceAppartientJoueur(piece)) {
            highlightPossibleMoves(ligne, colonne);
        } else {
            view.setCasesPossibles(new ArrayList<>());
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {
        if (modele.isJeuTermine() || !canPlayerInteract()) return;

        // Vérifier si c'est le tour du joueur local
        if (networkManager != null && modele.getJoueurActif() != networkManager.getLocalPlayer()) {
            return;
        }

        int ligne = (e.getY() - view.getOffsetY()) / view.getTileSize();
        int colonne = (e.getX() - view.getOffsetX()) / view.getTileSize();

        if (ligne < 0 || ligne >= 9 || colonne < 0 || colonne >= 9) return;

        Piece piece = modele.getPiece(ligne, colonne);
        if (piece != Piece.VIDE && modele.pieceAppartientJoueur(piece)) {
            isDragging = true;
            draggedRow = ligne;
            draggedCol = colonne;
            view.setDraggedPiece(piece, ligne, colonne, e.getX(), e.getY());
            highlightPossibleMoves(ligne, colonne);
        }
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        if (!isDragging) return;
        view.setDraggedPiece(view.getDraggedPiece(), draggedRow, draggedCol, e.getX(), e.getY());
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (modele.isJeuTermine()|| !canPlayerInteract()) return;

        // En mode réseau, ignorer les clics si ce n'est pas le tour du joueur local
        if (networkManager != null && modele.getJoueurActif() != networkManager.getLocalPlayer()) {
            return;
        }

        int ligne = (e.getY() - view.getOffsetY()) / view.getTileSize();
        int colonne = (e.getX() - view.getOffsetX()) / view.getTileSize();

        if (ligne < 0 || ligne >= 9 || colonne < 0 || colonne >= 9) return;

        Piece piece = modele.getPiece(ligne, colonne);

        // Logique de sélection (fonctionne dans tous les modes)
        if (piece != Piece.VIDE && modele.pieceAppartientJoueur(piece)) {
            if (selectedRow == ligne && selectedCol == colonne) {
                // Désélectionner si on reclique sur le même pion
                selectedRow = -1;
                selectedCol = -1;
                view.setCasesPossibles(new ArrayList<>());
            } else {
                // Sélectionner le pion
                selectedRow = ligne;
                selectedCol = colonne;
                highlightPossibleMoves(ligne, colonne);
            }
        } 
        // Logique de déplacement (uniquement en mode local)
        else if (networkManager == null) {
            if (selectedRow != -1 && selectedCol != -1 && piece == Piece.VIDE && isMoveValid(selectedRow, selectedCol, ligne, colonne)) {
                // Animer et déplacer le pion
                animator.animatePiece(selectedRow, selectedCol, ligne, colonne, () -> {
                    if (networkManager != null) {
                        networkManager.sendMove(selectedRow, selectedCol, ligne, colonne);
                    } else {
                        controller.jouerTourIA();
                    }
                });
                selectedRow = -1;
                selectedCol = -1;
                view.setCasesPossibles(new ArrayList<>());
            } else {
                // Désélectionner si clic invalide
                selectedRow = -1;
                selectedCol = -1;
                view.setCasesPossibles(new ArrayList<>());
            }
        } 
        // En mode réseau, désélectionner sans déplacer
        else {
            selectedRow = -1;
            selectedCol = -1;
            view.setCasesPossibles(new ArrayList<>());
        }
    }

    private boolean isMoveValid(int fromRow, int fromCol, int toRow, int toCol) {
        List<Object[]> casesPossibles = modele.getCasesPossibles(fromRow, fromCol);
        for (Object[] coup : casesPossibles) {
            if ((int)coup[0] == toRow && (int)coup[1] == toCol) return true;
        }
        return false;
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (!isDragging) return;

        isDragging = false;
        int toLigne = (e.getY() - view.getOffsetY()) / view.getTileSize();
        int toColonne = (e.getX() - view.getOffsetX()) / view.getTileSize();

        if (toLigne < 0 || toLigne >= 9 || toColonne < 0 || toColonne >= 9) {
            view.clearDraggedPiece();
            view.setCasesPossibles(new ArrayList<>());
            return;
        }

        // Vérifier si c'est le tour du joueur local
        if (networkManager != null && modele.getJoueurActif() != networkManager.getLocalPlayer()) {
            view.clearDraggedPiece();
            view.setCasesPossibles(new ArrayList<>());
            return;
        }

        if (modele.deplacerPiece(draggedRow, draggedCol, toLigne, toColonne)) {
            view.clearDraggedPiece();
            view.setCasesPossibles(new ArrayList<>());
            view.repaint();
            // Envoyer le mouvement au joueur adverse si en mode réseau
            if (networkManager != null) {
                networkManager.sendMove(draggedRow, draggedCol, toLigne, toColonne);
            } else {
                // Si pas en réseau, jouer le tour de l'IA localement
                javax.swing.Timer timer = new javax.swing.Timer(100, ev -> controller.jouerTourIA());
                timer.setRepeats(false);
                timer.start();
            }
        } else {
            view.clearDraggedPiece();
            view.setCasesPossibles(new ArrayList<>());
        }
    }

    private void highlightPossibleMoves(int ligne, int colonne) {
        List<Object[]> casesPossibles = modele.getCasesPossibles(ligne, colonne);
        view.setCasesPossibles(casesPossibles);
    }

    public boolean isDragging() {
        return isDragging;
    }

    // vérifier si le joueur peut interagir
    private boolean canPlayerInteract() {
        if (modele.isJeuTermine()) {
            return false;
        }
        
        // Vérifier si c'est le tour du joueur local en mode réseau
        if (networkManager != null && modele.getJoueurActif() != networkManager.getLocalPlayer()) {
            return false;
        }
        
        // Vérifier si une IA est en train de jouer
        Joueur joueurActif = modele.getJoueurActif();
        if (joueurActif == Joueur.BLANC && controller.isSwedishAI()) {
            return false;
        }
        if (joueurActif == Joueur.NOIR && controller.isMoscoviteAI()) {
            return false;
        }
        
        return true;
    }
}