package game;

import city.cs.engine.CollisionEvent;
import city.cs.engine.CollisionListener;
import city.cs.engine.StaticBody;

public class ConsumablePickup implements CollisionListener {

    private final summonWizard player;

    public ConsumablePickup(summonWizard player) {
        this.player = player;
    }

    @Override
    public void collide(CollisionEvent e) {

        if (e.getOtherBody() instanceof Consumable consumable) {

            // Increase score
            player.addScore(consumable.getScoreValue());

            // If ability item
            if (consumable.grantsAbility()) { // TO BE COMPLETED
               // player.grantAbility(consumable.getAbilityType());
            }

            // Remove the consumable from world
            consumable.destroy();
        }
    }
}
