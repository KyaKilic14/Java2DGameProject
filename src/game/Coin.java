package game;

import city.cs.engine.CircleShape;
import city.cs.engine.Shape;
import city.cs.engine.World;
import org.jbox2d.common.Vec2;
import city.cs.engine.BodyImage;
import city.cs.engine.SolidFixture;

public class Coin extends Consumable {

    private static final Shape COIN_SHAPE = new CircleShape(0.7f);
    private static final BodyImage COIN_IMAGE = new BodyImage("data/coin.png", 3.3f);

    public Coin(World world, Vec2 position) {
        super(world, position, 1, false, null);

        SolidFixture fixture = new SolidFixture(this, COIN_SHAPE);
        fixture.setFriction(0);
        fixture.setRestitution(0);
        addImage(COIN_IMAGE);
    }


    public String getSaveID() {
        return getPosition().x + "," + getPosition().y;
    }
}