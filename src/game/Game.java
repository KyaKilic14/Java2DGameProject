package game;

import city.cs.engine.*;
import org.jbox2d.common.Vec2;

import javax.swing.JFrame;
import java.awt.Graphics2D;
import java.awt.Font;
import java.awt.Color;
import java.awt.Image;

public class Game {

    public Game() {

        // 1) Create physics world
        World world = new World();

        // gravity multiplier change
        world.setGravity(20f); // stronger gravity (more negative = stronger pull down)

        // 2) Ground (invisible, player walks on this)
        // BoxShape uses HALF sizes (30 wide each side, 0.5 tall each side)
        Shape shape = new BoxShape(30, 0.5f);
        StaticBody ground = new StaticBody(world, shape);
        ground.setFillColor(new Color(0,0,0,0));
        ground.setLineColor(new Color(0,0,0,0));
        ground.setPosition(new Vec2(0f, -7.0f));

        // 3) Add bush obstacle using custom class
        spikeBush bush1 = new spikeBush(world, new Vec2(-4f, -5.0f));
        spikeBush bush2 = new spikeBush(world, new Vec2(4f, -5.0f));

        // 4) Build window + player + view
        final JFrame frame = getJFrame(world);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationByPlatform(true);
        frame.setResizable(false);
        frame.pack();
        frame.setVisible(true);

        // Important for WASD to work
        frame.setFocusable(true);
        frame.requestFocus();
        frame.requestFocusInWindow();

        // Debug viewer shows hitboxes (useful while developing)
        JFrame debugView = new DebugViewer(world, 500, 500);

        // Start physics engine
        world.start();
    }

    // Creates the window and attaches the player + controller
    private static JFrame getJFrame(World world) {

        // Create player
        summonWizard hero1 = new summonWizard(world, new Vec2(6, -3));
        // attach landing detection, didn't allow hero to jump more than once
        hero1.addCollisionListener(new LandingListener(hero1));

        // Custom view (draws background + HUD)
        GameView view = new GameView(world, 800, 600);


        final JFrame frame = new JFrame("City Game");
        frame.add(view);

        // Connect keyboard to player
        PlayerController controller = new PlayerController(hero1);
        frame.addKeyListener(controller);

        view.addKeyListener(controller);
        view.setFocusable(true);
        view.requestFocusInWindow();

        return frame;
    }

    public static void main(String[] args) {
        new Game();
    }

    // Custom view so we can draw background + HUD
    private static class GameView extends UserView {

        private final Image background;

        private int score = 0;
        private int lives = 3;

        public GameView(World world, int width, int height) {
            super(world, width, height);
            background = new javax.swing.ImageIcon("data/background.png").getImage();
        }

        @Override
        protected void paintBackground(Graphics2D g) {
            // Stretch background to fit window
            g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
        }

        @Override
        protected void paintForeground(Graphics2D g) {
            g.setFont(new Font("Arial", Font.BOLD, 16));
            g.setColor(Color.WHITE);

            g.drawString("Score: " + score, 10, 20);
            g.drawString("Lives: " + lives, 10, 40);
        }
    }
}