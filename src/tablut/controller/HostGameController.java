package tablut.controller;

import tablut.network.NetworkManager;
import tablut.view.HostGamePanel;
import tablut.view.MenuPrincipalView;
import tablut.view.GameBoardView;
import tablut.model.ModeleTablut;
import tablut.model.Joueur;

import java.io.IOException;

import javax.swing.*;

public class HostGameController {
    private HostGamePanel view;
    private MenuPrincipalView mainView;
    private GameBoardView gameBoardView;
    private ModeleTablut modele;
    private NetworkManager networkManager; // Instance partagée

    public HostGameController(HostGamePanel view, MenuPrincipalView mainView, GameBoardView gameBoardView, ModeleTablut modele) {
        this.view = view;
        this.mainView = mainView;
        this.gameBoardView = gameBoardView;
        this.modele = modele;
        this.networkManager = new NetworkManager(modele, gameBoardView); // Une seule instance
        initializeController();
    }

    private void initializeController() {
        // Bouton "Démarrer"
        view.getStartButton().addActionListener(e -> {
            String nomPartie = view.getGameNameField().getText().trim();

            if (nomPartie.isEmpty()) {
                JOptionPane.showMessageDialog(view, "Le nom de la partie ne peut pas être vide !", "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                // Nettoyage de l'ancienne vue
                mainView.getGeneralPanel().remove(gameBoardView);
                
                // Création des nouvelles instances
                ModeleTablut newModele = new ModeleTablut();
                GameBoardView newGameBoardView = new GameBoardView(newModele, "Hôte", "Invité");
                networkManager = new NetworkManager(newModele, newGameBoardView);
                
                // Configuration réseau
                networkManager.hostGame(nomPartie, 2121);
                
                // Ajout des nouveaux composants
                mainView.getGeneralPanel().add(newGameBoardView, "GameBoard");
                new GameBoardController(newModele, newGameBoardView, null, Joueur.BLANC, mainView, networkManager);
                
                // Affichage
                mainView.getCardLayout().show(mainView.getGeneralPanel(), "GameBoard");
                mainView.getGeneralPanel().revalidate();
                mainView.getGeneralPanel().repaint();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(view, "Erreur lors de l'hébergement : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Bouton "Retour"
        view.getBackButton().addActionListener(e -> {
            try {
                networkManager.close(); // Fermer proprement la connexion si elle existe
            } catch (IOException ex) {
                System.err.println("Erreur lors de la fermeture du NetworkManager : " + ex.getMessage());
            }
            mainView.getCardLayout().show(mainView.getGeneralPanel(), "MultiPlayer");
            mainView.getGeneralPanel().revalidate();
            mainView.getGeneralPanel().repaint();
        });
    }
}
