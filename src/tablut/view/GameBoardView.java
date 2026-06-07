package tablut.view;

import javax.imageio.ImageIO;
import java.awt.event.ItemListener;
import java.awt.event.ItemEvent;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import tablut.model.*;
import tablut.model.IA.Move;
import tablut.network.NetworkManager;
import java.util.Map;
import java.util.HashMap;

public class GameBoardView extends JPanel implements Observateur {
    private ModeleTablut modele;
    private String player1Name;
    private String player2Name;
    private List<Object[]> casesPossibles;
    private Map<Image, Image> imageCache = new HashMap<>();
	private int cachedSize = -1;

    private Piece draggedPiece;
    private Move coupSuggere;
    private double draggedX, draggedY;
    private int draggedLigne, draggedColonne;
    private int animatedFromRow = -1, animatedFromCol = -1;
    private float animatedX, animatedY;

    private IconButton redoButton, newGameButton, saveGameButton, hintButton, undoButton, backButton;
    // private JCheckBox activateSwedishAI = new JCheckBox("Activer l'IA");
    // private JCheckBox activateMoscoviteAI = new JCheckBox("Activer l'IA");
    private JComboBox<String> swedishDifficultyComboBox;
    private JComboBox<String> moscoviteDifficultyComboBox;
    private static final Color BOIS_CLAIR = new Color(210, 180, 140);
    private static final Color BOIS_FONCE = new Color(139, 69, 19);
    private static final Color CASE_CENTRALE = new Color(150, 0, 0);
    private static final Color CASE_EVASION = new Color(119, 136, 153);

    private Image pionNoir, pionBlanc, roi, suedoisImage, moscoviteImage, backgroundImage, castle, trone, suedoisImageContour, moscoviteImageContour;
    private boolean useImages = true;

    private NetworkManager networkManager;

    private String messagePanneau = null; // Message à afficher dans le panneau ("Raichi !" ou "Tuichi !")
    private boolean panneauVisible = false; // Indique si le panneau doit être affiché
    private long panneauDebutTemps = 0; // Temps de début de l'affichage (en millisecondes)
    private static final long DUREE_PANNEAU = 1000; // Durée d'affichage (1 secondes)

    public GameBoardView(ModeleTablut modele, String player1Name, String player2Name) {
        this.modele = modele;
        this.player1Name = player1Name;
        this.player2Name = player2Name;
        this.modele.ajouterObservateur(this);
        this.casesPossibles = new ArrayList<>();

        initPanel();
        initButtons();
        loadImages();
        addComponentListener(new ComponentAdapter() {
            public void componentResized(ComponentEvent e) {
                repositionButtons();
                repaint();
            }
        });
        update();
    }

    public void setNetworkManager(NetworkManager networkManager) {
        this.networkManager = networkManager;
    }

    public void setAnimatedPiece(int fromRow, int fromCol, float x, float y) {
        this.animatedFromRow = fromRow;
        this.animatedFromCol = fromCol;
        this.animatedX = x;
        this.animatedY = y;
    }

    public void clearAnimatedPiece() {
        this.animatedFromRow = -1;
    }
    
    public NetworkManager getNetworkManager() {
        return networkManager;
    }

    private void initPanel() {
        setLayout(null);
        setOpaque(false);
    }

    private void initButtons() {
        backButton = createIconButton("/images/right-arrow-white.png", true, "Back to menu", true);
        undoButton = createIconButton("/images/UndoArrow.png", false, "Undo", true);
        redoButton = createIconButton("/images/RedoArrow.png", false, "Redo", true);
        newGameButton = createIconButton("/images/NewGameIcon.png", true, "New Game", true);
        saveGameButton = createIconButton("/images/SaveIcon.png", true, "Save game and return to menu", true);
        hintButton = createIconButton("/images/Light-Bulb.png", true, "Suggest a move", true);
                
        String[] difficulties = {"Human", "Easy AI", "Medium AI", "Hard AI"};
        swedishDifficultyComboBox = new JComboBox<>(difficulties);
        moscoviteDifficultyComboBox = new JComboBox<>(difficulties);

        add(swedishDifficultyComboBox);
        add(moscoviteDifficultyComboBox);
        add(backButton);
        add(undoButton);
        add(redoButton);
        add(newGameButton);
        add(saveGameButton);
        add(hintButton);
    }

