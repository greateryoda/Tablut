package tablut.view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import tablut.model.ModeleTablut;
import tablut.model.PartieResume;


public class LoadGamePanel extends JPanel {
    private Image backgroundImage;
    private Map<String, JButton> buttons = new HashMap<>();
    private List<PartieResume> parties = new ArrayList<>();
    private ModeleTablut modele; // Ajout du modèle pour accéder à GestionJeu


    private JScrollPane scrollPane;
    private JPanel contentPanel;
    private JButton backButton;

    public LoadGamePanel(ModeleTablut modele) {
        this.modele = modele;

        // Chargement de l'image de fond
        URL backgroundUrl = getClass().getResource("/images/back_ground.jpg");
        if (backgroundUrl != null) {
            backgroundImage = new ImageIcon(backgroundUrl).getImage();
        } else {
            System.err.println("Image de fond non trouvée");
        }

        setPreferredSize(new Dimension(1215, 620));
        setLayout(null);
        setOpaque(false);

        // Charger les parties sauvegardées
        chargerParties();

        // === Contenu du Scroll ===
        contentPanel = new JPanel();
        contentPanel.setLayout(null);
        int scrollWidth = 1000;
        int contentHeight = 0;
        int startY = 10;
        int gap = 20;
        int buttonHeight = 40;

        // Ajouter les boutons pour chaque partie
        for (int i = 0; i < parties.size(); i++) {
            PartieResume partie = parties.get(i);
            JButton loadButton = new JButton(partie.toString());
            loadButton.setBounds(10, startY + i * (buttonHeight + gap), scrollWidth - 20, buttonHeight);
            loadButton.setFont(new Font("SansSerif", Font.PLAIN, 16));
            loadButton.setActionCommand("LoadPartie_" + partie.getIdPartie());
            contentPanel.add(loadButton);
            buttons.put("LoadPartie_" + partie.getIdPartie(), loadButton);
            contentHeight = startY + (parties.size() * (buttonHeight + gap));
        }

        // Bouton "Retour"
        backButton = new JButton("Retour");
        backButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        backButton.setActionCommand("Back");
        buttons.put("Back", backButton);
        add(backButton);
        buttons.put("Back", backButton);

        contentPanel.setPreferredSize(new Dimension(scrollWidth, contentHeight + 70));

        // Création du ScrollPane
        scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        contentPanel.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setOpaque(false);  
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        // ScrollBar stylisée
        scrollPane.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(160, 160, 160);
                this.trackColor = new Color(240, 240, 240);
            }
        });

        add(scrollPane);

        // Recentrage dynamique du scrollPane
        addComponentListener(new java.awt.event.ComponentAdapter() {
        @Override
        public void componentResized(java.awt.event.ComponentEvent e) {
            int panelWidth = getWidth();
            int panelHeight = getHeight();

            int scrollWidth = 1000;
            int scrollHeight = 350;

            int scrollX = (panelWidth - scrollWidth) / 2;
            int scrollY = (panelHeight - scrollHeight) / 2;
            scrollPane.setBounds(scrollX, scrollY, scrollWidth, scrollHeight);

            int retourX = scrollX + (scrollWidth - 150) / 2;
            int retourY = scrollY + scrollHeight + 20;
            backButton.setBounds(retourX, retourY, 150, 40);
        }
    });
    } 

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (backgroundImage != null) {
            g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }

        // Titre centré
        int titleX = (getWidth() - g2d.getFontMetrics(new Font("SansSerif", Font.BOLD, 48)).stringWidth("LOAD GAME")) / 2;
        int titleY = 80;
        g2d.setFont(new Font("SansSerif", Font.BOLD, 48));
        g2d.setColor(Color.BLACK);
        g2d.drawString("LOAD GAME", titleX, titleY);

        // Sous-titre
        int subtitleY = titleY + 40;
        g2d.setFont(new Font("Papyrus", Font.ITALIC, 24));
        g2d.setColor(Color.BLACK);
        g2d.drawString("\" Resume your battle \"", titleX + 40, subtitleY);
    }

    // Charger les métadonnées des parties sauvegardées
    private void chargerParties() {
        parties = modele.getGestion().getPartiesResume();
        if (parties.isEmpty()) {
            System.err.println("Aucune partie sauvegardée trouvée");
        }
    }

    public Map<String, JButton> getButtons() {
        return buttons;
    }

    public JButton getButton(String key) {
        return buttons.get(key);
    }

    public List<PartieResume> getParties() {
        return parties;
    }
}