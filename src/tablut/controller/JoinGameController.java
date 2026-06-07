package tablut.controller;

import tablut.network.NetworkManager;
import tablut.view.JoinGamePanel;
import tablut.view.MenuPrincipalView;
import tablut.view.GameBoardView;
import tablut.model.ModeleTablut;
import tablut.model.Joueur;

import javax.swing.*;
import java.util.List;

public class JoinGameController {
    private JoinGamePanel view;
    private MenuPrincipalView mainView;
    private GameBoardView gameBoardView;
    private ModeleTablut modele;
    private NetworkManager networkManager; // Instance partagée

    public JoinGameController(JoinGamePanel view, MenuPrincipalView mainView, GameBoardView gameBoardView, ModeleTablut modele) {
        this.view = view;
        this.mainView = mainView;
        this.gameBoardView = gameBoardView;
        this.modele = modele;
        this.networkManager = new NetworkManager(modele, gameBoardView); // Une seule instance
        initializeController();
    }

    private void initializeController() {
        // Récupérer la liste des parties disponibles au démarrage
        try {
            List<String> parties = networkManager.getPartiesListFromCentralServer();
            view.updatePartiesList(parties);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, "Erreur lors de la récupération des parties : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }

        // Bouton "Rejoindre"
        view.getJoinButton().addActionListener(e -> {
            String selectedPartie = view.getPartiesList().getSelectedValue();
            if (selectedPartie == null) {
                JOptionPane.showMessageDialog(view, "Veuillez sélectionner une partie !", "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                // Nettoyage
                mainView.getGeneralPanel().remove(gameBoardView);
                
                // Nouvelle instance
                ModeleTablut newModele = new ModeleTablut();
                GameBoardView newGameBoardView = new GameBoardView(newModele, "Client", "Invité");
                networkManager = new NetworkManager(newModele, newGameBoardView);
                
                // Connexion
                networkManager.joinGame(selectedPartie);
                
                // Configuration
                mainView.getGeneralPanel().add(newGameBoardView, "GameBoard");
                new GameBoardController(newModele, newGameBoardView, null, Joueur.NOIR, mainView, networkManager);
                
                // Affichage
                mainView.getCardLayout().show(mainView.getGeneralPanel(), "GameBoard");
                mainView.getGeneralPanel().revalidate();
                mainView.getGeneralPanel().repaint();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(view, "Erreur lors de la connexion : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Bouton "Retour"
        view.getBackButton().addActionListener(e -> {
            mainView.getCardLayout().show(mainView.getGeneralPanel(), "MultiPlayer");
            mainView.getGeneralPanel().revalidate();
            mainView.getGeneralPanel().repaint();
        });
    }
}