    private IconButton createIconButton(String iconPath, boolean enabled, String soustitre, boolean corners) {
        IconButton button = new IconButton(iconPath, soustitre, corners);
        button.setEnabled(enabled);
        return button;
    }

    private void loadImages() {
	    try {
	        pionNoir = load("/images/NouveauPionNoir.png");
	        pionBlanc = load("/images/NouveauPionBlanc.png");
	        roi = load("/images/NouveauPionRoi.png");
	        suedoisImage = load("/images/SuedoisTablut.png");
	        moscoviteImage = load("/images/MoscoviteTablut.png");
            suedoisImageContour = load("/images/SuedoisTablutContour.png");
            moscoviteImageContour = load("/images/MoscoviteTablutContour.png");
            trone = load("/images/throne.png");
            castle = load("/images/castle.png");
	        URL bgUrl = getClass().getResource("/images/back_ground.jpg");
	        backgroundImage = bgUrl != null ? new ImageIcon(bgUrl).getImage() : null;
	    } catch (IOException e) {
	        System.err.println("Erreur de chargement d'image: " + e.getMessage());
	        useImages = false;
	    }
	}

    private Image load(String path) throws IOException {
	    return ImageIO.read(getClass().getResourceAsStream(path));
	}

    private void repositionButtons() {
        int offsetY = getCenteredOffsetY();
        int bottom = offsetY + 9 * getTileSize();
        int tileSize = getTileSize();
        int w = tileSize * 2;
        int h = (int)(tileSize * 0.9);
        int margin = tileSize / 2;
        
        int undoX = (getWidth() - w) / 2;
        int undoY = bottom + margin - 10;

        saveGameButton.setBounds(margin, undoY, w, h);
        hintButton.setBounds(undoX - w - margin, undoY, w, h);
        //undoButton.setBounds(undoX, undoY, w, h);
        //redoButton.setBounds(undoX + w + margin, undoY, w, h);
        // Vérifier si les boutons Annuler et Rejouer sont visibles avant de les repositionner
        // cacher button annuler
        if (undoButton.isVisible()) {
            undoButton.setBounds(undoX, undoY, w, h);
            scaleIconButton(undoButton, h);
        }
        if (redoButton.isVisible()) {
            redoButton.setBounds(undoX + w + margin, undoY, w, h);
            scaleIconButton(redoButton, h);
        }
        newGameButton.setBounds(getWidth() - (w + 50 + margin), undoY, w, h);
        backButton.setBounds(0, 0, tileSize, tileSize);

        scaleIconButton(undoButton, h);
        scaleIconButton(redoButton, h);
        scaleIconButton(hintButton, h);
        scaleIconButton(saveGameButton, h);
        scaleIconButton(newGameButton, h);
        scaleIconButton(backButton, h);
    }

    private void scaleIconButton(IconButton button, int targetHeight) {
        if (button == null) return;
        ImageIcon originalIcon = button.getOriginalIcon();
        if (originalIcon != null) {
            int iconSize = (int) (targetHeight * 0.8);
            Image scaledImage = originalIcon.getImage().getScaledInstance(iconSize, iconSize, Image.SCALE_SMOOTH);
            button.setIcon(new ImageIcon(scaledImage));
        }
    }

    private int getCenteredOffsetX() {
        return (getWidth() - (9 * getTileSize())) / 2;
    }

    private int getCenteredOffsetY() {
        return (getHeight() - (9 * getTileSize())) / 2;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        drawBackground(g2d);
        int offsetX = getCenteredOffsetX();
        int offsetY = getCenteredOffsetY();
        drawTitle(g2d, offsetY);
        drawBoard(g, offsetX, offsetY);
        drawHighlights(g, offsetX, offsetY);
        drawPieces(g, offsetX, offsetY);
        drawDraggedPiece(g);
        drawMessage(g, offsetY);
        drawCharacters(g2d, offsetX, offsetY);
        if (coupSuggere != null) {
            drawArrow(g2d, coupSuggere.ligneDepart, coupSuggere.colonneDepart,
                    coupSuggere.ligneArrivee, coupSuggere.colonneArrivee);
        }
        drawPanneau(g); // Ajouter l'appel pour dessiner le panneau
        positionnerCheckBoxes();
    }

