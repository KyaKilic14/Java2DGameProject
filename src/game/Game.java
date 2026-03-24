package game;

import city.cs.engine.*;
import city.cs.engine.StepEvent;
import city.cs.engine.StepListener;
import org.jbox2d.common.Vec2;

import javax.swing.JFrame;
import java.awt.Graphics2D;
import java.awt.Font;
import java.awt.Color;
import java.awt.Image;

public class Game {

    private RespawnOverlay respawnOverlay;
    private boolean waitingToRespawn = false;
    private LevelCompleteOverlay levelCompleteOverlay;
    private GameView view;
    private JFrame frame;
    private GameLevel currentLevel;

    public Game() {

        // 1) Create the first level (Level1 extends GameLevel, which extends World)
        currentLevel = new Level1(this);
        GameLevel level = currentLevel;

        // gravity strength for this level
        level.setGravity(20f);

        // 2) Build window + player + view for the current level
        frame = getJFrame(level);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationByPlatform(true);
        frame.setResizable(false);
        frame.pack();
        frame.setVisible(true);

        // Focus the view so KeyListener receives WASD/arrow keys
        if (view != null) {
            view.requestFocusInWindow();
        }

        // Debug viewer shows hitboxes (useful while developing)
        JFrame debugView = new DebugViewer(level, 500, 500);

        // Start physics engine
        level.start();
    }

    // Creates the window and attaches the player + controller
    private JFrame getJFrame(GameLevel level) {

        // Create player
        summonWizard hero1 = level.player;
        // attach landing detection, didn't allow hero to jump more than once
        hero1.addCollisionListener(new LandingListener(hero1));
        hero1.addCollisionListener(new ConsumablePickup(hero1));
        hero1.addCollisionListener(new BushDamageListener(hero1));

        hero1.setOnDeath(() -> {
            // Pause physics and show the respawn UI
            level.stop();
            showRespawnScreen();
        });

        hero1.addCollisionListener(new PortalListener(level, () -> {
            goToNextLevel();
        }));



        //--------------------------------------------------------

        // Custom view (draws background + HUD)
        view = new GameView(level, hero1, 800, 600);

        // let the view update the camera every physics step
        level.addStepListener(view);

        final JFrame frame = new JFrame("City Game");
        frame.add(view);

        respawnOverlay = new RespawnOverlay(() -> {
            hideRespawnScreen();
            hero1.respawn();          // your existing respawn method
            waitingToRespawn = false;
            level.start();            // resume physics
            if (view != null) {
                view.requestFocusInWindow();
            }
        });
        levelCompleteOverlay = new LevelCompleteOverlay(() -> {
            // TODO: load next level later
//            frame.setGlassPane(levelCompleteOverlay);
//            levelCompleteOverlay.setVisible(true);
        });
        levelCompleteOverlay.setFocusable(false);
        // Don't let the overlay steal keyboard focus unless it's actually visible
        respawnOverlay.setFocusable(false);
        // start hidden
        respawnOverlay.setVisible(false);
        levelCompleteOverlay.setVisible(false);


        // Connect keyboard to player
        PlayerController controller = new PlayerController(hero1);
        level.addStepListener(controller);

        // Attach input to the view (more reliable than frame-only)
        view.addKeyListener(controller);
        view.setFocusable(true);
        // focus is requested again after frame becomes visible (in the constructor)

        return frame;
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

    public void goToNextLevel() {

        // stop current level
        currentLevel.stop();

        // get next level
        GameLevel next = currentLevel.getNextLevel();

        if (next == null) {
            System.out.println("Game complete!");
            return;
        }

        currentLevel = next;

        // ✅ IMPORTANT: set gravity for new level
        currentLevel.setGravity(20f);

        // rebuild window with new level
        frame.dispose();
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

    // ____ MAIN ____
    public static void main(String[] args) {
        new Game();
    }

    // Custom view so we can draw background + HUD
    private static class GameView extends UserView implements StepListener {

        private final Image background;

        // who the camera follows
        private final summonWizard hero;

        // keep camera vertical position steady (so the screen doesn't bob when jumping)
        private final float cameraY = 0.0f;

        // tune this so the background scroll speed feels right
        private final float pixelsPerMeter = 20.0f;

        // flag for is the level is complete
        private boolean levelComplete = false;

        public GameView(World world, summonWizard hero, int width, int height) {
            super(world, width, height);
            this.hero = hero;
            background = new javax.swing.ImageIcon("data/background.png").getImage();
        }

        @Override
        protected void paintBackground(Graphics2D g) {
            // Draw a horizontally looping background. The camera follows the hero,
            // so the world scrolls, and we offset the background using hero.x.

            int imgW = background.getWidth(this);
            int imgH = background.getHeight(this);

            // image may not be ready the first frame
            if (imgW <= 0 || imgH <= 0) {
                return;
            }

            // scale background to match view height
            float scale = (float) getHeight() / (float) imgH;
            int tileW = Math.round(imgW * scale);
            int tileH = getHeight();

            // hero world X -> pixel shift
            float heroX = hero.getPosition().x;
            int shift = (int) (heroX * pixelsPerMeter);

            // safe modulo to keep shift within [0, tileW)
            shift = ((shift % tileW) + tileW) % tileW;

            // draw enough tiles to cover the screen (usually 3 is enough)
            for (int x = -shift - tileW; x < getWidth() + tileW; x += tileW) {
                g.drawImage(background, x, 0, tileW, tileH, this);
            }
        }

        @Override
        protected void paintForeground(Graphics2D g) {
            g.setFont(new Font("Arial", Font.BOLD, 16));
            g.setColor(Color.WHITE);

            g.drawString("Score: " + hero.getScore(), 10, 20);
            g.drawString("Lives: " + hero.getLives(), 10, 40);

            // simple health bar -------------------
            int barX = 10;
            int barY = 60;
            int barW = 160;
            int barH = 12;

            // background box
            g.setColor(new Color(0, 0, 0, 160));
            g.fillRect(barX - 2, barY - 2, barW + 4, barH + 4);

            // health fraction
            float hp = hero.getHealth();
            float maxHp = hero.getMaxHealth();
            float frac = (maxHp <= 0) ? 0 : (hp / maxHp);
            if (frac < 0) frac = 0;
            if (frac > 1) frac = 1;

            // filled portion
            g.setColor(Color.GREEN);
            g.fillRect(barX, barY, (int) (barW * frac), barH);

            // outline
            g.setColor(Color.WHITE);
            g.drawRect(barX, barY, barW, barH);
            g.drawString("HP", barX + barW + 10, barY + barH);


        }

        @Override
        public void preStep(StepEvent e) {
            // not used
        }

        @Override
        public void postStep(StepEvent e) {
            // follow hero horizontally, keep a steady vertical camera position
            setCentre(new Vec2(hero.getPosition().x, cameraY));
        }

        //SETTER
        public void setLevelComplete(boolean levelComplete) {
            this.levelComplete = levelComplete;
        }
    }
}