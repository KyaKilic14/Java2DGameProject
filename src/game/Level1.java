package game;

import city.cs.engine.*;
import org.jbox2d.common.Vec2;
import java.awt.Color;

/**
 * First playable level.
 * Extends GameLevel so Milestone 2 can support multiple levels.
 */
public class Level1 extends GameLevel {
    private final Game game;

    private Portal portal;

    public Level1(Game game) {
        super();
        this.game = game;
        populate(game);
    }

    @Override
    public void populate(Game game) {

        // invisible ground
        Shape groundShape = new BoxShape(1000, 0.5f);
        StaticBody ground = new StaticBody(this, groundShape);
        ground.setFillColor(new Color(0, 0, 0, 0));
        ground.setLineColor(new Color(0, 0, 0, 0));
        ground.setPosition(new Vec2(0f, -7.0f));

        // player
        player = new summonWizard(this, getStartPosition());

        // SECTION 1: intro (lots of breathing room)
        coinLine(-55f, -0.6f, 6, 2.0f);

        // SECTION 2: first forced jump (3 bushes under a higher platform)
        new spikeBush(this, new Vec2(-28f, -5.0f));
        new spikeBush(this, new Vec2(-25f, -5.0f));
        new spikeBush(this, new Vec2(-22f, -5.0f));

        makePlatform(this, -18f, -1.7f, 4.2f, 0.35f);
        coinArc(-18f, -1.0f);

        // SECTION 3: mixed platform heights
        new spikeBush(this, new Vec2(2f, -5.0f));
        makePlatform(this, 10f, -2.1f, 2.8f, 0.35f);
        Monster m1 = new Monster(this, new Vec2(12f, -5.0f), 6f, 18f);
        m1.setSpeed(game.getMonsterSpeed());
        coinLine(7.5f, -0.7f, 4, 1.8f);

        new spikeBush(this, new Vec2(24f, -5.0f));
        new spikeBush(this, new Vec2(27f, -5.0f));
        new spikeBush(this, new Vec2(30f, -5.0f));
        makePlatform(this, 34f, -1.5f, 4.8f, 0.35f);
        coinArc(34f, -0.9f);

        new spikeBush(this, new Vec2(32.5f, -5.0f));
        new spikeBush(this, new Vec2(36.5f, -5.0f));

        // SECTION 3B: staggered platforms (stairs) + coins
        makePlatform(this, 44f, -2.4f, 2.2f, 0.35f);
        coinLine(42.5f, -1.4f, 2, 1.2f);

        makePlatform(this, 52f, -2.0f, 2.2f, 0.35f);
        coinLine(50.5f, -1.0f, 2, 1.2f);

        makePlatform(this, 60f, -1.6f, 2.2f, 0.35f);
        coinLine(58.5f, -0.6f, 2, 1.2f);

        makePlatform(this, 68f, -1.2f, 2.2f, 0.35f);
        Monster m2 = new Monster(this, new Vec2(-66f, -5.0f), -64f, -48f);
        m2.setSpeed(game.getMonsterSpeed());
        coinLine(66.5f, -0.2f, 2, 1.2f);

        // automatic checkpoint trigger
        Checkpoint cp1 = new Checkpoint(this, new Vec2(80f, 0f));
        cp1.setGame(game);
        cp1.setLabel("Level 1 - Mid");
        cp1.setPlayer(player);

        // SECTION 4: pipe zone
        makePipe(this, 60f, -3.6f, 2.0f, 3.2f);
        makePipe(this, 72f, -4.2f, 1.6f, 2.6f);
        makePipe(this, 82f, -4.7f, 1.2f, 2.1f);

        new spikeBush(this, new Vec2(66f, -5.0f));
        new spikeBush(this, new Vec2(77f, -5.0f));

        makePlatform(this, 94f, -1.7f, 4.2f, 0.35f);
        coinLine(90f, -0.6f, 6, 1.7f);

        new spikeBush(this, new Vec2(92f, -5.0f));

        // SECTION 5: final stretch
        new spikeBush(this, new Vec2(118f, -5.0f));
        makePlatform(this, 128f, -2.0f, 3.0f, 0.35f);
        Monster m3 = new Monster(this, new Vec2(182f, -5.0f), 174f, 188f);
        m3.setSpeed(game.getMonsterSpeed());

        new spikeBush(this, new Vec2(144f, -5.0f));
        new spikeBush(this, new Vec2(147f, -5.0f));
        new spikeBush(this, new Vec2(150f, -5.0f));
        makePlatform(this, 156f, -1.6f, 5.2f, 0.35f);
        coinArc(156f, -1.0f);

        // portal
        portal = new Portal(this, new Vec2(190f, -4.5f));

        // invisible world limits
        Shape wallShape = new BoxShape(0.5f, 50f);

        StaticBody leftWall = new StaticBody(this, wallShape);
        leftWall.setPosition(new Vec2(-85f, 0f));
        leftWall.setFillColor(new Color(0, 0, 0, 0));
        leftWall.setLineColor(new Color(0, 0, 0, 0));

        StaticBody rightWall = new StaticBody(this, wallShape);
        rightWall.setPosition(new Vec2(205f, 0f));
        rightWall.setFillColor(new Color(0, 0, 0, 0));
        rightWall.setLineColor(new Color(0, 0, 0, 0));

        this.addStepListener(new StepListener() {
            @Override
            public void preStep(StepEvent e) {
                for (DynamicBody b : Level1.this.getDynamicBodies()) {
                    if (b instanceof Monster m) {
                        m.chase(player);
                    }
                }
            }

            @Override
            public void postStep(StepEvent e) {
                // not used
            }
        });
    }

