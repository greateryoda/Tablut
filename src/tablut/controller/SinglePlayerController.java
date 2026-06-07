package tablut.controller;

import tablut.view.SinglePlayerPanel;
import tablut.view.MenuPrincipalView;
import tablut.view.GameBoardView;
import tablut.model.ModeleTablut;
import tablut.model.Joueur;
import tablut.model.IA.*;
import javax.swing.*;

public class SinglePlayerController {
    private SinglePlayerPanel view;
    private MenuPrincipalView menuView;
    private GameBoardView gameBoardView;
    private String selectedDifficulty = "Easy"; 

    public SinglePlayerController(SinglePlayerPanel view, MenuPrincipalView menuView, GameBoardView gameBoardView) {
        this.view = view;
        this.menuView = menuView;
        this.gameBoardView = gameBoardView;
        JButton backButton = view.getButton("Back");

        if (backButton != null) {
            backButton.addActionListener(e -> {
                menuView.getCardLayout().show(menuView.getGeneralPanel(), "MainMenu");
            });
        }

        view.addFacileListener(e -> selectedDifficulty = "Easy");
        view.addMoyenListener(e -> selectedDifficulty = "Medium");
        view.addDifficileListener(e -> selectedDifficulty = "Hard");

        view.addStartListener(e -> {
            String userId = view.getUserId();
            if (userId.isEmpty()) {
                JOptionPane.showMessageDialog(view, "Veuillez entrer un ID !", "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Récupérer le côté choisi par le joueur humain (BLANC ou NOIR)
            Joueur userSide = view.getSide();
            String player1Name = userSide == Joueur.BLANC ? userId : "IA (" + selectedDifficulty + ")";
            String player2Name = userSide == Joueur.BLANC ? "IA (" + selectedDifficulty + ")" : userId;
            Joueur iaSide = (userSide == Joueur.BLANC) ? Joueur.NOIR : Joueur.BLANC;
            // Créer une nouvelle instance du modèle et de la vue de jeu
            ModeleTablut modele = new ModeleTablut();
            GameBoardView newGameBoardView = new GameBoardView(modele, player1Name, player2Name);

         
            
           
            IA ia = null;
            if (selectedDifficulty.equals("Easy")) {
                ia = new IAFacile(modele, iaSide);
            } else if (selectedDifficulty.equals("Hard")) {
                ia = new IADifficile(modele, iaSide);
            } else {
            	ia = new IAMoyenne(modele, iaSide);
            }

           
            new GameBoardController(modele, newGameBoardView, ia, userSide, menuView, null);

            menuView.getGeneralPanel().add(newGameBoardView, "GameBoard");
            menuView.getCardLayout().show(menuView.getGeneralPanel(), "GameBoard");
            menuView.getGeneralPanel().revalidate();
            menuView.getGeneralPanel().repaint();
        });
    }
}
