package tablut.view;

import javax.swing.ToolTipManager;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class IconButton extends JButton {
    private ImageIcon originalIcon;

    private final Color semiTransparentBlack = new Color(0, 0, 0, 190);
    private final Color opaqueBlack = new Color(0, 0, 0, 255);

    private final boolean corners;

    public IconButton(String iconPath, String tooltipText, boolean corners) {
        this.corners = corners;

        ToolTipManager.sharedInstance().setInitialDelay(200);
        try {
            this.originalIcon = new ImageIcon(getClass().getResource(iconPath));
            setIcon(originalIcon);
        } catch (Exception e) {
            System.err.println("Erreur de chargement de l'icône: " + e.getMessage());
            setText("Annuler");
        }

        setToolTipText(tooltipText);

        setOpaque(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBackground(semiTransparentBlack);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBackground(opaqueBlack);
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setBackground(semiTransparentBlack);
                repaint();
            }
        });
    }

    public ImageIcon getOriginalIcon() {
        return originalIcon;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(getBackground());

        if (corners) {
            int arc = Math.min(getWidth(), getHeight()) / 3;
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
        } else {
            g2.fillRect(0, 0, getWidth(), getHeight());
        }

        if (getIcon() != null) {
            Icon icon = getIcon();
            int x = (getWidth() - icon.getIconWidth()) / 2;
            int y = (getHeight() - icon.getIconHeight()) / 2;
            icon.paintIcon(this, g2, x, y);
        } else if (getText() != null && !getText().isEmpty()) {
            super.paintComponent(g2);
        }

        g2.dispose();
    }
}
