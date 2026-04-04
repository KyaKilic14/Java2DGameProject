package game;

import city.cs.engine.BodyImage;
import city.cs.engine.BoxShape;
import city.cs.engine.DynamicBody;
import city.cs.engine.World;
import city.cs.engine.StepEvent;
import city.cs.engine.StepListener;
import city.cs.engine.AttachedImage;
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

    /** The actual image instance attached to this body (lets us flip/scale it). */
    private final AttachedImage wizardSprite;

    /** Track which way the wizard is facing so we only flip when direction changes. */
    private boolean facingRight;

    /** Visual squash/stretch values (1.0 = normal size). */
    private static final float NORMAL_SPRITE_SCALE = 1.0f;
    private static final float JUMP_SPRITE_SCALE = 1.08f; // small "pop" on jump


    // ----------------------------
    //  PLAYER STATS
    // ----------------------------

    private int lives;
    private int health;
    private int maxHealth;
    private int score;
    private float shield;
    private float maxShield;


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
    private long lastStepTimeMs;


    // ----------------------------
    //  SPAWN / CHECKPOINT
    // ----------------------------

    private Vec2 spawnPoint;
    private Vec2 lastCheckPoint;
    private Runnable onDeath;


    // ----------------------------
    //  CONSTRUCTOR
    // ----------------------------

    public summonWizard(World world, Vec2 position) {
        super(world, WIZARD_SHAPE);          // create a DynamicBody with our hitbox
        // This version of the engine doesn't expose a simple "fixed rotation" toggle.
        // So we register as a StepListener and force the angle to 0 every step.
        world.addStepListener(this);

        setPosition(position);               // place the wizard in the world
        // Attach the image and keep the returned instance so we can flip/scale it later.
        this.wizardSprite = addImage(WIZARD_IMAGE);

        // Default direction: facing right (matches how your sprite was drawn initially).
        this.facingRight = false;

        // ---- initial stats ----
        this.lives = 3;
        this.maxHealth = 100;
        this.health = this.maxHealth;
        this.maxShield = 50f;
        this.shield = 0f;

        // ---- movement tuning ----
        this.walkSpeed = 8.0f;               // tweak this to change run speed
        this.jumpStrength = 15.0f;           // tweak this to change jump height

        // ---- state ----
        // We set this true initially so you can test jumping.
        // Later, for a proper platformer, you should set canJump using a collision listener
        // (true when you touch ground/platform; false when you jump).
        this.canJump = true;
        this.invincibleUntilMs = 0;
        this.lastStepTimeMs = System.currentTimeMillis();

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

        // Small visual effect: slightly scale up the sprite while jumping.
        wizardSprite.setScale(JUMP_SPRITE_SCALE);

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

        // Reset sprite size when we land.
        wizardSprite.setScale(NORMAL_SPRITE_SCALE);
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

    public int getScore() {
        return score;
    }

    public float getShield() {
        return shield;
    }

    public float getMaxShield() {
        return maxShield;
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

    // Called when the player touches a checkpoint
    public void activateCheckpoint(Vec2 checkpointPos) {
        this.lastCheckPoint = new Vec2(checkpointPos.x, checkpointPos.y);
        this.spawnPoint = new Vec2(checkpointPos.x, checkpointPos.y);
    }

    public void setCanJump(boolean canJump) {
        this.canJump = canJump;
    }

    public void addScore(int amount) {
        this.score += amount;
    }

    public void setLives(int lives) {
        this.lives = lives;
    }

    public void setHealth(int health) {
        this.health = health;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void setShield(float shield) {
        if (shield < 0) {
            this.shield = 0;
        } else if (shield > maxShield) {
            this.shield = maxShield;
        } else {
            this.shield = shield;
        }
    }

    public void addShield(float amount) {
        setShield(this.shield + amount);
    }


    // ----------------------------
    //  DAMAGE + RESPAWN
    // ----------------------------

    /**
     * Reduce health by the given amount.
     * Uses a short invincibility window so you don't lose all health instantly while touching a hazard.
     */
    public void takeDamage(int amount) {

        // stops health draining instantly if you keep touching the bush
        if (System.currentTimeMillis() < invincibleUntilMs) {
            return;
        }

        float remainingDamage = amount;

        // Shield absorbs damage first
        if (shield > 0) {
            if (shield >= remainingDamage) {
                shield -= remainingDamage;
                remainingDamage = 0;
            } else {
                remainingDamage -= shield;
                shield = 0;
            }
        }

        health -= (int) remainingDamage;

        // 1 second invincibility after taking damage
        invincibleUntilMs = System.currentTimeMillis() + 1000;

        // if health is gone, lose a life and trigger death handling
        if (health <= 0) {
            lives--;
            health = maxHealth;

            // If Game has registered a death callback, let Game decide what happens
            // (e.g. pause world + show respawn screen). Otherwise just respawn instantly.
            if (onDeath != null) {
                onDeath.run();
            } else {
                respawn();
            }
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
        shield = 0;

        // Reset sprite visuals on respawn.
        wizardSprite.setScale(NORMAL_SPRITE_SCALE);

        // After respawn, allow jump again.
        canJump = true;
    }

    // Called before each physics step. We keep the wizard upright here.
    @Override
    public void preStep(StepEvent e) {
        setAngle(0);
        setAngularVelocity(0);

        // Shield slowly drains over 10 seconds when full.
        long now = System.currentTimeMillis();
        float dt = (now - lastStepTimeMs) / 1000.0f;
        lastStepTimeMs = now;

        if (shield > 0) {
            float shieldDrainPerSecond = maxShield / 10.0f;
            shield -= shieldDrainPerSecond * dt;
            if (shield < 0) {
                shield = 0;
            }
        }

        // Flip the sprite based on current horizontal movement.
        // Using velocity avoids rapid flip-flopping caused by key repeat.
        float vx = getLinearVelocity().x;
        float deadzone = 0.1f; // ignore tiny jitter around 0

        if (vx > deadzone && !facingRight) {
            wizardSprite.flipHorizontal();
            facingRight = true;
        } else if (vx < -deadzone && facingRight) {
            wizardSprite.flipHorizontal();
            facingRight = false;
        }
    }

    @Override
    public void postStep(StepEvent e) {
        // not used
    }

    public void setOnDeath(Runnable onDeath) {
        this.onDeath = onDeath;
    }
}