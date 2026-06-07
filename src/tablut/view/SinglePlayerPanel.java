package tablut.view;

import javax.swing.*;
import tablut.model.Joueur;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class SinglePlayerPanel extends JPanel {
    private final Image backgroundImage;
    private final Image leftImage;
    private final List<Component> rightComponents = new ArrayList<>();
    
    // Variables pour dessin de l'image mise à l'échelle
    private int scaledImageX = 0;
    private int scaledImageY = 0;
    private int scaledImageWidth = 0;
    private int scaledImageHeight = 0;
    
    // Composants
    private JTextField idField;
    private JRadioButton suedoButton;
    private JRadioButton moscoviteButton;
    private RoundedButton facileButton;
    private RoundedButton moyenButton;
    private RoundedButton difficileButton;
    private RoundedButton startButton;
    private RoundedButton backButton;
    private RoundedButton selectedDifficultyButton;

    public SinglePlayerPanel() {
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
        // Champ ID
        JLabel idLabel = new JLabel("Your username:");
        idLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
        idLabel.setForeground(Color.BLACK);
        rightComponents.add(idLabel);

        idField = new JTextField("Player"); 
        idField.setFont(new Font("SansSerif", Font.PLAIN, 18));
        idField.setBackground(new Color(255, 245, 220));
        rightComponents.add(idField);

        // Choix du côté
        JLabel sideLabel = new JLabel("Choose your side");
        sideLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
        sideLabel.setForeground(Color.BLACK);
        rightComponents.add(sideLabel);

        suedoButton = new JRadioButton("Swedes");
        moscoviteButton = new JRadioButton("Muscovites");
        suedoButton.setSelected(true);
        suedoButton.setFont(new Font("SansSerif", Font.PLAIN, 14));
        moscoviteButton.setFont(new Font("SansSerif", Font.PLAIN, 14));
        suedoButton.setForeground(Color.BLACK);
        moscoviteButton.setForeground(Color.BLACK);
        suedoButton.setOpaque(false);
        moscoviteButton.setOpaque(false);
        ButtonGroup sideGroup = new ButtonGroup();
        sideGroup.add(suedoButton);
        sideGroup.add(moscoviteButton);
        rightComponents.add(suedoButton);
        rightComponents.add(moscoviteButton);

        // Choix de la difficulté
        JLabel diffLabel = new JLabel("Difficulty level:");
        diffLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
        diffLabel.setForeground(Color.BLACK);
        rightComponents.add(diffLabel);

        facileButton = createStyledButton("Easy");
        moyenButton = createStyledButton("Medium");
        difficileButton = createStyledButton("Hard");
        rightComponents.add(facileButton);
        rightComponents.add(moyenButton);
        rightComponents.add(difficileButton);

        // Boutons
        startButton = createStyledButton("Start Game");
        rightComponents.add(startButton);

        backButton = createStyledButton("Back");
        rightComponents.add(backButton);

        // Ajout des composants au panel
        for (Component comp : rightComponents) {
            add(comp);
        }

        // Sélection par défaut
        facileButton.doClick();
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

        // --- Positionnement des composants à droite ---
        int rightPanelX = (int) (panelWidth * 0.60); // Début de la zone droite (60% de la largeur)
        int rightPanelWidth = (int) (panelWidth * 0.35); // Largeur de la zone droite (35% de la largeur)
        int currentY = (int) (panelHeight * 0.25); // Position verticale de départ (20% de la hauteur)

        // Champ ID
        JLabel idLabel = (JLabel) rightComponents.get(0);
        idLabel.setBounds(rightPanelX, currentY, 160, 25);
        idField = (JTextField) rightComponents.get(1);
        idField.setBounds(rightPanelX + 150, currentY, 200, 25);
        currentY += 40;

        // Choix du côté
        JLabel sideLabel = (JLabel) rightComponents.get(2);
        sideLabel.setBounds(rightPanelX, currentY, 200, 25);
        suedoButton = (JRadioButton) rightComponents.get(3);
        suedoButton.setBounds(rightPanelX + 200, currentY, 100, 25);
        moscoviteButton = (JRadioButton) rightComponents.get(4);
        moscoviteButton.setBounds(rightPanelX + 200, currentY + 25, 110, 25);
        currentY += 60;

        // Choix de la difficulté
        JLabel diffLabel = (JLabel) rightComponents.get(5);
        diffLabel.setBounds(rightPanelX, currentY, 200, 25);
        facileButton = (RoundedButton) rightComponents.get(6);
        facileButton.setBounds(rightPanelX + 200, currentY, 100, 30);
        moyenButton = (RoundedButton) rightComponents.get(7);
        moyenButton.setBounds(rightPanelX + 310, currentY, 100, 30);
        difficileButton = (RoundedButton) rightComponents.get(8);
        difficileButton.setBounds(rightPanelX + 420, currentY, 100, 30);
        currentY += 60;

        // Boutons
        int buttonWidth = (int) (rightPanelWidth * 0.7);
        int buttonHeight = 35;
        int buttonX = rightPanelX + (rightPanelWidth - buttonWidth) / 2;

        startButton = (RoundedButton) rightComponents.get(9);
        startButton.setBounds(buttonX, currentY, buttonWidth, buttonHeight);
        currentY += 50;

        backButton = (RoundedButton) rightComponents.get(10);
        backButton.setBounds(buttonX, currentY, buttonWidth, buttonHeight);

        repaint();
    }

    private RoundedButton createStyledButton(String text) {
        RoundedButton button = new RoundedButton(text);
        button.setFont(new Font("SansSerif", Font.PLAIN, 18));
        button.setBackground(Color.LIGHT_GRAY);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button != selectedDifficultyButton) {
                    button.setBackground(new Color(200, 200, 200));
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (button != selectedDifficultyButton) {
                    button.setBackground(Color.LIGHT_GRAY);
                }
            }
        });

        button.addActionListener(e -> {
            if (selectedDifficultyButton != null && selectedDifficultyButton != button) {
                selectedDifficultyButton.setBackground(Color.LIGHT_GRAY);
                selectedDifficultyButton.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));
            }
            selectedDifficultyButton = button;
            button.setBackground(new Color(150, 150, 150));
            button.setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));
        });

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
        String mainTitle = "SINGLE PLAYER";
        Font mainFont = new Font("SansSerif", Font.BOLD, 48);
        g2d.setFont(mainFont);
        FontMetrics fmMain = g2d.getFontMetrics(mainFont);
        int titleX = rightPanelX + (rightPanelWidth - fmMain.stringWidth(mainTitle)) / 2;
        g2d.setColor(Color.BLACK);
        g2d.drawString(mainTitle, titleX, 100);

        // Sous-titre
        String subTitle = "\"Conquer the Board Alone\"";
        Font subFont = new Font("Papyrus", Font.ITALIC, 24);
        g2d.setFont(subFont);
        FontMetrics fmSub = g2d.getFontMetrics(subFont);
        int subTitleX = rightPanelX + (rightPanelWidth - fmSub.stringWidth(subTitle)) / 2;
        g2d.drawString(subTitle, subTitleX, 140);
    }

    // Méthodes d'accès aux composants et données
    public JButton getButton(String text) {
        for (Component comp : getComponents()) {
            if (comp instanceof JButton && ((JButton) comp).getText().equals(text)) {
                return (JButton) comp;
            }
        }
        return null;
    }

    public String getUserId() {
        return idField.getText().trim();
    }

    public Joueur getSide() {
        return suedoButton.isSelected() ? Joueur.BLANC : Joueur.NOIR;
    }

    public void addFacileListener(ActionListener listener) {
        facileButton.addActionListener(listener);
    }

    public void addMoyenListener(ActionListener listener) {
        moyenButton.addActionListener(listener);
    }

    public void addDifficileListener(ActionListener listener) {
        difficileButton.addActionListener(listener);
    }

    public void addStartListener(ActionListener listener) {
        startButton.addActionListener(listener);
    }

    public void addBackListener(ActionListener listener) {
        backButton.addActionListener(listener);
    }
}