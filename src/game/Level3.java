package game;

import city.cs.engine.*;
import org.jbox2d.common.Vec2;
import java.awt.Color;

public class Level3 extends GameLevel {

    private final Game game;

    public Level3(Game game) {
        super();
        this.game = game;
        populate(game);
    }

    @Override
    public void populate(Game game) {

        // player
        player = new summonWizard(this, getStartPosition());

        // listeners
        player.addCollisionListener(new LandingListener(player));
        player.addCollisionListener(new ConsumablePickup(player, game));
        player.addCollisionListener(new BushDamageListener(player));

        // invisible ground
        Shape groundShape = new BoxShape(1000, 0.5f);
        StaticBody ground = new StaticBody(this, groundShape);
        ground.setPosition(new Vec2(0f, -7.0f));
        ground.setFillColor(new Color(0, 0, 0, 0));
        ground.setLineColor(new Color(0, 0, 0, 0));

        // --------------------
        // LEVEL 3 DESIGN
        // hardest so far.
        // --------------------

        // intro coins
        coinLine(-52f, -0.8f, 4, 2.0f);
        Monster m1 = new Monster(this, new Vec2(-56f, -5.0f), -64f, -48f);
        m1.setSpeed(game.getMonsterSpeed());

        // early hazards
        new spikeBush(this, new Vec2(-36f, -5.0f));
        new spikeBush(this, new Vec2(-32f, -5.0f));
        makePlatform(-24f, -1.8f, 3.0f, 0.3f);
        Monster m2 = new Monster(this, new Vec2(-22f, -5.0f), -30f, -14f);
        m2.setSpeed(game.getMonsterSpeed());
        coinArc(-24f, -1.2f);

        // staggered harder climb
        makePlatform(-8f, -2.2f, 2.4f, 0.3f);
        makePlatform(4f, -1.6f, 2.4f, 0.3f);
        makePlatform(16f, -1.0f, 2.4f, 0.3f);
        Monster m3 = new Monster(this, new Vec2(14f, -5.0f), 6f, 22f);
        m3.setSpeed(game.getMonsterSpeed());
        coinLine(12f, -0.2f, 3, 1.4f);

        // punish falling
        new spikeBush(this, new Vec2(0f, -5.0f));
        new spikeBush(this, new Vec2(8f, -5.0f));

        // pipe section
        makePipe(32f, -3.8f, 1.8f, 3.0f);
        Monster m4 = new Monster(this, new Vec2(30f, -5.0f), 24f, 38f);
        m4.setSpeed(game.getMonsterSpeed());
        makePipe(44f, -4.2f, 1.5f, 2.5f);
        makePipe(54f, -4.7f, 1.2f, 2.0f);
        Monster m5 = new Monster(this, new Vec2(56f, -5.0f), 50f, 62f);
        m5.setSpeed(game.getMonsterSpeed());

        new spikeBush(this, new Vec2(38f, -5.0f));
        new spikeBush(this, new Vec2(49f, -5.0f));

        // reward platform after pipes
        makePlatform(66f, -1.7f, 3.8f, 0.3f);
        Monster m6 = new Monster(this, new Vec2(68f, -5.0f), 62f, 74f);
        m6.setSpeed(game.getMonsterSpeed());

        coinLine(63f, -0.6f, 5, 1.4f);

        // automatic checkpoint trigger (mid level)
        Checkpoint cp1 = new Checkpoint(this, new Vec2(78f, 0f));
        cp1.setGame(game);
        cp1.setLabel("Level 3 - Mid");
        cp1.setPlayer(player);

        // harder staircase
        makePlatform(82f, -2.6f, 2.0f, 0.3f);
        makePlatform(90f, -2.0f, 2.0f, 0.3f);
        makePlatform(98f, -1.4f, 2.0f, 0.3f);
        Monster m7 = new Monster(this, new Vec2(96f, -5.0f), 88f, 104f);
        m7.setSpeed(game.getMonsterSpeed());
        makePlatform(106f, -0.8f, 2.0f, 0.3f);

        coinArc(106f, -0.5f);

        // floor hazards under staircase
        new spikeBush(this, new Vec2(84f, -5.0f));
        new spikeBush(this, new Vec2(92f, -5.0f));
        new spikeBush(this, new Vec2(100f, -5.0f));

        // final stretch
        makePlatform(124f, -1.8f, 3.5f, 0.3f);
        Monster m8 = new Monster(this, new Vec2(126f, -5.0f), 118f, 134f);
        m8.setSpeed(game.getMonsterSpeed());
        new spikeBush(this, new Vec2(136f, -5.0f));
        new spikeBush(this, new Vec2(140f, -5.0f));
        makePlatform(150f, -1.2f, 4.2f, 0.3f);

        coinLine(146f, -0.2f, 6, 1.3f);

        // automatic checkpoint trigger (late level)
        Checkpoint cp2 = new Checkpoint(this, new Vec2(160f, 0f));
        cp2.setGame(game);
        cp2.setLabel("Level 3 - Late");
        cp2.setPlayer(player);

        Monster m9 = new Monster(this, new Vec2(170f, -5.0f), 162f, 176f);
        m9.setSpeed(game.getMonsterSpeed());
        // final portal
        new Portal(this, new Vec2(178f, -4.5f));

        // invisible world limits
        Shape wallShape = new BoxShape(0.5f, 50f);

        StaticBody leftWall = new StaticBody(this, wallShape);
        leftWall.setPosition(new Vec2(-70f, 0f));
        leftWall.setFillColor(new Color(0, 0, 0, 0));
        leftWall.setLineColor(new Color(0, 0, 0, 0));

        StaticBody rightWall = new StaticBody(this, wallShape);
        rightWall.setPosition(new Vec2(190f, 0f));
        rightWall.setFillColor(new Color(0, 0, 0, 0));
        rightWall.setLineColor(new Color(0, 0, 0, 0));

        this.addStepListener(new StepListener() {
            @Override
            public void preStep(StepEvent e) {
                for (DynamicBody b : Level3.this.getDynamicBodies()) {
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
        return false;
    }

    @Override
    public GameLevel getNextLevel() {
        return null;
    }

    @Override
    public Color getBackgroundTint() {
        return new Color(150, 0, 0, 80);
    }

    // --------------------
    // Helpers
    // --------------------

    private StaticBody makePlatform(float x, float y, float halfW, float halfH) {
        Shape s = new BoxShape(halfW, halfH);
        StaticBody p = new StaticBody(this, s);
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

    private StaticBody makePipe(float x, float y, float halfW, float halfH) {
        Shape s = new BoxShape(halfW, halfH);
        StaticBody pipe = new StaticBody(this, s);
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