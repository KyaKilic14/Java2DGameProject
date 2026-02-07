
package game;

import city.cs.engine.BodyImage;
import city.cs.engine.PolygonShape;
import city.cs.engine.StaticBody;
import city.cs.engine.World;
import org.jbox2d.common.Vec2;

/**
 * A reusable thorn bush obstacle.
 * One object = one bush at any position you choose.
 */
public class spikeBush extends StaticBody {

    public spikeBush(World world, Vec2 position) {
        super(world, new PolygonShape(
                -1.4f,  0.8f,  // top left point
                 0.0f,  2.0f,  // top spike point
                 1.4f,  0.8f,  // top right point
                 2.5f, -1.0f,  // bottom right
                -2.5f, -1.0f   // bottom left
        ));

        // place the bush in the world
        setPosition(position);

        // attach its image
        addImage(new BodyImage("data/bush.png", 5));
    }
}
