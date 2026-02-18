package game;

import city.cs.engine.CircleShape;
import city.cs.engine.Shape;
import city.cs.engine.World;
import org.jbox2d.common.Vec2;
import city.cs.engine.BodyImage;

public class Coin extends Consumable { // basically inherits consumable

    private static final Shape COIN_SHAPE = new CircleShape(0.7f);
    private static final BodyImage COIN_IMAGE = new BodyImage("data/coin.png", 3.3f);

    public Coin(World world, Vec2 position) {

        // scoreValue = 1
        // grantsAbility = false
        // abilityType = null

        super(world, COIN_SHAPE, position, 1, false, null);

        addImage(COIN_IMAGE);
    }
}