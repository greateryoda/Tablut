package tablut.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class MultiplayerPanel extends JPanel {
    private static final String[] BUTTON_LABELS = {
        "Connect to Host", "Connect to Client", "Local", "Back"
    };

    private final Image backgroundImage;
    private final Image leftImage;
    private final List<RoundedButton> buttons = new ArrayList<>();
    
    // Variables pour dessin de l'image mise à l'échelle
    private int scaledImageX = 0;
    private int scaledImageY = 0;
    private int scaledImageWidth = 0;
    private int scaledImageHeight = 0;

    public MultiplayerPanel() {
        // Charger les images
        URL backgroundUrl = getClass().getResource("/images/back_ground.jpg");
        backgroundImage = backgroundUrl != null ? new ImageIcon(backgroundUrl).getImage() : null;
        
        URL leftImageUrl = getClass().getResource("/images/Tablut_game.jpg");
        leftImage = leftImageUrl != null ? new ImageIcon(leftImageUrl).getImage() : null;

        setLayout(null);
        setOpaque(false);

        createButtons();
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                repositionComponents();
            }
        });
    }

    private void createButtons() {
        for (String label : BUTTON_LABELS) {
            RoundedButton button = createButton(label);
            buttons.add(button);
            add(button);
        }
    }

    private RoundedButton createButton(String text) {
        RoundedButton button = new RoundedButton(text);
        button.setFont(new Font("SansSerif", Font.PLAIN, 20));
        button.setBackground(Color.LIGHT_GRAY);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        return button;
    }

    private void repositionComponents() {
        int panelWidth = getWidth();
        int panelHeight = getHeight();

        // --- Position et taille de l'image à gauche ---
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

        // --- Positionnement des boutons à droite ---
        int buttonWidth = (int) (panelWidth * 0.18);     // 18% de la largeur
        int buttonHeight = (int) (panelHeight * 0.06);   // 6% de la hauteur
        int spacing = (int) (panelHeight * 0.030);       // espacement vertical

        // Calcul position verticale des boutons (centrés par rapport à l'espace restant)
        int totalButtonsHeight = buttons.size() * buttonHeight + (buttons.size() - 1) * spacing;
        int startY = (panelHeight - totalButtonsHeight) / 2;

        int buttonX = (int) (panelWidth * 0.69); // Position droite (69% de la largeur)

        for (int i = 0; i < buttons.size(); i++) {
            int y = startY + i * (buttonHeight + spacing);
            buttons.get(i).setBounds(buttonX, y, buttonWidth, buttonHeight);
        }

        repaint();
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
        int buttonWidth = (int) (panelWidth * 0.18);
        int buttonX = (int) (panelWidth * 0.69);

        // Titre principal
        String mainTitle = "MULTIPLAYER MODE";
        Font mainFont = new Font("SansSerif", Font.BOLD, 42);
        g2d.setFont(mainFont);
        FontMetrics fmMain = g2d.getFontMetrics(mainFont);
        int titleX = buttonX + (buttonWidth - fmMain.stringWidth(mainTitle)) / 2;
        g2d.setColor(Color.BLACK);
        g2d.drawString(mainTitle, titleX, 100);

        // Sous-titre
        String subTitle = "\"Challenge a Friend in the Frozen Lands\"";
        Font subFont = new Font("Papyrus", Font.ITALIC, 22);
        g2d.setFont(subFont);
        FontMetrics fmSub = g2d.getFontMetrics(subFont);
        int subTitleX = buttonX + (buttonWidth - fmSub.stringWidth(subTitle)) / 2;
        g2d.drawString(subTitle, subTitleX, 140);
    }

    public JButton getButton(String text) {
        for (RoundedButton button : buttons) {
            if (button.getText().equals(text)) {
                return button;
            }
        }
        return null;
    }
}