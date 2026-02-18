package game;

import javax.swing.*;
import java.awt.*;

public class LevelCompleteOverlay extends JPanel {

    private final JLabel scoreLabel;
    private final JLabel livesLabel;
    private final JButton nextButton;

    public LevelCompleteOverlay(Runnable onNextLevel) {

        setOpaque(false);
        setLayout(new GridBagLayout());

        JPanel box = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g;

                // Dark transparent background
                g2.setColor(new Color(15, 15, 25, 210));
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Nice border colour (blue-ish)
                g2.setColor(new Color(120, 200, 255, 230));
                g2.setStroke(new BasicStroke(5));
                g2.drawRect(3, 3, getWidth() - 7, getHeight() - 7);
            }
        };

        box.setOpaque(false);
        box.setPreferredSize(new Dimension(420, 260));
        box.setLayout(new GridBagLayout());

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new Insets(10, 10, 10, 10);

        JLabel title = new JLabel("LEVEL COMPLETE!");
        title.setForeground(new Color(170, 255, 170)); // nicer green
        title.setFont(new Font("Monospaced", Font.BOLD, 34));

        c.gridy = 0;
        box.add(title, c);

        scoreLabel = new JLabel("Score: 0");
        scoreLabel.setForeground(Color.WHITE);
        scoreLabel.setFont(new Font("Monospaced", Font.BOLD, 18));

        c.gridy = 1;
        box.add(scoreLabel, c);

        livesLabel = new JLabel("Lives left: 0");
        livesLabel.setForeground(Color.WHITE);
        livesLabel.setFont(new Font("Monospaced", Font.BOLD, 18));

        c.gridy = 2;
        box.add(livesLabel, c);

        nextButton = new JButton("NEXT LEVEL");
        nextButton.setFont(new Font("Monospaced", Font.BOLD, 18));
        nextButton.setFocusPainted(false);

        nextButton.addActionListener(e -> {
            // Doesn't do anything yet — placeholder
            if (onNextLevel != null) {
                onNextLevel.run();
            }
        });

        c.gridy = 3;
        box.add(nextButton, c);

        add(box);
    }

    public void setStats(int score, int lives) {
        scoreLabel.setText("Score: " + score);
        livesLabel.setText("Lives left: " + lives);
    }

    public void focusButton() {
        nextButton.requestFocusInWindow();
    }
}