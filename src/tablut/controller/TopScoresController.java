package tablut.controller;

import javax.swing.JButton;

import tablut.view.MenuPrincipalView;
import tablut.view.TopScoresPanel;

public class TopScoresController{
    private TopScoresPanel view;
    private final MenuPrincipalView mainView;

    public TopScoresController(TopScoresPanel view, MenuPrincipalView mainView) {
        this.view = view;
        this.mainView = mainView;
        initializeController();
    }

    private void initializeController() {
        JButton backButton = view.getButton("Retour");

        if (backButton != null) {
            backButton.addActionListener(e -> goBackToMenu());
        }
    }

    private void goBackToMenu() {
        mainView.getCardLayout().show(mainView.getGeneralPanel(), "MainMenu");
    }
}