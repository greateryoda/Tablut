package tablut.controller;

import tablut.view.GameBoardView;
import tablut.model.ModeleTablut;
import tablut.model.Joueur;
import tablut.model.IA.*;
import tablut.network.NetworkManager;

import java.io.IOException;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import tablut.view.MenuPrincipalView;
import javax.swing.Timer;

public class GameBoardController {
    private final ModeleTablut modele;
    private final GameBoardView view;
    private final IA ia;
    private final Joueur humanSide;
    private IA iaSuggestion;
    private IA iASuedois;
    private IA iAMoscovite;
    private boolean SwedishAI = false;
    private boolean MoscoviteAI = false;
    private boolean initialSwedishAI = false;
    private boolean initialMoscoviteAI = false;
    private String stateSwedish = "Human";
    private String stateMoscovite = "Human";
    private String initialstateSwedish = "Human";
    private String initialstateMoscovite = "Human";
    private final GameMouseHandler mouseHandler;
    private final PieceAnimator animator;

    private final NetworkManager networkManager;

    public GameBoardController(ModeleTablut modele, GameBoardView view, IA ia, Joueur humanSide, MenuPrincipalView menuView,NetworkManager networkManager) {
        this.modele = modele;
        this.view = view;
        this.ia = ia;
        this.humanSide = humanSide;
        this.networkManager = networkManager;
        this.mouseHandler = new GameMouseHandler(modele, view, this);
        this.animator = new PieceAnimator(modele, view);
        
        view.addMouseListener(mouseHandler);
        view.addMouseMotionListener(mouseHandler);
        
        defAiPlayer();
        initializeUIComponents(menuView);
        
        jouerTourIA();
        updateButtons();
    }

    private void initializeUIComponents(MenuPrincipalView menuView) {
        setupAIComboboxes();
        setupButtons(menuView);

        // On affiche la difficulté correcte dans les comboboxs
        JComboBox<String> swedishComboBox = view.getSwedishDifficultyComboBox();
        JComboBox<String> moscoviteComboBox = view.getMoscoviteDifficultyComboBox();

        if (swedishComboBox != null) {
            if (SwedishAI){    
                swedishComboBox.setSelectedItem(stateSwedish);
                System.out.println("initializeUIComponents: Le setSelectedItem est " + stateSwedish);
            }
        }

        if (moscoviteComboBox != null) {
            if (MoscoviteAI){
                moscoviteComboBox.setSelectedItem(stateMoscovite);
                System.out.println("initializeUIComponents: Le setSelectedItem est " + stateMoscovite);
            }
        }
        System.out.println(SwedishAI);
    }

    private void setupAIComboboxes() {
        // JCheckBox activateSwedishAI = view.getActivateSwedishAIButton();
        // JCheckBox activateMoscoviteAI = view.getActivateMoscoviteAIButton();
        JComboBox<String> swedishComboBox = view.getSwedishDifficultyComboBox();
        JComboBox<String> moscoviteComboBox = view.getMoscoviteDifficultyComboBox();

        // activateSwedishAI.addActionListener(e -> {
        //     if (activateSwedishAI.isSelected()){
        //         swedishComboBox.setVisible(true);
        //     } else {
        //         SwedishAI = false;
        //         swedishComboBox.setVisible(false);
        //     }
        // });

        // activateMoscoviteAI.addActionListener(e -> {
        //     if (activateMoscoviteAI.isSelected()) {
        //         moscoviteComboBox.setVisible(true);
        //     } else {
        //         MoscoviteAI = false;
        //         moscoviteComboBox.setVisible(false);
        //     }
        // });
        swedishComboBox.addActionListener(e -> {
            stateSwedish = (String) swedishComboBox.getSelectedItem();
            if (stateSwedish.equals("Human")){
                SwedishAI = false;
            } else {
                System.out.println(SwedishAI);
                SwedishAI = true;
                toggleSwedishAI(stateSwedish);
            }
            System.out.println("Etat suédois choisi et lancé : " + stateSwedish);
        });

        moscoviteComboBox.addActionListener(e -> {
            stateMoscovite = (String) moscoviteComboBox.getSelectedItem();
            if (stateMoscovite.equals("Human")){
                MoscoviteAI = false;
            } else {
                MoscoviteAI = true;
                toggleMoscoviteAI(stateMoscovite);
            }
            System.out.println("Etat moscovite choisi et lancé : " + stateMoscovite);
        });
    }

