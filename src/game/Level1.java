package game;

import city.cs.engine.*;
import org.jbox2d.common.Vec2;
import java.awt.Color;

/**
 * Level builder helper.
 * Keeps all the level layout code in one place so Game.java stays clean.
 */

public class Level1 { // level 1

    /** Build the current level into the given world. */
    public static void buildLevel(World world) {

        // SECTION 1: intro (lots of breathing room)
        // Higher coins so you have to jump a bit to collect
        coinLine(world, -55f, -0.6f, 6, 2.0f);

        // SECTION 2: first forced jump (3 bushes under a higher platform)
        // long run-up -> hazard cluster -> reward platform
        new spikeBush(world, new Vec2(-28f, -5.0f));
        new spikeBush(world, new Vec2(-25f, -5.0f));
        new spikeBush(world, new Vec2(-22f, -5.0f));

        makePlatform(world, -18f, -1.7f, 4.2f, 0.35f);     // long platform
        coinArc(world, -18f, -1.0f);

        // SECTION 3: mixed platform heights (still only 1 level above ground)
        // short platform a bit lower
        new spikeBush(world, new Vec2(2f, -5.0f));
        makePlatform(world, 10f, -2.1f, 2.8f, 0.35f);
        coinLine(world, 7.5f, -0.7f, 4, 1.8f);

        // longer platform a bit higher + bush trio underneath
        new spikeBush(world, new Vec2(24f, -5.0f));
        new spikeBush(world, new Vec2(27f, -5.0f));
        new spikeBush(world, new Vec2(30f, -5.0f));
        makePlatform(world, 34f, -1.5f, 4.8f, 0.35f);
        coinArc(world, 34f, -0.9f);

        // "small spikes" on the platform (TEMP: using spikeBush placed higher)
        // Later: replace these with a dedicated SmallSpike class + smaller image
        // stretched down so they visually connect toward the floor
        new spikeBush(world, new Vec2(32.5f, -5.0f));
        new spikeBush(world, new Vec2(36.5f, -5.0f));

        // SECTION 3B: staggered platforms (stairs) + coins
        // simple staircase going up (still not a full "second floor")
        makePlatform(world, 44f, -2.4f, 2.2f, 0.35f);
        coinLine(world, 42.5f, -1.4f, 2, 1.2f);

        makePlatform(world, 52f, -2.0f, 2.2f, 0.35f);
        coinLine(world, 50.5f, -1.0f, 2, 1.2f);

        makePlatform(world, 60f, -1.6f, 2.2f, 0.35f);
        coinLine(world, 58.5f, -0.6f, 2, 1.2f);

        makePlatform(world, 68f, -1.2f, 2.2f, 0.35f);
        coinLine(world, 66.5f, -0.2f, 2, 1.2f);
        // SECTION 4: pipe zone (more pipes, different sizes)
        makePipe(world, 60f, -3.6f, 2.0f, 3.2f);  // big pipes
        makePipe(world, 72f, -4.2f, 1.6f, 2.6f);  // medium pipes
        makePipe(world, 82f, -4.7f, 1.2f, 2.1f);  // small pipes

        // bushes between pipes to punish sloppy landings
        new spikeBush(world, new Vec2(66f, -5.0f));
        new spikeBush(world, new Vec2(77f, -5.0f));

        // reward platform after pipe run
        makePlatform(world, 94f, -1.7f, 4.2f, 0.35f);
        coinLine(world, 90f, -0.6f, 6, 1.7f);

        // extra "small spikes" on the reward platform (TEMP)
        // stretched down so it doesn't float through the platform
        new spikeBush(world, new Vec2(92f, -5.0f));

        // SECTION 5: final stretch (more open, varied platform lengths)
        new spikeBush(world, new Vec2(118f, -5.0f));
        makePlatform(world, 128f, -2.0f, 3.0f, 0.35f);

        new spikeBush(world, new Vec2(144f, -5.0f));
        new spikeBush(world, new Vec2(147f, -5.0f));
        new spikeBush(world, new Vec2(150f, -5.0f));
        makePlatform(world, 156f, -1.6f, 5.2f, 0.35f);     // long final platform
        coinArc(world, 156f, -1.0f);

        // PORTAL (far off-screen so the player discovers it by walking)
        new Portal(world, new Vec2(190f, -4.5f));

        // Invisible world limits (player can't go past these)
        Shape wallShape = new BoxShape(0.5f, 50f); // thin wall, very tall

        StaticBody leftWall = new StaticBody(world, wallShape);
        leftWall.setPosition(new Vec2(-85f, 0f)); // a bit left of spawn (-70)
        leftWall.setFillColor(new Color(0, 0, 0, 0));
        leftWall.setLineColor(new Color(0, 0, 0, 0));

        StaticBody rightWall = new StaticBody(world, wallShape);
        rightWall.setPosition(new Vec2(205f, 0f)); // a bit right of the portal (190)
        rightWall.setFillColor(new Color(0, 0, 0, 0));
        rightWall.setLineColor(new Color(0, 0, 0, 0));
    }

    // --------------------
    // Helpers (private)
    // --------------------

    // simple rectangle platform (static)
    private static StaticBody makePlatform(World world, float x, float y, float halfW, float halfH) {
        Shape s = new BoxShape(halfW, halfH);
        StaticBody p = new StaticBody(world, s);
        p.setPosition(new Vec2(x, y));

        // Platform visuals:
        // - make them thinner by using a smaller image height
        // - stretch wider by tiling the same image across the platform length
        float imgH = halfH * 8.0f; // thinner than before (visual only)

        // tile count based on platform width (each tile ~4m wide in world terms)
        float fullW = halfW * 2.0f;
        float tileW = 4.0f;
        int tiles = Math.max(1, (int)Math.ceil(fullW / tileW));

        // place tiles evenly across the platform
        float startX = -halfW;
        float step = fullW / tiles;
        for (int i = 0; i < tiles; i++) {
            float offsetX = startX + step * (i + 0.5f);
            p.addImage(new BodyImage("data/platform.png", imgH)).setOffset(new Vec2(offsetX, 0f));
        }

        return p;
    }

    // simple pipe (tall rectangle)
    private static StaticBody makePipe(World world, float x, float y, float halfW, float halfH) {
        Shape s = new BoxShape(halfW, halfH);
        StaticBody pipe = new StaticBody(world, s);
        pipe.setPosition(new Vec2(x, y));

        // slightly smaller pipes (~10% reduction)
        float imgH = halfH * 3.0f;
        pipe.addImage(new BodyImage("data/pipe.png", imgH));

        return pipe;
    }

    // quick coin line (horizontal)
    private static void coinLine(World world, float startX, float y, int count, float spacing) {
        for (int i = 0; i < count; i++) {
            new Coin(world, new Vec2(startX + i * spacing, y));
        }
    }

    // simple 5-coin arc (reward jump)
    private static void coinArc(World world, float centerX, float baseY) {
        new Coin(world, new Vec2(centerX - 2f, baseY + 0.5f));
        new Coin(world, new Vec2(centerX - 1f, baseY + 1.2f));
        new Coin(world, new Vec2(centerX,       baseY + 1.6f));
        new Coin(world, new Vec2(centerX + 1f, baseY + 1.2f));
        new Coin(world, new Vec2(centerX + 2f, baseY + 0.5f));
    }
}
