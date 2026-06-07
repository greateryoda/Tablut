package tablut.controller;

import javax.swing.JButton;

import tablut.model.ModeleTablut;
import tablut.view.GameBoardView;
import tablut.view.HostGamePanel;
import tablut.view.JoinGamePanel;
import tablut.view.LoadGamePanel;
import tablut.view.MainMenuPanel;
import tablut.view.MenuPrincipalView;
import tablut.view.MultiplayerPanel;
import tablut.view.PseudoInputPanel;
import tablut.view.SinglePlayerPanel;
import tablut.view.TopScoresPanel;
import tablut.view.TutorialPanel;

public class MenuController {
    private final MenuPrincipalView view;
    private final ModeleTablut modele;

    private final MainMenuPanel mainMenuPanel;
    private final MultiplayerPanel multiplayerPanel;
    private final PseudoInputPanel pseudoInputPanel;
    private final GameBoardView gameBoardView;
    private final LoadGamePanel loadGamePanel;
    private final SinglePlayerPanel singlePlayerPanel;
    private final TutorialPanel tutorialPanel;
    private final HostGamePanel hostGamePanel;
    private final JoinGamePanel joinGamePanel;
    private final TopScoresPanel topScoresPanel;

    private final SinglePlayerController singlePlayerController;
    private final MultiplayerController multiplayerController;
    private final LoadGameController loadGameController;
    private final TutorialController tutorialController;
    private final TopScoresController topScoresController;

    public MenuController(
        MenuPrincipalView view,
        MainMenuPanel mainMenuPanel,
        MultiplayerPanel multiplayerPanel,
        PseudoInputPanel pseudoInputPanel,
        GameBoardView gameBoardView,
        LoadGamePanel loadGamePanel,
        SinglePlayerPanel singlePlayerPanel,
        TutorialPanel tutorialPanel,
        HostGamePanel hostGamePanel,
        JoinGamePanel joinGamePanel,
        TopScoresPanel topScoresPanel,
        ModeleTablut modele) {

        this.view = view;
        this.modele = modele;

        this.mainMenuPanel = mainMenuPanel;
        this.multiplayerPanel = multiplayerPanel;
        this.pseudoInputPanel = pseudoInputPanel;
        this.gameBoardView = gameBoardView;
        this.loadGamePanel = loadGamePanel;
        this.singlePlayerPanel = singlePlayerPanel;
        this.tutorialPanel = tutorialPanel;
        this.hostGamePanel = hostGamePanel;
        this.joinGamePanel = joinGamePanel;
        this.topScoresPanel = topScoresPanel;

        // On instancie les controllers une seule fois (pour éviter de multiplier les actionlisteners)
        this.singlePlayerController = new SinglePlayerController(singlePlayerPanel, view, gameBoardView);
        this.multiplayerController = new MultiplayerController(multiplayerPanel, view, pseudoInputPanel, gameBoardView, hostGamePanel, joinGamePanel);
        this.loadGameController = new LoadGameController(loadGamePanel, view, modele, gameBoardView);
        this.tutorialController = new TutorialController(tutorialPanel, view);
        this.topScoresController = new TopScoresController(topScoresPanel, view);

        initializeController();
    }

    private void initializeController() {
        JButton singlePlayerButton = mainMenuPanel.getButton("Single Player");
        JButton multiPlayerButton = mainMenuPanel.getButton("Multiplayer");
        JButton loadGameButton = mainMenuPanel.getButton("Load Game");
        JButton tutorialButton = mainMenuPanel.getButton("Tutorial");
        JButton topScoresButton = mainMenuPanel.getButton("Top Scores");
        JButton exitButton = mainMenuPanel.getButton("Exit");

        if (singlePlayerButton != null) {
            singlePlayerButton.addActionListener(e -> switchTo("SinglePlayer"));
        }

        if (multiPlayerButton != null) {
            multiPlayerButton.addActionListener(e -> switchTo("MultiPlayer"));
        }

        if (loadGameButton != null) {
            loadGameButton.addActionListener(e -> switchTo("LoadGame"));
        }

        if (tutorialButton != null) {
            tutorialButton.addActionListener(e -> switchTo("Tutorial"));
        }

        if (topScoresButton != null) {
            topScoresButton.addActionListener(e -> switchTo("TopScores"));
        }

        if (exitButton != null) {
            exitButton.addActionListener(e -> System.exit(0));
        }
    }

    private void switchTo(String cardName) {
        view.getCardLayout().show(view.getGeneralPanel(), cardName);
        view.getGeneralPanel().revalidate();
        view.getGeneralPanel().repaint();
    }
}
