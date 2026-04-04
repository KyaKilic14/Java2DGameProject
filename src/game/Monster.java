package game;

import city.cs.engine.BodyImage;
import city.cs.engine.BoxShape;
import city.cs.engine.DynamicBody;
import city.cs.engine.StepEvent;
import city.cs.engine.StepListener;
import city.cs.engine.World;
import org.jbox2d.common.Vec2;

public class Monster extends DynamicBody implements StepListener {

    // Wider than tall to better match your sprite
    private static final BoxShape MONSTER_SHAPE = new BoxShape(1.8f, 1.2f);

    private static final BodyImage MONSTER_IMAGE =
            new BodyImage("data/monster.png", 3.5f);

    private int damage;
    private float speed;
    private float chaseRange;
    private float jumpStrength;
    private float leftBound;
    private float rightBound;
    private boolean movingRight = true;
    private long lastJumpTime;
    private int hitsRemaining;
    private boolean dying;
    private long deathStartTimeMs;

    public Monster(World world, Vec2 position, float leftBound, float rightBound) {
        super(world, MONSTER_SHAPE);

        setPosition(position);
        addImage(MONSTER_IMAGE);
        world.addStepListener(this);

        this.damage = 25;
        this.speed = 0;
        this.chaseRange = 12f;
        this.jumpStrength = 10f;
        this.leftBound = leftBound;
        this.rightBound = rightBound;
        this.lastJumpTime = 0;
        this.hitsRemaining = 3 + (int) (Math.random() * 7); // 3 to 9 hits
        this.dying = false;
        this.deathStartTimeMs = 0;
    }

    public int getDamage() {
        return damage;
    }

    public void setDamage(int damage) {
        this.damage = damage;
    }

    public boolean isDying() {
        return dying;
    }

    public void takeProjectileHit(summonWizard hero) {
        if (dying) {
            return;
        }

        hitsRemaining--;

        if (hitsRemaining <= 0) {
            startDeath(hero);
        }
    }

    private void startDeath(summonWizard hero) {
        dying = true;
        deathStartTimeMs = System.currentTimeMillis();
        setGravityScale(0);
        setLinearVelocity(new Vec2(0, 0));
        hero.setShield(hero.getMaxShield());
    }

    public float getSpeed() {
        return speed;
    }

    public void setSpeed(float speed) {
        this.speed = speed;
    }

    public void patrol() {
        if (dying) {
            return;
        }
        Vec2 position = getPosition();

        if (movingRight) {
            setLinearVelocity(new Vec2(speed, getLinearVelocity().y));
            if (position.x >= rightBound) {
                movingRight = false;
            }
        } else {
            setLinearVelocity(new Vec2(-speed, getLinearVelocity().y));
            if (position.x <= leftBound) {
                movingRight = true;
            }
        }
    }

    public void chase(summonWizard hero) {
        if (dying) {
            return;
        }
        Vec2 monsterPos = getPosition();
        Vec2 heroPos = hero.getPosition();

        float dx = heroPos.x - monsterPos.x;
        float dy = heroPos.y - monsterPos.y;

        // If player is far, just patrol
        if (Math.abs(dx) > chaseRange) {
            patrol();
            return;
        }

        // Move toward player
        if (dx > 0) {
            setLinearVelocity(new Vec2(speed, getLinearVelocity().y));
        } else {
            setLinearVelocity(new Vec2(-speed, getLinearVelocity().y));
        }

        // Jump if player is above (with cooldown)
        long now = System.currentTimeMillis();
        if (dy > 1.5f && now - lastJumpTime > 1200) {
            setLinearVelocity(new Vec2(getLinearVelocity().x, jumpStrength));
            lastJumpTime = now;
        }
    }
    @Override
    public void preStep(StepEvent e) {
        if (dying) {
            long elapsedMs = System.currentTimeMillis() - deathStartTimeMs;
            float progress = elapsedMs / 1000.0f;

            setLinearVelocity(new Vec2(0, 0));
            setAngle((float) (Math.PI * 2 * progress));

            var img = getImages().isEmpty() ? null : getImages().get(0);
            if (img != null) {
                img.setScale(Math.max(0f, 1.0f - progress));
            }

            if (progress >= 1.0f) {
                destroy();
            }
            return;
        }

        setAngle(0);
        setAngularVelocity(0);
    }

    @Override
    public void postStep(StepEvent e) {
        // not used
    }
}