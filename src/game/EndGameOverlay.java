package game;

import javax.swing.*;
import java.awt.*;

public class EndGameOverlay extends JPanel {

    private final JLabel titleLabel;
    private final JLabel scoreLabel;
    private final JLabel livesLabel;
    private final JLabel difficultyLabel;
    private final JButton restartButton;

    public EndGameOverlay(Runnable onRestart) {

        setOpaque(false);
        setLayout(new GridBagLayout());

        JPanel box = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(new Color(20, 20, 30, 220));
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(4));
                g2.drawRect(2, 2, getWidth() - 5, getHeight() - 5);
            }
        };

        box.setPreferredSize(new Dimension(420, 300));
        box.setLayout(new GridBagLayout());

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        titleLabel = new JLabel("GAME COMPLETE", SwingConstants.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Monospaced", Font.BOLD, 28));

        scoreLabel = new JLabel("Final Score: 0", SwingConstants.CENTER);
        scoreLabel.setForeground(Color.WHITE);
        scoreLabel.setFont(new Font("Monospaced", Font.BOLD, 18));

        livesLabel = new JLabel("Lives Left: 0", SwingConstants.CENTER);
        livesLabel.setForeground(Color.WHITE);
        livesLabel.setFont(new Font("Monospaced", Font.BOLD, 18));

        difficultyLabel = new JLabel("Difficulty: NORMAL", SwingConstants.CENTER);
        difficultyLabel.setForeground(Color.WHITE);
        difficultyLabel.setFont(new Font("Monospaced", Font.BOLD, 18));

        restartButton = new JButton("RESTART");
        restartButton.setFont(new Font("Monospaced", Font.BOLD, 18));
        restartButton.setFocusPainted(false);
        restartButton.addActionListener(e -> onRestart.run());

        c.gridy = 0;
        box.add(titleLabel, c);

        c.gridy = 1;
        box.add(scoreLabel, c);

        c.gridy = 2;
        box.add(livesLabel, c);

        c.gridy = 3;
        box.add(difficultyLabel, c);

        c.gridy = 4;
        box.add(restartButton, c);

        add(box);
    }

    public void setStats(int score, int lives, String difficulty) {
        scoreLabel.setText("Final Score: " + score);
        livesLabel.setText("Lives Left: " + lives);
        difficultyLabel.setText("Difficulty: " + difficulty.toUpperCase());
    }

    public void focusButton() {
        restartButton.requestFocusInWindow();
    }
}
