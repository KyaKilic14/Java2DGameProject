
package game;

import city.cs.engine.BodyImage;
import city.cs.engine.BoxShape;
import city.cs.engine.DynamicBody;
import city.cs.engine.World;
import org.jbox2d.common.Vec2;

/**
 * Reusable cat-wizard player character.
 * This is a dynamic physics body (it can move, collide, and respond to gravity).
 */
public class summonWizard extends DynamicBody {

    // --- PLAYER STATS ---
    private int lives;
    private int health;
    private int maxHealth;
    // --- MOVEMENT ---
    private float walkSpeed;
    private float jumpStrength;
    // --- STATE FLAGS ---
    private boolean canJump;
    private boolean invincible;
    // --- SPAWN / RESPAWN ---
    private Vec2 spawnPoint;
    private Vec2 lastCheckPoint;


    // Hitbox (half-width, half-height) in world units
    private static final BoxShape WIZARD_SHAPE = new BoxShape(1.0f, 2.0f);

    public summonWizard(World world, Vec2 position) {
        super(world, WIZARD_SHAPE);
        setPosition(position);
        addImage(new BodyImage("data/catWizard.png", 5.0f));
    }

    // getters and setters
};
