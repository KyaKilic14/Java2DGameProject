package game;

import city.cs.engine.BodyImage;
import city.cs.engine.BoxShape;
import city.cs.engine.DynamicBody;
import city.cs.engine.World;
import city.cs.engine.StepEvent;
import city.cs.engine.StepListener;
import org.jbox2d.common.Vec2;

/**
 * Reusable cat-wizard player character.
 *
 * IMPORTANT IDEA:
 * - The IMAGE is just what you see.
 * - The SHAPE is what collides (the hitbox).
 *
 * This class stores player stats (lives/health), movement tuning (walkSpeed/jumpStrength),
 * and provides movement methods that the PlayerController calls.
 */
public class summonWizard extends DynamicBody implements StepListener {

    // ----------------------------
    //  HITBOX + VISUALS
    // ----------------------------

    /** Hitbox (half-width, half-height) in world units (metres). */
    private static final BoxShape WIZARD_SHAPE = new BoxShape(1.0f, 2.0f);

    /** Sprite image. Height is in world units. */
    private static final BodyImage WIZARD_IMAGE = new BodyImage("data/catWizard.png", 5.0f);


    // ----------------------------
    //  PLAYER STATS
    // ----------------------------

    private int lives;
    private int health;
    private int maxHealth;


    // ----------------------------
    //  MOVEMENT TUNING
    // ----------------------------

    /** How fast the wizard moves left/right (world units per second-ish). */
    private float walkSpeed;

    /** Upward velocity applied when jumping. Bigger = higher jump. */
    private float jumpStrength;


    // ----------------------------
    //  STATE FLAGS
    // ----------------------------

    /** If true, the wizard is allowed to jump. You should set this true when landing. */
    private boolean canJump;

    /** Invincibility timer: while current time < invincibleUntilMs, damage is ignored. */
    private long invincibleUntilMs;


    // ----------------------------
    //  SPAWN / CHECKPOINT
    // ----------------------------

    private Vec2 spawnPoint;
    private Vec2 lastCheckPoint;


    // ----------------------------
    //  CONSTRUCTOR
    // ----------------------------

    public summonWizard(World world, Vec2 position) {
        super(world, WIZARD_SHAPE);          // create a DynamicBody with our hitbox
        // This version of the engine doesn't expose a simple "fixed rotation" toggle.
        // So we register as a StepListener and force the angle to 0 every step.
        world.addStepListener(this);

        setPosition(position);               // place the wizard in the world
        addImage(WIZARD_IMAGE);              // draw the wizard sprite on top

        // ---- initial stats ----
        this.lives = 3;
        this.maxHealth = 100;
        this.health = this.maxHealth;

        // ---- movement tuning ----
        this.walkSpeed = 6.0f;               // tweak this to change run speed
        this.jumpStrength = 12.0f;           // tweak this to change jump height

        // ---- state ----
        // We set this true initially so you can test jumping.
        // Later, for a proper platformer, you should set canJump using a collision listener
        // (true when you touch ground/platform; false when you jump).
        this.canJump = true;
        this.invincibleUntilMs = 0;

        // ---- spawn / checkpoint ----
        // Store copies (Vec2 is mutable, so we avoid sharing references).
        this.spawnPoint = new Vec2(position.x, position.y);
        this.lastCheckPoint = new Vec2(position.x, position.y);
    }


    // ----------------------------
    //  MOVEMENT (called by PlayerController)
    // ----------------------------

    /** Move left by setting horizontal velocity to -walkSpeed (keeps current vertical velocity). */
    public void moveLeft() {
        Vec2 v = getLinearVelocity();
        setLinearVelocity(new Vec2(-walkSpeed, v.y));
    }

    /** Move right by setting horizontal velocity to +walkSpeed (keeps current vertical velocity). */
    public void moveRight() {
        Vec2 v = getLinearVelocity();
        setLinearVelocity(new Vec2(walkSpeed, v.y));
    }

    /** Stop horizontal movement but keep vertical movement (so falling/jumping still works). */
    public void stopMoving() {
        Vec2 v = getLinearVelocity();
        setLinearVelocity(new Vec2(0, v.y));
    }

    /**
     * Jump by setting upward velocity.
     *
     * Why canJump?
     * - Without it, holding W/Space or key-repeat can cause "rocket" jumps.
     * - Proper behaviour is: canJump becomes true when you LAND, and becomes false when you JUMP.
     */
    public void jump() {
        if (!canJump) {
            return;
        }

        Vec2 v = getLinearVelocity();
        setLinearVelocity(new Vec2(v.x, jumpStrength));

        // After we jump, disable jumping until we land again.
        canJump = false;
    }

    /**
     * Call this when the wizard lands on the ground/platform.
     *
     * You will typically call this from a CollisionListener attached to the wizard.
     */
    public void landed() {
        this.canJump = true;
    }


    // ----------------------------
    //  GETTERS
    // ----------------------------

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


    // ----------------------------
    //  SETTERS
    // ----------------------------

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


    // ----------------------------
    //  DAMAGE + RESPAWN
    // ----------------------------

    /**
     * Reduce health by the given amount.
     * Uses a short invincibility window so you don't lose all health instantly while touching a hazard.
     */
    public void takeDamage(int amount) {
        if (isInvincible()) {
            return;
        }

        health -= amount;

        // 1 second invincibility after taking damage
        invincibleUntilMs = System.currentTimeMillis() + 1000;

        if (health <= 0) {
            lives--;               // lose a life
            health = maxHealth;    // restore health for the next life
            // You can call respawn() here once you have a death animation / delay.
        }
    }

    /**
     * Teleport the wizard back to the spawn point and stop movement.
     * Also re-enables jumping so the player isn't stuck after respawn.
     */
    public void respawn() {
        setPosition(new Vec2(spawnPoint.x, spawnPoint.y));
        setLinearVelocity(new Vec2(0, 0));
        setAngularVelocity(0);

        // After respawn, allow jump again.
        canJump = true;
    }

    // Called before each physics step. We keep the wizard upright here.
    @Override
    public void preStep(StepEvent e) {
        setAngle(0);
        setAngularVelocity(0);
    }

    @Override
    public void postStep(StepEvent e) {
        // not used
    }
}