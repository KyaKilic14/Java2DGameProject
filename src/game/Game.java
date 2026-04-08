package game;

import city.cs.engine.*;
import city.cs.engine.StepEvent;
import city.cs.engine.StepListener;
import org.jbox2d.common.Vec2;

import javax.swing.JFrame;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.Graphics2D;
import java.awt.Font;
import java.awt.Color;
import java.awt.Image;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import javax.swing.JOptionPane;

import java.util.ArrayList;
import java.io.ObjectOutputStream;
import java.io.ObjectInputStream;
import java.io.FileOutputStream;
import java.io.FileInputStream;
import java.io.IOException;

public class Game {

    private RespawnOverlay respawnOverlay;
    private boolean waitingToRespawn = false;
    private LevelCompleteOverlay levelCompleteOverlay;
    private EndGameOverlay endGameOverlay;
    private GameView view;
    private JFrame frame;
    private MenuOverlay menuOverlay;
    private GameLevel currentLevel;
    private boolean switchingLevel = false;
    private ArrayList<String> collectedCoinIDs = new ArrayList<>();
    private String difficulty = "Normal";
    public static boolean soundMuted = false;
    private ArrayList<GameState> checkpointStates = new ArrayList<>();
    private ArrayList<String> checkpointLabels = new ArrayList<>();

    public Game() {

        // Create the first level.
        currentLevel = new Level1(this);
        GameLevel level = currentLevel;

        // Set gravity for the current level.
        level.setGravity(20f);

        // Build the game window and view.
        frame = getJFrame(level);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationByPlatform(true);
        frame.setResizable(false);
        frame.pack();
        frame.setVisible(true);



        // Give keyboard focus to the game view.
        if (view != null) {
            view.requestFocusInWindow();
        }

        // Debug viewer shows hitboxes during testing.
        // JFrame debugView = new DebugViewer(level, 500, 500);

        // Start the physics simulation.
        level.start();
    }