    @Override
    public Vec2 getStartPosition() {
        return new Vec2(-60f, -3f);
    }

    @Override
    public boolean isComplete() {
        return player.getPosition().x > 188f;
    }

    @Override
    public GameLevel getNextLevel() {
        return new Level2(game);
    }

    @Override
    public Color getBackgroundTint() {
        return new Color(0, 0, 0, 0);
    }

    // --------------------
    // Helpers (private)
    // --------------------

    private static StaticBody makePlatform(World world, float x, float y, float halfW, float halfH) {
        Shape s = new BoxShape(halfW, halfH);
        StaticBody p = new StaticBody(world, s);
        p.setPosition(new Vec2(x, y));

        float imgH = halfH * 8.0f;
        float fullW = halfW * 2.0f;
        float tileW = 4.0f;
        int tiles = Math.max(1, (int) Math.ceil(fullW / tileW));

        float startX = -halfW;
        float step = fullW / tiles;
        for (int i = 0; i < tiles; i++) {
            float offsetX = startX + step * (i + 0.5f);
            p.addImage(new BodyImage("data/platform.png", imgH)).setOffset(new Vec2(offsetX, 0f));
        }

        return p;
    }

    private static StaticBody makePipe(World world, float x, float y, float halfW, float halfH) {
        Shape s = new BoxShape(halfW, halfH);
        StaticBody pipe = new StaticBody(world, s);
        pipe.setPosition(new Vec2(x, y));

        float imgH = halfH * 3.0f;
        pipe.addImage(new BodyImage("data/pipe.png", imgH));

        return pipe;
    }

    private void coinLine(float startX, float y, int count, float spacing) {
        for (int i = 0; i < count; i++) {
            float x = startX + i * spacing;
            spawnCoinIfNeeded(x, y);
        }
    }

    private void coinArc(float centerX, float baseY) {
        spawnCoinIfNeeded(centerX - 2f, baseY + 0.5f);
        spawnCoinIfNeeded(centerX - 1f, baseY + 1.2f);
        spawnCoinIfNeeded(centerX, baseY + 1.6f);
        spawnCoinIfNeeded(centerX + 1f, baseY + 1.2f);
        spawnCoinIfNeeded(centerX + 2f, baseY + 0.5f);
    }

    private void spawnCoinIfNeeded(float x, float y) {
        String id = x + "," + y;
        if (!game.isCoinCollected(id)) {
            new Coin(this, new Vec2(x, y));
        }
    }
}
