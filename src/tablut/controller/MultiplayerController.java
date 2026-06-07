package tablut.controller;

import tablut.view.MultiplayerPanel;
import tablut.view.MenuPrincipalView;
import tablut.view.PseudoInputPanel;
import tablut.view.GameBoardView;
import tablut.view.HostGamePanel;
import tablut.view.JoinGamePanel; // Ajout de l'import
import javax.swing.JButton;

public class MultiplayerController {
    private MultiplayerPanel view;
    private MenuPrincipalView mainView;
    private PseudoInputPanel pseudoInputPanel;
    private GameBoardView gameBoardView;
    private HostGamePanel hostGamePanel;
    private JoinGamePanel joinGamePanel; // Nouvelle référence

    public MultiplayerController(MultiplayerPanel view, MenuPrincipalView mainView, PseudoInputPanel pseudoInputPanel, 
                                 GameBoardView gameBoardView, HostGamePanel hostGamePanel, JoinGamePanel joinGamePanel) {
        this.view = view;
        this.mainView = mainView;
        this.pseudoInputPanel = pseudoInputPanel;
        this.gameBoardView = gameBoardView;
        this.hostGamePanel = hostGamePanel;
        this.joinGamePanel = joinGamePanel; // Initialisation
        initializeController();
    }

    private void initializeController() {
        JButton connectHostButton = view.getButton("Connect to Host");
        JButton connectClientButton = view.getButton("Connect to Client");
        JButton localButton = view.getButton("Local");
        JButton backButton = view.getButton("Back");

        if (connectHostButton != null) {
            connectHostButton.addActionListener(e -> {
                System.out.println("Connect to Host clicked");
                mainView.getCardLayout().show(mainView.getGeneralPanel(), "HostGame");
                mainView.getGeneralPanel().revalidate();
                mainView.getGeneralPanel().repaint();
                new HostGameController(hostGamePanel, mainView, gameBoardView, mainView.getModele());
            });
        }

        if (connectClientButton != null) {
            connectClientButton.addActionListener(e -> {
                System.out.println("Connect to Client clicked");
                // Afficher l'interface JoinGamePanel
                mainView.getCardLayout().show(mainView.getGeneralPanel(), "JoinGame");
                mainView.getGeneralPanel().revalidate();
                mainView.getGeneralPanel().repaint();
                // Initialiser le contrôleur pour JoinGamePanel
                new JoinGameController(joinGamePanel, mainView, gameBoardView, mainView.getModele());
            });
        }
        
        if (localButton != null) {
            localButton.addActionListener(e -> {
                System.out.println("Clic sur Local détecté");
                mainView.getCardLayout().show(mainView.getGeneralPanel(), "PseudoInput");
                mainView.getGeneralPanel().revalidate();
                mainView.getGeneralPanel().repaint();
                new PseudoInputController(pseudoInputPanel, mainView, gameBoardView);
            });
        }
        if (backButton != null) {
            backButton.addActionListener(e -> {
                mainView.getCardLayout().show(mainView.getGeneralPanel(), "MainMenu");
                mainView.getGeneralPanel().revalidate();
                mainView.getGeneralPanel().repaint();
            });
        }
    }
}
