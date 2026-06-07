package tablut.controller;

import tablut.view.TutorialPanel;
import tablut.view.MenuPrincipalView;
import javax.swing.JButton;

public class TutorialController {
    private TutorialPanel view;
    private final MenuPrincipalView mainView;

    public TutorialController(TutorialPanel view, MenuPrincipalView mainView) {
        this.view = view;
        this.mainView = mainView;
        initializeController();
    }

    private void initializeController() {
        JButton nextButton = view.getButton("Suivant →");
        JButton prevButton = view.getButton("← Précédent");
        JButton backButton = view.getButton("Retour");

        if (nextButton != null) {
            nextButton.addActionListener(e -> nextPage());
        }

        if (prevButton != null) {
            prevButton.addActionListener(e -> previousPage());
        }

        if (backButton != null) {
            backButton.addActionListener(e -> goBackToMenu());
        }
    }


    private void nextPage() {
        view.setCurrentPage(view.getCurrentPage() + 1);
        view.updateText();
        view.repaint();
    }

    private void previousPage() {
        view.setCurrentPage(view.getCurrentPage() - 1);
        view.updateText();
        view.repaint();
    }

    private void goBackToMenu() {
        view.setCurrentPage(0);
        view.updateText();
        mainView.getCardLayout().show(mainView.getGeneralPanel(), "MainMenu");
    }
}
