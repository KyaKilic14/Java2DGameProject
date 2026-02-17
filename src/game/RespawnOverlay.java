package game;

import javax.swing.*;
import java.awt.*;

public class RespawnOverlay extends JPanel {

    private final JButton respawnButton;

    public RespawnOverlay(Runnable onRespawn) {

        setOpaque(false);                 // lets the game view show behind it
        setLayout(new GridBagLayout());   // easy to centre the UI

        // Panel box that looks like a pixel popup
        JPanel box = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g;

                // simple "pixel UI" style box (dark background + thick border)
                g2.setColor(new Color(20, 20, 30, 220));
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(new Color(255, 255, 255, 220));
                g2.setStroke(new BasicStroke(4));
                g2.drawRect(2, 2, getWidth() - 5, getHeight() - 5);
            }
        };

        box.setPreferredSize(new Dimension(320, 180));
        box.setLayout(new GridBagLayout());

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.insets = new Insets(10, 10, 10, 10);

        JLabel title = new JLabel("YOU DIED");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Monospaced", Font.BOLD, 28));
        box.add(title, c);

        c.gridy++;

        respawnButton = new JButton("RESPAWN");
        respawnButton.setFont(new Font("Monospaced", Font.BOLD, 18));
        respawnButton.setFocusPainted(false);

        respawnButton.addActionListener(e -> onRespawn.run());

        box.add(respawnButton, c);

        add(box);
    }

    public void focusButton() {
        respawnButton.requestFocusInWindow();
    }
}