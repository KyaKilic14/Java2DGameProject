package game;

import city.cs.engine.BodyImage;
import city.cs.engine.BoxShape;
import city.cs.engine.DynamicBody;
import city.cs.engine.World;
import org.jbox2d.common.Vec2;

public class Monster extends DynamicBody {

    // Wider than tall to better match your sprite
    private static final BoxShape MONSTER_SHAPE = new BoxShape(1.8f, 1.2f);

    private static final BodyImage MONSTER_IMAGE =
            new BodyImage("data/monster.png", 3.5f);

    private int damage;
    private float speed;
    private float leftBound;
    private float rightBound;
    private boolean movingRight = true;

    public Monster(World world, Vec2 position, float leftBound, float rightBound) {
        super(world, MONSTER_SHAPE);

        setPosition(position);
        addImage(MONSTER_IMAGE);

        this.damage = 15;
        this.speed = 2.5f;
        this.leftBound = leftBound;
        this.rightBound = rightBound;
    }

    public int getDamage() {
        return damage;
    }

    public void setDamage(int damage) {
        this.damage = damage;
    }

    public float getSpeed() {
        return speed;
    }

    public void setSpeed(float speed) {
        this.speed = speed;
    }

    public void patrol() {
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
}