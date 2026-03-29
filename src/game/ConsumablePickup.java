package game;

import city.cs.engine.CollisionEvent;
import city.cs.engine.CollisionListener;

public class ConsumablePickup implements CollisionListener {

    private final summonWizard player;
    private final Game game;

    public ConsumablePickup(summonWizard player, Game game) {
        this.player = player;
        this.game = game;
    }

    @Override
    public void collide(CollisionEvent e) {

        if (e.getOtherBody() instanceof Consumable consumable) {

            player.addScore(consumable.getScoreValue());

            if (consumable instanceof Coin coin) {
                game.markCoinCollected(coin);
            }

            if (consumable.grantsAbility()) {
                // future power-up logic
            }

            consumable.destroy();
        }
    }
}