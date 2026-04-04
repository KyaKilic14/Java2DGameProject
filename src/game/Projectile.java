package game;

import city.cs.engine.CircleShape;
import city.cs.engine.DynamicBody;
import city.cs.engine.Shape;
import city.cs.engine.World;
import java.awt.Color;
import org.jbox2d.common.Vec2;

public class Projectile extends DynamicBody {

    private static final Shape PROJECTILE_SHAPE = new CircleShape(0.35f);
    private static final float PROJECTILE_SPEED = 20f;

    public Projectile(World world, Vec2 startPosition, Vec2 direction) {
        super(world, PROJECTILE_SHAPE);

        setPosition(startPosition);
        setFillColor(Color.CYAN);
        setLineColor(Color.WHITE);
        setGravityScale(0);

        // Normalize the direction so the projectile always travels
        // at the same speed no matter where the mouse is.
        float length = (float) Math.sqrt(direction.x * direction.x + direction.y * direction.y);
        if (length == 0) {
            length = 1;
        }

        float dx = direction.x / length;
        float dy = direction.y / length;

        setLinearVelocity(new Vec2(dx * PROJECTILE_SPEED, dy * PROJECTILE_SPEED));
    }
}
