package tablut.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class PseudoInputPanel extends JPanel {
    private final Image backgroundImage;
    private final Image leftImage;
    private final List<Component> rightComponents = new ArrayList<>();
    
    private int scaledImageX = 0;
    private int scaledImageY = 0;
    private int scaledImageWidth = 0;
    private int scaledImageHeight = 0;
    
    private JTextField player1Field;
    private JTextField player2Field;
    private RoundedButton startGameButton;
    private RoundedButton backButton;

    public PseudoInputPanel() {
        // Charger les images
        URL backgroundUrl = getClass().getResource("/images/back_ground.jpg");
        backgroundImage = backgroundUrl != null ? new ImageIcon(backgroundUrl).getImage() : null;
        
        URL leftImageUrl = getClass().getResource("/images/Tablut_game.jpg");
        leftImage = leftImageUrl != null ? new ImageIcon(leftImageUrl).getImage() : null;

        setLayout(null);
        setOpaque(false);

        createRightComponents();
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                repositionComponents();
            }
        });
    }

    private void createRightComponents() {
        JLabel player1Label = new JLabel("Swedes:");
        player1Label.setFont(new Font("SansSerif", Font.PLAIN, 20));
        player1Label.setForeground(Color.BLACK);
        rightComponents.add(player1Label);

        player1Field = new JTextField("Swede");
        player1Field.setFont(new Font("SansSerif", Font.PLAIN, 18));
        rightComponents.add(player1Field);

        JLabel player2Label = new JLabel("Muscovites:");
        player2Label.setFont(new Font("SansSerif", Font.PLAIN, 20));
        player2Label.setForeground(Color.BLACK);
        rightComponents.add(player2Label);

        player2Field = new JTextField("Muscovite");
        player2Field.setFont(new Font("SansSerif", Font.PLAIN, 18));
        rightComponents.add(player2Field);

        // Boutons
        startGameButton = createStyledButton("Start Game", 20);
        rightComponents.add(startGameButton);

        backButton = createStyledButton("Back", 20);
        rightComponents.add(backButton);

        // Ajout des composants au panel
        for (Component comp : rightComponents) {
            add(comp);
        }
    }

    private void repositionComponents() {
        int panelWidth = getWidth();
        int panelHeight = getHeight();

        int imageX = (int) (panelWidth * 0.05);           // Marge gauche (5% de la largeur)
        int imageWidth = (int) (panelWidth * 0.45);       // L'image occupe 50% de la largeur

        int originalW = (leftImage != null) ? leftImage.getWidth(this) : 1;
        int originalH = (leftImage != null) ? leftImage.getHeight(this) : 1;

        int imageHeight = originalH * imageWidth / originalW; // Hauteur proportionnelle
        int imageY = (panelHeight - imageHeight) / 2;         // Centrée verticalement

        // Stockage pour l'affichage dans paintComponent
        this.scaledImageX = imageX;
        this.scaledImageY = imageY;
        this.scaledImageWidth = imageWidth;
        this.scaledImageHeight = imageHeight;

        int rightPanelX = (int) (panelWidth * 0.60); // Début de la zone droite (60% de la largeur)
        int rightPanelWidth = (int) (panelWidth * 0.35); // Largeur de la zone droite (35% de la largeur)
        int currentY = (int) (panelHeight * 0.3); // Position verticale de départ (30% de la hauteur)

        JLabel player1Label = (JLabel) rightComponents.get(0);
        player1Label.setBounds(rightPanelX, currentY, rightPanelWidth, 30);
        player1Field = (JTextField) rightComponents.get(1);
        player1Field.setBounds(rightPanelX, currentY + 30, rightPanelWidth, 30);
        currentY += 80;

        JLabel player2Label = (JLabel) rightComponents.get(2);
        player2Label.setBounds(rightPanelX, currentY, rightPanelWidth, 30);
        player2Field = (JTextField) rightComponents.get(3);
        player2Field.setBounds(rightPanelX, currentY + 30, rightPanelWidth, 30);
        currentY += 100;

        // Boutons
        int buttonWidth = (int) (rightPanelWidth * 0.8);
        int buttonHeight = 50;
        int buttonX = rightPanelX + (rightPanelWidth - buttonWidth) / 2;

        startGameButton = (RoundedButton) rightComponents.get(4);
        startGameButton.setBounds(buttonX, currentY, buttonWidth, buttonHeight);
        currentY += 70;

        backButton = (RoundedButton) rightComponents.get(5);
        backButton.setBounds(buttonX, currentY, buttonWidth, buttonHeight);

        repaint();
    }

    private RoundedButton createStyledButton(String text, int fontSize) {
        RoundedButton button = new RoundedButton(text);
        button.setFont(new Font("SansSerif", Font.PLAIN, fontSize));
        button.setBackground(Color.LIGHT_GRAY);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));
        return button;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Fond
        if (backgroundImage != null) {
            g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }

        // Image à gauche
        if (leftImage != null) {
            g2d.drawImage(leftImage, scaledImageX, scaledImageY, scaledImageWidth, scaledImageHeight, this);
        }

        // Titres
        int panelWidth = getWidth();
        int rightPanelX = (int) (panelWidth * 0.60);
        int rightPanelWidth = (int) (panelWidth * 0.35);

        // Titre principal
        String mainTitle = "ENTER PLAYER NAMES";
        Font mainFont = new Font("SansSerif", Font.BOLD, 42);
        g2d.setFont(mainFont);
        FontMetrics fmMain = g2d.getFontMetrics(mainFont);
        int titleX = rightPanelX + (rightPanelWidth - fmMain.stringWidth(mainTitle)) / 2;
        g2d.setColor(Color.BLACK);
        g2d.drawString(mainTitle, titleX, 100);

        // Sous-titre
        String subTitle = "\"Prepare for a Local Battle\"";
        Font subFont = new Font("Papyrus", Font.ITALIC, 24);
        g2d.setFont(subFont);
        FontMetrics fmSub = g2d.getFontMetrics(subFont);
        int subTitleX = rightPanelX + (rightPanelWidth - fmSub.stringWidth(subTitle)) / 2;
        g2d.drawString(subTitle, subTitleX, 140);
    }

    // Getters
    public JTextField getPlayer1Field() {
        return player1Field;
    }

    public JTextField getPlayer2Field() {
        return player2Field;
    }

    public JButton getButton(String text) {
        for (Component comp : getComponents()) {
            if (comp instanceof JButton && ((JButton) comp).getText().equals(text)) {
                return (JButton) comp;
            }
        }
        return null;
    }
}