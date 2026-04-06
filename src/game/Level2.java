package game;

import city.cs.engine.*;
import org.jbox2d.common.Vec2;
import java.awt.Color;

public class Level2 extends GameLevel {
    private final Game game;

    public Level2(Game game) {
        super();
        this.game = game;
        populate(game);
    }

    @Override
    public void populate(Game game) {

        // create player at start position
        player = new summonWizard(this, getStartPosition());

        // listeners
        player.addCollisionListener(new LandingListener(player));
        player.addCollisionListener(new ConsumablePickup(player, game));
        player.addCollisionListener(new BushDamageListener(player));



        // ground
        Shape groundShape = new BoxShape(1000, 0.5f);
        StaticBody ground = new StaticBody(this, groundShape);
        ground.setPosition(new Vec2(0f, -7.0f));
        ground.setFillColor(new Color(0,0,0,0));
        ground.setLineColor(new Color(0,0,0,0));

        // LEVEL DESIGN (harder than Level1)

        // coins higher (forces jumping)
        coinLine(-50f, -0.5f, 5, 2.2f);
        // first monster
        Monster m1 = new Monster(this, new Vec2(-55f, -5.0f), -65f, -45f);
        m1.setSpeed(game.getMonsterSpeed());


        // more bushes
        new spikeBush(this, new Vec2(-30f, -5.0f));
        new spikeBush(this, new Vec2(-26f, -5.0f));

        makePlatform(-20f, -1.5f, 3.5f, 0.3f);

        //monster 2
        Monster m2 = new Monster(this, new Vec2(-18f, -5.0f), -28f, -8f);
        m2.setSpeed(game.getMonsterSpeed());

        Monster m3a = new Monster(this, new Vec2(25f, -3f), 20f, 30f);
        m3a.setSpeed(game.getMonsterSpeed());

        new spikeBush(this, new Vec2(0f, -5.0f));
        makePlatform(10f, -2.2f, 2.5f, 0.3f);

        // harder jumps (higher platforms)
        makePlatform(25f, -1.0f, 2.5f, 0.3f);

        // monster 3
        Monster m3 = new Monster(this, new Vec2(20f, -5.0f), 10f, 30f);
        m3.setSpeed(game.getMonsterSpeed());

        makePlatform(35f, -0.5f, 2.5f, 0.3f);

        coinArc(35f, -0.5f);

        // automatic checkpoint trigger (mid level)
        Checkpoint cp1 = new Checkpoint(this, new Vec2(45f, 0f));
        cp1.setGame(game);
        cp1.setLabel("Level 2 - Mid");
        cp1.setPlayer(player);

        // pipe section
        makePipe(55f, -3.8f, 1.8f, 3.0f);

        // monster 4
        Monster m4 = new Monster(this, new Vec2(58f, -5.0f), 50f, 68f);
        m4.setSpeed(game.getMonsterSpeed());

        makePipe(65f, -4.2f, 1.4f, 2.5f);

        new spikeBush(this, new Vec2(60f, -5.0f));

        // final platform
        makePlatform(90f, -1.5f, 4.0f, 0.3f);

        // monster 5
        Monster m5 = new Monster(this, new Vec2(85f, -5.0f), 75f, 95f);
        m5.setSpeed(game.getMonsterSpeed());

        // automatic checkpoint trigger (late level)
        Checkpoint cp2 = new Checkpoint(this, new Vec2(100f, 0f));
        cp2.setGame(game);
        cp2.setLabel("Level 2 - Late");
        cp2.setPlayer(player);

        // portal
        new Portal(this, new Vec2(120f, -4.5f));

        //monster 6
        Monster m6 = new Monster(this, new Vec2(110f, -5.0f), 100f, 118f);
        m6.setSpeed(game.getMonsterSpeed());

        // invisible walls
        Shape wallShape = new BoxShape(0.5f, 50f);

        StaticBody leftWall = new StaticBody(this, wallShape);
        leftWall.setPosition(new Vec2(-70f, 0f));
        leftWall.setFillColor(new Color(0,0,0,0));
        leftWall.setLineColor(new Color(0,0,0,0));

        StaticBody rightWall = new StaticBody(this, wallShape);
        rightWall.setPosition(new Vec2(140f, 0f));
        rightWall.setFillColor(new Color(0,0,0,0));
        rightWall.setLineColor(new Color(0,0,0,0));

        this.addStepListener(new StepListener() {
            @Override
            public void preStep(StepEvent e) {
                for (DynamicBody b : Level2.this.getDynamicBodies()) {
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
        return new Vec2(-60, -3);
    }

    @Override
    public boolean isComplete() {
        return false;
    }

    @Override
    public GameLevel getNextLevel() {
        return new Level3(game);
    }

    @Override
    public Color getBackgroundTint() {
        return new Color(255, 140, 0, 60);
    }
    // --------------------
    // Helpers (private)
    // --------------------

    private StaticBody makePlatform(float x, float y, float halfW, float halfH) {
        Shape s = new BoxShape(halfW, halfH);
        StaticBody p = new StaticBody(this, s);
        p.setPosition(new Vec2(x, y));

        // Tile the platform image so long platforms still look stretched nicely.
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