    private void drawPanneau(Graphics g) {
        //if (!panneauVisible || messagePanneau == null) return;
        // Vérifier si le panneau doit être affiché et si Raichi ou Tuichi est toujours valide
        if (!panneauVisible || messagePanneau == null || 
            (!modele.isRaichi() && !modele.isTuichi())) {
            panneauVisible = false;
            messagePanneau = null;
            return;
        }
        // Vérifier si le délai d'affichage est écoulé
        long tempsEcoule = System.currentTimeMillis() - panneauDebutTemps;
        if (tempsEcoule > DUREE_PANNEAU) {
            panneauVisible = false;
            messagePanneau = null;
            return;
        }

        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Dimensions du panneau
        int panneauWidth = 200;
        int panneauHeight = 80;
        int panneauX = (getWidth() - panneauWidth) / 2;
        int panneauY = (getHeight() - panneauHeight) / 2;

        // Dessiner un rectangle semi-transparent
        g2d.setColor(new Color(0, 0, 0, 180)); // Noir semi-transparent
        g2d.fillRoundRect(panneauX, panneauY, panneauWidth, panneauHeight, 20, 20);

        // Dessiner une bordure blanche
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(panneauX, panneauY, panneauWidth, panneauHeight, 20, 20);

        // Dessiner le texte
        g2d.setFont(new Font("SansSerif", Font.BOLD, 24));
        g2d.setColor(Color.WHITE);
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(messagePanneau);
        int textHeight = fm.getAscent();
        int textX = panneauX + (panneauWidth - textWidth) / 2;
        int textY = panneauY + (panneauHeight + textHeight) / 2 - fm.getDescent();
        g2d.drawString(messagePanneau, textX, textY);

        g2d.dispose();
        repaint();
    }

    public void updateAICheckboxes(String swedishActive, String moscoviteActive) {
        // activateSwedishAI.setSelected(swedishActive);
        // activateMoscoviteAI.setSelected(moscoviteActive);
        // activateSwedishAI.setOpaque(false);
        // activateMoscoviteAI.setOpaque(false);
        // add(activateMoscoviteAI);    
        // add(activateSwedishAI);
        swedishDifficultyComboBox.setSelectedItem(swedishActive);
        moscoviteDifficultyComboBox.setSelectedItem(moscoviteActive);
    }
    
