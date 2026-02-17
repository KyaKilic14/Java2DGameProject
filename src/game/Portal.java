package game;

import city.cs.engine.*;
import org.jbox2d.common.Vec2;

public class Portal extends StaticBody {

    private static final Shape PORTAL_SHAPE = new BoxShape(1.6f, 3.0f);

    public Portal(World world, Vec2 position) {
        super(world, PORTAL_SHAPE);
        setPosition(position);

        // make sure this file exists in your project: data/portal.png
        addImage(new BodyImage("data/portal.png", 6.0f));
    }
}