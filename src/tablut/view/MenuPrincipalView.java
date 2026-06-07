package tablut.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;

import javax.swing.JPanel;

import tablut.controller.MenuController;
import tablut.model.ModeleTablut;

public class MenuPrincipalView extends JPanel {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel generalPanel = new JPanel(cardLayout);
    private final ModeleTablut modele = new ModeleTablut();

    private final MainMenuPanel mainMenuPanel = new MainMenuPanel();
    private final MultiplayerPanel multiplayerPanel = new MultiplayerPanel();
    private final PseudoInputPanel pseudoInputPanel = new PseudoInputPanel();
    private final GameBoardView gameBoardView = new GameBoardView(modele, "", "");
    private final LoadGamePanel loadGamePanel = new LoadGamePanel(modele);
    private final SinglePlayerPanel singlePlayerPanel = new SinglePlayerPanel();
    private final TopScoresPanel topScoresPanel = new TopScoresPanel();
    private final TutorialPanel tutorialPanel = new TutorialPanel();
    private final HostGamePanel hostGamePanel = new HostGamePanel();
    private final JoinGamePanel joinGamePanel = new JoinGamePanel();

    public MenuPrincipalView() {
        setLayout(new BorderLayout());
        generalPanel.add(mainMenuPanel, "MainMenu");
        generalPanel.add(multiplayerPanel, "MultiPlayer");
        generalPanel.add(pseudoInputPanel, "PseudoInput");
        generalPanel.add(gameBoardView, "GameBoard");
        generalPanel.add(loadGamePanel, "LoadGame");
        generalPanel.add(singlePlayerPanel, "SinglePlayer");
        generalPanel.add(tutorialPanel, "Tutorial");
        generalPanel.add(hostGamePanel, "HostGame");
        generalPanel.add(joinGamePanel, "JoinGame");
        generalPanel.add(topScoresPanel, "TopScores");

        add(generalPanel, BorderLayout.CENTER);

        new MenuController(this, mainMenuPanel, multiplayerPanel, pseudoInputPanel, gameBoardView, loadGamePanel,
                singlePlayerPanel, tutorialPanel, hostGamePanel, joinGamePanel,topScoresPanel ,modele);

        cardLayout.show(generalPanel, "MainMenu");
    }

    // Getters
    public CardLayout getCardLayout() { return cardLayout; }
    public JPanel getGeneralPanel() { return generalPanel; }
    public ModeleTablut getModele() { return modele; }
    public GameBoardView getGameBoardView() { return gameBoardView; }
    public HostGamePanel getHostGamePanel() { return hostGamePanel; }
    public JoinGamePanel getJoinGamePanel() { return joinGamePanel; }
}