    private void toggleSwedishAI(String difficulty) {
        //SwedishAI = !SwedishAI;
        if (SwedishAI) {
            switch (difficulty) {
                case "Easy AI":
                    iASuedois = new IAFacile(modele, Joueur.BLANC);
                    break;
                case "Medium AI":
                    iASuedois = new IAMoyenne(modele, Joueur.BLANC);
                    break;
                case "Hard AI":
                    iASuedois = new IADifficile(modele, Joueur.BLANC);
                    break;
            }
            jouerTourIA();
        }
    }

    private void toggleMoscoviteAI(String difficulty) {
        //MoscoviteAI = !MoscoviteAI;
        if (MoscoviteAI) {
            switch (difficulty) {
                case "Easy AI":
                    iAMoscovite = new IAFacile(modele, Joueur.NOIR);
                    break;
                case "Medium AI":
                    iAMoscovite = new IAMoyenne(modele, Joueur.NOIR);
                    break;
                case "Hard AI":
                    iAMoscovite = new IADifficile(modele, Joueur.NOIR);
                    break;
            }
            jouerTourIA();
        }
    }

    private void setupButtons(MenuPrincipalView menuView) {
        view.getBackButton().addActionListener(e -> {
            arreterIA();
            menuView.getCardLayout().show(menuView.getGeneralPanel(), "MainMenu");
        });
        view.getHintButton().addActionListener(e -> showHint());
        view.getUndoButton().addActionListener(e -> undoMove());
        view.getRedoButton().addActionListener(e -> redoMove());
        view.getNewGameButton().addActionListener(e -> newGame());
        view.getSaveGameButton().addActionListener(e -> saveGame(menuView));
    }

    public void arreterIA() {
        SwedishAI = false;
        MoscoviteAI = false;
        iASuedois = null;
        iAMoscovite = null;
        animator.stopAnimation();
    }

    private void showHint() {
        iaSuggestion = new IADifficile(modele, modele.getJoueurActif());
        Move coupSuggere = iaSuggestion.suggererCoup();
        view.setCoupSuggere(coupSuggere);
    }

    private void undoMove() {
        animator.stopAnimation(); 
        if (MoscoviteAI == true || SwedishAI == true) {
            modele.annulerDeuxCoups();
            jouerTourIA();
        } else {
            modele.annulerCoup();
        }
        updateButtons();
    }

    private void redoMove() {
        if (MoscoviteAI == true || SwedishAI == true) {
            modele.rejouerDeuxCoups();
        } else {
            modele.rejouerCoup();
        }
        updateButtons();
    }

    private void newGame() {
        animator.stopAnimation();
        modele.nouvellePartie();
        // On reprend les choix d'IA
        SwedishAI = initialSwedishAI;
        MoscoviteAI = initialMoscoviteAI;
        stateSwedish = initialstateSwedish;
        stateMoscovite = initialstateMoscovite;
        view.updateAICheckboxes(stateSwedish, stateMoscovite);
        jouerTourIA();
    }

    private void saveGame(MenuPrincipalView menuView) {
        modele.sauvegarderPartie(view.getPlayer1Name(), view.getPlayer2Name());
        menuView.getCardLayout().show(menuView.getGeneralPanel(), "MainMenu");
    }

    public void jouerTourIA() {
        if (modele.isJeuTermine()) {
            verifierFinPartie();
            return;
        }

        // Vérifier si c'est le tour du joueur local
        if (networkManager != null && modele.getJoueurActif() != networkManager.getLocalPlayer()) {
            return; // Ne rien faire si ce n'est pas le tour du joueur local
        }

        // En mode réseau, ne pas faire jouer l'IA automatiquement si c'est un joueur humain distant
        if (networkManager != null) {
            // En réseau, seul le joueur local (humain ou IA) doit jouer
            // L'IA ne joue que si le joueur local EST l'IA
            if (SwedishAI && modele.getJoueurActif() == Joueur.BLANC && networkManager.getLocalPlayer() == Joueur.BLANC && iASuedois != null) {
                jouerCoupIAAvecAnimation(iASuedois);
            } else if (MoscoviteAI && modele.getJoueurActif() == Joueur.NOIR && networkManager.getLocalPlayer() == Joueur.NOIR && iAMoscovite != null) {
                jouerCoupIAAvecAnimation(iAMoscovite);
            }
            // Sinon, attendre que l'autre joueur envoie son mouvement via le réseau
            return;
        }

        // Mode local - jouer le coup de l'IA avec animation
        if (SwedishAI && modele.getJoueurActif() == Joueur.BLANC && iASuedois != null) {
            jouerCoupIAAvecAnimation(iASuedois);
        } else if (MoscoviteAI && modele.getJoueurActif() == Joueur.NOIR && iAMoscovite != null) {
            jouerCoupIAAvecAnimation(iAMoscovite);
        }
    }