    // Builds the main game window for the current level.
    private JFrame getJFrame(GameLevel level) {

        // Get the level player.
        summonWizard hero1 = level.player;
        // Attach player collision listeners.
        hero1.addCollisionListener(new LandingListener(hero1));
        hero1.addCollisionListener(new ConsumablePickup(hero1, this));
        hero1.addCollisionListener(new BushDamageListener(hero1));
        hero1.addCollisionListener(new MonsterDamageListener(hero1, this));

        hero1.setOnDeath(() -> {
            // Pause physics and show the respawn UI
            level.stop();
            showRespawnScreen();
        });

        // Handle portal collisions here so level flow stays centralised.
        hero1.addCollisionListener(new PortalListener(level, () -> {
            level.stop();

            if (level.getNextLevel() == null) {
                showEndGameScreen(hero1.getScore(), hero1.getLives(), difficulty);
            } else {
                showLevelCompleteScreen(hero1.getScore(), hero1.getLives());
            }
        }));

        // Create the custom view used for background and HUD drawing.
        view = new GameView(level, hero1, 800, 600);

        // Let the view update the camera every physics step.
        level.addStepListener(view);

        final JFrame frame = new JFrame("City Game");
        frame.add(view);

        respawnOverlay = new RespawnOverlay(() -> {
            hideRespawnScreen();
            hero1.respawn();
            waitingToRespawn = false;
            level.start();
            if (view != null) {
                view.requestFocusInWindow();
            }
        });
        // The next-level overlay calls back into Game to switch levels.
        levelCompleteOverlay = new LevelCompleteOverlay(() -> {
            goToNextLevel();
        });

        endGameOverlay = new EndGameOverlay(() -> {
            restartGame();
        });
        endGameOverlay.setFocusable(false);
        endGameOverlay.setVisible(false);

        menuOverlay = new MenuOverlay(
                () -> {
                    hideMenu();
                    currentLevel.start();
                    if (view != null) {
                        view.requestFocusInWindow();
                    }
                },
                () -> showCheckpointChooser(),
                () -> saveGame(),
                () -> loadGame(),
                () -> toggleMute(),
                () -> cycleDifficulty(),
                difficulty
        );

        menuOverlay.setFocusable(false);
        menuOverlay.setVisible(false);

        levelCompleteOverlay.setFocusable(false);
        // Keep overlays from stealing keyboard focus unless needed.
        respawnOverlay.setFocusable(false);
        // Start overlays hidden.
        respawnOverlay.setVisible(false);
        levelCompleteOverlay.setVisible(false);

        // Connect keyboard input to the player.
        PlayerController controller = new PlayerController(hero1);
        level.addStepListener(controller);

        // Attach input listeners to the view.
        view.addKeyListener(controller);
        view.setFocusable(true);
        // Mouse input handles both the menu button and projectile firing.
        view.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int x = e.getX();
                int y = e.getY();

                // Match the menu button area drawn in the HUD.
                int menuX = view.getWidth() - 100;
                int menuY = 10;
                int menuW = 80;
                int menuH = 30;

                boolean insideMenu = x >= menuX && x <= menuX + menuW
                        && y >= menuY && y <= menuY + menuH;

                if (insideMenu) {
                    showMenu();
                    return;
                }

                // Fire a projectile toward the mouse position in world space.
                Vec2 mouseWorld = view.screenToWorld(x, y);
                Vec2 heroPos = hero1.getPosition();
                Vec2 direction = new Vec2(mouseWorld.x - heroPos.x, mouseWorld.y - heroPos.y);

                // Only force shot direction when the player is already moving.
                float playerVelX = hero1.getLinearVelocity().x;
                float facingDeadzone = 0.1f;

                if (playerVelX > facingDeadzone) {
                    // While moving right, keep shots moving right.
                    if (direction.x < 0) {
                        direction.x = Math.abs(direction.x);
                    }
                } else if (playerVelX < -facingDeadzone) {
                    // While moving left, keep shots moving left.
                    if (direction.x > 0) {
                        direction.x = -Math.abs(direction.x);
                    }
                }

                // Spawn the projectile slightly in front of the player.
                float offsetX = (direction.x >= 0) ? 1.0f : -1.0f;

                Projectile projectile = new Projectile(level,
                        new Vec2(heroPos.x + offsetX, heroPos.y + 0.5f),
                        direction);
                projectile.addCollisionListener(new ProjectileCollisionListener(Game.this, hero1));
            }
        });
        // focus is requested again after frame becomes visible (in the constructor)

        return frame;
    }

    public void markCoinCollected(Coin coin) {
        String id = coin.getSaveID();
        if (!collectedCoinIDs.contains(id)) {
            collectedCoinIDs.add(id);
        }
    }


    private void showRespawnScreen() {
        waitingToRespawn = true;

        if (frame != null) {
            frame.setGlassPane(respawnOverlay);
        }

        respawnOverlay.setVisible(true);
        respawnOverlay.focusButton();
    }

    private void hideRespawnScreen() {
        respawnOverlay.setVisible(false);
        if (view != null) {
            view.requestFocusInWindow();
        }
    }

    private void showLevelCompleteScreen(int score, int lives) {
        levelCompleteOverlay.setStats(score, lives);

        if (frame != null) {
            frame.setGlassPane(levelCompleteOverlay);
        }

        levelCompleteOverlay.setVisible(true);
        levelCompleteOverlay.focusButton();
    }

    private void hideLevelCompleteScreen() {
        levelCompleteOverlay.setVisible(false);
        if (view != null) {
            view.requestFocusInWindow();
        }
    }

    private void showEndGameScreen(int score, int lives, String difficulty) {
        endGameOverlay.setStats(score, lives, difficulty);

        if (frame != null) {
            frame.setGlassPane(endGameOverlay);
        }

        endGameOverlay.setVisible(true);
        endGameOverlay.focusButton();
    }

    private void hideEndGameScreen() {
        endGameOverlay.setVisible(false);
        if (view != null) {
            view.requestFocusInWindow();
        }
    }

    private void restartGame() {
        checkpointStates.clear();
        checkpointLabels.clear();
        collectedCoinIDs.clear();
        difficulty = "Normal";

        if (frame != null) {
            frame.dispose();
        }

        currentLevel = new Level1(this);
        currentLevel.setGravity(20f);
        frame = getJFrame(currentLevel);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationByPlatform(true);
        frame.setResizable(false);
        frame.pack();
        frame.setVisible(true);

        if (view != null) {
            view.requestFocusInWindow();
        }

        currentLevel.start();
    }

    public void goToNextLevel() {

        // Ignore repeated level-change calls while a transition is already running.
        if (switchingLevel) {
            return;
        }
        switchingLevel = true;

        // Ask the current level for the next level.
        GameLevel next = currentLevel.getNextLevel();

        // If there is no next level, the game is finished.
        if (next == null) {
            currentLevel.stop();
            System.out.println("Game complete!");
            showEndGameScreen(currentLevel.player.getScore(), currentLevel.player.getLives(), difficulty);
            switchingLevel = false;
            return;
        }

        // Hide the level-complete overlay before switching.
        hideLevelCompleteScreen();

        // Stop the old level and switch references.
        currentLevel.stop();
        currentLevel = next;

        // Keep gravity consistent after changing levels.
        currentLevel.setGravity(20f);

        // Rebuild the window for the new level.
        if (frame != null) {
            frame.dispose();
        }
        frame = getJFrame(currentLevel);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationByPlatform(true);
        frame.setResizable(false);
        frame.pack();
        frame.setVisible(true);

        if (view != null) {
            view.requestFocusInWindow();
        }

        currentLevel.start();
        switchingLevel = false;
    }

    private int getCurrentLevelNumber() {
        if (currentLevel instanceof Level1) {
            return 1;
        }
        if (currentLevel instanceof Level2) {
            return 2;
        }
        if (currentLevel instanceof Level3) {
            return 3;
        }
        return 1;
    }

    private void saveGame() {
        if (currentLevel == null || currentLevel.player == null) {
            return;
        }

        GameState state = new GameState();

        state.setLevelNumber(getCurrentLevelNumber());
        state.setPlayerX(currentLevel.player.getPosition().x);
        state.setPlayerY(currentLevel.player.getPosition().y);
        state.setScore(currentLevel.player.getScore());
        state.setLives(currentLevel.player.getLives());
        state.setHealth(currentLevel.player.getHealth());
        state.setShield(currentLevel.player.getShield());
        state.setMaxShield(currentLevel.player.getMaxShield());
        state.setDifficulty(difficulty);
        state.setCollectedCoins(new ArrayList<>(collectedCoinIDs));

        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("savegame.dat"))) {
            out.writeObject(state);
            JOptionPane.showMessageDialog(frame, "Game saved.");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Could not save game.");
            e.printStackTrace();
        }
    }

    private void loadGame() {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("savegame.dat"))) {

            GameState state = (GameState) in.readObject();

            collectedCoinIDs = new ArrayList<>(state.getCollectedCoins());
            difficulty = state.getDifficulty();
            GameLevel loadedLevel;
            if (state.getLevelNumber() == 1) {
                loadedLevel = new Level1(this);
            } else if (state.getLevelNumber() == 2) {
                loadedLevel = new Level2(this);
            } else {
                loadedLevel = new Level3(this);
            }


            loadedLevel.setGravity(20f);

            if (frame != null) {
                frame.dispose();
            }

            currentLevel = loadedLevel;
            frame = getJFrame(currentLevel);

            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationByPlatform(true);
            frame.setResizable(false);
            frame.pack();
            frame.setVisible(true);

            currentLevel.player.setPosition(new org.jbox2d.common.Vec2(state.getPlayerX(), state.getPlayerY()));
            currentLevel.player.setLives(state.getLives());
            currentLevel.player.setHealth(state.getHealth());
            currentLevel.player.setShield(state.getShield());
            currentLevel.player.setScore(state.getScore());

            currentLevel.start();

        } catch (IOException | ClassNotFoundException e) {
            JOptionPane.showMessageDialog(frame, "No valid save file found.");
            e.printStackTrace();
        }
    }

    // Entry point.
    public static void main(String[] args) {
        new Game();
    }

    // Custom view used to draw the background, HUD, and camera follow.
    private static class GameView extends UserView implements StepListener {

        private final Image background;
        private final World world;

        // Player followed by the camera.
        private final summonWizard hero;

        // Keep the camera height steady while the player jumps.
        private final float cameraY = 0.0f;

        // Background scroll tuning.
        private final float pixelsPerMeter = 20.0f;

        // Stored completion flag for the view.
        private boolean levelComplete = false;

        public GameView(World world, summonWizard hero, int width, int height) {
            super(world, width, height);
            this.world = world;
            this.hero = hero;
            background = new javax.swing.ImageIcon("data/background.png").getImage();
        }

        public Vec2 screenToWorld(int screenX, int screenY) {
            float worldX = hero.getPosition().x + (screenX - getWidth() / 2.0f) / pixelsPerMeter;
            float worldY = cameraY + (getHeight() / 2.0f - screenY) / pixelsPerMeter;
            return new Vec2(worldX, worldY);
        }

        @Override
        protected void paintBackground(Graphics2D g) {
            // Draw a horizontally looping background that scrolls with the player.

            int imgW = background.getWidth(this);
            int imgH = background.getHeight(this);

            // The image may not be ready on the first frame.
            if (imgW <= 0 || imgH <= 0) {
                return;
            }

            // Scale the background to match the view height.
            float scale = (float) getHeight() / (float) imgH;
            int tileW = Math.round(imgW * scale);
            int tileH = getHeight();

            // Convert player world position into background shift.
            float heroX = hero.getPosition().x;
            int shift = (int) (heroX * pixelsPerMeter);

            // Keep the shift inside one tile width.
            shift = ((shift % tileW) + tileW) % tileW;

            // Draw enough tiles to cover the full screen width.
            for (int x = -shift - tileW; x < getWidth() + tileW; x += tileW) {
                g.drawImage(background, x, 0, tileW, tileH, this);
            }

            // Apply the level tint over the background.
            if (world instanceof GameLevel gameLevel) {
                Color tint = gameLevel.getBackgroundTint();
                if (tint != null && tint.getAlpha() > 0) {
                    g.setColor(tint);
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        }

        @Override
        protected void paintForeground(Graphics2D g) {
            g.setFont(new Font("Arial", Font.BOLD, 16));
            g.setColor(Color.WHITE);

            g.drawString("Score: " + hero.getScore(), 10, 20);
            g.drawString("Lives: " + hero.getLives(), 10, 40);

            // Track checkpoint UI state for this frame.
            boolean showCheckpointMessage = false;
            Checkpoint nextCheckpoint = null;
            float nextCheckpointDx = Float.MAX_VALUE;

            for (StaticBody b : world.getStaticBodies()) {
                if (b instanceof Checkpoint checkpoint) {
                    if (checkpoint.shouldShowMessage()) {
                        showCheckpointMessage = true;
                    }

                    // Find the nearest checkpoint ahead of the player.
                    if (!checkpoint.isActivated()) {
                        float dx = checkpoint.getPosition().x - hero.getPosition().x;
                        if (dx >= 0 && dx < nextCheckpointDx) {
                            nextCheckpointDx = dx;
                            nextCheckpoint = checkpoint;
                        }
                    }
                }
            }

            int monsterCount = 0;
            for (DynamicBody b : world.getDynamicBodies()) {
                if (b instanceof Monster) {
                    monsterCount++;
                }
            }
            g.drawString("Monsters: " + monsterCount, 10, 60);

            // Draw an arrow pointing toward the next checkpoint.
            if (nextCheckpoint != null) {
                int arrowScreenX = Math.round(getWidth() / 2.0f
                        + (nextCheckpoint.getPosition().x - hero.getPosition().x) * pixelsPerMeter);
                int arrowY = 18;

                // Clamp the arrow so it stays on-screen.
                if (arrowScreenX < 20) {
                    arrowScreenX = 20;
                }
                if (arrowScreenX > getWidth() - 20) {
                    arrowScreenX = getWidth() - 20;
                }

                g.setColor(new Color(255, 255, 255, 210));

                // Arrow head.
                int[] xs = {arrowScreenX - 8, arrowScreenX + 8, arrowScreenX};
                int[] ys = {arrowY, arrowY, arrowY + 12};
                g.fillPolygon(xs, ys, 3);

                // Arrow stem.
                g.fillRect(arrowScreenX - 2, arrowY - 10, 4, 10);
            }

            // Show a short checkpoint confirmation message.
            if (showCheckpointMessage) {
                g.setColor(Color.WHITE);
                String text = "Checkpoint saved";
                int textX = (getWidth() / 2) - 70;
                int textY = 55;
                g.drawString(text, textX, textY);
            }

            // Health bar.
            int barX = 10;
            int barY = 80;
            int barW = 160;
            int barH = 12;

            // Bar background.
            g.setColor(new Color(0, 0, 0, 160));
            g.fillRect(barX - 2, barY - 2, barW + 4, barH + 4);

            // Health fraction.
            float hp = hero.getHealth();
            float maxHp = hero.getMaxHealth();
            float frac = (maxHp <= 0) ? 0 : (hp / maxHp);
            if (frac < 0) frac = 0;
            if (frac > 1) frac = 1;

            // Filled health amount.
            g.setColor(Color.GREEN);
            g.fillRect(barX, barY, (int) (barW * frac), barH);

            // Health outline.
            g.setColor(Color.WHITE);
            g.drawRect(barX, barY, barW, barH);
            g.drawString("HP", barX + barW + 10, barY + barH);

            // Shield bar.
            int shieldBarX = 10;
            int shieldBarY = 100;
            int shieldBarW = 80;
            int shieldBarH = 10;

            g.setColor(new Color(0, 0, 0, 160));
            g.fillRect(shieldBarX - 2, shieldBarY - 2, shieldBarW + 4, shieldBarH + 4);

            float shield = hero.getShield();
            float maxShield = hero.getMaxShield();
            float shieldFrac = (maxShield <= 0) ? 0 : (shield / maxShield);
            if (shieldFrac < 0) shieldFrac = 0;
            if (shieldFrac > 1) shieldFrac = 1;

            g.setColor(new Color(100, 200, 255));
            g.fillRect(shieldBarX, shieldBarY, (int) (shieldBarW * shieldFrac), shieldBarH);

            g.setColor(Color.WHITE);
            g.drawRect(shieldBarX, shieldBarY, shieldBarW, shieldBarH);
            g.drawString("SH", shieldBarX + shieldBarW + 10, shieldBarY + shieldBarH);

            // Menu button.
            int menuX = getWidth() - 100;
            int menuY = 10;
            int menuW = 80;
            int menuH = 30;

            // Button outline.
            g.setColor(Color.WHITE);
            g.drawRect(menuX, menuY, menuW, menuH);

            // Button label.
            g.drawString("MENU", menuX + 15, menuY + 20);
        }

        @Override
        public void preStep(StepEvent e) {
            // not used
        }

        @Override
        public void postStep(StepEvent e) {
            // Follow the player horizontally while keeping a fixed camera height.
            setCentre(new Vec2(hero.getPosition().x, cameraY));
        }

        // Setter used by the view.
        public void setLevelComplete(boolean levelComplete) {
            this.levelComplete = levelComplete;
        }
    }

    public int getMonsterDamage() {
        switch (difficulty) {
            case "Easy":
                return 10;   // same as bushes
            case "Hard":
                return 35;   // stronger (~1/3 HP)
            default:
                return 25;   // current normal
        }
    }

    public float getMonsterSpeed() {
        switch (difficulty) {
            case "Easy":
                return 2.0f;
            case "Hard":
                return 5.0f;
            default:
                return 3.5f;
        }
    }

    private void cycleDifficulty() {
        if (difficulty.equals("Easy")) {
            difficulty = "Normal";
        } else if (difficulty.equals("Normal")) {
            difficulty = "Hard";
        } else {
            difficulty = "Easy";
        }

        JOptionPane.showMessageDialog(frame, "Difficulty set to: " + difficulty);
    }

    public boolean isSoundMuted() {
        return soundMuted;
    }

    private void toggleMute() {
        soundMuted = !soundMuted;
        JOptionPane.showMessageDialog(frame, soundMuted ? "Sound: OFF" : "Sound: ON");
    }

    private void showMenu() {
        currentLevel.stop();

        if (frame != null) {
            frame.setGlassPane(menuOverlay);
        }

        menuOverlay.setVisible(true);
    }

    public boolean isCoinCollected(String id) {
        return collectedCoinIDs.contains(id);
    }

    private GameState createSnapshot() {
        GameState state = new GameState();
        state.setLevelNumber(getCurrentLevelNumber());
        state.setPlayerX(currentLevel.player.getPosition().x);
        state.setPlayerY(currentLevel.player.getPosition().y);
        state.setScore(currentLevel.player.getScore());
        state.setLives(currentLevel.player.getLives());
        state.setHealth(currentLevel.player.getHealth());
        state.setShield(currentLevel.player.getShield());
        state.setMaxShield(currentLevel.player.getMaxShield());
        state.setDifficulty(difficulty);
        state.setCollectedCoins(new ArrayList<>(collectedCoinIDs));
        return state;
    }

    public void saveCheckpointState(String label) {
        GameState snapshot = createSnapshot();
        checkpointStates.add(snapshot);
        checkpointLabels.add(label);
    }

    public ArrayList<String> getCheckpointLabels() {
        return new ArrayList<>(checkpointLabels);
    }

    public void showCheckpointChooser() {
        if (checkpointLabels.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "No checkpoints saved yet.");
            return;
        }

        Object selection = JOptionPane.showInputDialog(
                frame,
                "Choose a checkpoint:",
                "Checkpoints",
                JOptionPane.PLAIN_MESSAGE,
                null,
                checkpointLabels.toArray(),
                checkpointLabels.get(checkpointLabels.size() - 1)
        );

        if (selection == null) {
            return;
        }

        int index = checkpointLabels.indexOf(selection.toString());
        if (index >= 0) {
            loadCheckpointState(index);
        }
    }

    public void loadCheckpointState(int index) {
        if (index < 0 || index >= checkpointStates.size()) {
            return;
        }

        GameState state = checkpointStates.get(index);
        collectedCoinIDs = new ArrayList<>(state.getCollectedCoins());
        difficulty = state.getDifficulty();

        GameLevel loadedLevel;
        if (state.getLevelNumber() == 1) {
            loadedLevel = new Level1(this);
        } else if (state.getLevelNumber() == 2) {
            loadedLevel = new Level2(this);
        } else {
            loadedLevel = new Level3(this);
        }

        loadedLevel.setGravity(20f);

        if (frame != null) {
            frame.dispose();
        }

        currentLevel = loadedLevel;
        frame = getJFrame(currentLevel);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationByPlatform(true);
        frame.setResizable(false);
        frame.pack();
        frame.setVisible(true);

        currentLevel.player.setPosition(new Vec2(state.getPlayerX(), state.getPlayerY()));
        currentLevel.player.setLives(state.getLives());
        currentLevel.player.setHealth(state.getHealth());
        currentLevel.player.setShield(state.getShield());
        currentLevel.player.setScore(state.getScore());

        currentLevel.start();
    }

    private void hideMenu() {
        menuOverlay.setVisible(false);
    }
}