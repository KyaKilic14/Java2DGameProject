
package game;

import city.cs.engine.World;
import org.jbox2d.common.Vec2;
import java.awt.Color;

/**
 * Parent class for all game levels.
 * Each level will extend this.
 */
public abstract class GameLevel extends World {

    // The player (shared across levels)
    protected summonWizard player;
    /**
     * Each level must build its own layout.
     */
    public abstract void populate(Game game);

    /**
     * Where the player starts in this level.
     */
    public abstract Vec2 getStartPosition();

    /**
     * Returns true when level is complete.
     */
    public abstract boolean isComplete();

    /**
     * Returns the next level.
     */
    public abstract GameLevel getNextLevel();
    /**
     * Returns the background tint for this level.
     */
    public abstract Color getBackgroundTint();
}