    private void jouerCoupIAAvecAnimation(IA iaJoueur) {
        Move coupIA = iaJoueur.suggererCoup();

        if (coupIA == null) {
            return;
        }
        
        animator.animatePiece(
            coupIA.ligneDepart, 
            coupIA.colonneDepart, 
            coupIA.ligneArrivee, 
            coupIA.colonneArrivee,
            () -> {
                if (iaJoueur instanceof IADifficile) {
                    ((IADifficile) iaJoueur).setDernierCoup(coupIA);
                } else if (iaJoueur instanceof IAFacile) {
                    ((IAFacile) iaJoueur).setDernierCoup(coupIA);
                } else if (iaJoueur instanceof IAMoyenne) {
                    ((IAMoyenne) iaJoueur).setDernierCoup(coupIA);
                }
                
                // Envoyer le mouvement au joueur adverse si en mode réseau
                if (networkManager != null) {
                    networkManager.sendMove(coupIA.ligneDepart, coupIA.colonneDepart, 
                                          coupIA.ligneArrivee, coupIA.colonneArrivee);
                }
                
                verifierFinPartie();
                
                // Si le jeu n'est pas terminé et que l'autre joueur est aussi une IA, programmer le prochain coup
                if (!modele.isJeuTermine()) {
                    Joueur prochain = modele.getJoueurActif();
                    if ((prochain == Joueur.BLANC && SwedishAI) || (prochain == Joueur.NOIR && MoscoviteAI)) {
                        scheduleNextAIMove();
                    }
                }
            }
        );
    }

    private void scheduleNextAIMove() {
        javax.swing.Timer timer = new javax.swing.Timer(500, e -> {
            if (!modele.isJeuTermine()) {
                jouerTourIA();
            }
        });
        timer.setRepeats(false);
        timer.start();
    }

    public String getSwedishDifficultyText() {
        if (ia instanceof IAFacile) return "Easy AI";
        else if (ia instanceof IADifficile) return "Hard AI";
        else if (ia instanceof IAMoyenne) return "Medium AI";
        else return "Human";
    }

    public NetworkManager getNetworkManager() {
        return networkManager;
    }

    public String getMoscoviteDifficultyText() {
        if (ia instanceof IAFacile) return "Easy AI";
        else if (ia instanceof IADifficile) return "Hard AI";
        else if (ia instanceof IAMoyenne) return "Medium AI";
        else return "Human";
    }

    private void defAiPlayer() {

        if (humanSide == Joueur.BLANC && ia!=null) {
            System.out.println("ON RENTRE");
            stateSwedish = "Human";
            stateMoscovite = getMoscoviteDifficultyText();
            
            MoscoviteAI = true;
            initialMoscoviteAI = true;
            iAMoscovite = ia;

            System.out.println(stateSwedish + " " + stateMoscovite);
        } else if (humanSide == Joueur.NOIR && ia!=null) {
            System.out.println("ON RENTRE");
            stateMoscovite = "Human";
            stateSwedish = getSwedishDifficultyText();

            SwedishAI = true;
            initialSwedishAI = true;
            iASuedois = ia;
            System.out.println(stateSwedish + " " + stateMoscovite);
        }
        initialstateMoscovite = stateMoscovite;
        initialstateSwedish = stateSwedish;
    }

    private void updateButtons() {
        boolean isLocalTurn = networkManager == null || modele.getJoueurActif() == networkManager.getLocalPlayer();

        if (ia != null) {
            view.getUndoButton().setEnabled(modele.peutAnnulerDeuxCoups());
            view.getRedoButton().setEnabled(modele.peutRejouerDeuxCoups());
        } else {
            view.getUndoButton().setEnabled(modele.peutAnnuler());
            view.getRedoButton().setEnabled(modele.peutRejouer());
        }
        view.getHintButton().setEnabled(isLocalTurn);
        view.getSaveGameButton().setEnabled(true);
        view.getNewGameButton().setEnabled(true);
        view.getBackButton().setEnabled(true);
    }

    private void verifierFinPartie() {
        if (modele.isJeuTermine()) {
            String idJoueurBlanc = view.getPlayer1Name();
            String idJoueurNoir = view.getPlayer2Name();
            String joueur = (humanSide == Joueur.BLANC) ? idJoueurBlanc : idJoueurNoir;
            modele.enregistrerScore(joueur, ia, humanSide, idJoueurBlanc, idJoueurNoir);
        }
    }
    
    public boolean isSwedishAI() {
        return SwedishAI;
    }

    public boolean isMoscoviteAI() {
        return MoscoviteAI;
    }
}