package game;

import javax.swing.*;
import java.awt.*;

public class MenuOverlay extends JPanel {

    private final JButton resumeButton;
    private final JButton checkpointsButton;
    private final JButton saveButton;
    private final JButton loadButton;
    private final JButton volumeButton;
    private final JButton difficultyButton;

    public MenuOverlay(Runnable onResume, Runnable onCheckpoints, Runnable onSave, Runnable onLoad,
                       Runnable onVolume, Runnable onDifficulty, String currentDifficulty) {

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

        box.setPreferredSize(new Dimension(360, 340));
        box.setLayout(new GridBagLayout());

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("MENU");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Monospaced", Font.BOLD, 28));

        c.gridy = 0;
        box.add(title, c);

        resumeButton = new JButton("RESUME");
        checkpointsButton = new JButton("CHECKPOINTS");
        saveButton = new JButton("SAVE GAME");
        loadButton = new JButton("LOAD LAST SAVE");
        volumeButton = new JButton("VOLUME");
        difficultyButton = new JButton("DIFFICULTY: " + currentDifficulty.toUpperCase());

        Font buttonFont = new Font("Monospaced", Font.BOLD, 16);
        resumeButton.setFont(buttonFont);
        checkpointsButton.setFont(buttonFont);
        saveButton.setFont(buttonFont);
        loadButton.setFont(buttonFont);
        volumeButton.setFont(buttonFont);
        difficultyButton.setFont(buttonFont);

        resumeButton.setFocusPainted(false);
        checkpointsButton.setFocusPainted(false);
        saveButton.setFocusPainted(false);
        loadButton.setFocusPainted(false);
        volumeButton.setFocusPainted(false);
        difficultyButton.setFocusPainted(false);

        resumeButton.addActionListener(e -> onResume.run());
        checkpointsButton.addActionListener(e -> onCheckpoints.run());
        saveButton.addActionListener(e -> onSave.run());
        loadButton.addActionListener(e -> onLoad.run());
        volumeButton.addActionListener(e -> onVolume.run());
        difficultyButton.addActionListener(e -> {
            onDifficulty.run();

            if (difficultyButton.getText().endsWith("EASY")) {
                difficultyButton.setText("DIFFICULTY: NORMAL");
            } else if (difficultyButton.getText().endsWith("NORMAL")) {
                difficultyButton.setText("DIFFICULTY: HARD");
            } else {
                difficultyButton.setText("DIFFICULTY: EASY");
            }
        });

        c.gridy = 1;
        box.add(resumeButton, c);

        c.gridy = 2;
        box.add(checkpointsButton, c);

        c.gridy = 3;
        box.add(saveButton, c);

        c.gridy = 4;
        box.add(loadButton, c);

        c.gridy = 5;
        box.add(volumeButton, c);

        c.gridy = 6;
        box.add(difficultyButton, c);

        add(box);
    }

    public void focusButton() {
        resumeButton.requestFocusInWindow();
    }
}