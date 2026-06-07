package tablut.controller;

import tablut.view.PseudoInputPanel;
import tablut.view.GameBoardView;
import tablut.view.MenuPrincipalView;
import tablut.model.ModeleTablut;

import javax.swing.JButton;
import javax.swing.JOptionPane;

public class PseudoInputController {
    private PseudoInputPanel view;
    private MenuPrincipalView mainView;
    private GameBoardView gameBoardView;
    private String player1Name;
    private String player2Name;

    public PseudoInputController(PseudoInputPanel view, MenuPrincipalView mainView, GameBoardView gameBoardView) {
        this.view = view;
        this.mainView = mainView;
        this.gameBoardView = gameBoardView;
        initializeController();
    }

    private void initializeController() {
        JButton startGameButton = view.getButton("Start Game");
        JButton backButton = view.getButton("Back");

        if (startGameButton != null) {
            startGameButton.addActionListener(e -> {
                player1Name = view.getPlayer1Field().getText().trim();
                player2Name = view.getPlayer2Field().getText().trim();

                // Validation des pseudos
                if (player1Name.isEmpty() || player2Name.isEmpty()) {
                    JOptionPane.showMessageDialog(view, "Les pseudos ne peuvent pas être vides !", "Erreur", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (player1Name.length() < 3 || player2Name.length() < 3) {
                    JOptionPane.showMessageDialog(view, "Les pseudos doivent contenir au moins 3 caractères !", "Erreur", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                System.out.println("Pseudos enregistrés : " + player1Name + " vs " + player2Name);

                // Créer une seule instance de ModeleTablut
                ModeleTablut modele = new ModeleTablut();
                mainView.getGeneralPanel().remove(gameBoardView);
                gameBoardView = new GameBoardView(modele, player1Name, player2Name);
                //new GameBoardController(modele, gameBoardView);
                new GameBoardController(modele, gameBoardView, null, null, mainView, null); // Pas d'IA ici
                mainView.getGeneralPanel().add(gameBoardView, "GameBoard");

                mainView.getCardLayout().show(mainView.getGeneralPanel(), "GameBoard");
                mainView.getGeneralPanel().revalidate();
                mainView.getGeneralPanel().repaint();
            });
        }

        if (backButton != null) {
            backButton.addActionListener(e -> {
                mainView.getCardLayout().show(mainView.getGeneralPanel(), "MultiPlayer");
                mainView.getGeneralPanel().revalidate();
                mainView.getGeneralPanel().repaint();
            });
        }
    }

    public String getPlayer1Name() {
        return player1Name;
    }

    public String getPlayer2Name() {
        return player2Name;
    }
}
