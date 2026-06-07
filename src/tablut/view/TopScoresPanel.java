package tablut.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.net.URL;
import java.util.*;
import java.awt.image.BufferedImage;

import org.json.JSONArray;
import org.json.JSONObject;
import tablut.model.Scores;

public class TopScoresPanel extends JPanel {

    private Image backgroundImage;
    private final Map<String, JButton> buttons = new HashMap<>();
    private JButton backButton;

    private JLabel titleLabel;
    private JLabel subtitle;
    private JLabel colJoueur;
    private JLabel colScore;

    private java.util.List<JLabel> joueursLabels = new ArrayList<>();
    private java.util.List<JLabel> scoresLabels = new ArrayList<>();

    public TopScoresPanel() {
        setLayout(null);
        setOpaque(false);

        URL backgroundUrl = getClass().getResource("/images/back_ground.jpg");
        if (backgroundUrl != null) {
            backgroundImage = new ImageIcon(backgroundUrl).getImage();
        }

        titleLabel = new JLabel("MEILLEURS JOUEURS", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Serif", Font.BOLD, 42));
        titleLabel.setForeground(Color.BLACK);
        add(titleLabel);

        subtitle = new JLabel("\" Know your ancient warriors. \"", SwingConstants.CENTER);
        subtitle.setFont(new Font("Papyrus", Font.ITALIC, 22));
        subtitle.setForeground(new Color(80, 60, 30));
        add(subtitle);

        colJoueur = new JLabel("Joueur", SwingConstants.LEFT);
        colScore = new JLabel("Score", SwingConstants.CENTER);

        Font headerFont = new Font("Papyrus", Font.BOLD, 26);
        colJoueur.setFont(headerFont);
        colScore.setFont(headerFont);
        colJoueur.setForeground(new Color(60, 40, 20));
        colScore.setForeground(new Color(60, 40, 20));
        add(colJoueur);
        add(colScore);

        JSONArray scoresArray = Scores.chargerScores();
        java.util.List<JSONObject> scoresList = new ArrayList<>();
        for (int i = 0; i < scoresArray.length(); i++) {
            scoresList.add(scoresArray.getJSONObject(i));
        }
        scoresList.sort((a, b) -> Integer.compare(b.getInt("score"), a.getInt("score")));

        int max = Math.min(5, scoresList.size());
        Font entryFont = new Font("Papyrus", Font.PLAIN, 28);

        ImageIcon icon1 = resizeIcon(new ImageIcon(getClass().getResource("/images/rank_1.png")), 50, 70);
        ImageIcon icon2 = resizeIcon(new ImageIcon(getClass().getResource("/images/rank_2.png")), 40, 50);
        ImageIcon icon3 = resizeIcon(new ImageIcon(getClass().getResource("/images/rank_3.png")), 40, 70);

        for (int i = 0; i < max; i++) {
            JSONObject obj = scoresList.get(i);
            String joueur = obj.getString("joueur");
            int score = obj.getInt("score");

            JLabel joueurLabel = new JLabel(joueur, SwingConstants.LEFT);
            JLabel scoreLabel = new JLabel(String.valueOf(score), SwingConstants.CENTER);

            if (i == 0) joueurLabel.setIcon(icon1);
            else if (i == 1) joueurLabel.setIcon(icon2);
            else if (i == 2) joueurLabel.setIcon(icon3);
            else joueurLabel.setIcon(new ImageIcon(new BufferedImage(50, 50, BufferedImage.TYPE_INT_ARGB)));

            joueurLabel.setFont(entryFont);
            scoreLabel.setFont(entryFont);
            joueurLabel.setForeground(new Color(60, 40, 20));
            scoreLabel.setForeground(new Color(60, 40, 20));
            joueurLabel.setHorizontalTextPosition(SwingConstants.RIGHT);
            joueurLabel.setIconTextGap(10);

            joueursLabels.add(joueurLabel);
            scoresLabels.add(scoreLabel);
            add(joueurLabel);
            add(scoreLabel);
        }

        backButton = new JButton("Retour");
        backButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        buttons.put("Retour", backButton);
        add(backButton);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int panelWidth = getWidth();
                int panelHeight = getHeight();

                int contentWidth = 600;
                int contentStartX = (panelWidth - contentWidth) / 2;
                int titleY = 40;
                int subtitleY = titleY + 50;
                int headersY = subtitleY + 40;
                int rowStartY = headersY + 40;

                titleLabel.setBounds(0, titleY, panelWidth, 50);
                subtitle.setBounds(0, subtitleY, panelWidth, 30);
                colJoueur.setBounds(contentStartX, headersY, contentWidth / 2, 30);
                colScore.setBounds(contentStartX + contentWidth / 2, headersY, contentWidth / 2, 30);

                for (int i = 0; i < joueursLabels.size(); i++) {
                    joueursLabels.get(i).setBounds(contentStartX, rowStartY + i * 50, contentWidth / 2, 40);
                    scoresLabels.get(i).setBounds(contentStartX + contentWidth / 2, rowStartY + i * 50, contentWidth / 2, 40);
                }

                int buttonWidth = 150;
                int buttonHeight = 40;
                backButton.setBounds((panelWidth - buttonWidth) / 2, panelHeight - buttonHeight - 40, buttonWidth, buttonHeight);
            }
        });
    }

    private ImageIcon resizeIcon(ImageIcon icon, int width, int height) {
        Image img = icon.getImage();
        Image resized = img.getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(resized);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }

    public JButton getButton(String name) {
        return buttons.get(name);
    }
}