    private void drawBackground(Graphics2D g) {
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        } else {
            g.setColor(BOIS_CLAIR);
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    private void drawArrow(Graphics2D g2d, int startRow, int startCol, int endRow, int endCol) {
        int tileSize = getTileSize();
        int ox = getCenteredOffsetX();
        int oy = getCenteredOffsetY();

        int x1 = ox + startCol * tileSize + tileSize / 2;
        int y1 = oy + startRow * tileSize + tileSize / 2;
        int x2 = ox + endCol * tileSize + tileSize / 2;
        int y2 = oy + endRow * tileSize + tileSize / 2;

        // Paramètres
        int arrowHeadSize = tileSize / 2;
        double angle = Math.atan2(y2 - y1, x2 - x1);

        // Point d'arrêt de la ligne, reculé de arrowHeadSize
        int xLineEnd = (int) (x2 - arrowHeadSize * Math.cos(angle));
        int yLineEnd = (int) (y2 - arrowHeadSize * Math.sin(angle));

        // Dessiner la ligne jusqu'à l'arrière de la tête
        g2d.setColor(Color.RED);
        g2d.setStroke(new BasicStroke(6));
        g2d.drawLine(x1, y1, xLineEnd, yLineEnd);

        // Tête de flèche
        int xArrow1 = (int) (x2 - arrowHeadSize * Math.cos(angle - Math.PI / 6));
        int yArrow1 = (int) (y2 - arrowHeadSize * Math.sin(angle - Math.PI / 6));
        int xArrow2 = (int) (x2 - arrowHeadSize * Math.cos(angle + Math.PI / 6));
        int yArrow2 = (int) (y2 - arrowHeadSize * Math.sin(angle + Math.PI / 6));

        Polygon arrowHead = new Polygon();
        arrowHead.addPoint(x2, y2);         // pointe
        arrowHead.addPoint(xArrow1, yArrow1);
        arrowHead.addPoint(xArrow2, yArrow2);

        g2d.fill(arrowHead);
    }

    private void drawTitle(Graphics2D g, int offsetY) {
        int baseHeight = getHeight();
        int namesFontSize = Math.max(12, baseHeight / 32);

        // Coordonnées de référence
        int tileSize = getTileSize();
        int boardHeight = (int) (9 * tileSize * 0.75);
        int centerX = getCenteredOffsetX();
        int centerY = getCenteredOffsetY();

        // Coordonnées image gauche
        int img1Width = (int) (boardHeight * (605.0 / 908.0));
        int img1X = centerX - img1Width - 120;
        int imgY = centerY + (9 * tileSize - boardHeight) / 2;

        // Coordonnées image droite
        int img2Width = (int) (boardHeight * (408.0 / 612.0));
        int img2X = centerX + 9 * tileSize + 120;

        // Affichage du nom des joueurs au dessus de leurs images
        g.setFont(new Font("SansSerif", Font.PLAIN, namesFontSize));

        g.setColor(Color.white);
        drawCenteredText(g, player1Name + " (Swede)", img1X, img1Width, imgY - 10);
        g.setColor(Color.black);
        drawCenteredText(g, player2Name + " (Muscovite)", img2X, img2Width, imgY - 10);
    }

    private void drawCenteredText(Graphics2D g, String text, int x, int width, int y) {
        int textWidth = g.getFontMetrics().stringWidth(text);
        int textX = x + (width - textWidth) / 2;
        g.drawString(text, textX, y);
    }

    private void drawBoard(Graphics g, int ox, int oy) {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                setCaseColor(g, i, j);
                g.fillRect(ox + j * getTileSize(), oy + i * getTileSize(), getTileSize(), getTileSize());
                
                // Le trône
                if (i == 4 && j == 4 && trone != null) {
                    int tileSize = getTileSize();
                    int throneSize = (int)(tileSize * 0.65); // Taille pour être caché derrière la pièce
                    int throneX = ox + 4 * tileSize + (tileSize - throneSize)/2;
                    int throneY = oy + 4 * tileSize + (tileSize - throneSize)/2;
                    g.drawImage(trone, throneX, throneY, throneSize, throneSize, this);
                }
                
                /*if ((i == 0 || i == 8) && (j == 0 || j == 8)) {
                    drawCornerCross(g, ox + j * getTileSize(), oy + i * getTileSize(), getTileSize());
                }*/
                if ((i == 0 || i == 8) && (j == 0 || j == 8) && castle != null) {
                    int tileSize = getTileSize();
                    int castleSize = (int)(tileSize * 0.90); // taille du château
                    int castleX = ox + j * tileSize + (tileSize - castleSize) / 2;
                    int castleY = oy + i * tileSize + (tileSize - castleSize) / 2;
                    g.drawImage(castle, castleX, castleY, castleSize, castleSize, this);
                }

                
                g.setColor(Color.BLACK);
                g.drawRect(ox + j * getTileSize(), oy + i * getTileSize(), getTileSize(), getTileSize());   
            }
        }
    }


    private void setCaseColor(Graphics g, int i, int j) {
        if ((i == 0 || i == 8) && (j == 0 || j == 8)) g.setColor(BOIS_CLAIR);
        else g.setColor((i + j) % 2 == 0 ? BOIS_CLAIR : BOIS_FONCE);
    }

    private void drawHighlights(Graphics g, int ox, int oy) {
        int[] dep = modele.getDernierCoupDepart();
        int[] arr = modele.getDernierCoupArrivee();
        if (dep != null) drawHighlight(g, dep[0], dep[1], ox, oy, new Color(255, 255, 0, 100));
        if (arr != null) drawHighlight(g, arr[0], arr[1], ox, oy, new Color(0, 255, 0, 100));

        for (Object[] pos : casesPossibles) {
            int l = (int) pos[0], c = (int) pos[1];
            boolean isAttackable = (boolean) pos[2];
            int x = ox + c * getTileSize();
            int y = oy + l * getTileSize();
            int size = getTileSize();
            int thickness = Math.max(4, size / 10);
            int padding = size / 4;

            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
            g2d.setColor(isAttackable ? Color.RED : Color.WHITE);

            // Rail horizontal
            g2d.fillRect(x + padding, y + (size - thickness) / 2, size - 2 * padding, thickness);
            // Rail vertical
            g2d.fillRect(x + (size - thickness) / 2, y + padding, thickness, size - 2 * padding);

            g2d.dispose();
        }
    }

    private void drawHighlight(Graphics g, int i, int j, int ox, int oy, Color c) {
        g.setColor(c);
        g.fillRect(ox + j * getTileSize(), oy + i * getTileSize(), getTileSize(), getTileSize());
    }

	private void drawPieces(Graphics g, int ox, int oy) {
        int tileSize = getTileSize();
        int pieceSize = getPieceSize();
        int offset = (tileSize - pieceSize) / 2 + 1;
        
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                // Ne pas dessiner la pièce en cours de déplacement
                if (animatedFromRow != -1 && i == animatedFromRow && j == animatedFromCol) continue;
                if (draggedPiece != null && i == draggedLigne && j == draggedColonne) continue;
                
                Piece p = modele.getPiece(i, j);
                if (p != Piece.VIDE) {
                    int x = ox + j * tileSize + offset;
                    int y = oy + i * tileSize + offset;
                    drawPiece(g, p, x, y);
                }
            }
        }
        
        // Dessiner la pièce animée
        if (animatedFromRow != -1) {
            Piece p = modele.getPiece(animatedFromRow, animatedFromCol);
            if (p != Piece.VIDE) {
                int x = (int)(ox + animatedX * tileSize + offset);
                int y = (int)(oy + animatedY * tileSize + offset);
                drawPiece(g, p, x, y);
            }
        }
    }

	private void clearImageCache() {
	    imageCache.clear();
	}

	private Image getScaledImage(Image original, int size) {
	    if (cachedSize != size) {
	        clearImageCache();
	        cachedSize = size;
	    }
	    return imageCache.computeIfAbsent(original, 
	        img -> img.getScaledInstance(size, size, Image.SCALE_SMOOTH));
	}

	private void drawPiece(Graphics g, Piece p, int x, int y) {
        int pieceSize = getPieceSize();
        
        if (useImages) {
            Image img;
            switch (p) {
                case ROI:
                    img = roi;
                    break;
                case BLANCHE:
                    img = pionBlanc;
                    break;
                default:
                    img = pionNoir;
                    break;
            }
            Image scaledImg = getScaledImage(img, pieceSize);
            g.drawImage(scaledImg, x, y, null);
        } else {
            if (p == Piece.ROI) {
                g.setColor(Color.YELLOW);
            } else if (p == Piece.BLANCHE) {
                g.setColor(Color.WHITE);
            } else {
                g.setColor(Color.BLACK);
            }
            g.fillOval(x, y, pieceSize, pieceSize);
        }
    }

    private void drawDraggedPiece(Graphics g) {
        if (draggedPiece != null) {
            int pieceSize = getPieceSize();
            
            if (useImages) {
                Image img;
                switch (draggedPiece) {
                    case ROI:
                        img = roi;
                        break;
                    case BLANCHE:
                        img = pionBlanc;
                        break;
                    default:
                        img = pionNoir;
                        break;
                }
                Image scaledImg = getScaledImage(img, pieceSize);
                g.drawImage(scaledImg, 
                            (int) draggedX - pieceSize / 2, 
                            (int) draggedY - pieceSize / 2, 
                            null);
            } else {
                if (draggedPiece == Piece.ROI) {
                    g.setColor(Color.YELLOW);
                } else if (draggedPiece == Piece.BLANCHE) {
                    g.setColor(Color.WHITE);
                } else {
                    g.setColor(Color.BLACK);
                }
                g.fillOval((int) draggedX - pieceSize / 2, 
                           (int) draggedY - pieceSize / 2, 
                           pieceSize, pieceSize);
            }
        }
    }

    private void drawMessage(Graphics g, int oy) {
        int baseHeight = getHeight();
        int messageFontSize = Math.max(12, baseHeight / 30);
        g.setFont(new Font("SansSerif", Font.PLAIN, messageFontSize));

        int y = oy - messageFontSize - 5 + 10;
        FontMetrics fm = g.getFontMetrics();
        String msg;
        Color color;

        if (modele.isJeuTermine()) {
            if (modele.getGagnant() == null) {
                // Partie nulle (par répétition ou autre raison)
                color = Color.GRAY;
                msg = "Draw: move repetition";
            } else {
                boolean gagnantEstBlanc = modele.getGagnant() == Joueur.BLANC;
                color = gagnantEstBlanc ? Color.WHITE : Color.BLACK;
                msg = "Game over! Winner: " + (gagnantEstBlanc ? "White (" + player1Name + ")" : "Black (" + player2Name + ")");
            }
        } else {
            boolean joueurBlanc = modele.getJoueurActif() == Joueur.BLANC;
            color = joueurBlanc ? Color.WHITE : Color.BLACK;
            msg = "It's " + (joueurBlanc ? player1Name : player2Name) + "'s turn";
            if (networkManager != null) {
                boolean isLocalTurn = modele.getJoueurActif() == networkManager.getLocalPlayer();
                msg += isLocalTurn ? " (your turn)" : " (waiting)";
            }
        }

        int x = (getWidth() - fm.stringWidth(msg)) / 2;

        g.setColor(color);
        g.drawString(msg, x, y);
    }

    private void drawCharacters(Graphics2D g, int ox, int oy) {
        if (suedoisImage == null || moscoviteImage == null) return;
        int height = (int) (9 * getTileSize() * 0.75);

        int sw = (int) (height * (1024.0 / 1536.0));
        int sx = ox - sw - 120;
        int sy = oy + (9 * getTileSize() - height) / 2;

        int mw = (int) (height * (320.0 / 630.0));
        int mx = ox + 9 * getTileSize() + 120;
        int my = sy;

        Composite original = g.getComposite();

        if (modele.isJeuTermine()) {
            g.drawImage(suedoisImage, sx, sy, sw, height, this);
            g.drawImage(moscoviteImage, mx, my, mw, height, this);
        } else if (modele.getJoueurActif() == Joueur.BLANC) {
            g.drawImage(suedoisImageContour, sx, sy, sw, height, this);

            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
            g.drawImage(moscoviteImage, mx, my, mw, height, this);
        } else {
            g.drawImage(moscoviteImageContour, mx, my, mw, height, this);
            
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
            g.drawImage(suedoisImage, sx, sy, sw, height, this);
        }
        g.setComposite(original);
    }

    private void positionnerCheckBoxes() {
        int tileSize = getTileSize();
        int boardHeight = (int) (9 * tileSize * 0.75);
        int centerX = getCenteredOffsetX();
        int centerY = getCenteredOffsetY();

        int img1Width = (int) (boardHeight * (605.0 / 908.0));
        int img1X = centerX - img1Width - 120;
        int imgY = centerY + (9 * tileSize - boardHeight) / 2;

        int img2Width = (int) (boardHeight * (408.0 / 612.0));
        int img2X = centerX + 9 * tileSize + 120;

        int checkboxHeight = 25;
        int checkboxWidth = 100;
        int spacing = 5;

        // activateSwedishAI.setBounds(img1X + (img1Width - checkboxWidth) / 2, imgY + boardHeight + 5, checkboxWidth, checkboxHeight);
        // activateMoscoviteAI.setBounds(img2X + (img2Width - checkboxWidth) / 2, imgY + boardHeight + 5, checkboxWidth, checkboxHeight);
        swedishDifficultyComboBox.setBounds(
        img1X + (img1Width - checkboxWidth) / 2, imgY + boardHeight + 5,
        checkboxWidth+40,
        checkboxHeight
        );
        moscoviteDifficultyComboBox.setBounds(
        img2X + (img2Width - checkboxWidth) / 2,
        imgY + boardHeight + 5,
        checkboxWidth+40,
        checkboxHeight
        );
    }


    @Override
    public void update() {
        draggedPiece = null;
        coupSuggere = null;
        casesPossibles.clear();
        undoButton.setEnabled(modele.peutAnnuler());
        redoButton.setEnabled(modele.peutRejouer());

        if (networkManager != null) {
            boolean isLocalTurn = modele.getJoueurActif() == networkManager.getLocalPlayer();
            hintButton.setEnabled(isLocalTurn);
            // Cacher tous les boutons sauf backButton et hintButton en mode réseau
            undoButton.setVisible(false);
            redoButton.setVisible(false);
            newGameButton.setVisible(false);
            saveGameButton.setVisible(false);
            backButton.setVisible(true);
            hintButton.setVisible(true);
            // Cacher les combo box en mode réseau
            swedishDifficultyComboBox.setVisible(false);
            moscoviteDifficultyComboBox.setVisible(false);
        } else {
            // Afficher tous les boutons et combo box en mode local
            undoButton.setVisible(true);
            redoButton.setVisible(true);
            newGameButton.setVisible(true);
            saveGameButton.setVisible(true);
            backButton.setVisible(true);
            hintButton.setVisible(true);
            swedishDifficultyComboBox.setVisible(true);
            moscoviteDifficultyComboBox.setVisible(true);
        }

        if (!modele.isJeuTermine()) {
            if (modele.isTuichi()) {
                messagePanneau = "Tuichi !";
                panneauVisible = true;
                panneauDebutTemps = System.currentTimeMillis();
            } else if (modele.isRaichi()) {
                messagePanneau = "Raichi !";
                panneauVisible = true;
                panneauDebutTemps = System.currentTimeMillis();
            } else {
                panneauVisible = false;
                messagePanneau = null;
            }
        } else {
            panneauVisible = false;
            messagePanneau = null;
        }
        repaint();
    }
    
    public void setCasesPossibles(List<Object[]> c) {
        this.casesPossibles = c;
        repaint();
    }

    public List<Object[]> getCasesPossibles() {
        return casesPossibles;
    }

    public void setDraggedPiece(Piece p, int l, int c, double x, double y) {
        draggedPiece = p;
        draggedLigne = l;
        draggedColonne = c;
        draggedX = x;
        draggedY = y;
        repaint();
    }

    public void clearDraggedPiece() {
        draggedPiece = null;
        repaint();
    }

    public int getDraggedLigne() { return draggedLigne; }
    public int getDraggedColonne() { return draggedColonne; }
    public Piece getDraggedPiece() { return draggedPiece; }
    public JButton getHintButton() { return hintButton; }
    public JButton getBackButton() { return backButton; }
    public JButton getUndoButton() { return undoButton; }
    public JButton getRedoButton() { return redoButton; }
    public JButton getNewGameButton() { return newGameButton; }
    public JButton getSaveGameButton() { return saveGameButton; }
    // public JCheckBox getActivateSwedishAIButton() { return activateSwedishAI; }
    // public JCheckBox getActivateMoscoviteAIButton() { return activateMoscoviteAI; }
    public JComboBox<String> getSwedishDifficultyComboBox() { return swedishDifficultyComboBox; }
    public JComboBox<String> getMoscoviteDifficultyComboBox() { return moscoviteDifficultyComboBox; }
    public void setCoupSuggere(Move move) {
        this.coupSuggere = move;
        repaint(); // Pour redessiner la flèche
    }
    //getters pour les pseudos
    public String getPlayer1Name() { return player1Name; } 
    public String getPlayer2Name() {
        return player2Name;
    }

    // Getters pour les offsets et la taille des cases
    public int getOffsetX() {
        return getCenteredOffsetX();
    }

    public int getOffsetY() {
        return getCenteredOffsetY();
    }

    public int getTileSize() {
	    int sizeW = getWidth() / 12;
	    int sizeH = getHeight() / 12;
	    return Math.min(sizeW, sizeH);
	}

	public int getPieceSize() {
	    int newSize = (int) (getTileSize() * 0.8);
	    if (newSize != cachedSize) {
	        clearImageCache();
	    }
	    return newSize;
	}
}
