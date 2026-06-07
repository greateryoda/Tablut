package tablut.view;

import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class TutorialPanel extends JPanel {
    private Image backgroundImage;

    private JTextArea textArea;
    private RoundedButton nextButton, prevButton, backButton;
    private int currentPage = 0;
    private final List<String> pages = new ArrayList<>();

    private JLabel titleIconLabel;
    private JLabel titleTextLabel;
    private final String[] titles = {
        "Objective of the Game",
        "Movement Rules",
        "Capture Rules",
        "End of the Game"
    };

    private String[] iconPaths = {
        "/images/target.png",
        "/images/right-arrow.png",
        "/images/swords.png",
        "/images/flag.png"
    };

    public TutorialPanel() {
        URL backgroundUrl = getClass().getResource("/images/back_ground.jpg");
        if (backgroundUrl != null) {
            backgroundImage = new ImageIcon(backgroundUrl).getImage();
        }

        setPreferredSize(Toolkit.getDefaultToolkit().getScreenSize());
        setLayout(new GridBagLayout()); // centre le contenu
        setOpaque(false);

        createPages();

        // Panel principal centré
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);

        // Titre (icône + texte)
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        titlePanel.setOpaque(false);

        titleIconLabel = new JLabel();
        titleTextLabel = new JLabel();
        titleTextLabel.setFont(new Font("Serif", Font.BOLD, 36));
        titlePanel.add(titleIconLabel);
        titlePanel.add(Box.createRigidArea(new Dimension(10, 0)));
        titlePanel.add(titleTextLabel);

        // Zone de texte
        textArea = new JTextArea();
        textArea.setFont(new Font("Serif", Font.PLAIN, 26));
        textArea.setWrapStyleWord(true);
        textArea.setLineWrap(true);
        textArea.setEditable(false);
        textArea.setOpaque(false);
        textArea.setForeground(Color.BLACK);
        textArea.setFocusable(false);

        // ScrollPane transparent
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Taille fixe confortable
        scrollPane.setPreferredSize(new Dimension(1000, 400));
        scrollPane.setMaximumSize(new Dimension(1000, 400));
        scrollPane.setMinimumSize(new Dimension(800, 300));

        // Boutons avec disposition fixe
        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 40, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setMaximumSize(new Dimension(600, 50)); // Taille fixe pour l'alignement
        buttonPanel.setPreferredSize(new Dimension(600, 50));

        prevButton = new RoundedButton("← Précédent");
        backButton = new RoundedButton("Retour");
        nextButton = new RoundedButton("Suivant →");

        Dimension buttonSize = new Dimension(160, 40); // largeur et hauteur des boutons
        prevButton.setPreferredSize(buttonSize);
        backButton.setPreferredSize(buttonSize);
        nextButton.setPreferredSize(buttonSize);

        // Wrappers pour garder l’alignement centré même si le bouton est invisible
        buttonPanel.add(wrapButton(prevButton));
        buttonPanel.add(wrapButton(backButton));
        buttonPanel.add(wrapButton(nextButton));

        // Ajouter tous les éléments au panneau centré
        centerPanel.add(titlePanel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        centerPanel.add(scrollPane);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        centerPanel.add(buttonPanel);


        add(centerPanel); // centré grâce à GridBagLayout

        updateText();
    }

    private void createPages() {
        pages.add(
            "\n" +
            "Tablut is an ancient Nordic strategy game dating back to the Viking era.\n" +
            "It pits two asymmetric sides against each other:\n" +
            "- The Swedes (defenders), who protect their King.\n" +
            "- The Muscovites (attackers), who are more numerous.\n" +
            "\n" +
            "Objective:\n" +
            "- The King must escape to one of the 4 fortress squares on the board.\n" +
            "- The Muscovites must capture the King by completely surrounding him."
        );

        pages.add(
            "\n" +
            "- All pieces move in straight lines, horizontally or vertically, like a rook in chess.\n" +
            "- They can move across multiple squares but cannot jump over other pieces.\n" +
            "\n" +
            "Restrictions:\n" +
            "- Only the King can enter the throne (center square). Other pieces may pass through the center square but cannot stop on it.\n" +
            "- Only the Swedes can enter the fortress squares (the 4 corners of the board).\n" +
            "\n" +
            "Draw condition:\n" +
            "- The game is declared a draw if the same sequence of 4 moves (2 Swedes moves, 2 Muscovites moves) is repeated 3 times in a row."
        );

        pages.add(
            "\n" +
            "- A piece is captured when it is surrounded on a straight line by two enemy pieces.\n" +
            "- Example: Muscovite - Swede - Muscovite ➜ the Swede is captured.\n" +
            "- A piece can move between two enemy pieces and won't be captured.\n" +
            "Special cases:\n" +
            "- The throne (center), the fortress squares, and the edges of the board serve as fixed positions that help surround and trap the King.\n" +
            "- When the King is on the throne, he must be surrounded on all 4 sides by enemies to be captured.\n" +
            "  Otherwise, 2 or 3 enemies may be enough to capture him, because the throne, the fortress squares, and the edges act as natural barriers that help to trap the King."
        );

        pages.add(
            "\n" +
            "Special endgame terminology:\n" +
            "- The King is said to be *raichi* when he is one move away from reaching a fortress square.\n" +
            "- The King is said to be *tuichu* when he is one move away from being captured.\n" +
            "\n" +
            "Victory conditions:\n" +
            "- The Swedes win if the King reaches one of the fortress squares.\n" +
            "- The Muscovites win if they manage to capture the King.\n" +
            "\n" +
            "Good luck!"
        );
    }

    private JPanel wrapButton(JButton button) {
        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        wrapper.setOpaque(false);
        wrapper.add(button);
        return wrapper;
    }

    public void updateText() {
        textArea.setText(pages.get(currentPage));
        prevButton.setVisible(currentPage > 0);
        nextButton.setVisible(currentPage < pages.size() - 1);
        backButton.setVisible(true);

        titleTextLabel.setText(titles[currentPage]);

        URL iconUrl = getClass().getResource(iconPaths[currentPage]);
        if (iconUrl != null) {
            ImageIcon icon = new ImageIcon(iconUrl);
            Image scaledIcon = icon.getImage().getScaledInstance(48, 48, Image.SCALE_SMOOTH);
            titleIconLabel.setIcon(new ImageIcon(scaledIcon));
        } else {
            titleIconLabel.setIcon(null);
        }
    }

    public RoundedButton getButton(String name) {
        switch (name) {
            case "Suivant →": return nextButton;
            case "← Précédent": return prevButton;
            case "Retour": return backButton;
            default: return null;
        }
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public void setCurrentPage(int page) {
        this.currentPage = page;
    }

    public int getTotalPages() {
        return pages.size();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (backgroundImage != null) {
            g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }
}
