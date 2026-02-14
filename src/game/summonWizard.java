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

    // Hitbox (half-width, half-height) in world units
    private static final BoxShape WIZARD_SHAPE = new BoxShape(1.0f, 2.0f);

    // movement
    // We use velocity-based movement for a "Mario-like" feel.
    // Only the X (horizontal) velocity is changed when walking, so falling/jumping still works.
    public void moveLeft() {
        Vec2 v = getLinearVelocity();
        setLinearVelocity(new Vec2(-walkSpeed, v.y));
    }

    public void moveRight() {
        Vec2 v = getLinearVelocity();
        setLinearVelocity(new Vec2(walkSpeed, v.y));
    }

    public void stopMoving() {
        Vec2 v = getLinearVelocity();
        setLinearVelocity(new Vec2(0, v.y));
    }

    // Jump: for now this allows jumping whenever canJump is true.
    // You'll set canJump=true when the player touches the ground/platform via a collision listener.
    public void jump() {
        if (!canJump) {
            return;
        }
        Vec2 v = getLinearVelocity();
        setLinearVelocity(new Vec2(v.x, jumpStrength));
        canJump = false;
    }

    // --- PLAYER STATS ---
    private int lives;
    private int health;
    private int maxHealth;

    // --- MOVEMENT ---
    private float walkSpeed;
    private float jumpStrength;

    // --- STATE FLAGS ---
    private boolean canJump;
    private long invincibleUntilMs;

    // --- SPAWN / RESPAWN ---
    private Vec2 spawnPoint;
    private Vec2 lastCheckPoint;

    public summonWizard(World world, Vec2 position) {
        super(world, WIZARD_SHAPE);

        // physics + visuals
        setPosition(position);
        addImage(new BodyImage("data/catWizard.png", 5.0f));

        // ---- initialise stats ----
        this.lives = 3;

        // health system (optional, but you declared it)
        this.maxHealth = 100;
        this.health = this.maxHealth;

        // ---- movement tuning ----
        this.walkSpeed = 6.0f;      // tune later
        this.jumpStrength = 12.0f;  // tune later

        // ---- state ----
        this.canJump = true;
        this.invincibleUntilMs = 0;

        // ---- spawn / checkpoint ----
        this.spawnPoint = new Vec2(position.x, position.y);
        this.lastCheckPoint = new Vec2(position.x, position.y);
    }

    // getters and setters go here
    public int getLives() {
        return lives;
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public float getWalkSpeed() {
        return walkSpeed;
    }

    public float getJumpStrength() {
        return jumpStrength;
    }

    public boolean canJump() {
        return canJump;
    }

    public boolean isInvincible() {
        return System.currentTimeMillis() < invincibleUntilMs;
    }

    public Vec2 getSpawnPoint() {
        return spawnPoint;
    }

    public Vec2 getLastCheckPoint() {
        return lastCheckPoint;
    }
    // setters
    public void setWalkSpeed(float walkSpeed) {
        this.walkSpeed = walkSpeed;
    }

    public void setJumpStrength(float jumpStrength) {
        this.jumpStrength = jumpStrength;
    }

    public void setSpawnPoint(Vec2 spawnPoint) {
        this.spawnPoint = new Vec2(spawnPoint.x, spawnPoint.y);
    }

    public void setLastCheckPoint(Vec2 lastCheckPoint) {
        this.lastCheckPoint = new Vec2(lastCheckPoint.x, lastCheckPoint.y);
    }

    public void setCanJump(boolean canJump) {
        this.canJump = canJump;
    }

    //---------------------------------------------------

    // sub procedure to make the character take damage
    public void takeDamage(int amount) {
        if (isInvincible()) return;

        health -= amount;

        invincibleUntilMs = System.currentTimeMillis() + 1000; // delay on invincibility milliseconds

        if (health <= 0) {
            lives--; // lives is reduced by 1
            health = maxHealth; // health is restored in preparation for respawn
            // need a die procedure & animation
            // need a respawn procedure and animation
            // to do: respawn here
        }
    }

    //respawn

    public void respawn() {
        setPosition(new Vec2(spawnPoint.x, spawnPoint.y));// sets spawn point, last checkpoint eventually
        setLinearVelocity(new Vec2(0, 0)); // makes the character still
        setAngularVelocity(0);
        canJump = false;
    }
}