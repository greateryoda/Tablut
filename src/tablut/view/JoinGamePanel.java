package tablut.view;

import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.util.List;

public class JoinGamePanel extends JPanel {
    private Image backgroundImage;
    private Image leftImage;
    private int leftImageWidth = 500;
    private int leftImageHeight;

    private JList<String> partiesList;
    private DefaultListModel<String> listModel;
    private JButton joinButton;
    private JButton backButton;

    public JoinGamePanel() {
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
        JLabel titleLabel = new JLabel("JOIN A GAME");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 48));
        titleLabel.setForeground(Color.BLACK);
        titleLabel.setBounds(600, 50, 500, 50);
        add(titleLabel);

        // Subtitle
        JLabel subtitleLabel = new JLabel("\"Enter an online battle\"");
        subtitleLabel.setFont(new Font("Papyrus", Font.ITALIC, 24));
        subtitleLabel.setForeground(Color.BLACK);
        subtitleLabel.setBounds(650, 100, 400, 30);
        add(subtitleLabel);

        // List of available games
        JLabel listLabel = new JLabel("Available games:");
        listLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
        listLabel.setForeground(Color.BLACK);
        listLabel.setBounds(650, 150, 200, 25);
        add(listLabel);

        listModel = new DefaultListModel<>();
        partiesList = new JList<>(listModel);
        partiesList.setFont(new Font("SansSerif", Font.PLAIN, 16));
        partiesList.setBackground(new Color(255, 245, 220));
        partiesList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(partiesList);
        scrollPane.setBounds(650, 180, 300, 150);
        add(scrollPane);

        // Join Button
        RoundedButton joinButton = new RoundedButton("Join");
        joinButton.setBounds(750, 340, 200, 35);
        joinButton.setFont(new Font("SansSerif", Font.PLAIN, 18));
        joinButton.setBackground(Color.LIGHT_GRAY);
        joinButton.setForeground(Color.BLACK);
        joinButton.setFocusPainted(false);
        joinButton.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));
        add(joinButton);
        this.joinButton = joinButton;

        // Back Button
        RoundedButton backButton = new RoundedButton("Back");
        backButton.setBounds(750, 380, 200, 35);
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
    public JList<String> getPartiesList() {
        return partiesList;
    }

    public DefaultListModel<String> getListModel() {
        return listModel;
    }

    public JButton getJoinButton() {
        return joinButton;
    }

    public JButton getBackButton() {
        return backButton;
    }

    // Méthode pour mettre à jour la liste des parties
    public void updatePartiesList(List<String> parties) {
        listModel.clear();
        for (String partie : parties) {
            listModel.addElement(partie);
        }
    }
}
