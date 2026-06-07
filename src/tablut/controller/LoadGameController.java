package tablut.controller;

import tablut.view.LoadGamePanel;
import tablut.view.MenuPrincipalView;
import tablut.view.GameBoardView;
import tablut.model.ModeleTablut;
import tablut.model.Joueur;
import tablut.model.IA.IA;
import tablut.model.IA.IADifficile;
import tablut.model.IA.IAFacile;
import tablut.model.PartieResume; 

import javax.swing.JButton;
import java.io.File;
import java.nio.file.Files;
import org.json.JSONObject;

public class LoadGameController {
    private LoadGamePanel view;
    private MenuPrincipalView mainView;
    private ModeleTablut modele;
    private GameBoardView gameBoardView;

    public LoadGameController(LoadGamePanel view, MenuPrincipalView mainView, ModeleTablut modele, GameBoardView gameBoardView) {
        this.view = view;
        this.mainView = mainView;
        this.modele = modele;
        this.gameBoardView = gameBoardView;
        initializeController();
    }

    private void initializeController() {
        JButton backButton = view.getButton("Back");
        if (backButton != null) {
            backButton.addActionListener(e -> {
                System.out.println("Retour au menu principal depuis LoadGame");
                mainView.getCardLayout().show(mainView.getGeneralPanel(), "MainMenu");
            });
        }

        for (PartieResume partie : view.getParties()) {
            JButton loadButton = view.getButton("LoadPartie_" + partie.getIdPartie());
            if (loadButton != null) {
                loadButton.addActionListener(e -> {
                    try {
                        System.out.println("Chargement de la partie " + partie.getIdPartie());
                        chargerPartie(partie.getIdPartie());
                    } catch (Exception ex) {
                        System.err.println("Erreur lors du chargement de la partie : " + ex.getMessage());
                    }
                });
            }
        }
    }
        
    private void chargerPartie(int idPartie) throws Exception {
        File file = new File("res/data/partie_" + idPartie + ".json");
        if (!file.exists()) {
            throw new Exception("Fichier de partie non trouvé : " + file.getAbsolutePath());
        }
        System.out.println("Chargement du fichier : " + file.getAbsolutePath());

        String content = new String(Files.readAllBytes(file.toPath()));
        JSONObject json = new JSONObject(content);

        // Charge l’état du modèle
        modele.chargerDepuisJson(json);

        // Récupère les identifiants des joueurs
        String idJoueurBlanc = json.getString("idJoueurBlanc");
        String idJoueurNoir = json.getString("idJoueurNoir");

        // Variables pour gérer l’IA
        IA ia = null;
        Joueur iaSide = null;
        Joueur humanSide = null;

        // Vérifie si le joueur blanc est une IA
        if (idJoueurBlanc.contains("IA")) {
            System.out.println("Joueur blanc est une IA");
            String difficulte = extraireDifficulte(idJoueurBlanc);
            iaSide = Joueur.BLANC;
            humanSide = Joueur.NOIR;
            ia = creerIA(difficulte, modele, iaSide);
        }
        // Vérifie si le joueur noir est une IA
        else if (idJoueurNoir.contains("IA")) {
            System.out.println("Joueur noir est une IA");
            String difficulte = extraireDifficulte(idJoueurNoir);
            iaSide = Joueur.NOIR;
            humanSide = Joueur.BLANC;
            ia = creerIA(difficulte, modele, iaSide);
        } else {
            System.out.println("Les deux joueurs sont humains");
        }

        // Réutilise l'instance existante de gameBoard../src/View ou remplace-la correctement
        mainView.getGeneralPanel().remove(this.gameBoardView); // Supprime l'ancienne vue
        this.gameBoardView = new GameBoardView(modele, idJoueurBlanc, idJoueurNoir);
        mainView.getGeneralPanel().add(this.gameBoardView, "GameBoard");

        // Crée le contrôleur avec la nouvelle vue
        new GameBoardController(modele, this.gameBoardView, ia, humanSide, mainView, null);

        // Affiche la vue
        mainView.getCardLayout().show(mainView.getGeneralPanel(), "GameBoard");
        mainView.getGeneralPanel().revalidate();
        mainView.getGeneralPanel().repaint();
    }

    private String extraireDifficulte(String idJoueur) {
        int debut = idJoueur.indexOf('(') + 1;
        int fin = idJoueur.indexOf(')');
        if (debut > 0 && fin > debut) {
            System.out.println("Difficulté extraite : " + idJoueur.substring(debut, fin));
            return idJoueur.substring(debut, fin);
        }
        return "Facile"; 
    }

    // Crée l’IA selon la difficulté
    private IA creerIA(String difficulte, ModeleTablut modele, Joueur side) {
        switch (difficulte) {
            case "Facile":
                System.out.println("Création de l'IA Facile");
                return new IAFacile(modele, side);
            //case "Moyen":
                //return new IAMoyen(modele, side);
            case "Difficile":
                return new IADifficile(modele, side);
            default:
                return new IAFacile(modele, side);
        }
    }
}
