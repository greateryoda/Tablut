package tablut.view;

import javax.swing.*;
import java.awt.*;
import java.net.URL;
import tablut.model.Joueur;

public class HostGamePanel extends JPanel {
    private Image backgroundImage;
    private Image leftImage;
    private int leftImageWidth = 500;
    private int leftImageHeight;

    private JTextField gameNameField;
    private JRadioButton suedoButton;
    private JRadioButton moscoviteButton;
    private JButton startButton;
    private JButton backButton;

    public HostGamePanel() {
        // Charger l'image de fond
        URL backgroundUrl = getClass().getResource("/images/back_ground.jpg");
        if (backgroundUrl != null) {
            backgroundImage = new ImageIcon(backgroundUrl).getImage();
        } else {
            System.err.println("Image de fond non trouvée");
        }

        // Charger l'image à gauche
        URL leftImageUrl = getClass().getResource("/images/Tablut_game.jpg");
        if (leftImageUrl != null) {
            leftImage = new ImageIcon(leftImageUrl).getImage();
            int originalWidth = leftImage.getWidth(this);
            int originalHeight = leftImage.getHeight(this);
            if (originalWidth > 0 && originalHeight > 0) {
                leftImageHeight = (leftImageWidth * originalHeight) / originalWidth;
            } else {
                leftImageHeight = 400;
            }
        } else {
            System.err.println("Image gauche non trouvée");
        }

        setPreferredSize(new Dimension(1215, 620));
        setLayout(null);
        setOpaque(false);

        // Title
        JLabel titleLabel = new JLabel("HOST A GAME");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 48));
        titleLabel.setForeground(Color.BLACK);
        titleLabel.setBounds(600, 50, 500, 50);
        add(titleLabel);

        // Subtitle
        JLabel subtitleLabel = new JLabel("\"Create your online battle\"");
        subtitleLabel.setFont(new Font("Papyrus", Font.ITALIC, 24));
        subtitleLabel.setForeground(Color.BLACK);
        subtitleLabel.setBounds(650, 100, 400, 30);
        add(subtitleLabel);

        // Field for game name
        JLabel nameLabel = new JLabel("Game name:");
        nameLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
        nameLabel.setForeground(Color.BLACK);
        nameLabel.setBounds(650, 150, 150, 25);
        add(nameLabel);

        gameNameField = new JTextField("Game1");
        gameNameField.setFont(new Font("SansSerif", Font.PLAIN, 18));
        gameNameField.setBackground(new Color(255, 245, 220));
        gameNameField.setBounds(800, 150, 150, 25);
        add(gameNameField);

        // Start Button
        RoundedButton startButton = new RoundedButton("Start");
        startButton.setBounds(750, 300, 200, 35);
        startButton.setFont(new Font("SansSerif", Font.PLAIN, 18));
        startButton.setBackground(Color.LIGHT_GRAY);
        startButton.setForeground(Color.BLACK);
        startButton.setFocusPainted(false);
        startButton.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));
        add(startButton);
        this.startButton = startButton;

        // Back Button
        RoundedButton backButton = new RoundedButton("Back");
        backButton.setBounds(750, 340, 200, 35);
        backButton.setFont(new Font("SansSerif", Font.PLAIN, 18));
        backButton.setBackground(Color.LIGHT_GRAY);
        backButton.setForeground(Color.BLACK);
        backButton.setFocusPainted(false);
        backButton.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));
        add(backButton);
        this.backButton = backButton;

    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (backgroundImage != null) {
            g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }

        if (leftImage != null) {
            int y = (getHeight() - leftImageHeight) / 2;
            g2d.drawImage(leftImage, 50, y, leftImageWidth, leftImageHeight, this);
        }
    }

    // Getters
    public JTextField getGameNameField() {
        return gameNameField;
    }

    public Joueur getSide() {
        return suedoButton.isSelected() ? Joueur.BLANC : Joueur.NOIR;
    }

    public JButton getStartButton() {
        return startButton;
    }

    public JButton getBackButton() {
        return backButton;
    }
}
